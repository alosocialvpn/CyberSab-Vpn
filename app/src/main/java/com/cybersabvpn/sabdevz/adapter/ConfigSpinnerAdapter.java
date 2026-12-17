package com.cybersabvpn.sabdevz.adapter;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.config.ConfigUtil;
import com.cybersabvpn.sabdevz.config.SettingsConstants;
import com.cybersabvpn.sabdevz.service.OpenVPNService;
import com.cybersabvpn.sabdevz.utils.Model;
import com.cybersabvpn.sabdevz.utils.util;
import com.cybersabvpn.sabdevz.view.swipe.DragListView;
import com.cybersabvpn.sabdevz.view.swipe.ItemAdapter;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Objects;

import io.michaelrocks.paranoid.Obfuscate;

@Obfuscate
public class ConfigSpinnerAdapter extends AppCompatActivity implements SettingsConstants {

    private DragListView ConfigListView;
    private EditText search;
    private ItemAdapter listAdapter;
    private ImageView search_btn, clear_btn;
    private String ConfigType;
    private SharedPreferences mPref;
    private SharedPreferences.Editor mEditor;
    private ConfigUtil mConfig;
    private View randonSpaceLay;
    private final ArrayList<Model> arrayList = new ArrayList<>();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Initialize config and theme BEFORE super.onCreate to ensure dialog transparency works
        mConfig = ConfigUtil.getInstance(ConfigSpinnerAdapter.this);
        setTheme(mConfig.getAppThemeUtil() ? R.style.AppThemeDialogDark : R.style.AppThemeDialogLight);

        super.onCreate(savedInstanceState);

        mPref = MainApplication.getPrivateSharedPreferences();
        mEditor = mPref.edit();

