package com.cybersabvpn.sabdevz.view;

import android.app.DatePickerDialog;
import android.content.Context;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.view.ContextThemeWrapper;

import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.Spinner;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.adapter.SerAdapter;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.utils.SpinnerListener;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

import android.widget.AdapterView;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.utils.c_01;
import com.cybersabvpn.sabdevz.utils.util;
import android.content.SharedPreferences;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;

public class ServerDialog implements SettingsConstants {
    private final int mTimeFormat = -100;
    public static final int TIME_FORMAT_NONE = 0;
    public static final int TIME_FORMAT_SHORT = 1;
    public static final int TIME_FORMAT_ISO = 2;
    private long mValidade = 0;
    private final SharedPreferences mPref;
    private final AlertDialog a;
    private final Context c;
    private TextView sName_xp;
    private View server_web_renew_lay;
    private TextInputEditText sName, sUdpObfs, etServerIP, etV2rayID, etServerCloudFront, etServerHTTP, etTcpPort, etSSLPort, etUser, etPass, etCertificate, etProxyHost, etProxyPort, edServerWebRenew;
    private Spinner sFlag, category, serverType, serverV2rayMode;
    private CheckBox ckUseLogin, ckMultiCert, protegerCheck, protect;
    private View v;
    private final ConfigUtil mConfig;
    private boolean isAddOrEdited = false;

    public ServerDialog(Context c) {
        mConfig = ConfigUtil.getInstance(c);
        mPref = MainApplication.getPrivateSharedPreferences();
        Context themedContext = new ContextThemeWrapper(c, R.style.AppTheme);
        a = new AlertDialog.Builder(themedContext, mConfig.getAlertDialog()).create();
        a.setCancelable(false);
        this.c = themedContext;
    }

