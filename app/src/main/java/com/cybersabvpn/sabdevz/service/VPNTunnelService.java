package com.cybersabvpn.sabdevz.service;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.net.VpnService;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import android.os.StrictMode;
import androidx.core.app.NotificationCompat;
import com.trilead.ssh2.transport.TransportManager;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.core.CIDRIP;
import com.cybersabvpn.sabdevz.core.NetworkSpace;
import com.cybersabvpn.sabdevz.core.vpnutils.Pdnsd;
import com.cybersabvpn.sabdevz.core.vpnutils.Tun2Socks;
import com.cybersabvpn.sabdevz.core.vpnutils.VpnUtils;
import com.cybersabvpn.sabdevz.logger.hLogStatus;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import io.michaelrocks.paranoid.Obfuscate;

@Obfuscate
public class VPNTunnelService extends VpnService implements SettingsConstants {
    public static final String START_VPN_SERVICE = "com.cybersabvpn.sabdevz.service.START_VPN_SERVICE";
    public static final String STOP_VPN_SERVICE = "com.cybersabvpn.sabdevz.service.STOP_VPN_SERVICE";
    private ConfigUtil mConfig;
    private int mMtu = 1500;
    private Thread mBuilderThread;
    private Pdnsd mPdnsd;
    private static final String VPN_INTERFACE_NETMASK = "255.255.255.0";
    private Tun2Socks mTun2Socks;
    private static final int DNS_RESOLVER_PORT = 53;
    public final AtomicBoolean isServiceRunning = new AtomicBoolean(false);
    private final IBinder mBinder = new LocalBinder();
    private VpnUtils.PrivateAddress mPrivateAddress;
    private AtomicReference<ParcelFileDescriptor> mTunFd;
    private AtomicBoolean mRoutingThroughTunnel;
    private NetworkSpace mRoutes;
    private static VPNTunnelService mInstance;
    private final int NOTIFICATION_ID = 456;

    public static VPNTunnelService getInstance() {
        return mInstance;
    }
    public class LocalBinder extends Binder {
        public VPNTunnelService getService() {
            return VPNTunnelService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        String action = intent.getAction();
        if (action != null && action.equals(START_VPN_SERVICE)) return mBinder;
        else return super.onBind(intent);
    }


    public void onCreate() {
        super.onCreate();
        mInstance = this;
        StrictMode.ThreadPolicy.Builder builder = new StrictMode.ThreadPolicy.Builder();
        StrictMode.setThreadPolicy(builder.permitAll().build());
        mConfig = ConfigUtil.getInstance(VPNTunnelService.this);
        mTunFd = new AtomicReference<>();
        mRoutingThroughTunnel = new AtomicBoolean(false);
        mRoutes = new NetworkSpace();
    }

    @Override
    public void onDestroy() {
        mInstance = null;
        super.onDestroy();
    }

    public int onStartCommand(Intent intent, int flags, int startId)  {
        if (intent == null) return START_NOT_STICKY;
        String action = intent.getAction();
        if (action == null) return START_NOT_STICKY;

        // Show notification for SDK 34+ requirement
        showNotification();

        switch (action) {
            case START_VPN_SERVICE:
                addLogInfo("Starting VPN Service");
                submit_establish_builder();
                break;
            case STOP_VPN_SERVICE:
                submit_destroy_builder();
                break;
        }
        return START_STICKY;
    }

    private void showNotification() {
        String channelId = "vpn_tunnel_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "VPN Tunnel", NotificationManager.IMPORTANCE_LOW);
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_app_icon)
                .setContentTitle(getString(R.string.app_name))
                .setContentText("VPN Service is running")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }


    private void submit_establish_builder(){
        if (mBuilderThread != null) {
            mBuilderThread.interrupt();
            mBuilderThread = null;
        }

        boolean enableTethering = mConfig.getIsTetheringSubnet();
        boolean dnsByPass = mConfig.getServerType().equals(SERVER_TYPE_DNS);
        boolean enabledFilter = mConfig.getIsFilterApps();
        boolean filterBypassMode = mConfig.getIsFilterBypassMode();
        boolean forwardDns = mConfig.getVpnDnsForward();
        String[] dnsResolver = mDnsResolvers();
        String excludeIps = excludeIps();
        Set<String> filterApps = mConfig.getPackageFilterApps();

        mBuilderThread = new Thread(() -> {
            try{
                startVpn(forwardDns,dnsResolver,excludeIps,enabledFilter,filterBypassMode,filterApps,enableTethering,dnsByPass);
            }catch (Exception ex){
                destroyAll();
            }
        });
        mBuilderThread.start();
    }

    private void destroyAll(){
        if (isServiceRunning.get())addLogInfo("application is not prepared or revoked");
        submit_destroy_builder();
        if(hLogStatus.isTunnelActive())startService(new Intent(VPNTunnelService.this, SabrinaService.class).setAction(SabrinaService.STOP_SERVICE).putExtra("stateSTOP_SERVICE", getResources().getString(R.string.state_disconnected)));
    }