        setContentView(R.layout.main_adapters);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            params.height = (int) (getResources().getDisplayMetrics().heightPixels * 0.85);
            params.gravity = Gravity.CENTER;
            params.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND;
            params.dimAmount = 0.5f;
            window.setAttributes(params);
        }

        View root = findViewById(R.id.main_adapt_bg);
        if (root != null) {
            // Use the rounded background from resources instead of a solid color
            root.setBackgroundResource(mConfig.getAppThemeUtil() ? R.drawable.bg_round_d : R.drawable.bg_round_l);
            root.setClipToOutline(true);

            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }
        Bundle bundle = getIntent().getExtras();
        if (bundle == null) {
            finish();
            return;
        }
        search = findViewById(R.id.config_search);
        ConfigListView = findViewById(R.id.config_listview);
        TextView config_title = findViewById(R.id.config_title);
        View show_random_ly = findViewById(R.id.show_random_l);
        randonSpaceLay = findViewById(R.id.random_space_lay);
        search.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 9);
        config_title.setTextColor(mConfig.getAppThemeUtil() ? Color.WHITE : Color.BLACK);
        LinearLayoutManager mLinearLayoutManager = new LinearLayoutManager(ConfigSpinnerAdapter.this);
        ConfigType = bundle.getString("mConfigType");
        if (Objects.equals(ConfigType, "0")) {
            config_title.setText("Choose A Server Location");
            show_random_ly.setVisibility(View.VISIBLE);
        } else if (Objects.equals(ConfigType, "1")) {
            config_title.setText("Choose Payload Tweaks");
            show_random_ly.setVisibility(View.GONE);
        }
        ConfigListView.setBackgroundColor(Color.TRANSPARENT);
        ((TextView) findViewById(R.id.config_btn_closetv)).setTextColor(mConfig.getAppThemeUtil() ? Color.WHITE : Color.BLACK);
        ((TextView) findViewById(R.id.use_random1)).setTextColor(mConfig.gettextColor());
        ((TextView) findViewById(R.id.use_random2)).setTextSize(TypedValue.COMPLEX_UNIT_DIP, 7);
        ((TextView) findViewById(R.id.name3)).setTextSize(TypedValue.COMPLEX_UNIT_DIP, 7);
        findViewById(R.id.config_bord_title).setBackgroundColor(mConfig.getColorAccent());

        // Removed setBackgroundColor to allow the transparent/rounded background to show
        // findViewById(R.id.main_adapt_bg).setBackgroundColor(mConfig.getAppThemeUtil() ? getResources().getColor(R.color.black_light) : Color.WHITE);

        randonSpaceLay.setVisibility(mPref.getBoolean(CONFIG_PASSCODE_KEY, false) ? View.VISIBLE : View.GONE);
        ConfigListView.getRecyclerView().setVerticalScrollBarEnabled(false);
        ConfigListView.setLayoutManager(mLinearLayoutManager);
        listAdapter = new ItemAdapter(ConfigSpinnerAdapter.this, getConfigAdapter(ConfigType), R.layout.list_item, R.id.image, Integer.parseInt(ConfigType));
        ConfigListView.setAdapter(listAdapter, true);
        ConfigListView.setCanDragHorizontally(false);
        ConfigListView.setCanDragVertically(true);
        ConfigListView.setDragListListener(new DragListView.DragListListenerAdapter() {
            @Override
            public void onItemDragEnded(int fromPosition, int toPosition) {
                loadNewJS(listAdapter.getNewJS(), toPosition);
            }
        });
        clear_btn = findViewById(R.id.clear_btn);
        search_btn = findViewById(R.id.search_btn);
        CardView cancel = findViewById(R.id.config_btn_close);
        int colorFromRes = ContextCompat.getColor(this, R.color.textColorDim);
        config_title.setTextColor(colorFromRes);
        TextView closeTv = findViewById(R.id.config_btn_closetv);
        if (closeTv != null) {
            closeTv.setTextColor(colorFromRes);
        }
        ((ImageView) findViewById(R.id.search_btn)).setColorFilter(colorFromRes);


        search.setText(mPref.getString("my_config_research_" + ConfigType, ""));
        listAdapter.setOnSelectedSerListener(new ItemAdapter.OnSelectedSerListener() {
            @Override
            public void onSelectSer(String charText, int position) {
                if (Objects.equals(ConfigType, "0")) {
                    mEditor.putInt(SERVER_POSITION, position).apply();
                    mEditor.putBoolean("isRandom", false).apply();
                    try {
                        JSONArray sArr = getServerArrayDragaPosition();
                        if (sArr != null && position < sArr.length()) {
                            JSONObject sObj = sArr.getJSONObject(position);
                            mEditor.putString("last_selected_server_name", sObj.optString("Name", charText)).apply();
                        }
                    } catch (Exception ignored) {}
                } else if (Objects.equals(ConfigType, "1")) {
                    mEditor.putInt(NETWORK_POSITION, position).apply();
                    // FIX: Set Auto Select to true whenever a new payload is selected
                    mEditor.putBoolean("isRandom", true).apply();
                    try {
                        JSONObject p_js;
                        p_js = networkArrayDragaPosition().getJSONObject(mPref.getInt(NETWORK_POSITION, 0));

                        if (p_js.has("payload_type")) {
                            String password = p_js.getString("payload_type");
                            int sabrinav2raytype = p_js.optInt("V2rayPayloadType", 0);
                            switch (password) {
                                case "ovpn" -> {
                                    mEditor.putInt(manual_tunnel_radio_key, 0).apply();
                                }
                                case "ssh" -> {
                                    mEditor.putInt(manual_tunnel_radio_key, 2).apply();
                                }
                                case "udp" -> {
                                    mEditor.putInt(manual_tunnel_radio_key, 1).apply();
                                }
                                case "dnstt" -> {
                                    mEditor.putInt(manual_tunnel_radio_key, 3).apply();
                                }
                                case "v2ray" -> {
                                    if (sabrinav2raytype >= 0 && sabrinav2raytype <= 5) {
                                        mEditor.putInt(manual_tunnel_radio_key, 4 + sabrinav2raytype).apply();
                                    } else {
                                        mEditor.putInt(manual_tunnel_radio_key, 4).apply();
                                    }
                                }
                            }
                        }
                    } catch (JSONException ignored) {}
                }
                finish();
            }

            @Override
            public void onReloadConfig(int position) {
                loadNewJS(listAdapter.getNewJS(), position);
                mLinearLayoutManager.scrollToPosition(position);
                reloadOvpnProfile(Objects.equals(ConfigType, "0"), mPref.getString(SERVER_TYPE_OVPN, "[]"));
            }
        });
        search.setOnEditorActionListener((v, actionId, event) -> {
            String newText = search.getText().toString().trim();
            mEditor.putString("my_config_research_" + ConfigType, newText).apply();
            if (TextUtils.isEmpty(newText)) {
                listAdapter.filter("");
            } else {
                listAdapter.filter(newText);
            }
            setupListRecyclerView(ConfigListView, listAdapter);
            if (Objects.equals(ConfigType, "0")) {
                show_random_ly.setVisibility(View.VISIBLE);
            }
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(v.getWindowToken(), 0);
            return false;
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String newText = search.getText().toString().trim();
                mEditor.putString("my_config_research_" + ConfigType, newText).apply();
                clear_btn.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
                search_btn.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
                if (TextUtils.isEmpty(newText)) {
                    listAdapter.filter("");
                } else {
                    listAdapter.filter(newText);
                }
                setupListRecyclerView(ConfigListView, listAdapter);
                if (Objects.equals(ConfigType, "0")) {
                    show_random_ly.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        clear_btn.setOnClickListener(v -> {
            search.getText().clear();
            mEditor.putString("my_config_research_" + ConfigType, "").apply();
            if (reloadAdapterView())
                mLinearLayoutManager.scrollToPosition(Objects.equals(ConfigType, "0") ? mPref.getInt(SERVER_POSITION, 0) : mPref.getInt(NETWORK_POSITION, 0));
        });
        search_btn.setOnClickListener(v -> {
            String newText = search.getText().toString().trim();
            mEditor.putString("my_config_research_" + ConfigType, newText).apply();
            if (TextUtils.isEmpty(newText)) {
                listAdapter.filter("");
            } else {
                listAdapter.filter(newText);
            }
            setupListRecyclerView(ConfigListView, listAdapter);
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(v.getWindowToken(), 0);
        });
        show_random_ly.setBackgroundResource(mPref.getBoolean("isRandom", false) ? R.drawable.border_selected : R.drawable.border_normal);
        show_random_ly.setOnClickListener(p1 -> {
            mEditor.putBoolean("isRandom", true).apply();
            finish();
        });
        cancel.setOnClickListener(p1 -> {
            finish();
        });
        if (reloadAdapterView())
            mLinearLayoutManager.scrollToPosition(Objects.equals(ConfigType, "0") ? mPref.getInt(SERVER_POSITION, 0) : mPref.getInt(NETWORK_POSITION, 0));
        if (mPref.getBoolean("show_random_layout", false) && Objects.equals(ConfigType, "0")) {
            show_random_ly.setVisibility(View.VISIBLE);
        }
    }


    protected JSONArray networkArrayDragaPosition() {
        try {
            JSONArray jar = new JSONArray();
            JSONArray jarr = new JSONArray(mPref.getString(SettingsConstants.LOAD_ALL_TWEAKS_KEY, "[]"));
            for (int i = 0; i < jarr.length(); i++) {
                jar.put(jarr.getJSONObject(i));
            }
            return jar;
        } catch (JSONException e) {
            util.showToast("Error-13!", e.getMessage());
        }

        return null;
    }

    private boolean reloadAdapterView() {
        String research = search.getText().toString().trim();
        clear_btn.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
        search_btn.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
        if (TextUtils.isEmpty(research)) {
            return true;
        } else {
            listAdapter.filter(research);
            setupListRecyclerView(ConfigListView, listAdapter);
            return false;
        }
    }


    private void loadNewJS(String data, int position) {
        try {
            if (Objects.equals(ConfigType, "0")) {
                String a = SERVER_TYPE_OVPN;
                mEditor.putInt(SERVER_POSITION, position).apply();
                if (mPref.getInt(manual_tunnel_radio_key, 0) == 0) {
                    a = SERVER_TYPE_OVPN;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 1) {
                    a = SERVER_TYPE_UDP_HYSTERIA_V1;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 2) {
                    a = SERVER_TYPE_SSH;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 3) {
                    a = SERVER_TYPE_DNS;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 4) {
                    a = SERVER_TYPE_V2RAY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 5) {
                    a = SERVER_TYPE_CDN_V2RAY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 6) {
                    a = SERVER_TYPE_SSL_V2RAY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 7) {
                    a = SERVER_TYPE_PROXY_V2RAY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 8) {
                    a = SERVER_TYPE_XHTTP_V2RAY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 9) {
                    a = SERVER_TYPE_WEBSOCKET_V2RAY;
                }

                mEditor.putString(a, data).apply();

            } else if (Objects.equals(ConfigType, "1")) {
                String b = SERVER_TYPE_OVPN;
                mEditor.putInt(NETWORK_POSITION, position).apply();
                if (mPref.getInt(manual_tunnel_radio_key, 0) == 0 || mPref.getInt(manual_tunnel_radio_key, 0) == 2) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 1) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 3) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 4) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 5) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 6) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 7) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 8) {
                    b = LOAD_ALL_TWEAKS_KEY;
                } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 9) {
                    b = LOAD_ALL_TWEAKS_KEY;
                }
                mEditor.putString(b, data).apply();
            }
        } catch (Exception ignored) {
        }
    }

    private void setupListRecyclerView(DragListView mDragListView, ItemAdapter listAdapter) {
        LinearLayoutManager mLinearLayoutManager = new LinearLayoutManager(ConfigSpinnerAdapter.this);
        randonSpaceLay.setVisibility(mPref.getBoolean(CONFIG_PASSCODE_KEY, false) ? View.VISIBLE : View.GONE);
        mDragListView.setLayoutManager(mLinearLayoutManager);
        mDragListView.setAdapter(listAdapter, true);
        mDragListView.setCanDragHorizontally(false);
        mDragListView.setCanDragVertically(true);
        mLinearLayoutManager.scrollToPosition(Objects.equals(ConfigType, "0") ? mPref.getInt(SERVER_POSITION, 0) : mPref.getInt(NETWORK_POSITION, 0));
    }

    private ArrayList<Pair<Long, String>> getConfigAdapter(String t) {
        ArrayList<Pair<Long, String>> mItemArray = new ArrayList<>();
        arrayList.clear();
        JSONArray jar = null;
        try {
            if (Objects.equals(t, "0")) {
                jar = getServerArrayDragaPosition();
            } else if (Objects.equals(t, "1")) {
                jar = getNetworkArrayDragaPosition();
            }
            for (int i = 0; i < jar.length(); i++) {
                String name = jar.getJSONObject(i).getString("Name");
                Model model = new Model(name, i);
                arrayList.add(model);
                mItemArray.add(new Pair<>((long) i, jar.getJSONObject(i).toString()));
            }
            return mItemArray;
        } catch (Exception e) {
            return null;
        }
    }

    public JSONArray getServerArrayDragaPosition() {
        try {
            JSONArray jar = new JSONArray();
            if (mPref.getInt(manual_tunnel_radio_key, 0) == 0) {
                JSONArray jarr1 = new JSONArray(mPref.getString(SERVER_TYPE_OVPN, "[]"));
                for (int i = 0; i < jarr1.length(); i++) {
                    if (jarr1.getJSONObject(i).getInt("serverType") == 0) {
                        jar.put(jarr1.getJSONObject(i));
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 2) {
                JSONArray jarr2 = new JSONArray(mPref.getString(SERVER_TYPE_SSH, "[]"));
                for (int i = 0; i < jarr2.length(); i++) {
                    if (jarr2.getJSONObject(i).getInt("serverType") == 1) {
                        jar.put(jarr2.getJSONObject(i));
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 3) {
                JSONArray jarr3 = new JSONArray(mPref.getString(SERVER_TYPE_DNS, "[]"));
                for (int i = 0; i < jarr3.length(); i++) {
                    if (jarr3.getJSONObject(i).getInt("serverType") == 2) {
                        jar.put(jarr3.getJSONObject(i));
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 1) {
                JSONArray jarr4 = new JSONArray(mPref.getString(SERVER_TYPE_UDP_HYSTERIA_V1, "[]"));
                for (int i = 0; i < jarr4.length(); i++) {
                    if (jarr4.getJSONObject(i).getInt("serverType") == 4) {
                        jar.put(jarr4.getJSONObject(i));
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 4) {
                JSONArray jarr5 = new JSONArray(mPref.getString(SERVER_TYPE_V2RAY, "[]"));
                for (int i = 0; i < jarr5.length(); i++) {
                    if (jarr5.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr5.getJSONObject(i).getInt("V2rayType") == 0) {
                            jar.put(jarr5.getJSONObject(i));
                        }
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 5) {
                JSONArray jarr6 = new JSONArray(mPref.getString(SERVER_TYPE_CDN_V2RAY, "[]"));
                for (int i = 0; i < jarr6.length(); i++) {
                    if (jarr6.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr6.getJSONObject(i).getInt("V2rayType") == 1) {
                            jar.put(jarr6.getJSONObject(i));
                        }
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 6) {
                JSONArray jarr7 = new JSONArray(mPref.getString(SERVER_TYPE_SSL_V2RAY, "[]"));
                for (int i = 0; i < jarr7.length(); i++) {
                    if (jarr7.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr7.getJSONObject(i).getInt("V2rayType") == 2) {
                            jar.put(jarr7.getJSONObject(i));
                        }
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 7) {
                JSONArray jarr8 = new JSONArray(mPref.getString(SERVER_TYPE_PROXY_V2RAY, "[]"));
                for (int i = 0; i < jarr8.length(); i++) {
                    if (jarr8.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr8.getJSONObject(i).getInt("V2rayType") == 3) {
                            jar.put(jarr8.getJSONObject(i));
                        }
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 8) {
                JSONArray jarr9 = new JSONArray(mPref.getString(SERVER_TYPE_XHTTP_V2RAY, "[]"));
                for (int i = 0; i < jarr9.length(); i++) {
                    if (jarr9.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr9.getJSONObject(i).getInt("V2rayType") == 4) {
                            jar.put(jarr9.getJSONObject(i));
                        }
                    }
                }
            } else if (mPref.getInt(manual_tunnel_radio_key, 0) == 9) {
                JSONArray jarr10 = new JSONArray(mPref.getString(SERVER_TYPE_WEBSOCKET_V2RAY, "[]"));
                for (int i = 0; i < jarr10.length(); i++) {
                    if (jarr10.getJSONObject(i).getInt("serverType") == 3) {
                        if (jarr10.getJSONObject(i).getInt("V2rayType") == 5) {
                            jar.put(jarr10.getJSONObject(i));
                        }
                    }
                }

            }
            if (jar.length() >= 2) {
                mEditor.putBoolean("show_random_layout", true).apply();
            } else {
                mEditor.putBoolean("show_random_layout", false).apply();
            }
            return jar;
        } catch (JSONException e) {
            mEditor.putBoolean("isRandom", false).apply();
            mEditor.putBoolean("show_random_layout", false).apply();
            util.showToast("Error-8!", e.getMessage());
        }
        return null;
    }

    public JSONArray getNetworkArrayDragaPosition() {
        try {
            JSONArray jar = new JSONArray();
            JSONArray jarr = new JSONArray(mPref.getString(LOAD_ALL_TWEAKS_KEY, "[]"));
            for (int i = 0; i < jarr.length(); i++) {
                jar.put(jarr.getJSONObject(i));
            }
            // jar = JsonUtils.sort(jar, JsonUtils.getComparator(this, "FLAG", 1));
            return jar;
        } catch (JSONException e) {
            util.showToast("Error-2!", e.getMessage());
        }
        return null;
    }

    private void show_input_code() {
        final String b1 = mPref.getString(CONFIG_EDITOR_CODE, "");
        if (b1.isEmpty()) {
            util.showToast("Empty key code!", "Please insert key code at Gen");
            return;
        }
        randonSpaceLay.setVisibility(View.GONE);
        View inflate = LayoutInflater.from(ConfigSpinnerAdapter.this).inflate(R.layout.add_pass_config, null);
        final AlertDialog cBuiler = new AlertDialog.Builder(ConfigSpinnerAdapter.this, mConfig.getAlertDialog()).create();
        final EditText ed1 = inflate.findViewById(R.id.editText1);
        final EditText ed2 = inflate.findViewById(R.id.editText2);
        final EditText ed3 = inflate.findViewById(R.id.editText3);
        final EditText ed4 = inflate.findViewById(R.id.editText4);
        final TextView title = inflate.findViewById(R.id.codeTv);
        inflate.findViewById(R.id.color_bg).setBackgroundColor(mConfig.getColorAccent());
        ((TextView) inflate.findViewById(R.id.appButton1)).setTextColor(mConfig.getColorAccent());
        int textColor = mConfig.getAppThemeUtil() ? Color.WHITE : Color.BLACK;
        ((TextView) inflate.findViewById(R.id.confirm_btn)).setTextColor(textColor);
        title.setTextColor(textColor);
        inflate.findViewById(R.id.appButton2).setBackgroundTintList(ColorStateList.valueOf(mConfig.getColorAccent()));
        ed1.setText(mPref.getString("_p01", ""));
        ed2.setText(mPref.getString("_p02", ""));
        ed3.setText(mPref.getString("_p03", ""));
        ed4.setText(mPref.getString("_p04", ""));
        title.setText("Admin PassCode");
        inflate.findViewById(R.id.appButton2).setOnClickListener(view -> {
            mEditor.putBoolean(CONFIG_PASSCODE_KEY, false).apply();
            Animation animation = AnimationUtils.loadAnimation(ConfigSpinnerAdapter.this, R.anim.shake);
            String p01 = ed1.getText().toString().trim();
            String p02 = ed2.getText().toString().trim();
            String p03 = ed3.getText().toString().trim();
            String p04 = ed4.getText().toString().trim();
            String b2 = p01 + ":" + p02 + "-" + p03 + ":" + p04;
            if (p01.isEmpty()) {
                title.setText("Invalid key code");
                title.startAnimation(animation);
                util.showToast("Error!", "Please enter the code");
                return;
            }
            if (p02.isEmpty()) {
                title.setText("Invalid key code");
                title.startAnimation(animation);
                util.showToast("Error!", "Please enter the code");
                return;
            }
            if (p03.isEmpty()) {
                title.setText("Invalid key code");
                title.startAnimation(animation);
                util.showToast("Error!", "Please enter the code");
                return;
            }
            if (p04.isEmpty()) {
                title.setText("Invalid key code");
                title.startAnimation(animation);
                util.showToast("Error!", "Please enter the code");
                return;
            }
            if (!b2.equals(b1)) {
                setupListRecyclerView(ConfigListView, listAdapter);
                title.setText("Invalid key code");
                title.startAnimation(animation);
                util.showToast("Oppss...!", "Invalid key code");
                return;
            }
            mEditor.putBoolean(CONFIG_PASSCODE_KEY, true).apply();
            title.clearAnimation();
            animation.cancel();
            setupListRecyclerView(ConfigListView, listAdapter);
            util.showToast("Code Accepted", "Code verifying successfully.");
            cBuiler.dismiss();
        });
        inflate.findViewById(R.id.cancel_btn).setOnClickListener(p1 -> {
            setupListRecyclerView(ConfigListView, listAdapter);
            cBuiler.dismiss();
        });
        ed1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                mEditor.putString("_p01", ed1.getText().toString().trim()).apply();
                if (ed1.getText().toString().length() == 1) {
                    ed2.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        ed2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                mEditor.putString("_p02", ed2.getText().toString().trim()).apply();
                if (ed2.getText().toString().length() == 1) {
                    ed3.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        ed3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                mEditor.putString("_p03", ed3.getText().toString().trim()).apply();
                if (ed3.getText().toString().length() == 1) {
                    ed4.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        ed4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                mEditor.putString("_p04", ed4.getText().toString().trim()).apply();
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        cBuiler.setView(inflate);
        cBuiler.setCancelable(false);
        cBuiler.getWindow().getAttributes().windowAnimations = R.style.alertDialog;
        cBuiler.show();
    }

    private void reloadOvpnProfile(boolean isOvpnServer, String profile_content) {
        if (isOvpnServer && mPref.getInt(manual_tunnel_radio_key, 0) == 0) {
            String prefix = OpenVPNService.INTENT_PREFIX;
            startService(new Intent(ConfigSpinnerAdapter.this, OpenVPNService.class).setAction(OpenVPNService.ACTION_REFRESH_PROFILE).putExtra(prefix + ".CONTENT", profile_content));
        }
    }
}
