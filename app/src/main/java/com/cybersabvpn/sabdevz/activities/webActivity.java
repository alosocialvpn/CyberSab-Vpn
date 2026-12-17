package com.cybersabvpn.sabdevz.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.cybersabvpn.sabdevz.R;
import com.cybersabvpn.sabdevz.utils.util;

public class webActivity extends OpenVPNClientBase {
    private RotateAnimation ra = null;
    private SwipeRefreshLayout refreshWebView;
    private TextView web_title;
    private EditText search;
    private WebView webView;
    private static boolean isError = false;
    private Context mContext;
    private ImageView mPoint, webImage, web_iv_close, web_iv_menu, btn_clear, btn_search;
    private ProgressBar progressBar1, progressBar2;
    public ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);
        setContentView(R.layout.activity_web);
        mContext = webActivity.this;

        String configPanelUrl = "";
        if (getIntent().hasExtra("mConfigPanelRenew")) {
            configPanelUrl = getIntent().getStringExtra("mConfigPanelRenew");
        }

        if (configPanelUrl != null && !configPanelUrl.isEmpty()) {
            getEditor().putString("savePrefUrl_key", configPanelUrl).apply();
        }

        initView();
        initWeb();

        // FIX: Bagong paraan para sa Back Button (OnBackPressedDispatcher)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private void hideProgrss() {
        hideKeyboard(search);
        btn_clear.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
        btn_search.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
        progressBar1.setVisibility(View.GONE);
        progressBar2.setVisibility(View.GONE);
        mPoint.setVisibility(View.GONE);
        mPoint.clearAnimation();
        if (ra != null) ra.cancel();
        isError = (search.getText().toString().contains("asset/error_internet") || search.getText().toString().contains("asset/no_internet"));
    }

    private void showProgrss() {
        ra = new RotateAnimation(0, 360, Animation.RELATIVE_TO_PARENT, 0.37f, Animation.RELATIVE_TO_PARENT, 0.37f);
        ra.setDuration(2000);
        ra.setRepeatCount(Animation.INFINITE);
        ra.setRepeatMode(Animation.RESTART);
        btn_clear.setVisibility(View.GONE);
        btn_search.setVisibility(View.GONE);
        progressBar1.setVisibility(View.VISIBLE);
        progressBar2.setVisibility(View.VISIBLE);
        mPoint.setVisibility(View.VISIBLE);
        mPoint.startAnimation(ra);
        isError = (search.getText().toString().contains("asset/error_internet") || search.getText().toString().contains("asset/no_internet"));
    }

    private int getProgressColor(int progress) {
        if (progress <= 30) return Color.parseColor("#ffd50000");
        if (progress <= 70) return Color.parseColor("#ffffd600");
        return Color.parseColor("#ff00c853");
    }

    private void initView() {
        web_title = findViewById(R.id.web_title);
        search = findViewById(R.id.web_search);
        progressBar1 = findViewById(R.id.webviewProgressBar1);
        progressBar2 = findViewById(R.id.webviewProgressBar2);
        web_iv_close = findViewById(R.id.web_iv_close);
        web_iv_menu = findViewById(R.id.web_iv_menu);
        webImage = findViewById(R.id.web_iv);
        webView = findViewById(R.id.mWebview);
        refreshWebView = findViewById(R.id.swipeRefresh);
        mPoint = findViewById(R.id.progPoint);
        btn_clear = findViewById(R.id.btn_clear);
        btn_search = findViewById(R.id.btn_search);

        mPoint.setColorFilter(getConfig().getColorAccent(), PorterDuff.Mode.SRC_IN);
        web_title.setTextColor(getConfig().getAppThemeUtil() ? Color.BLACK : Color.BLACK);
        web_title.setBackgroundColor(getConfig().getColorAccent());
        findViewById(R.id.toolbar_main_appbar).setBackgroundColor(getConfig().getColorAccent());
        findViewById(R.id.web_edit_ly).setBackgroundTintList(ColorStateList.valueOf(getConfig().getMainLayoutBG()));

        search.setOnEditorActionListener((v, actionId, event) -> {
            loadSearchUrl();
            return false;
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                btn_clear.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
                btn_search.setVisibility(search.length() > 0 ? View.VISIBLE : View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        refreshWebView.setOnRefreshListener(() -> {
            webView.reload();
            refreshWebView.setRefreshing(false);
        });

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) -> {
            try {
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                request.setMimeType(mimeType);
                request.addRequestHeader("cookie", CookieManager.getInstance().getCookie(url));
                request.addRequestHeader("User-Agent", userAgent);
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, contentDisposition, mimeType));
                ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(request);
                util.showToast("Download", "Starting download...");
            } catch (Exception e) {
                util.showToast("Error", "Could not start download");
            }
        });

        web_iv_close.setOnClickListener(v -> finish());
        btn_clear.setOnClickListener(v -> search.getText().clear());
        btn_search.setOnClickListener(v -> loadSearchUrl());

        web_iv_menu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(webActivity.this, v);
            popup.getMenu().add(1, 1, 1, "Go Forward");
            popup.getMenu().add(2, 2, 2, "Go Back");
            popup.getMenu().add(3, 3, 3, "Reload");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 1 && webView.canGoForward()) webView.goForward();
                if (item.getItemId() == 2 && webView.canGoBack()) webView.goBack();
                if (item.getItemId() == 3) webView.reload();
                return true;
            });
            popup.show();
        });
    }

    private void loadSearchUrl() {
        String input = search.getText().toString().trim();
        if (input.isEmpty()) return;

        if (!input.startsWith("http://") && !input.startsWith("https://")) {
            if (input.contains(".")) input = "https://" + input;
            else input = "https://www.google.com/search?q=" + input;
        }

        getEditor().putString("savePrefUrl_key", input).apply();
        if (util.isNetworkAvailable(this)) webView.loadUrl(input);
        else webView.loadUrl("file:///android_asset/no_internet.html");
        hideKeyboard(search);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initWeb() {
        webView.setWebViewClient(new MkWebViewClient());
        webView.setWebChromeClient(new MkWebChromeClient());
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }

        String input = getPref().getString("savePrefUrl_key", "https://www.google.com");
        search.setText(input);
        if (util.isNetworkAvailable(this)) webView.loadUrl(input);
        else webView.loadUrl("file:///android_asset/no_internet.html");
    }

    private class MkWebViewClient extends WebViewClient {
        @Override
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            isError = true;
            view.loadUrl("file:///android_asset/error_internet.html");
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            // FIX: Ito ang mag-aayos para sa WhatsApp, Telegram, at ibang social links
            if (url.startsWith("intent://") || url.startsWith("whatsapp:") || url.contains("wa.me") ||
                    url.contains("t.me") || url.contains("mailto:") || url.contains("tel:") || url.startsWith("market://")) {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    return true;
                } catch (Exception e) {
                    util.showToast("Error", "No application found to handle this link");
                    return true;
                }
            }
            return false;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            search.setText(url);
            showProgrss();
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            hideProgrss();
            web_title.setText(view.getTitle());
        }
    }

    private class MkWebChromeClient extends WebChromeClient {
        @Override
        public void onProgressChanged(WebView view, int progress) {
            progressBar2.setProgress(progress);
            if (progress == 100) hideProgrss();
        }
    }

    private void setWebImage(Bitmap icon) {
        if (icon != null) webImage.setImageBitmap(icon);
        else webImage.setImageResource(R.drawable.web_server);
    }

    void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
