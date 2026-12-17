package com.cybersabvpn.sabdevz.activities;

import static com.cybersabvpn.sabdevz.utils.c_01.decrypt;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.TimeoutError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.cybersabvpn.sabdevz.MainApplication;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.utils.c_01;
import com.cybersabvpn.sabdevz.utils.panelapi_auth;
import com.cybersabvpn.sabdevz.utils.util;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.MessageDigest;
import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class LoginActivity extends OpenVPNClientBase {

    private EditText mUsername, mPassword;
    private AppCompatButton loginBtn;
    private TextView mWarningText;
    private ImageView mPoint;
    private View mStrengthLine;
    private BottomSheetBehavior<View> progressSheetBehavior;
    protected SharedPreferences.Editor editor;
    private boolean isPasswordVisible = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        panelapi_auth.fetchLatestApi();

        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);
        
        SharedPreferences pPref = MainApplication.getPrivateSharedPreferences();
        editor = pPref.edit();

        mUsername = findViewById(R.id.login_username);
        mPassword = findViewById(R.id.login_password);
        loginBtn = findViewById(R.id.login_button);
        mWarningText = findViewById(R.id.warning_text);
        mStrengthLine = findViewById(R.id.password_strength_line);
        ImageView showPasswordBtn = findViewById(R.id.login_show_password);

        mUsername.setText(pPref.getString("_screenUsername_key", ""));
        mPassword.setText(pPref.getString("_screenPassword_key", ""));

        mPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateStrengthLine(s.toString().length());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        showPasswordBtn.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            int cursor = mPassword.getSelectionEnd();
            if (isPasswordVisible) {
                mPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                showPasswordBtn.setAlpha(1.0f);
            } else {
                mPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                showPasswordBtn.setAlpha(0.5f);
            }
            mPassword.setSelection(Math.max(cursor, 0));
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { moveTaskToBack(true); }
        });

        View bottomSheetView = findViewById(R.id.progress_bottom_sheet);
        View updateProgLayout = findViewById(R.id.update_progress_layout);
        View targetView = updateProgLayout != null ? updateProgLayout : bottomSheetView;
        if (targetView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(targetView, (v, insets) -> {
                int bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottomInset);
                return insets;
            });
        }
        if (bottomSheetView != null) {
            mPoint = findViewById(R.id.progPoint);
            progressSheetBehavior = BottomSheetBehavior.from(bottomSheetView);
            progressSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        }

        loginBtn.setOnClickListener(v -> loginApi());
    }

    private void updateStrengthLine(int length) {
        if (mStrengthLine == null) return;
        
        float density = getResources().getDisplayMetrics().density;
        int newWidth = (int) ((20 + (length * 15)) * density);
        int maxWidth = (int) (200 * density);
        
        ViewGroup.LayoutParams params = mStrengthLine.getLayoutParams();
        params.width = Math.min(newWidth, maxWidth);
        mStrengthLine.setLayoutParams(params);
        
        if (length == 0) {
            mStrengthLine.setVisibility(View.INVISIBLE);
        } else {
            mStrengthLine.setVisibility(View.VISIBLE);
            if (length < 6) {
                mStrengthLine.setBackgroundColor(ContextCompat.getColor(this, R.color.login_dark_pink));
            } else if (length < 10) {
                mStrengthLine.setBackgroundColor(ContextCompat.getColor(this, R.color.colorAccent));
            } else {
                mStrengthLine.setBackgroundColor(ContextCompat.getColor(this, R.color.connected_color));
            }
        }
    }

    private void loginApi() {
        String user = mUsername.getText().toString().trim();
        String pass = Objects.requireNonNull(mPassword.getText()).toString().trim();

        if (user.length() < 4 || pass.length() < 4) {
            util.showToast(resString(R.string.app_name), "Invalid username or password");
            return;
        }

        if (!isConnected()) {
            util.showToast(resString(R.string.app_name), "No Internet Connection");
            return;
        }
        panelapi_auth.fetchLatestApi();
        String api = new panelapi_auth().panelapi_auth;
        if (api == null || api.isEmpty()) {
            api = decrypt(c_01.getGitHubApi());
        }
        String url = api + "?username=" + android.net.Uri.encode(user)
                + "&password=" + android.net.Uri.encode(pass)
                + "&device_id=" + getHWID()
                + "&device_model=" + Build.MODEL;

        showProgress();
        loginBtn.setEnabled(false);
        loginBtn.setText(R.string.logging_in);
        StringRequest request = createLoginRequest(url, user, pass);
        Volley.newRequestQueue(this).add(request);
    }

    private StringRequest createLoginRequest(String url, String user, String pass) {
        StringRequest request = new StringRequest(url,
                response -> handleLoginResponse(response, user, pass),
                error -> {
                    String errorMsg = "Network error";
                    if (error instanceof TimeoutError) {
                        errorMsg = "Request timeout";
                    } else if (error instanceof NoConnectionError) {
                        errorMsg = "No internet connection";
                    } else if (error.networkResponse != null) {
                        errorMsg = "Server error: " + error.networkResponse.statusCode;
                    }
                    resetLoginUi(errorMsg);
                });

        request.setRetryPolicy(new DefaultRetryPolicy(
                20000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        return request;
    }

    @SuppressLint("HardwareIds")
    public static String getHWID() {
        return Objects.requireNonNull(md5(Build.SERIAL + Build.MODEL + Build.MANUFACTURER)).toUpperCase(Locale.getDefault());
    }

    public static String md5(String str) {
        try {
            MessageDigest instance = MessageDigest.getInstance("MD5");
            instance.update(str.getBytes());
            byte[] digest = instance.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                StringBuilder h = new StringBuilder(Integer.toHexString(b & 255));
                while (h.length() < 2) h.insert(0, "0");
                sb.append(h);
            }
            return sb.toString();
        } catch (Exception e) { return null; }
    }

    private void handleLoginResponse(String response, String user, String pass) {
        try {
            JSONObject js = new JSONObject(response);
            boolean auth = js.optBoolean("auth", false);
            boolean deviceOk = js.optBoolean("device_match", true);

            if (!auth || !deviceOk) {
                resetLoginUi("Authentication Failed");
                return;
            }

            editor.putString("_screenUsername_key", user);
            editor.putString("_screenPassword_key", pass);
            editor.putBoolean("isLogin", true);
            editor.putBoolean("hasAccount", true);
            editor.apply();

            onExpireDate(js.optString("expiry", "none"));

            util.showToast(resString(R.string.app_name), "Login Credentials Success 🎉");
            navigateToMain();

        } catch (JSONException e) {
            resetLoginUi("Invalid server response");
        }
    }

    private void resetLoginUi(String msg) {
        hideProgress();
        loginBtn.setEnabled(true);
        loginBtn.setText(R.string.login);
        util.showToast("CyberSab Vpn", msg);
    }

    private boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkCapabilities cap = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return cap != null && (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
    }

    private void navigateToMain() {
        Executors.newSingleThreadScheduledExecutor().schedule(() -> runOnUiThread(() -> {
            startActivity(new Intent(this, OpenVPNClient.class));
            finish();
        }), 800, TimeUnit.MILLISECONDS);
    }

    @SuppressLint("SetTextI18n")
    private void onExpireDate(String expiry) {
        if (expiry != null && !expiry.equals("none")) {
            mWarningText.setVisibility(View.VISIBLE);
            mWarningText.setText("Account Validity: " + getDaysLeft(expiry));
        }
    }

    private String getDaysLeft(String thatDate) {
        if (thatDate.contains(" ")) {
            thatDate = thatDate.split(" ")[0];
        }
        String[] split = thatDate.split("-");
        Calendar instance = Calendar.getInstance();
        instance.set(Integer.parseInt(split[0]), Integer.parseInt(split[1]) - 1, Integer.parseInt(split[2]));
        return String.format("%s Days", (instance.getTimeInMillis() - Calendar.getInstance().getTimeInMillis()) / ((long) 86400000));
    }

    private void showProgress() {
        if (progressSheetBehavior != null) {
            progressSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            if (mPoint != null) {
                RotateAnimation ra = new RotateAnimation(0, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                ra.setDuration(1500); ra.setRepeatCount(Animation.INFINITE);
                mPoint.startAnimation(ra);
            }
        }
    }

    private void hideProgress() {
        if (mPoint != null) mPoint.clearAnimation();
        if (progressSheetBehavior != null) progressSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
    }
}
