package com.cybersabvpn.sabdevz.thread;

import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.core.vpnutils.CustomNativeLoader;
import com.cybersabvpn.sabdevz.core.vpnutils.StreamGobbler;
import com.cybersabvpn.sabdevz.core.vpnutils.VpnUtils;
import com.cybersabvpn.sabdevz.logger.hLogStatus;
import com.cybersabvpn.sabdevz.service.SabrinaService;
import com.cybersabvpn.sabdevz.utils.util;


public class DNSTunnelThread extends Thread implements SettingsConstants {

    private static final String DNS_BIN = "libdns";
    private Process dnsProcess;
    private File filedns;
    private final Context context;
    private final ConfigUtil mConfig;

    public DNSTunnelThread(Context context) {
        this.context = context;
        mConfig = ConfigUtil.getInstance(context);
    }

    @Override
    public final void run() {
        super.run();
        if (!SabrinaService.isRunning) {
            interrupt();
            return;
        }

        StreamGobbler stdoutGobbler = null;
        StreamGobbler stderrGobbler = null;

        try {
            hLogStatus.updateStateString(hLogStatus.VPN_CONNECTING, context.getString(R.string.state_connecting));
            addLogInfo("<b>DNS Tunnel: </b>" + context.getString(R.string.state_connecting));

            filedns = CustomNativeLoader.loadNativeBinary(context, DNS_BIN, new File(context.getFilesDir(), DNS_BIN));
            if (filedns == null) {
                interrupt();
                throw new IOException("<b>DNS Tunnel: </b> bin not found");
            }

            String dnsAddrRaw = this.mConfig.getSecureString(DNS_ADDRESS_KEY);
            if (dnsAddrRaw == null || dnsAddrRaw.trim().isEmpty()) {
                dnsAddrRaw = "1.1.1.1";
            }
            dnsAddrRaw = dnsAddrRaw.trim();

            String pubKey = mConfig.getSecureString(DNS_PUBLIC_KEY);
            String nameServer = this.mConfig.getSecureString(DNS_NAME_SERVER_KEY);

            if (nameServer == null || nameServer.trim().isEmpty()) {
                addLogInfo("<b>DNS Tunnel error: </b>Nameserver is empty");
                return;
            }
            nameServer = nameServer.trim();

            List<String> cmd = new ArrayList<>();
            cmd.add(filedns.getCanonicalPath());

            boolean isDoh = dnsAddrRaw.startsWith("https://") || dnsAddrRaw.startsWith("http://");

            if (isDoh) {
                cmd.add("-doh");
                cmd.add(dnsAddrRaw);
                addLogInfo("<b>DNS Target (DoH): </b> NS=" + nameServer + " | Resolver=" + dnsAddrRaw);
            } else {
                String dnsAddr = "1.1.1.1";
                java.util.regex.Matcher matcher = java.util.regex.Pattern
                        .compile("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b")
                        .matcher(dnsAddrRaw);
                if (matcher.find()) {
                    dnsAddr = matcher.group();
                } else if (dnsAddrRaw.contains(":")) {
                    dnsAddr = dnsAddrRaw.split(":")[0].trim();
                }
                if (dnsAddr.isEmpty()) {
                    dnsAddr = "1.1.1.1";
                }
                dnsAddr = dnsAddr + ":53";

                cmd.add("-udp");
                cmd.add(dnsAddr);
                addLogInfo("<b>DNS Target (UDP): </b> NS=" + nameServer + " | Resolver=" + dnsAddr);
            }

            if (pubKey != null && !pubKey.trim().isEmpty()) {
                cmd.add("-pubkey");
                cmd.add(pubKey.trim());
            }

            cmd.add(nameServer);
            cmd.add("127.0.0.1:2222");

            ProcessBuilder pb = new ProcessBuilder(cmd);
            dnsProcess = pb.start();

            StreamGobbler.OnLineListener onLineListener = log -> {
                addLogInfo("<b>DNS Tunnel: </b>" + log);
            };

            stdoutGobbler = new StreamGobbler(dnsProcess.getInputStream(), onLineListener);
            stderrGobbler = new StreamGobbler(dnsProcess.getErrorStream(), onLineListener);

            stdoutGobbler.start();
            stderrGobbler.start();

            dnsProcess.waitFor();
        } catch (IOException | InterruptedException e) {
            interrupt();
            addLogInfo("DNS Tunnel error: " + e.getMessage());
        } catch (Exception ex) {
            hLogStatus.logDebug("DNS Tunnel Error" + ex.getMessage());
        } finally {
            if (stdoutGobbler != null) {
                try {
                    stdoutGobbler.join(500);
                } catch (InterruptedException ignored) {
                }
            }
            if (stderrGobbler != null) {
                try {
                    stderrGobbler.join(500);
                } catch (InterruptedException ignored) {
                }
            }
            if (dnsProcess != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    dnsProcess.destroyForcibly();
                }
            }
            try {
                if (filedns != null) {
                    VpnUtils.killProcess(filedns);
                }
            } catch (Exception ignored) {
            }
            dnsProcess = null;
            filedns = null;
        }
    }


    private void addLogInfo(String mLog) {
        if (mLog != null && !mLog.isEmpty()) {
            hLogStatus.logInfo(mLog);
        }
    }

    @Override
    public void interrupt() {
        super.interrupt();
        if (dnsProcess != null)
            dnsProcess.destroy();
        try {
            if (filedns != null)
                VpnUtils.killProcess(filedns);
        } catch (Exception ignored) {
        }
        dnsProcess = null;
        filedns = null;
    }

}


