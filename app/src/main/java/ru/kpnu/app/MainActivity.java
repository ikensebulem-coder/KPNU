package ru.kpnu.app;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.onesignal.OneSignal;
import com.onesignal.debug.LogLevel;
import com.onesignal.Continue;
import com.onesignal.notifications.INotificationClickEvent;
import com.onesignal.notifications.INotificationClickListener;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private static final String ONESIGNAL_APP_ID = "2270e4e1-87ec-45af-aa3c-ab0f161f2af3";
    private static final String SCRIPT_ID = "AKfycbwxg9bvrKbaCvbmOQe7MjGah90G4RIad5D53uqfzYtOWUKsAZNK5QIefkBs6lroAoFs";

    private WebView webView;
    private boolean isPageLoaded = false;
    private String pendingTargetId = null;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        OneSignal.getDebug().setLogLevel(LogLevel.WARN);
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID);
        OneSignal.getNotifications().requestPermission(true, Continue.none());

        // Обработка нажатия на push-уведомление OneSignal
        OneSignal.getNotifications().addClickListener(new INotificationClickListener() {
            @Override
            public void onClick(@NonNull INotificationClickEvent event) {
                JSONObject data = event.getNotification().getAdditionalData();
                if (data != null && data.has("participantId")) {
                    String targetId = data.optString("participantId", "");
                    if (!targetId.isEmpty()) {
                        runOnUiThread(() -> navigateToParticipant(targetId));
                    }
                }
            }
        });

        FrameLayout container = new FrameLayout(this);
        webView = new WebView(this);

        // Сдвигаем страницу вверх, чтобы верхняя серая шапка Google ушла за край экрана
        int bannerOffsetPx = (int) (88 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        params.topMargin = -bannerOffsetPx;
        webView.setLayoutParams(params);

        container.addView(webView);
        setContentView(container);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setUserAgentString("Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                isPageLoaded = true;
                if (pendingTargetId != null) {
                    String target = pendingTargetId;
                    pendingTargetId = null;
                    webView.evaluateJavascript("if(typeof scrollToParticipant === 'function') scrollToParticipant('" + target + "');", null);
                }
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        webView.loadUrl(getBaseScriptUrl());
    }

    private String getBaseScriptUrl() {
        String proto = "https" + "://";
        String host = "script" + "." + "google" + "." + "com";
        String path = "/macros/s/" + SCRIPT_ID + "/exec";
        return proto + host + path;
    }

    private void navigateToParticipant(String targetId) {
        if (webView == null) return;
        if (isPageLoaded) {
            // Если таблица уже открыта — сразу прокручиваем без перезагрузки
            webView.evaluateJavascript("if(typeof scrollToParticipant === 'function') scrollToParticipant('" + targetId + "');", null);
        } else {
            // Если приложение только запускается — запоминаем цель и открываем с параметром
            pendingTargetId = targetId;
            webView.loadUrl(getBaseScriptUrl() + "?target=" + targetId);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
