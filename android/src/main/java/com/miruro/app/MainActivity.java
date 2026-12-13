package com.miruro.app;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends Activity {

    private static final String START_URL = "https://www.miruro.cx";
    private static final List<String> ALLOWED_DOMAINS = Arrays.asList(
            "miruro.cx",
            "miruro.com",
            "miruro.moe",
            "miruro.tv",
            "miruro.to",
            "miruro.online",
            "cloudflare.com",
            "anilist.co",
            "myanimelist.net",
            "accounts.google.com",
            "discord.com"
    );

    private FrameLayout rootLayout;
    private WebView webView;
    private LinearLayout dockRow;
    private LinearLayout navPill;
    private TextView backBtn;
    private TextView forwardBtn;
    private TextView reloadBtn;
    private TextView toggleBtn;

    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private boolean isDockExpanded = true;
    private boolean isPageLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int bgColor = Color.parseColor("#0B0B0F");
        Window window = getWindow();
        window.setStatusBarColor(bgColor);
        window.setNavigationBarColor(bgColor);

        rootLayout = new FrameLayout(this);
        rootLayout.setBackgroundColor(bgColor);

        // 1. Setup WebView
        webView = new WebView(this);
        webView.setBackgroundColor(bgColor);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        // Clean User-Agent so Cloudflare & login providers treat it like standard Chrome
        String cleanUA = settings.getUserAgentString()
                .replace("; wv", "")
                .replaceAll("Version/\\d+\\.\\d+\\s*", "");
        settings.setUserAgentString(cleanUA);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !isAllowed(request.getUrl());
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                isPageLoading = true;
                syncNavState();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                isPageLoading = false;
                syncNavState();
            }
        });

        // Fullscreen landscape video player support
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                customView = view;
                customViewCallback = callback;
                customView.setBackgroundColor(Color.BLACK);
                rootLayout.addView(customView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                ));
                dockRow.setVisibility(View.GONE);
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                setImmersiveMode(true);
            }

            @Override
            public void onHideCustomView() {
                exitFullscreenVideo();
            }
        });

        rootLayout.addView(webView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // 2. Floating Glass Dock
        buildGlassDock();

        // Keep WebView and glass dock clear of status bar & Android gesture bar
        rootLayout.setOnApplyWindowInsetsListener((v, insets) -> {
            int top;
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            FrameLayout.LayoutParams webParams = (FrameLayout.LayoutParams) webView.getLayoutParams();
            webParams.topMargin = top;
            webParams.bottomMargin = bottom;
            webView.setLayoutParams(webParams);

            FrameLayout.LayoutParams dockParams = (FrameLayout.LayoutParams) dockRow.getLayoutParams();
            dockParams.bottomMargin = bottom + dp(14);
            dockRow.setLayoutParams(dockParams);
            return insets;
        });

        setContentView(rootLayout);
        webView.loadUrl(START_URL);
    }

    private void buildGlassDock() {
        dockRow = new LinearLayout(this);
        dockRow.setOrientation(LinearLayout.HORIZONTAL);
        dockRow.setGravity(Gravity.CENTER_VERTICAL);

        navPill = new LinearLayout(this);
        navPill.setOrientation(LinearLayout.HORIZONTAL);
        navPill.setGravity(Gravity.CENTER_VERTICAL);
        navPill.setPadding(dp(14), dp(6), dp(14), dp(6));
        navPill.setBackground(makeGlassDrawable(dp(999)));
        navPill.setElevation(dp(10));

        backBtn = makeDockButton("\u2039", v -> {
            if (webView.canGoBack()) webView.goBack();
        });
        forwardBtn = makeDockButton("\u203A", v -> {
            if (webView.canGoForward()) webView.goForward();
        });
        TextView homeBtn = makeDockButton("\u2302", v -> webView.loadUrl(START_URL));
        reloadBtn = makeDockButton("\u21BB", v -> {
            if (isPageLoading) {
                webView.stopLoading();
            } else {
                webView.reload();
            }
        });

        navPill.addView(backBtn);
        navPill.addView(forwardBtn);
        navPill.addView(homeBtn);
        navPill.addView(reloadBtn);

        LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        pillParams.rightMargin = dp(10);
        dockRow.addView(navPill, pillParams);

        toggleBtn = new TextView(this);
        toggleBtn.setText("\u2304");
        toggleBtn.setTextColor(Color.WHITE);
        toggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        toggleBtn.setGravity(Gravity.CENTER);
        toggleBtn.setBackground(makeGlassDrawable(dp(999)));
        toggleBtn.setElevation(dp(10));
        toggleBtn.setOnClickListener(v -> toggleDock());

        dockRow.addView(toggleBtn, new LinearLayout.LayoutParams(dp(46), dp(46)));

        FrameLayout.LayoutParams dockParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        dockParams.bottomMargin = dp(14);
        dockParams.rightMargin = dp(16);
        dockParams.leftMargin = dp(16);
        rootLayout.addView(dockRow, dockParams);

        syncNavState();
    }

    private TextView makeDockButton(String symbol, View.OnClickListener listener) {
        TextView btn = new TextView(this);
        btn.setText(symbol);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumWidth(dp(42));
        btn.setMinimumHeight(dp(36));
        btn.setOnClickListener(listener);
        return btn;
    }

    private GradientDrawable makeGlassDrawable(float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.parseColor("#B8161822"));
        d.setCornerRadius(radius);
        d.setStroke(dp(1), Color.parseColor("#55FFFFFF"));
        return d;
    }

    private void toggleDock() {
        isDockExpanded = !isDockExpanded;
        navPill.setVisibility(isDockExpanded ? View.VISIBLE : View.GONE);
        toggleBtn.setText(isDockExpanded ? "\u2304" : "\u2630");
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) dockRow.getLayoutParams();
        params.gravity = Gravity.BOTTOM | (isDockExpanded ? Gravity.CENTER_HORIZONTAL : Gravity.END);
        dockRow.setLayoutParams(params);
    }

    private void syncNavState() {
        runOnUiThread(() -> {
            boolean canBack = webView.canGoBack();
            boolean canForward = webView.canGoForward();
            backBtn.setEnabled(canBack);
            backBtn.setAlpha(canBack ? 1.0f : 0.35f);
            forwardBtn.setEnabled(canForward);
            forwardBtn.setAlpha(canForward ? 1.0f : 0.35f);
            reloadBtn.setText(isPageLoading ? "\u2715" : "\u21BB");
        });
    }

    private boolean isAllowed(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if (scheme == null) return false;
        scheme = scheme.toLowerCase();
        if (scheme.equals("about")) return true;
        if (!scheme.equals("http") && !scheme.equals("https")) return false;
        String host = uri.getHost();
        if (host == null) return false;
        host = host.toLowerCase();
        for (String domain : ALLOWED_DOMAINS) {
            if (host.equals(domain) || host.endsWith("." + domain)) {
                return true;
            }
        }
        return false;
    }

    private void exitFullscreenVideo() {
        if (customView == null) return;
        rootLayout.removeView(customView);
        customView = null;
        if (customViewCallback != null) {
            customViewCallback.onCustomViewHidden();
            customViewCallback = null;
        }
        dockRow.setVisibility(View.VISIBLE);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        setImmersiveMode(false);
    }

    @SuppressWarnings("deprecation")
    private void setImmersiveMode(boolean enable) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                if (enable) {
                    controller.hide(WindowInsets.Type.systemBars());
                    controller.setSystemBarsBehavior(
                            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );
                } else {
                    controller.show(WindowInsets.Type.systemBars());
                }
            }
        } else {
            View decor = getWindow().getDecorView();
            if (enable) {
                decor.setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                );
            } else {
                decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
            }
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (customView != null) {
            exitFullscreenVideo();
        } else if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
