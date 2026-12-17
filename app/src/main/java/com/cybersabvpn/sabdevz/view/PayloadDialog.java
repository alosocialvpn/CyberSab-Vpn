package com.cybersabvpn.sabdevz.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.appcompat.widget.AppCompatImageView;

import com.google.android.material.textfield.TextInputLayout;
import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.adapter.pAdapter;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.utils.SpinnerListener;
import com.cybersabvpn.sabdevz.utils.c_01;
import com.cybersabvpn.sabdevz.utils.gen;

import org.json.JSONObject;

import java.util.ArrayList;

public class PayloadDialog implements SettingsConstants {

    private final AlertDialog a;
    private final Context c;
    private RadioGroup server_type, payload_type;
    private Spinner pLogo, proto_spin, payload_v2ray_type_spinner;
    private CheckBox ckUseDefProxy, isReplace;
    private AppCompatImageView btnPayloadGen;
    private View v;
    private final SharedPreferences mPref;
    private ConfigUtil mConfig;
    private TextInputEditText etNetworkName, etNetworkPayload, etNetworkInfo, etSquidProxy, etSquidPort, etNetworkFrontQuery, etNetworkBackQuery;
    private TextInputEditText etSSLSNI, etSSLPort;
    private final String UDP_CLI = "{\n  \"server\": \"%s\",\n  \"obfs\": \"%s\",\n  \"auth_str\": \"%s\",\n  \"up_mbps\": %s,\n  \"down_mbps\": %s,\n  \"retry\": %s,\n  \"retry_interval\": %s,\n  \"socks5\": {\n    \"listen\": \"%s\"\n  },\n  \"http\": {\n    \"listen\": \"%s\"\n  },\n  \"insecure\": %s,\n  \"lazy_start\": true,\n  \"ca\": \"%s\",\n  \"recv_window_conn\": %s,\n \"recv_window\": %s\n}";

    public PayloadDialog(Context c) {
        mConfig = ConfigUtil.getInstance(c);
        mPref = MainApplication.getPrivateSharedPreferences();
        Context themedContext = new ContextThemeWrapper(c, R.style.AppTheme);
        a = new AlertDialog.Builder(themedContext, mConfig.getAlertDialog()).create();
        a.setCancelable(false);
        this.c = themedContext;
    }

    private String mServerType() {
        if (server_type.getCheckedRadioButtonId() == R.id.cf_radio) {
            return "cf";
        }
        if (server_type.getCheckedRadioButtonId() == R.id.ws_radio) {
            return "ws";
        }
        return "http";
    }

    private String mProtoType() {
        if (payload_type.getCheckedRadioButtonId() == R.id.ovpn_radio) {
            return "ovpn";
        }
        if (payload_type.getCheckedRadioButtonId() == R.id.ssh_radio) {
            return "ssh";
        }
        if (payload_type.getCheckedRadioButtonId() == R.id.udp_radio) {
            return "udp";
        }
        if (payload_type.getCheckedRadioButtonId() == R.id.dnstt_radio) {
            return "dnstt";
        }
        if (payload_type.getCheckedRadioButtonId() == R.id.v2ray_radio) {
            return "v2ray";
        }
        return "default";
    }

    private RadioButton ovpn, ssh, udp, dnstt, v2ray;