    private void submit_destroy_builder(){
        new Thread(() -> {
            boolean isV2RAY = mConfig.getServerType().contains("v2ray");
            try {
                if (mTun2Socks != null) {
                    mTun2Socks.interrupt();
                    mTun2Socks = null;
                }
            }catch (Exception ignored){}
            try {
                if (mPdnsd != null) {
                    mPdnsd.interrupt();
                    mPdnsd = null;
                }
            }catch (Exception ignored){}
            try {
                ParcelFileDescriptor tunFd = mTunFd.getAndSet(null);
                if (tunFd != null) {
                    tunFd.close();
                }
            }catch (Exception ignored){}
            try {
                if (mBuilderThread != null) {
                    mBuilderThread.interrupt();
                    mBuilderThread = null;
                }
            }catch (Exception ignored){}
            if (isServiceRunning.get() && !isV2RAY){
                addLogInfo("<b>VPNService stopped</b>");
            }
            isServiceRunning.set(false);
            stopForeground(true);
        }).start();
    }


    private String excludeIps() {
        try {
            if (mConfig.getServerType().equals(SERVER_TYPE_UDP_HYSTERIA_V1)) {
                return mConfig.getSecureString(SERVER_KEY);
            }
            if (mConfig.getServerType().equals(SERVER_TYPE_DNS)) {
                return null;
            }
            if (mConfig.getServerType().contains("v2ray")) {
                return null;
            }
            String serverIP = mConfig.getSecureString(SERVER_KEY);
            if (mConfig.getPayloadType()==PAYLOAD_TYPE_HTTP_PROXY) {
                serverIP = mConfig.getSecureString(PROXY_IP_KEY);
            }
            if (mConfig.getServerType().equals(SERVER_TYPE_OVPN) && !mConfig.getSocketTYPE().equals("cf")){
                serverIP = mConfig.getSecureString(SERVER_KEY);
            }
            InetAddress addr = TransportManager.createInetAddress(serverIP);
            return addr.getHostAddress();
        } catch (UnknownHostException e) {
            return null;
        }
    }


    private String[] mDnsResolvers(){
        boolean forwardDns = mConfig.getVpnDnsForward();
        if (forwardDns)
            return mConfig.getVpnDnsResolver();
        else{
            List<String> lista = VpnUtils.getNetworkDnsServer(VPNTunnelService.this);
            if (lista != null && !lista.isEmpty()) {
                return new String[]{lista.get(0)};
            } else {
                return new String[]{"8.8.8.8"};
            }
        }
    }


