package com.cybersabvpn.sabdevz.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.widget.Toast;
import android.view.View;
import android.widget.TextView;

import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.service.SabrinaService;

import java.lang.reflect.Field;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.security.GeneralSecurityException;
import java.util.Enumeration;

import android.telephony.TelephonyManager;
import io.michaelrocks.paranoid.Obfuscate;

@Obfuscate
@SuppressLint("StaticFieldLeak")
public class util implements SettingsConstants {

    private static Context mContext;
    private static ConfigUtil mConfig;

    public static String x = new String(new byte[]{68,101,120,116,101,114,69,115,107,97,108,97,114,116,101,50,48,50,52});

    public util(Context c)
    {
        mContext = c;
        mConfig = ConfigUtil.getInstance(c);
    }
    private static Context mContext(){
        if(mContext==null){
            return MainApplication.getApp();
        }
        return mContext;
    }



    public void overrideFont(String defaultFontNameToOverride, String customFontFileNameInAssets) {
        try {
            final Typeface customFontTypeface = Typeface.createFromAsset(mContext().getAssets(), customFontFileNameInAssets);
            final Field defaultFontTypefaceField = Typeface.class.getDeclaredField(defaultFontNameToOverride);
            defaultFontTypefaceField.setAccessible(true);
            defaultFontTypefaceField.set(null, customFontTypeface);
        } catch (Exception e) {
            Toast.makeText(mContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static void showToast(String title, String subtitle){
        Toast toast = new Toast(mContext());
        toast.setDuration(Toast.LENGTH_LONG);
        @SuppressLint("InflateParams") View custom_view = LayoutInflater.from(mContext()).inflate(R.layout.snackbar, null);
        View bg = custom_view.findViewById(R.id.toast_bg);
        bg.setBackgroundResource(R.drawable.bg_round_d);
        bg.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(mContext(), R.color.colorAccent)));
        
        TextView tv1 = custom_view.findViewById(R.id.itemtoastTv1);
        TextView tv2 = custom_view.findViewById(R.id.itemtoastTv2);
        
        tv1.setTextColor(Color.WHITE);
        tv2.setTextColor(Color.WHITE);
        
        tv1.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        tv2.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        tv1.setText(title);
        tv2.setText(subtitle);
        toast.setView(custom_view);
        toast.show();
    }
    public static void showToastGreen(String title, String subtitle){
        Toast toast = new Toast(mContext());
        toast.setDuration(Toast.LENGTH_LONG);
        @SuppressLint("InflateParams") View custom_view = LayoutInflater.from(mContext()).inflate(R.layout.snackbar, null);
        View bg = custom_view.findViewById(R.id.toast_bg);
        bg.setBackgroundResource(R.drawable.bg_round_d);
        bg.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(mContext(), R.color.colorAccent)));

        TextView tv1 = custom_view.findViewById(R.id.itemtoastTv1);
        TextView tv2 = custom_view.findViewById(R.id.itemtoastTv2);

        tv1.setTextColor(Color.WHITE);
        tv2.setTextColor(Color.WHITE);

        tv1.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        tv2.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        tv1.setText(title);
        tv2.setText(subtitle);
        toast.setView(custom_view);
        toast.show();
    }
    public static void showToastRed(String title, String subtitle){
        Toast toast = new Toast(mContext());
        toast.setDuration(Toast.LENGTH_LONG);
        @SuppressLint("InflateParams") View custom_view = LayoutInflater.from(mContext()).inflate(R.layout.snackbar, null);
        View bg = custom_view.findViewById(R.id.toast_bg);
        bg.setBackgroundResource(R.drawable.bg_round_d);
        bg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F44336")));
        
        TextView tv1 = custom_view.findViewById(R.id.itemtoastTv1);
        TextView tv2 = custom_view.findViewById(R.id.itemtoastTv2);
        
        tv1.setTextColor(Color.WHITE);
        tv2.setTextColor(Color.WHITE);

        tv1.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        tv2.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        tv1.setText(title);
        tv2.setText(subtitle);
        toast.setView(custom_view);
        toast.show();
    }

    //shakil_devz_telegram@xlvipv2ray
    public static String encrypt(String str) {
        try {
            str = c_00.encrypt(SabrinaService.xs, str);
        } catch (GeneralSecurityException ignored) {
        }
        return str;
    }

    //shakil_devz_telegram@xlvipv2ray
    public static String decrypt(String str) {
        try {
            str = c_00.decrypt(SabrinaService.xs, str);
        } catch (GeneralSecurityException ignored) {
        }
        return str;
    }

    public static boolean isMyApp(){
        if(!mContext().getString(R.string.app_name).equals("CyberSab Vpn")){
            return false;
        }else return mContext().getPackageName().equals(new String("com.cybersabvpn.sabdevz"));
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return false;
        }
        NetworkInfo info = connectivityManager.getActiveNetworkInfo();
        return info != null && info.isAvailable() && info.isConnected();
    }

    public static String getLocalIpAddress() {
        try {
            for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements();) {
                NetworkInterface intf = en.nextElement();
                for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements();) {
                    InetAddress inetAddress = enumIpAddr.nextElement();
                    if (!inetAddress.isLoopbackAddress() && inetAddress instanceof Inet4Address) {
                        return inetAddress.getHostAddress();
                    }
                }
            }
        } catch (SocketException ex) {
            ex.printStackTrace();
        }
        return "0.0.0.0";
    }

    public interface NetworkChangeListener {
        void onNetworkChanged(String type, String ip);
    }

    public static void observeNetworkChange(Context context, NetworkChangeListener listener) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        android.net.NetworkRequest request = new android.net.NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                listener.onNetworkChanged(getNetworkType(context), getLocalIpAddress());
            }

            @Override
            public void onLost(Network network) {
                listener.onNetworkChanged("Offline", "Checking Ip..");
            }

            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities cap) {
                listener.onNetworkChanged(getNetworkType(context), getLocalIpAddress());
            }
        };

        if (cm != null) {
            cm.registerNetworkCallback(request, callback);
        }
    }
    public static String getNetworkType(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return "Unknown";

        NetworkInfo info = cm.getActiveNetworkInfo();
        if (info == null || !info.isConnected()) return "Offline";

        if (info.getType() == ConnectivityManager.TYPE_WIFI) return "Wifi Connection";

        if (info.getType() == ConnectivityManager.TYPE_MOBILE) {
            int networkType = info.getSubtype();
            return switch (networkType) {
                case TelephonyManager.NETWORK_TYPE_GPRS, TelephonyManager.NETWORK_TYPE_EDGE,
                     TelephonyManager.NETWORK_TYPE_GSM -> "Mobile Data/2G";
                case TelephonyManager.NETWORK_TYPE_UMTS, TelephonyManager.NETWORK_TYPE_HSDPA,
                     TelephonyManager.NETWORK_TYPE_HSPA, TelephonyManager.NETWORK_TYPE_HSPAP ->
                        "Mobile Data/3G";
                case TelephonyManager.NETWORK_TYPE_LTE, 19 ->
                        "Mobile Data/4G-LTE";
                case TelephonyManager.NETWORK_TYPE_NR -> "Mobile Data/5G";
                default -> "Data";
            };
        }
        return "Connected";
    }

    public static String pw_repl(String user, String pw) {
        return pw;
    }

    public static String b(Context context) {
        try {
            StringBuilder sb = new StringBuilder();
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature sign : info.signatures) {
                sb.append(sign.toCharsString());
            }
            return sb.toString();
        }catch(Exception e){
            return "";
        }
    }
}
   