    @SuppressLint("InflateParams")
    public void add() {
        v = LayoutInflater.from(c).inflate(R.layout.dialog_add_payload, null);
        v.findViewById(R.id.color_bg).setBackgroundColor(mConfig.getColorAccent());
        v.findViewById(R.id.save).setBackgroundTintList(ColorStateList.valueOf(mConfig.getColorAccent()));

        pLogo = v.findViewById(R.id.pLogo);
        proto_spin = v.findViewById(R.id.proto_spin);
        payload_v2ray_type_spinner = v.findViewById(R.id.payload_v2ray_type_spinner);
        server_type = v.findViewById(R.id.server_type);
        etSSLSNI = v.findViewById(R.id.etSSLSNI);
        etSSLPort = v.findViewById(R.id.etSSLPort);
        payload_type = v.findViewById(R.id.payload_type);
        ovpn = v.findViewById(R.id.ovpn_radio);
        ssh = v.findViewById(R.id.ssh_radio);
        udp = v.findViewById(R.id.udp_radio);
        dnstt = v.findViewById(R.id.dnstt_radio);
        v2ray = v.findViewById(R.id.v2ray_radio);
        etNetworkName = v.findViewById(R.id.etNetworkName);
        etNetworkPayload = v.findViewById(R.id.etNetworkPayload);
        etNetworkInfo = v.findViewById(R.id.etNetworkInfo);
        ckUseDefProxy = v.findViewById(R.id.ckUseDefProxy);
        etSquidProxy = v.findViewById(R.id.etSquidProxy);
        etSquidPort = v.findViewById(R.id.etSquidPort);
        etNetworkFrontQuery = v.findViewById(R.id.etNetworkFrontQuery);
        etNetworkBackQuery = v.findViewById(R.id.etNetworkBackQuery);
        btnPayloadGen = v.findViewById(R.id.btnPayloadGen);
        isReplace = v.findViewById(R.id.isReplace);

        ((TextView) v.findViewById(R.id.save_tl)).setTextColor(Color.WHITE);
        ((TextView) v.findViewById(R.id.pTitle)).setText("ADD PAYLOAD");
        ((TextView) v.findViewById(R.id.save_tl)).setText("Add");

        ckUseDefProxy.setChecked(true);
        etSquidProxy.setText("[Default]");
        etSquidProxy.setEnabled(false);
        server_type.check(R.id.cf_radio);

        proto_spin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUIForProtocol(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        ckUseDefProxy.setOnClickListener(p1 -> {
            if (ckUseDefProxy.isChecked()) {
                etSquidProxy.setText("[Default]");
                etSquidProxy.setEnabled(false);
            } else {
                etSquidProxy.setText("");
                etSquidProxy.setEnabled(true);
            }
        });

        btnPayloadGen.setOnClickListener(p1 -> showGenerator());

        try {
            String[] list = c.getAssets().list("networks");
            ArrayList<String> plg = new ArrayList<>();
            for (String s : list) {
                plg.add(s.replace("icon_", "").replace(".png", ""));
            }
            pLogo.setAdapter(new pAdapter(c, plg));
        } catch (Exception e) {
            Toast.makeText(c, e.getMessage(), Toast.LENGTH_LONG).show();
        }

        if (mPref.getInt("_GET_PROTO_TYPE", 0) != 0) {
            proto_spin.setSelection(mPref.getInt("_GET_PROTO_TYPE", 0));
            proto_spin.setEnabled(false);
        }
        a.setView(v);
    }

    private void updateUIForProtocol(int position) {
        v.findViewById(R.id.l_SNI).setVisibility(position == 3 || position == 5 ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.l_PORTSNI).setVisibility(position == 3 || position == 5 ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.l_add).setVisibility(position == 2 || position == 3 || position == 6 ? View.GONE : View.VISIBLE);
        v.findViewById(R.id.excluded_udp_layout).setVisibility(position == 0 || position == 5 ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.p_layout).setVisibility(position == 0 || position == 3 || position == 4 || position == 5 ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.radio_type).setVisibility(position == 2 || position == 6 ? View.GONE : View.VISIBLE);
        v.findViewById(R.id.payload_v2ray_type_ly).setVisibility(position == 6 ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.etNetworkPayloadInput).setVisibility(position == 3 ? View.GONE : View.VISIBLE);
        
        btnPayloadGen.setVisibility(position == 0 || position == 1 || position == 4 || position == 5 ? View.VISIBLE : View.GONE);

        TextInputLayout payloadInput = v.findViewById(R.id.etNetworkPayloadInput);
        if (position == 1) payloadInput.setHint("Config.json");
        else if (position == 2) payloadInput.setHint("DNS Address");
        else if (position == 6) payloadInput.setHint("V2Ray SNI Host");
        else payloadInput.setHint("Payload");

        // Default Ports Logic
        if (position == 0) {
            etSquidPort.setText("80");
        } else if (position == 5) {
            etSquidPort.setText("443");
            etSSLPort.setText("443");
        } else if (position == 3 || position == 4) {
             etSSLPort.setText("443");
        }

        // RESET: Enable OVPN/SSH by default for multi-choice protocols
        ovpn.setEnabled(true);
        ssh.setEnabled(true);
        udp.setEnabled(true);
        dnstt.setEnabled(true);
        v2ray.setEnabled(true);

        if (position == 0 || position == 3 || position == 4 || position == 5) {
            udp.setEnabled(false);
            dnstt.setEnabled(false);
            v2ray.setEnabled(false);
            if (!ovpn.isChecked() && !ssh.isChecked()) {
                ovpn.setChecked(true);
            }
        } else if (position == 1) {
            udp.setChecked(true);
            ovpn.setEnabled(false);
            ssh.setEnabled(false);
            dnstt.setEnabled(false);
            v2ray.setEnabled(false);
        } else if (position == 2) {
            dnstt.setChecked(true);
            ovpn.setEnabled(false);
            ssh.setEnabled(false);
            udp.setEnabled(false);
            v2ray.setEnabled(false);
        } else if (position == 6) {
            v2ray.setChecked(true);
            ovpn.setEnabled(false);
            ssh.setEnabled(false);
            udp.setEnabled(false);
            dnstt.setEnabled(false);
        }
    }

    private void showGenerator() {
        int pos = proto_spin.getSelectedItemPosition();
        if (pos == 0 || pos == 4 || pos == 5) {
            gen pg = new gen(c);
            pg.setCancelListener("Close", null);
            pg.setGenerateListener("Generate", payloadGenerated -> etNetworkPayload.setText(payloadGenerated));
            pg.show();
        } else if (pos == 1) {
            AlertDialog.Builder u = new AlertDialog.Builder(c);
            View view = LayoutInflater.from(c).inflate(R.layout.dialog_udp_maker, null);
            final TextInputEditText etUDPPort = view.findViewById(R.id.etUDPPort);
            final TextInputEditText etServerObfs = view.findViewById(R.id.etServerObfs);
            final TextInputEditText etRetry = view.findViewById(R.id.etRetry);
            final TextInputEditText etRetryInterval = view.findViewById(R.id.etRetryInterval);
            final TextInputEditText etServerUpMBPS = view.findViewById(R.id.etServerUpMBPS);
            final TextInputEditText etServerDownMBPS = view.findViewById(R.id.etServerDownMBPS);
            final TextInputEditText etServerRWConn = view.findViewById(R.id.etServerRWConn);
            final TextInputEditText etServerRW = view.findViewById(R.id.etServerRW);
            u.setNegativeButton("Cancel", null);
            u.setPositiveButton("Generate", (p11, p2) -> {
                try {
                    String mObfs = etServerObfs.getText().toString();
                    String ServerPort = "[host]:" + etUDPPort.getText().toString();
                    String mUser = "[user]";
                    int up = Integer.parseInt(etServerUpMBPS.getText().toString());
                    int dw = Integer.parseInt(etServerDownMBPS.getText().toString());
                    int rt = Integer.parseInt(etRetry.getText().toString());
                    int rt_in = Integer.parseInt(etRetryInterval.getText().toString());
                    String mSocks5 = "127.0.0.1:1080";
                    String mHttp = "127.0.0.1:8989";
                    boolean mInsecure = true;
                    String mCa = "";
                    int mRecv_window_conn = Integer.parseInt(etServerRWConn.getText().toString());
                    int mRecv_window = Integer.parseInt(etServerRW.getText().toString());
                    etNetworkPayload.setText(String.format(UDP_CLI, ServerPort, mObfs, mUser, up, dw, rt, rt_in, mSocks5, mHttp, mInsecure, mCa, mRecv_window_conn, mRecv_window));
                } catch (Exception e) {
                    Toast.makeText(c, e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
            u.setTitle("UDP Generator");
            u.setView(view);
            u.create().show();
        }
    }

    @SuppressLint("InflateParams")
    public void edit(JSONObject json) {
        v = LayoutInflater.from(c).inflate(R.layout.dialog_add_payload, null);
        v.findViewById(R.id.color_bg).setBackgroundColor(mConfig.getColorAccent());
        v.findViewById(R.id.save).setBackgroundTintList(ColorStateList.valueOf(mConfig.getColorAccent()));
        
        pLogo = v.findViewById(R.id.pLogo);
        proto_spin = v.findViewById(R.id.proto_spin);
        payload_v2ray_type_spinner = v.findViewById(R.id.payload_v2ray_type_spinner);
        server_type = v.findViewById(R.id.server_type);
        ovpn = v.findViewById(R.id.ovpn_radio);
        ssh = v.findViewById(R.id.ssh_radio);
        udp = v.findViewById(R.id.udp_radio);
        dnstt = v.findViewById(R.id.dnstt_radio);
        v2ray = v.findViewById(R.id.v2ray_radio);
        etSSLSNI = v.findViewById(R.id.etSSLSNI);
        etSSLPort = v.findViewById(R.id.etSSLPort);
        payload_type = v.findViewById(R.id.payload_type);
        etNetworkName = v.findViewById(R.id.etNetworkName);
        etNetworkPayload = v.findViewById(R.id.etNetworkPayload);
        etNetworkInfo = v.findViewById(R.id.etNetworkInfo);
        ckUseDefProxy = v.findViewById(R.id.ckUseDefProxy);
        etSquidProxy = v.findViewById(R.id.etSquidProxy);
        etSquidPort = v.findViewById(R.id.etSquidPort);
        etNetworkFrontQuery = v.findViewById(R.id.etNetworkFrontQuery);
        etNetworkBackQuery = v.findViewById(R.id.etNetworkBackQuery);
        btnPayloadGen = v.findViewById(R.id.btnPayloadGen);
        isReplace = v.findViewById(R.id.isReplace);

        ((TextView) v.findViewById(R.id.pTitle)).setTextColor(mConfig.getAppThemeUtil() ? Color.WHITE : Color.BLACK);
        ((TextView) v.findViewById(R.id.save_tl)).setTextColor(Color.WHITE);
        ((TextView) v.findViewById(R.id.pTitle)).setText("EDIT PAYLOAD");
        ((TextView) v.findViewById(R.id.save_tl)).setText("Save");

        proto_spin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUIForProtocol(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        ckUseDefProxy.setOnClickListener(p1 -> {
            if (ckUseDefProxy.isChecked()) {
                etSquidProxy.setText("[Default]");
                etSquidProxy.setEnabled(false);
            } else {
                etSquidProxy.setText("");
                etSquidProxy.setEnabled(true);
            }
        });

        btnPayloadGen.setOnClickListener(p1 -> showGenerator());

        try {
            String[] list = c.getAssets().list("networks");
            ArrayList<String> plg = new ArrayList<>();
            int selectedPosition = 0;
            String currentFlag = json.optString("FLAG", "");
            for (int i = 0; i < list.length; i++) {
                String name = list[i].replace("icon_", "").replace(".png", "");
                plg.add(name);
                if (name.equals(currentFlag)) selectedPosition = i;
            }
            pLogo.setAdapter(new pAdapter(c, plg));
            pLogo.setSelection(selectedPosition);
        } catch (Exception e) {
            Toast.makeText(c, e.getMessage(), Toast.LENGTH_LONG).show();
        }

        try {
            proto_spin.setSelection(json.optInt("proto_spin", 0));
            etSSLSNI.setText(c_01.decrypt(json.optString("SSLSNI", "")));
            etSSLPort.setText(json.optString("SSLPort", ""));
            payload_v2ray_type_spinner.setSelection(json.optInt("V2rayPayloadType", 0));
            etNetworkName.setText(json.optString("Name", ""));
            etNetworkPayload.setText(c_01.decrypt(json.optString("NetworkPayload", "")));
            etNetworkInfo.setText(json.optString("Info", ""));
            ckUseDefProxy.setChecked(json.optBoolean("UseDefProxy", false));
            isReplace.setChecked(json.optBoolean("AutoReplace", false));
            etSquidPort.setText(json.optString("SquidPort", ""));
            etNetworkFrontQuery.setText(c_01.decrypt(json.optString("NetworkFrontQuery", "")));
            etNetworkBackQuery.setText(c_01.decrypt(json.optString("NetworkBackQuery", "")));

            String sType = json.optString("server_type", "cf");
            if (sType.equals("cf")) server_type.check(R.id.cf_radio);
            else if (sType.equals("ws")) server_type.check(R.id.ws_radio);
            else server_type.check(R.id.http_radio);

            String pType = json.optString("payload_type", "ovpn");
            if (pType.equals("ovpn")) payload_type.check(R.id.ovpn_radio);
            else if (pType.equals("ssh")) payload_type.check(R.id.ssh_radio);
            else if (pType.equals("udp")) payload_type.check(R.id.udp_radio);
            else if (pType.equals("dnstt")) payload_type.check(R.id.dnstt_radio);
            else if (pType.equals("v2ray")) payload_type.check(R.id.v2ray_radio);

            if (json.optBoolean("UseDefProxy", false)){
                etSquidProxy.setText("[Default]");
                etSquidProxy.setEnabled(false);
            } else {
                etSquidProxy.setText(c_01.decrypt(json.optString("SquidProxy", "[host]")));
                etSquidProxy.setEnabled(true);
            }
        } catch (Exception e) {
            Toast.makeText(c, e.getMessage(), Toast.LENGTH_LONG).show();
        }
        a.setView(v);
    }

    public void onPayloadAdd(final SpinnerListener oca) {
        v.findViewById(R.id.cancel).setOnClickListener(p1 -> a.dismiss());
        v.findViewById(R.id.save).setOnClickListener(p1 -> {
            JSONObject jo = new JSONObject();
            try {
                int position1 = pLogo.getSelectedItemPosition();
                int protoSpin = proto_spin.getSelectedItemPosition();
                String[] list = c.getAssets().list("networks");
                jo.put("FLAG", list[position1].replace("icon_", "").replace(".png", ""));
                jo.put("proto_spin", protoSpin);
                jo.put("server_type", mServerType());
                jo.put("payload_type", mProtoType().isEmpty() ? "ovpn" : mProtoType());
                jo.put("SSLSNI", c_01.encrypt(etSSLSNI.getText().toString()));
                jo.put("SSLPort", etSSLPort.getText().toString());
                jo.put("Name", etNetworkName.getText().toString());
                jo.put("NetworkPayload", c_01.encrypt(etNetworkPayload.getText().toString()));
                jo.put("Info", etNetworkInfo.getText().toString());
                jo.put("UseDefProxy", ckUseDefProxy.isChecked());
                jo.put("AutoReplace", isReplace.isChecked());
                jo.put("SquidProxy", c_01.encrypt(etSquidProxy.getText().toString()));
                jo.put("SquidPort", etSquidPort.getText().toString());
                jo.put("V2rayPayloadType", payload_v2ray_type_spinner.getSelectedItemPosition());
                jo.put("NetworkFrontQuery", c_01.encrypt(etNetworkFrontQuery.getText().toString()));
                jo.put("NetworkBackQuery", c_01.encrypt(etNetworkBackQuery.getText().toString()));
                jo.put("isAddOrEdited", true);
                oca.onAdd(jo);
                a.dismiss();
            } catch (Exception e) {
                Toast.makeText(c, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void init() {
        a.show();
    }
}