    @SuppressLint("ObsoleteSdkInt")
    private void startVpn(boolean forwardDns, String[] dnsResolver, String excludeIps, boolean enabledFilter, boolean filterBypassMode, Set<String> filterApps, boolean enableTethering, boolean isSlowDNS) throws Exception {
        String socksServerAddress = "127.0.0.1:"+mConfig.getLocalPort();
        String udpResolver = (this.mConfig.getVpnUdpForward())?this.mConfig.getVpnUdpResolver():null;
        boolean mUdpDnsRelay = (forwardDns && udpResolver == null || !forwardDns && udpResolver != null);
        StringBuilder routeMessage = new StringBuilder("Routes: ");
        StringBuilder routeExcludeMessage = new StringBuilder("Routes Excluded: ");

        mPrivateAddress = VpnUtils.selectPrivateAddress();

        if (excludeIps != null) {
            for (String ip : excludeIps.split(",")) {
                ip = ip.trim();
                try {
                    InetAddress addr = InetAddress.getByName(ip);
                    if (addr instanceof Inet4Address) {
                        mRoutes.addIP(new CIDRIP(ip, 32), false);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        Locale previousLocale = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("en"));
            ParcelFileDescriptor tunFd;
            Builder builder = new Builder().addAddress(mPrivateAddress.mIpAddress, mPrivateAddress.mPrefixLength);
            mRoutes.addIP(new CIDRIP("0.0.0.0", 0), true);
            mRoutes.addIP(new CIDRIP("10.0.0.0", 8), false);
            mRoutes.addIP(new CIDRIP(mPrivateAddress.mSubnet, mPrivateAddress.mPrefixLength), false);

            if (enableTethering) {
                mRoutes.addIP(new CIDRIP("192.168.42.0", 23), false);
                mRoutes.addIP(new CIDRIP("192.168.44.0", 24), false);
                mRoutes.addIP(new CIDRIP("192.168.49.0", 24), false);
            }

            for (String dns : dnsResolver) {
                try {
                    builder.addDnsServer(dns);
                    mRoutes.addIP(new CIDRIP(dns, 32), forwardDns);
                } catch (IllegalArgumentException iae) {
                    addLogInfo(String.format("Error Adding dns %s, %s", dns, iae.getLocalizedMessage()));
                }
            }

            if (isSlowDNS) {
                mMtu = 1300;
            }
            builder.setMtu(mMtu);

            Collection<NetworkSpace.ipAddress> include_routes = mRoutes.getNetworks(true);
            for (NetworkSpace.ipAddress ip : include_routes) {
                routeMessage.append(String.format("%s/%s", ip.getIPv4Address(), ip.networkMask)).append(", ");
            }
            if (routeMessage.length() > 8) routeMessage.delete(routeMessage.length()-2, routeMessage.length());

            Collection<NetworkSpace.ipAddress> exclude_routes = mRoutes.getNetworks(false);
            for (NetworkSpace.ipAddress ip : exclude_routes) {
                routeExcludeMessage.append(String.format("%s/%s", ip.getIPv4Address(), ip.networkMask)).append(", ");
            }
            if (routeExcludeMessage.length() > 17) routeExcludeMessage.delete(routeExcludeMessage.length()-2, routeExcludeMessage.length());

            addLogInfo(routeMessage.toString());
            addLogInfo(routeExcludeMessage.toString());

            for (NetworkSpace.ipAddress route : mRoutes.getPositiveIPList()) {
                try {
                    builder.addRoute(route.getIPv4Address(), route.networkMask);
                } catch (IllegalArgumentException ia) {
                    addLogInfo("Route rejected: " + route + " " + ia.getLocalizedMessage());
                }
            }

            if (isSlowDNS) builder.addDisallowedApplication(getPackageName());

            String[] snifferApps = {
                    "com.guoshi.httpcanary", "com.guoshi.httpcanary.premium",
                    "app.greyshirts.sslcapture", "com.minhui.networkcapture",
                    "com.eg42.pcapdroid", "jp.co.taosoftware.android.packetcapture",
                    "com.evp.proxy", "com.github.xf2016.httpcapture",
                    "bin.mt.plus", "bin.mt.plus.canary", "com.wn.app.np",
                    "com.termux", "com.data.phreak", "com.data.dor"
            };
            for (String snifferPkg : snifferApps) {
                try {
                    builder.addDisallowedApplication(snifferPkg);
                } catch (Exception ignored) {}
            }

            if (enabledFilter) {
                for (String app_pacote : filterApps) {
                    try {
                        if (filterBypassMode) builder.addDisallowedApplication(app_pacote);
                        else builder.addAllowedApplication(app_pacote);
                    } catch(PackageManager.NameNotFoundException e) {
                        addLogInfo("App " + app_pacote + " not found.");
                    }
                }
            }

            tunFd = builder
                    .setSession(String.format("%s - %s", getString(R.string.app_name), mConfig.getServerName()))
                    .setConfigureIntent(ConfigUtil.getPendingIntent(VPNTunnelService.this))
                    .establish();

            if (tunFd == null) { destroyAll(); return; }

            mTunFd.set(tunFd);
            mRoutingThroughTunnel.set(false);

            if (routeThroughTunnel(socksServerAddress,dnsResolver,forwardDns,udpResolver,mUdpDnsRelay)){
                mRoutes.clear();
                isServiceRunning.set(true);
                addLogInfo("<font color = #68B86B><b>VPNService Connected</b>");
            }
        } catch (Exception e) {
            throw new Exception("startVpn failed", e);
        } finally {
            Locale.setDefault(previousLocale);
        }
    }


    @SuppressLint("DefaultLocale")
    private boolean routeThroughTunnel(final String socksServerAddress, final String[] dnsResolver, boolean forwardDns, final String udpResolver, final boolean transparentDns){
        if (!mRoutingThroughTunnel.compareAndSet(false, true)) {
            destroyAll();
            return false;
        }
        final ParcelFileDescriptor tunFd = mTunFd.get();
        if (tunFd == null) {
            destroyAll();
            return false;
        }

        String dnsgwRelay = null;
        if (forwardDns) {
            int pdnsdPort = VpnUtils.findAvailablePort(8091, 10);
            dnsgwRelay = String.format("%s:%d", mPrivateAddress.mIpAddress, pdnsdPort);
            mPdnsd = new Pdnsd(VPNTunnelService.this, dnsResolver, DNS_RESOLVER_PORT, mPrivateAddress.mIpAddress, pdnsdPort);
            mPdnsd.start();
        }
        mTun2Socks = new Tun2Socks(VPNTunnelService.this, tunFd, mMtu, mPrivateAddress.mRouter, VPN_INTERFACE_NETMASK, socksServerAddress, udpResolver, dnsgwRelay, transparentDns);
        mTun2Socks.start();
        return true;
    }

    private void addLogInfo(String msg){
        String hst = mConfig.getSecureString(SERVER_KEY);
        String prx = mConfig.getSecureString(PROXY_IP_KEY);
        String dns = mConfig.getSecureString(DNS_NAME_SERVER_KEY);
        if (!msg.contains(hst) || !msg.contains(prx) || !msg.contains(dns)){
            hLogStatus.logInfo(msg);
        }
    }

}