    private void setupCloudFrontListener() {
        etServerCloudFront.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int position = serverType.getSelectedItemPosition();
                if (position == 0 || position == 1 || position == 5) {
                    etProxyHost.setText(s.toString());
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    public void add() {
        v = LayoutInflater.from(c).inflate(R.layout.dialog_add_server, null);
        v.findViewById(R.id.color_bg).setBackgroundColor(mConfig.getColorAccent());
        v.findViewById(R.id.save).setBackgroundTintList(ColorStateList.valueOf(mConfig.getColorAccent()));
        
        ((TextView) v.findViewById(R.id.notiftext1)).setText("ADD SERVER");
        ((TextView) v.findViewById(R.id.savetv)).setText("Add");
        ((TextView) v.findViewById(R.id.savetv)).setTextColor(Color.WHITE);
        ((TextView) v.findViewById(R.id.cancel_tv)).setText("CLOSE");

        sName = v.findViewById(R.id.etServerName);
        sFlag = v.findViewById(R.id.flagspin);
        category = v.findViewById(R.id.categorySpinner);
        serverV2rayMode = v.findViewById(R.id.server_v2ray_type_spinner);
        etV2rayID = v.findViewById(R.id.etV2rayID);
        sUdpObfs = v.findViewById(R.id.etServerObfs);
        etServerIP = v.findViewById(R.id.etServerIP);
        etServerCloudFront = v.findViewById(R.id.etServerCloudFront);
        etServerHTTP = v.findViewById(R.id.etServerHTTP);
        etTcpPort = v.findViewById(R.id.etTcpPort);
        etSSLPort = v.findViewById(R.id.etSSLPort);
        etCertificate = v.findViewById(R.id.etCertificate);
        etProxyHost = v.findViewById(R.id.etServerProxyHost);
        etProxyPort = v.findViewById(R.id.etServerProxyPort);
        etUser = v.findViewById(R.id.etUser);
        etPass = v.findViewById(R.id.etPass);
        ckUseLogin = v.findViewById(R.id.ckUseLogin);
        protect = v.findViewById(R.id.protect);
        ckMultiCert = v.findViewById(R.id.ckMultiCert);
        protegerCheck = v.findViewById(R.id.server_xp);
        edServerWebRenew = v.findViewById(R.id.server_web_renew);
        server_web_renew_lay = v.findViewById(R.id.server_web_renew_lay);
        sName_xp = v.findViewById(R.id.sName_xp);

        setupCloudFrontListener();

        try {
            String[] list = c.getAssets().list("flags");
            ArrayList<String> flg = new ArrayList<>();
            Collections.addAll(flg, list);
            sFlag.setAdapter(new SerAdapter(c, flg));
        } catch (Exception e) {
            util.showToast("Server Dialog", e.getMessage());
        }
        serverType = v.findViewById(R.id.server_sptype);
        serverType.setEnabled(true);
        serverType.setSelection(mPref.getInt(server_spin_mSelection_key, 0));
        serverV2rayMode = v.findViewById(R.id.server_v2ray_type_spinner);
        serverV2rayMode.setEnabled(true);
        serverV2rayMode.setSelection(mPref.getInt(v2ray_server_type_mSelection_key, 0));
        serverType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TextInputLayout ipLay = v.findViewById(R.id.etServerIP_ly);
                TextInputLayout cfLay = v.findViewById(R.id.etServerCloudFront_ly);
                TextInputLayout v2IDLay = v.findViewById(R.id.etV2rayID_ly);

                v.findViewById(R.id.title3).setVisibility(View.VISIBLE);
                v.findViewById(R.id.etTcpPort_ly).setVisibility(View.VISIBLE);
                v.findViewById(R.id.etSSLPort_ly).setVisibility(View.VISIBLE);
                ckMultiCert.setVisibility(View.GONE);
                ipLay.setVisibility(View.VISIBLE);
                v.findViewById(R.id.etCertificate_ly).setVisibility(View.GONE);
                
                if (position == 0 || position == 1 || position == 5) {
                    ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint(position == 0 ? "TCP Port" : "SSH Port");
                    ipLay.setHint("Server IP/Host (cf)");
                    cfLay.setHint("Cloud Front DNS (ws)");
                    v.findViewById(R.id.http_ly).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.title3).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.etTcpPort_ly).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.etSSLPort_ly).setVisibility(View.VISIBLE);
                    // Itinago ang Proxy layout dahil automated na ang default values
                    v.findViewById(R.id.etServerProxyLay).setVisibility(View.GONE); 
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.GONE);
                    v2IDLay.setVisibility(View.GONE);
                    v.findViewById(R.id.Account_x2).setVisibility(View.VISIBLE);
                    if(position==0){
                        ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint("TCP PORT");
                        etTcpPort.setText("1194");
                        etSSLPort.setText("443");
                        etProxyPort.setText("80");
                        etProxyHost.setText(etServerCloudFront.getText().toString());
                        ckMultiCert .setVisibility(View.VISIBLE);
                        v.findViewById(R.id.etCertificate_ly).setVisibility(ckMultiCert.isChecked()?View.VISIBLE:View.GONE);
                    } if (position==1) {
                        ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint("SSH PORT");
                        etTcpPort.setText("22");
                        etProxyHost.setText(etServerCloudFront.getText().toString());
                    } if (position==5) {
                        ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint("TCP PORT");
                        etTcpPort.setText("1194");
                        etSSLPort.setText("443");
                        etProxyPort.setText("80");
                        etProxyHost.setText(etServerCloudFront.getText().toString());
                    }
                } else if (position == 2) {
                    ipLay.setHint("Server IP/Host (ServerName)");
                    cfLay.setHint("Public Key");
                    v.findViewById(R.id.http_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.GONE);
                    v2IDLay.setVisibility(View.GONE);
                    v.findViewById(R.id.Account_x2).setVisibility(View.VISIBLE);
                } else if (position == 3) {
                    ipLay.setVisibility(View.GONE);
                    cfLay.setHint("Config Json");
                    v.findViewById(R.id.http_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.VISIBLE);
                    v2IDLay.setHint("V2ray/Xray ID");
                    v2IDLay.setVisibility(protect.isChecked() ? View.GONE : View.VISIBLE);
                    v.findViewById(R.id.Account_x2).setVisibility(View.GONE);
                } else if (position == 4) {
                    ipLay.setHint("Server IP/Host (cf)");
                    cfLay.setHint("Cloud Front DNS (ws)");
                    v.findViewById(R.id.Account_x2).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.http_ly).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.title3).setVisibility(View.GONE);
                    v.findViewById(R.id.etTcpPort_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.etSSLPort_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.etServerProxyLay).setVisibility(View.GONE);
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.GONE);
                    v2IDLay.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        ckMultiCert.setOnClickListener(p1 -> {
            if (ckMultiCert.isChecked()) {
                v.findViewById(R.id.etCertificate_ly).setVisibility(View.VISIBLE);
            } else {
                v.findViewById(R.id.etCertificate_ly).setVisibility(View.GONE);
            }
        });
        ckUseLogin.setOnClickListener(p1 -> {
            if (ckUseLogin.isChecked()) {
                v.findViewById(R.id.Account_ly).setVisibility(View.VISIBLE);
            } else {
                v.findViewById(R.id.Account_ly).setVisibility(View.GONE);
            }
        });
        protegerCheck.setOnClickListener(p1 -> {
            if (protegerCheck.isChecked()) {
                server_web_renew_lay.setVisibility(View.VISIBLE);
                setValidadeDate(c);
            } else {
                server_web_renew_lay.setVisibility(View.GONE);
                mValidade = 0;
            }
        });
        protect.setOnClickListener(p1 -> {
            if (protect.isChecked()) {
                v.findViewById(R.id.etV2rayID_ly).setVisibility(View.GONE);
            } else {
                v.findViewById(R.id.etV2rayID_ly).setVisibility(View.VISIBLE);
            }
        });
        isAddOrEdited = true;
        a.setView(v);
    }


    public void edit(JSONObject json) {
        v = LayoutInflater.from(c).inflate(R.layout.dialog_add_server, null);
        v.findViewById(R.id.color_bg).setBackgroundColor(mConfig.getColorAccent());
        v.findViewById(R.id.save).setBackgroundTintList(ColorStateList.valueOf(mConfig.getColorAccent()));
        
        ((TextView) v.findViewById(R.id.notiftext1)).setText("EDIT SERVER");
        ((TextView) v.findViewById(R.id.savetv)).setText("Save");
        ((TextView) v.findViewById(R.id.savetv)).setTextColor(Color.WHITE);
        ((TextView) v.findViewById(R.id.cancel_tv)).setText("CLOSE");

        sName = v.findViewById(R.id.etServerName);
        sFlag = v.findViewById(R.id.flagspin);
        category = v.findViewById(R.id.categorySpinner);
        serverV2rayMode = v.findViewById(R.id.server_v2ray_type_spinner);
        etV2rayID = v.findViewById(R.id.etV2rayID);
        sUdpObfs = v.findViewById(R.id.etServerObfs);
        etServerIP = v.findViewById(R.id.etServerIP);
        etServerCloudFront = v.findViewById(R.id.etServerCloudFront);
        etServerHTTP = v.findViewById(R.id.etServerHTTP);
        etTcpPort = v.findViewById(R.id.etTcpPort);
        etSSLPort = v.findViewById(R.id.etSSLPort);
        etCertificate = v.findViewById(R.id.etCertificate);
        etProxyHost = v.findViewById(R.id.etServerProxyHost);
        etProxyPort = v.findViewById(R.id.etServerProxyPort);
        etUser = v.findViewById(R.id.etUser);
        etPass = v.findViewById(R.id.etPass);
        ckUseLogin = v.findViewById(R.id.ckUseLogin);
        protect = v.findViewById(R.id.protect);
        ckMultiCert = v.findViewById(R.id.ckMultiCert);
        protegerCheck = v.findViewById(R.id.server_xp);
        server_web_renew_lay = v.findViewById(R.id.server_web_renew_lay);
        edServerWebRenew = v.findViewById(R.id.server_web_renew);
        sName_xp = v.findViewById(R.id.sName_xp);

        setupCloudFrontListener();

        try {
            String[] list = c.getAssets().list("flags");
            ArrayList<String> flg = new ArrayList<>();
            for (String s : list) {
                flg.add(s);
            }
            sFlag.setAdapter(new SerAdapter(c, flg));
        } catch (Exception e) {
            util.showToast("Server Dialog", e.getMessage());
        }
        serverType = v.findViewById(R.id.server_sptype);
        serverType.setEnabled(true);
        serverType.setSelection(mPref.getInt(server_spin_mSelection_key, 0));
        serverV2rayMode = v.findViewById(R.id.server_v2ray_type_spinner);
        serverV2rayMode.setEnabled(true);
        serverV2rayMode.setSelection(mPref.getInt(v2ray_server_type_mSelection_key, 0));
        serverType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TextInputLayout ipLay = v.findViewById(R.id.etServerIP_ly);
                TextInputLayout cfLay = v.findViewById(R.id.etServerCloudFront_ly);
                TextInputLayout v2IDLay = v.findViewById(R.id.etV2rayID_ly);

                v.findViewById(R.id.title3).setVisibility(View.VISIBLE);
                v.findViewById(R.id.etTcpPort_ly).setVisibility(View.VISIBLE);
                v.findViewById(R.id.etSSLPort_ly).setVisibility(View.VISIBLE);
                ckMultiCert.setVisibility(View.GONE);
                ipLay.setVisibility(View.VISIBLE);
                v.findViewById(R.id.etCertificate_ly).setVisibility(View.GONE);

                if (position == 0 || position == 1 || position == 5) {
                    ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint(position == 0 ? "TCP Port" : "SSH Port");
                    ipLay.setHint("Server IP/Host (cf)");
                    cfLay.setHint("Cloud Front DNS (ws)");
                    v.findViewById(R.id.http_ly).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.title3).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.etTcpPort_ly).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.etSSLPort_ly).setVisibility(View.VISIBLE);
                    // Itinago ang Proxy layout dahil automated na ang default values
                    v.findViewById(R.id.etServerProxyLay).setVisibility(View.GONE);
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.GONE);
                    v2IDLay.setVisibility(View.GONE);
                    v.findViewById(R.id.Account_x2).setVisibility(View.VISIBLE);
                    if(position==0){
                        ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint("TCP PORT");
                        etTcpPort.setText("1194");
                        etSSLPort.setText("443");
                        etProxyPort.setText("80");
                        etProxyHost.setText(etServerCloudFront.getText().toString());
                        ckMultiCert .setVisibility(View.VISIBLE);
                        v.findViewById(R.id.etCertificate_ly).setVisibility(ckMultiCert.isChecked()?View.VISIBLE:View.GONE);
                    } if (position==1) {
                        ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint("SSH PORT");
                        etTcpPort.setText("22");
                        etProxyHost.setText(etServerCloudFront.getText().toString());
                    } if (position==5) {
                        ((TextInputLayout)v.findViewById(R.id.etTcpPort_ly)).setHint("TCP PORT");
                        etTcpPort.setText("1194");
                        etSSLPort.setText("443");
                        etProxyPort.setText("80");
                        etProxyHost.setText(etServerCloudFront.getText().toString());
                    }
                } else if (position == 2) {
                    ipLay.setHint("Server IP/Host (ServerName)");
                    cfLay.setHint("Public Key");
                    v.findViewById(R.id.http_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.GONE);
                    v2IDLay.setVisibility(View.GONE);
                    v.findViewById(R.id.Account_x2).setVisibility(View.VISIBLE);
                } else if (position == 3) {
                    ipLay.setVisibility(View.GONE);
                    cfLay.setHint("Config Json");
                    v.findViewById(R.id.http_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.VISIBLE);
                    v2IDLay.setHint("V2ray encrypted ID");
                    v2IDLay.setVisibility(protect.isChecked() ? View.GONE : View.VISIBLE);
                    v.findViewById(R.id.Account_x2).setVisibility(View.GONE);
                } else if (position == 4) {
                    ipLay.setHint("Server IP/Host (cf)");
                    cfLay.setHint("Cloud Front DNS (ws)");
                    v.findViewById(R.id.Account_x2).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.http_ly).setVisibility(View.VISIBLE);
                    v.findViewById(R.id.title3).setVisibility(View.GONE);
                    v.findViewById(R.id.etTcpPort_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.etSSLPort_ly).setVisibility(View.GONE);
                    v.findViewById(R.id.etServerProxyLay).setVisibility(View.GONE);
                    v.findViewById(R.id.server_v2ray_type_ly).setVisibility(View.GONE);
                    v2IDLay.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        ckMultiCert.setOnClickListener(p1 -> {
            if (ckMultiCert.isChecked()) {
                v.findViewById(R.id.etCertificate_ly).setVisibility(View.VISIBLE);
            } else {
                v.findViewById(R.id.etCertificate_ly).setVisibility(View.GONE);
            }
        });
        ckUseLogin.setOnClickListener(p1 -> {
            if (ckUseLogin.isChecked()) {
                v.findViewById(R.id.Account_ly).setVisibility(View.VISIBLE);
            } else {
                v.findViewById(R.id.Account_ly).setVisibility(View.GONE);
            }
        });
        protegerCheck.setOnClickListener(p1 -> {
            if (protegerCheck.isChecked()) {
                server_web_renew_lay.setVisibility(View.VISIBLE);
                setValidadeDate(c);
            } else {
                sName_xp.setVisibility(View.GONE);
                server_web_renew_lay.setVisibility(View.GONE);
                mValidade = 0;
            }
        });
        protect.setOnClickListener(p1 -> {
            if (protect.isChecked()) {
                v.findViewById(R.id.etV2rayID_ly).setVisibility(View.GONE);
            } else {
                v.findViewById(R.id.etV2rayID_ly).setVisibility(View.VISIBLE);
            }
        });
        try {
            sName.setText(json.getString("Name"));
            etServerIP.setText(c_01.decrypt(json.getString("ServerIP")));
            etV2rayID.setText(c_01.decodeID(c_01.decrypt(c_01.decrypt(json.getString("V2rayID")))));
            etServerCloudFront.setText(c_01.decrypt(json.getString("ServerCloudFront")));
            etServerHTTP.setText(c_01.decrypt(json.getString("ServerHTTP")));
            etTcpPort.setText(json.getString("TcpPort"));
            etSSLPort.setText(json.getString("SSLPort"));
            etProxyHost.setText(json.has("ProxyHost") ? c_01.decrypt(json.getString("ProxyHost")) : "");
            etProxyPort.setText(json.has("ProxyPort") ? json.getString("ProxyPort") : "");
            etCertificate.setText(json.has("ovpnCertificate") ? c_01.decrypt(json.getString("ovpnCertificate")) : "");
            ckMultiCert.setChecked(json.has("MultiCert") ? json.getBoolean("MultiCert") : false);
            ckUseLogin.setChecked(json.getBoolean("AutoLogIn"));
            protect.setChecked(json.optBoolean("SecureV2", false));
            
            // CORRECTED DECRYPTION LOGIC (Mula sa iyong orihinal na code)
            etUser.setText(json.getBoolean("AutoLogIn") ? c_01.decrypt(json.getString("Username")) : "");
            etPass.setText(json.getBoolean("AutoLogIn") ? c_01.decrypt(json.getString("Password")) : "");

            edServerWebRenew.setText(json.has("server_web_renew") ? json.getString("server_web_renew") : "");
            String[] list = c.getAssets().list("flags");
            for (int i = 0; i < list.length; i++) {
                if (list[i].replace("flag_", "").replace(".png", "").equals(json.getString("FLAG"))) {
                    sFlag.setSelection(i);
                }
            }
            edServerWebRenew.setText(json.has("server_web_renew") ? json.getString("server_web_renew") : "");
            serverType.setSelection(json.getInt("serverType"));
            category.setSelection(json.getInt("Category"));
            serverV2rayMode.setSelection(json.getInt("V2rayType"));
            v.findViewById(R.id.Account_ly).setVisibility(json.getBoolean("AutoLogIn") ? View.VISIBLE : View.GONE);
            if (json.getInt("serverType") == 0 && json.has("MultiCert")) {
                v.findViewById(R.id.etCertificate_ly).setVisibility(json.getBoolean("MultiCert") ? View.VISIBLE : View.GONE);
            }
            if (json.has("Server_exp_box")) {
                protegerCheck.setChecked(json.getBoolean("Server_exp_box"));
                if (Long.parseLong(json.getString("Server_exp").split("-spliter-")[0]) != 0) {
                    mValidade = Long.parseLong(json.getString("Server_exp").split("-spliter-")[0]);
                    String getTime = json.getString("Server_exp").split("-spliter-")[1];
                    Calendar cal = Calendar.getInstance();
                    long time_hoje = cal.getTimeInMillis();
                    DateFormat df = DateFormat.getDateInstance();
                    long dias = ((mValidade - time_hoje) / 1000 / 60 / 60 / 24);
                    sName_xp.setVisibility(View.VISIBLE);
                    server_web_renew_lay.setVisibility(View.VISIBLE);
                    if (String.format("%s (%s)", dias, df.format(mValidade)).startsWith("1 (")) {
                        sName_xp.setText(String.format("%s Day left Until (%s) ", dias, df.format(mValidade)) + getTime);
                    } else {
                        sName_xp.setText(String.format("%s Days left Until (%s) ", dias, df.format(mValidade)) + getTime);
                    }
                }
            } else {
                mValidade = 0;
                protegerCheck.setChecked(false);
                sName_xp.setVisibility(View.GONE);
                server_web_renew_lay.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
            util.showToast("Server Dialog", ignored.getMessage());
            Log.e("Server Dialog", ignored.getMessage());
        }
        isAddOrEdited = true;
        a.setView(v);
    }

    public void onServerAdd(final SpinnerListener oca) {
        v.findViewById(R.id.cancel).setOnClickListener(p1 -> a.dismiss());
        v.findViewById(R.id.save).setOnClickListener(p1 -> {
            JSONObject jo = new JSONObject();
            try {
                int position2 = sFlag.getSelectedItemPosition();
                String[] list = c.getAssets().list("flags");
                boolean isOvpn = serverType.getSelectedItemPosition() == 0;
                boolean useCert = isOvpn && ckMultiCert.isChecked();
                jo.put("Name", sName.getText().toString());
                jo.put("serverType", serverType.getSelectedItemPosition());
                jo.put("Server_msg", "");
                jo.put("FLAG", list[position2].replace("flag_", "").replace(".png", ""));
                jo.put("Category", category.getSelectedItemPosition());
                jo.put("V2rayType", serverV2rayMode.getSelectedItemPosition());
                jo.put("V2rayID", c_01.encrypt(c_01.encrypt(c_01.encodeID(etV2rayID.getText().toString()))));
                jo.put("ServerIP", c_01.encrypt(etServerIP.getText().toString()));
                jo.put("sUdpObfs", "");//c_01.encrypt(c_01.encodeID(sUdpObfs.getText().toString())));
                jo.put("ServerCloudFront", c_01.encrypt(etServerCloudFront.getText().toString()));
                jo.put("ServerHTTP", c_01.encrypt(etServerHTTP.getText().toString()));
                jo.put("TcpPort", etTcpPort.getText().toString());
                jo.put("SSLPort", etSSLPort.getText().toString());
                jo.put("ProxyHost", c_01.encrypt(etProxyHost.getText().toString()));
                jo.put("ProxyPort", etProxyPort.getText().toString());
                jo.put("AutoLogIn", ckUseLogin.isChecked());
                jo.put("SecureV2", protect.isChecked());
                jo.put("Username", ckUseLogin.isChecked() ? c_01.encrypt(etUser.getText().toString()) : "");
                jo.put("Password", ckUseLogin.isChecked() ? c_01.encrypt(etPass.getText().toString()) : "");
                jo.put("MultiCert", useCert);
                jo.put("ovpnCertificate", useCert ? c_01.encrypt(etCertificate.getText().toString()) : "");
                jo.put("Server_exp_box", protegerCheck.isChecked());
                jo.put("Server_exp", mValidade + "-spliter-" + getCurrentTime(mTimeFormat));
                jo.put("server_web_renew", edServerWebRenew.getText().toString());
                if (isAddOrEdited) jo.put("isAddOrEdited", true);
                oca.onAdd(jo);
                a.dismiss();
            } catch (Exception e) {
                util.showToast("Server Dialog", e.getMessage());
                Log.e("Server Dialog", e.getMessage());
            }
        });
    }

    private void setValidadeDate(final Context mComtext) {
        sName_xp.setVisibility(sName_xp.getText().toString().isEmpty() ? View.GONE : View.VISIBLE);
        Calendar c = Calendar.getInstance();
        final long time_hoje = c.getTimeInMillis();
        c.setTimeInMillis(time_hoje + (1000 * 60 * 60 * 24));
        int mYear = c.get(Calendar.YEAR);
        int mMonth = c.get(Calendar.MONTH);
        int mDay = c.get(Calendar.DAY_OF_MONTH);
        mValidade = c.getTimeInMillis();
        final DatePickerDialog dialog = new DatePickerDialog(mComtext,
                (p1, year, monthOfYear, dayOfMonth) -> {
                    Calendar c12 = Calendar.getInstance();
                    c12.set(year, monthOfYear, dayOfMonth);
                    mValidade = c12.getTimeInMillis();
                },
                mYear, mMonth, mDay);
        dialog.setButton(DialogInterface.BUTTON_POSITIVE, "ok",
                (dialog2, which) -> {
                    DateFormat df = DateFormat.getDateInstance();
                    DatePicker date = dialog.getDatePicker();
                    Calendar c1 = Calendar.getInstance();
                    c1.set(date.getYear(), date.getMonth(), date.getDayOfMonth());
                    mValidade = c1.getTimeInMillis();
                    if (mValidade < time_hoje) {
                        mValidade = 0;
                        Toast.makeText(mComtext, "The selected day cannot be less than today", Toast.LENGTH_SHORT).show();
                    } else {
                        long dias = ((mValidade - time_hoje) / 1000 / 60 / 60 / 24);
                        sName_xp.setVisibility(View.VISIBLE);
                        if (String.format("%s (%s)", dias, df.format(mValidade)).startsWith("1 (")) {
                            sName_xp.setText(String.format("%s Day left Until (%s) ", dias, df.format(mValidade)) + getCurrentTime(mTimeFormat));
                        } else {
                            sName_xp.setText(String.format("%s Days left Until (%s) ", dias, df.format(mValidade)) + getCurrentTime(mTimeFormat));
                        }
                    }
                }
        );
        dialog.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel", (dialog1, which) -> {
            sName_xp.setVisibility(View.GONE);
            mValidade = 0;
            protegerCheck.setChecked(false);
            server_web_renew_lay.setVisibility(View.GONE);
        });
        dialog.setOnCancelListener(v1 -> {
            sName_xp.setVisibility(View.GONE);
            mValidade = 0;
            server_web_renew_lay.setVisibility(View.GONE);
            protegerCheck.setChecked(false);
        });
        dialog.show();
    }

    private String getCurrentTime(int time) {
        if (time != TIME_FORMAT_NONE) {
            Date d = new Date(System.currentTimeMillis());
            java.text.DateFormat timeformat;
            if (time == TIME_FORMAT_ISO)
                timeformat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            else if (time == TIME_FORMAT_SHORT)
                timeformat = new SimpleDateFormat("HH:mm");
            else
                timeformat = android.text.format.DateFormat.getTimeFormat(c);

            return timeformat.format(d);
        } else {
            return "";
        }
    }

    public void init() {
        a.show();
    }
}
