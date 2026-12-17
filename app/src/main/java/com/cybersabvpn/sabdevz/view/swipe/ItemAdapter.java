package com.cybersabvpn.sabdevz.view.swipe;

import static android.content.Context.CLIPBOARD_SERVICE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.core.util.Pair;

import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.utils.c_01;
import com.cybersabvpn.sabdevz.utils.util;
import com.cybersabvpn.sabdevz.view.PayloadDialog;
import com.cybersabvpn.sabdevz.view.ServerDialog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ItemAdapter extends DragItemAdapter<Pair<Long, String>, ItemAdapter.ViewHolder> implements SettingsConstants {

    private final int mLayoutId;
    private final int ConfigType;
    private final int mGrabHandleId;
    private final boolean mDragOnLongPress;
    private boolean isConfigSearch = false;
    private final Context mContext;
    private final ArrayList<Pair<Long, String>> data;
    private final ArrayList<Pair<Long, String>> newData;
    private final ConfigUtil mConfig;
    private final SharedPreferences mPref;
    private final SharedPreferences.Editor mEditor;
    private OnSelectedSerListener mListener;

    public interface OnSelectedSerListener {
        void onSelectSer(String name, int position);

        void onReloadConfig(int position);
    }

    public void setOnSelectedSerListener(OnSelectedSerListener listener) {
        this.mListener = listener;
    }

    public ItemAdapter(Context mContext, ArrayList<Pair<Long, String>> list, int layoutId, int grabHandleId, int ConfigType) {
        this.mContext = mContext;
        mPref = MainApplication.getPrivateSharedPreferences();
        mEditor = mPref.edit();
        mConfig = ConfigUtil.getInstance(mContext);
        this.newData = new ArrayList<>();
        this.ConfigType = ConfigType;
        mLayoutId = layoutId;
        mGrabHandleId = grabHandleId;
        mDragOnLongPress = false;
        this.data = list;
        this.newData.addAll(list);
        setItemList(list);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(mLayoutId, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        super.onBindViewHolder(holder, position);
        InputStream open;
        try {
            JSONObject js = new JSONObject(mItemList.get(position).second);
            holder.itemView.findViewById(R.id.image_menu).setVisibility(js.optBoolean("isAddOrEdited") ? View.VISIBLE : View.GONE);

            holder.mName1.setText(js.getString("Name"));
            holder.itemView.setTag(mItemList.get(position));
            if (ConfigType == 0) {
                holder.mName3_ly.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(mContext, R.color.colorAccent)));
                if (js.has("Server_msg") && !js.getString("Server_msg").isEmpty()) {
                    holder.mName2.setText(js.getString("Server_msg"));
                    holder.mName2.setVisibility(View.VISIBLE);
                } else {
                    holder.mName2.setText(R.string.app);
                }
//                if (js.has("Server_exp_box")) {
//                    Animation anim = AnimationUtils.loadAnimation(mContext.getApplicationContext(), R.anim.shake);
//                    String svldt = sValidity(js);
//                    holder.mName2.setVisibility(svldt.isEmpty() ? View.GONE : View.VISIBLE);
//                    if (isConfigXpired(js)) {
//                        holder.mName2.setTextColor(Color.RED);
//                        holder.mName3.setText("Expired");
//                        holder.mName2.setText("This server Expired!");
//                        holder.mName3_ly.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#68B86B")));
//                        holder.item_layout.startAnimation(anim);
//                    } else {
//                        anim.cancel();
//                        holder.mName2.setTextColor(mConfig.getAppThemeUtil() ? Color.parseColor("#C6C6C6") : Color.parseColor("#333333"));
//                        holder.mName3.setText(getServerType(js));
//                        holder.mName2.setText(svldt);
//                        holder.item_layout.clearAnimation();
//                    }
//                } else {
//                    holder.mName3.setText(getServerType(js));
//                    holder.mName2.setVisibility(View.GONE);
//                }
                open = mContext.getAssets().open("flags/" + "flag_" + js.getString("FLAG") + ".png");
            } else {
                holder.mName3.setText(getNetworkType(js));
                holder.mName3.setVisibility(View.GONE);
                if (js.has("Info") && !js.getString("Info").isEmpty()) {
                    holder.mName2.setText(js.getString("Info"));
                    holder.mName2.setVisibility(View.VISIBLE);
                } else {
                    holder.mName2.setText(R.string.app);
                }
                open = mContext.getAssets().open("networks/" + "icon_" + js.getString("FLAG") + ".png");
                if (mConfig.getServerType().equals(SERVER_TYPE_UDP_HYSTERIA_V1)) {
                    holder.mName3_ly.setVisibility(View.GONE);
                } else if (mConfig.getServerType().equals(SERVER_TYPE_DNS)) {
                    holder.mName3_ly.setVisibility(View.GONE);
                } else {
                    holder.mName3_ly.setVisibility(View.VISIBLE);
                    holder.mName3_ly.setBackgroundTintList(ColorStateList.valueOf(mConfig.getColorAccent()));
                }
            }
            holder.mDragBtn.setVisibility(isConfigSearch ? View.GONE : View.VISIBLE);
            if (position == mPref.getInt(SERVER_POSITION, 0) && ConfigType == 0) {
                holder.item_layout.setBackgroundResource(mPref.getBoolean("isRandom", false) ? R.drawable.border_normal : R.drawable.border_selected);
                holder.selected.setBackgroundResource(mPref.getBoolean("isRandom", false) ? R.drawable.ic_unchecked : R.drawable.ic_checked);
            } else if (position == mPref.getInt(NETWORK_POSITION, 0) && ConfigType == 1) {
                holder.item_layout.setBackgroundResource(R.drawable.border_selected);
                holder.selected.setBackgroundResource(R.drawable.ic_checked);
            } else {
                holder.item_layout.setBackgroundResource(R.drawable.border_normal);
                holder.selected.setBackgroundResource(R.drawable.ic_unchecked);
            }
            holder.mIcon.setImageDrawable(Drawable.createFromStream(open, null));
            open.close();
        } catch (Exception e) {
            holder.mName1.setText(e.getMessage());
        }
    }


    private String sValidity(JSONObject json) throws Exception {
        if (json.has("Server_exp_box")) {
            long mValidade = Long.parseLong(json.getString("Server_exp").split("-spliter-")[0]);
            String getTime = json.getString("Server_exp").split("-spliter-")[1];
            if (mValidade != 0) {
                Calendar cal = Calendar.getInstance();
                long time_hoje = cal.getTimeInMillis();
                cal.setTimeInMillis(time_hoje + (1000 * 60 * 60 * 24));
                DateFormat df = DateFormat.getDateInstance();
                long dias = ((mValidade - time_hoje) / 1000 / 60 / 60 / 24);
                if (String.format("%s (%s)", dias, df.format(mValidade)).startsWith("1 (")) {
                    return String.format("%s Day left Until (%s) ", dias, df.format(mValidade)) + getTime;
                } else {
                    return String.format("%s Days left Until (%s) ", dias, df.format(mValidade)) + getTime;
                }
            }
            return "";
        }
        return "";
    }

    private boolean isConfigXpired(JSONObject js) {
        try {
            if (js.has("Server_exp_box")) {
                long mValidade = Long.parseLong(js.getString("Server_exp").split("-spliter-")[0]);
                if (mValidade > 0 && isValidadeExpirou(mValidade)) {
                    return true;
                }
                return false;
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isValidadeExpirou(long validadeDateMillis) {
        if (validadeDateMillis == 0) {
            return false;
        }
        long date_atual = Calendar.getInstance().getTime().getTime();
        if (date_atual >= validadeDateMillis) {
            return true;
        }
        return false;
    }

    public String getJS(int position) {
        try {
            JSONObject js = new JSONObject(mItemList.get(position).second);
            return js.getString("Name");
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void addServer() {
        final ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
        int radioKey = mPref.getInt(manual_tunnel_radio_key, 0);
        if (radioKey == 0) mEditor.putInt(server_spin_mSelection_key, 0).apply();
        else if (radioKey == 2) mEditor.putInt(server_spin_mSelection_key, 1).apply();
        else if (radioKey == 3) mEditor.putInt(server_spin_mSelection_key, 2).apply();
        else if (radioKey >= 4 && radioKey <= 9) {
            mEditor.putInt(server_spin_mSelection_key, 3).apply();
            mEditor.putInt(v2ray_server_type_mSelection_key, radioKey - 4).apply();
        } else if (radioKey == 1) mEditor.putInt(server_spin_mSelection_key, 4).apply();

        ServerDialog a = new ServerDialog(mContext);
        a.add();
        a.onServerAdd(json -> {
            try {
                if (radioKey == 0) json.put("serverType", 0);
                else if (radioKey == 2) json.put("serverType", 1);
                else if (radioKey == 3) json.put("serverType", 2);
                else if (radioKey >= 4 && radioKey <= 9) {
                    json.put("serverType", 3);
                    json.put("V2rayType", radioKey - 4);
                } else if (radioKey == 1) json.put("serverType", 4);
                json.put("isAddOrEdited", true);

                JSONArray ja = new JSONArray(getNewJS());
                ja.put(json);
                newData.clear();
                clearItemList();
                for (int i = 0; i < ja.length(); i++) {
                    mItemArray.add(new Pair<>((long) i, ja.getJSONObject(i).toString()));
                }
                newData.addAll(mItemArray);
                setItemList(mItemArray);
                notifyDataSetChanged();
                mListener.onReloadConfig(ja.length() - 1);
                util.showToast("Success", "Server added successfully");
            } catch (Exception e) {
                util.showToast("showManualServer Error!", e.getMessage());
            }
        });
        a.init();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void addConfigServer(String decryptedJson) {
        try {
            final ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
            JSONArray ja = getShanServerJsonArray(decryptedJson);
            newData.clear();
            clearItemList();
            for (int i = 0; i < ja.length(); i++) {
                mItemArray.add(new Pair<>((long) i, ja.getJSONObject(i).toString()));
            }
            newData.addAll(mItemArray);
            setItemList(mItemArray);
            notifyDataSetChanged();
            mListener.onReloadConfig(ja.length() - 1);
            util.showToast("Custom Configs!", "Shan config added successfully");
        } catch (Exception e) {
            util.showToast("showManualServer Error!", e.getMessage());
        }
    }
    @SuppressLint("NotifyDataSetChanged")
    public void addConfigNetwork(String decryptedJson) {
        try {
            final ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
            JSONArray ja = getShanNetworkJsonArray(decryptedJson);
            newData.clear();
            clearItemList();
            for (int i = 0; i < ja.length(); i++) {
                mItemArray.add(new Pair<>((long) i, ja.getJSONObject(i).toString()));
            }
            newData.addAll(mItemArray);
            setItemList(mItemArray);
            notifyDataSetChanged();
            mListener.onReloadConfig(ja.length() - 1);
            util.showToast("Custom Configs!", "Shan config added successfully");
        } catch (Exception e) {
            util.showToast("showManualServer Error!", e.getMessage());
        }
    }

    @NonNull
    private JSONArray getShanServerJsonArray(String decryptedJson) throws JSONException {
        JSONArray ja = new JSONArray(getNewJS());
        JSONObject newObj = new JSONObject();
        JSONObject obj = new JSONObject(decryptedJson);
        String[] ob = new String[]{"Name", "serverType", "FLAG", "Category", "V2rayType", "V2rayID", "ServerIP", "sUdpObfs", "ServerCloudFront", "ServerHTTP", "TcpPort", "SSLPort", "ProxyHost", "ProxyPort", "AutoLogIn", "Username", "Password", "MultiCert", "ovpnCertificate", "Server_exp_box", "Server_exp", "server_web_renew", "isAddOrEdited"};
        for (String key : ob) {
            newObj.put(key, obj.optString(key));
        }
        ja.put(newObj);
        return ja;
    }
    @NonNull
    private JSONArray getShanNetworkJsonArray(String decryptedJson) throws JSONException {
        JSONArray ja = new JSONArray(getNewJS());
        JSONObject newObj = new JSONObject();
        JSONObject obj = new JSONObject(decryptedJson);
        String[] ob = new String[]{"FLAG", "proto_spin", "server_type", "payload_type", "Name", "NetworkPayload", "V2rayPayloadType", "Info", "UseDefProxy", "AutoReplace", "SquidProxy", "SquidPort", "NetworkFrontQuery", "NetworkBackQuery", "SSLSNI", "SSLPort", "isAddOrEdited"};
        for (String key : ob) {
            newObj.put(key, obj.optString(key));
        }
        ja.put(newObj);
        return ja;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void addPayload() {
        final ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
        PayloadDialog a = new PayloadDialog(mContext);
        a.add();
        a.onPayloadAdd(json -> {
            try {
                JSONArray ja = new JSONArray(getNewJS());
                ja.put(json);
                newData.clear();
                clearItemList();
                for (int i = 0; i < ja.length(); i++) {
                    mItemArray.add(new Pair<>((long) i, ja.getJSONObject(i).toString()));
                }
                newData.addAll(mItemArray);
                setItemList(mItemArray);
                notifyDataSetChanged();
                mListener.onReloadConfig(ja.length() - 1);
                util.showToast("Success", "Payload added successfully");
            } catch (JSONException e) {
                util.showToast("Error!", e.getMessage());
            }
        });
        a.init();
    }

    public boolean getServerDialog() {
        if (ConfigType == 0) {
            int radioKey = mPref.getInt(manual_tunnel_radio_key, 0);
            if (radioKey == 0) {
                mEditor.putInt(server_spin_mSelection_key, 0).apply();
            } else if (radioKey == 2) {
                mEditor.putInt(server_spin_mSelection_key, 1).apply();
            } else if (radioKey == 3) {
                mEditor.putInt(server_spin_mSelection_key, 2).apply();
            } else if (radioKey >= 4 && radioKey <= 9) {
                mEditor.putInt(server_spin_mSelection_key, 3).apply();
                mEditor.putInt(v2ray_server_type_mSelection_key, radioKey - 4).apply();
            } else if (radioKey == 1) {
                mEditor.putInt(server_spin_mSelection_key, 4).apply();
            }
            return true;
        } else {
            if (mPref.getInt(manual_tunnel_radio_key, 0) == 0 || mPref.getInt(manual_tunnel_radio_key, 0) == 2) {
                mEditor.putInt(network_spin_mSelection_key, 0).apply();
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 3) {
                mEditor.putInt(network_spin_mSelection_key, 2).apply();
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 1) {
                mEditor.putInt(network_spin_mSelection_key, 1).apply();
            }
            return false;
        }
    }

    @Override
    public long getUniqueItemId(int position) {
        return mItemList.get(position).first;
    }

    public class ViewHolder extends DragItemAdapter.ViewHolder {
        TextView mName1, mName3, mName2;
        ImageView mIcon, selected;
        RelativeLayout mDragBtn, mName3_ly;
        LinearLayout item_layout;

        @SuppressLint("NotifyDataSetChanged")
        ViewHolder(final View itemView) {
            super(itemView, mGrabHandleId, mDragOnLongPress);
            item_layout = itemView.findViewById(R.id.item_layout);
            mName3_ly = itemView.findViewById(R.id.name3_ly);
            mName1 = itemView.findViewById(R.id.name1);
            mName2 = itemView.findViewById(R.id.name2);
            mName3 = itemView.findViewById(R.id.name3);
            mIcon = itemView.findViewById(R.id.icon);
            selected = itemView.findViewById(R.id.server_item_checked_view);
            mDragBtn = itemView.findViewById(R.id.image);
            mName1.setTextColor(mConfig.gettextColor());
            mName3.setTextColor(mConfig.getAppThemeUtil() ? Color.WHITE : Color.BLACK);
            mName1.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            mName2.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 8);
            mName3.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 8);
            itemView.findViewById(R.id.image_menu).setOnClickListener(view -> {
                PopupMenu popup = new PopupMenu(mContext, view);
                popup.getMenu().add(0, 0, 0, "Edit");
                popup.getMenu().add(1, 1, 1, "Delete");
                popup.getMenu().add(2, 2, 2, "Copy");
                popup.setOnMenuItemClickListener(item -> {
                    switch (item.getItemId()) {
                        case 0:
                            try {
                                JSONObject js = new JSONArray(getNewJS()).getJSONObject(getAdapterPosition());
                                if (ConfigType == 0) {
                                    if (js.getBoolean("isAddOrEdited")) {
                                        mEditServer();
                                    }
                                } else {
                                    if (js.getBoolean("isAddOrEdited")) {
                                        mEditHTTP();
                                    }
                                }
                            } catch (Exception e) {
                                util.showToast("Error!", e.getMessage());
                            }
                            break;
                        case 1:
                            try {
                                ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
                                JSONArray ja = new JSONArray(getNewJS());
                                ja.remove(getAdapterPosition());
                                newData.clear();
                                clearItemList();
                                for (int i = 0; i < ja.length(); i++) {
                                    mItemArray.add(new Pair<>((long) i, ja.getJSONObject(i).toString()));
                                }
                                newData.addAll(mItemArray);
                                setItemList(mItemArray);
                                notifyDataSetChanged();
                                mListener.onReloadConfig(0);
                                util.showToast("Success", "Deleted successfully");
                            } catch (Exception e) {
                                util.showToast("Error!", e.getMessage());
                            }
                            break;
                        case 2:
                            try {
                                if (getServerDialog()) {
                                    String copyText = getShanServerString();
                                    // Copy to clipboard
                                    android.content.ClipboardManager clipboard =
                                            (android.content.ClipboardManager) mContext.getSystemService(CLIPBOARD_SERVICE);
                                    android.content.ClipData clip =
                                            android.content.ClipData.newPlainText("Copied JSON", copyText);
                                    clipboard.setPrimaryClip(clip);
                                    Log.e("JSON", copyText);
                                    util.showToast("Success", "Copied to clipboard");
                                } else {
                                    String copyText = getShanNetworkString();
                                    // Copy to clipboard
                                    android.content.ClipboardManager clipboard =
                                            (android.content.ClipboardManager) mContext.getSystemService(CLIPBOARD_SERVICE);
                                    android.content.ClipData clip =
                                            android.content.ClipData.newPlainText("Copied JSON", copyText);
                                    clipboard.setPrimaryClip(clip);
                                    Log.e("JSON", copyText);
                                    util.showToast("Success", "Copied to clipboard");
                                }

                            } catch (Exception e) {
                                util.showToast("Error!", e.getMessage());
                            }
                            break;
                    }
                    return true;
                });
                popup.show();
            });
        }

        @NonNull
        private String getShanServerString() throws JSONException {
            JSONObject js = new JSONObject(mItemList.get(getAdapterPosition()).second);
            JSONObject copyObj = new JSONObject();
            String[] ob = new String[]{"Name", "serverType", "FLAG", "Category", "V2rayType", "V2rayID", "ServerIP", "sUdpObfs", "ServerCloudFront", "ServerHTTP", "TcpPort", "SSLPort", "ProxyHost", "ProxyPort", "AutoLogIn", "Username", "Password", "MultiCert", "ovpnCertificate", "Server_exp_box", "Server_exp", "server_web_renew", "isAddOrEdited"};
            for (String key : ob) {
                if (js.has(key)) {
                    copyObj.put(key, js.getString(key));
                }
            }
            String encrypted = c_01.encrypt(copyObj.toString());
            return "sabdevz://" + encrypted;
        }

        @NonNull
        private String getShanNetworkString() throws JSONException {
            JSONObject js = new JSONObject(mItemList.get(getAdapterPosition()).second);
            JSONObject copyObj = new JSONObject();
            String[] ob = new String[]{"FLAG", "proto_spin", "server_type", "payload_type", "Name", "NetworkPayload", "V2rayPayloadType", "Info", "UseDefProxy", "AutoReplace", "SquidProxy", "SquidPort", "NetworkFrontQuery", "NetworkBackQuery", "SSLSNI", "SSLPort", "isAddOrEdited"};
            for (String key : ob) {
                if (js.has(key)) {
                    copyObj.put(key, js.getString(key));
                }
            }
            String encrypted = c_01.encrypt(copyObj.toString());
            return "SabDev://" + encrypted;
        }

        // Hanapin ang mEditServer() sa ItemAdapter.java at gawin itong ganito:
        @SuppressLint("NotifyDataSetChanged")
        private void mEditServer() {
            final int position = getAdapterPosition();
            ServerDialog a = new ServerDialog(mContext);
            try {
                final JSONArray ja = new JSONArray(getNewJS());
                final ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
                a.edit(ja.getJSONObject(position));
                a.onServerAdd(json -> {
                    try {
                        // Eto ang fix: Palitan ang lumang object sa array ng bagong data
                        ja.put(position, json);

                        newData.clear();
                        clearItemList();
                        for (int i = 0; i < ja.length(); i++) {
                            mItemArray.add(new Pair<>((long) i, ja.getJSONObject(i).toString()));
                        }
                        newData.addAll(mItemArray);
                        setItemList(mItemArray);
                        notifyDataSetChanged();
                        mListener.onReloadConfig(position);
                        util.showToast("Success", "Server updated successfully");
                    } catch (JSONException e) {
                        util.showToast("Error!", e.getMessage());
                    }
                });
                a.init();
            } catch (JSONException e) {
                util.showToast("Error!", e.getMessage());
            }
        }

        // Hanapin ang mEditHTTP() sa ItemAdapter.java at gawin itong ganito:
        @SuppressLint("NotifyDataSetChanged")
        private void mEditHTTP() {
            final int position = getAdapterPosition();
            PayloadDialog a = new PayloadDialog(mContext);
            try {
                final JSONArray ja = new JSONArray(getNewJS());
                final ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
                a.edit(ja.getJSONObject(position));
                a.onPayloadAdd(json -> {
                    try {
                        // Eto ang fix: Palitan ang lumang object sa array ng bagong data
                        ja.put(position, json);

                        newData.clear();
                        clearItemList();
                        for (int i = 0; i < ja.length(); i++) {
                            mItemArray.add(new Pair<>((long) i, ja.getJSONObject(i).toString()));
                        }
                        newData.addAll(mItemArray);
                        setItemList(mItemArray);
                        notifyDataSetChanged();
                        mListener.onReloadConfig(position);
                        util.showToast("Success", "Payload updated successfully");
                    } catch (JSONException e) {
                        util.showToast("Error!", e.getMessage());
                    }
                });
                a.init();
            } catch (JSONException e) {
                util.showToast("Error!", e.getMessage());
            }
        }
        @Override
        public void onItemClicked(View view) {
            int pos = getAdapterPosition();
            if (pos != androidx.recyclerview.widget.RecyclerView.NO_POSITION) {
                int realPos = pos;
                if (isConfigSearch && pos < mItemList.size()) {
                    realPos = mItemList.get(pos).first.intValue();
                }
                mListener.onSelectSer(getJS(pos), realPos);
            }
        }

        @Override
        public boolean onItemLongClicked(View view) {
            return true;
        }
    }

    public String getNewJS() {
        try {
            JSONArray jarr = new JSONArray();
            for (Pair<Long, String> str : getItemList()) {
                JSONObject js = new JSONObject(str.second);
                jarr.put(js);
            }
            return jarr.toString();
        } catch (Exception e) {
            util.showToast("Error!", e.getMessage());
            return null;
        }
    }


    @SuppressLint("NotifyDataSetChanged")
    public void filter(String charText) {
        try {
            charText = charText.toLowerCase(Locale.getDefault());
            data.clear();
            clearItemList();
            if (charText.isEmpty()) {
                isConfigSearch = false;
                data.addAll(newData);
            } else {
                isConfigSearch = true;
                for (Pair<Long, String> model : newData) {
                    String name = new JSONObject(model.second).getString("Name");
                    if (name.toLowerCase(Locale.getDefault()).contains(charText)) {
                        data.add(model);
                    }
                }
            }
            setItemList(data);
            notifyDataSetChanged();
        } catch (Exception e) {
            util.showToast("Error!", e.getMessage());
        }
    }

    private String getServerType(JSONObject js) throws JSONException {
        if (js.getInt("Category") == 0) {
            return "Premium";
        } else if (js.getInt("Category") == 1) {
            return "VIP";
        } else if (js.getInt("Category") == 2) {
            return "Private";
        }
        return "Random";
    }

    private String getNetworkType(JSONObject js) throws JSONException {
        boolean is = (js.getString("Name").contains("Direct") || js.getString("Name").contains("direct"));
        if (js.getInt("proto_spin") == 0) {
            if (is) {
                if (js.getString("NetworkPayload").isEmpty()) {
                    return "Direct";
                } else {
                    return "Direct Payload";
                }
            }
            return "TcpV4 | Http | Proxy";
        } else if (js.getInt("proto_spin") == 1) {
            return "Hysteria V2";
        } else if (js.getInt("proto_spin") == 2) {
            return "SlowDns";
        } else if (js.getInt("proto_spin") == 3) {
            return "TcpV4 | Direct | Ssl";
        } else if (js.getInt("proto_spin") == 4) {
            return "TcpV4 | Ssl | Payload";
        } else if (js.getInt("proto_spin") == 5) {
            return "TcpV4 | Ssl | proxy";
        } else if (js.getInt("proto_spin") == 6) {
            return "V2ray | Xray";
        }
        return "Unknown!";
    }


}
