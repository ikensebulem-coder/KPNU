package ru.kpnu.app;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

import com.onesignal.OneSignal;
import com.onesignal.debug.LogLevel;
import com.onesignal.Continue;

public class MainActivity extends AppCompatActivity {

    private static final String ONESIGNAL_APP_ID = "2270e4e1-87ec-45af-aa3c-ab0f161f2af3";
    private static final String SCRIPT_ID = "AKfycbwxg9bvrKbaCvbmOQe7MjGah90G4RIad5D53uqfzYtOWUKsAZNK5QIefkBs6lroAoFs";

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        OneSignal.getDebug().setLogLevel(LogLevel.WARN);
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID);
        OneSignal.getNotifications().requestPermission(true, Continue.none());

        webView = new WebView(this);
        setContentView(webView);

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
                view.evaluateJavascript(
                    "(function() {" +
                    "  var banner = document.getElementById('warning-bar-table') || document.querySelector('.warning-bar');" +
                    "  if (banner) banner.style.display = 'none';" +
                    "  var iframe = document.getElementById('sandboxFrame');" +
                    "  if (iframe && iframe.parentElement) {" +
                    "    iframe.parentElement.style.top = '0px';" +
                    "    iframe.parentElement.style.height = '100%';" +
                    "  }" +
                    "})();",
                    null
                );
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        String proto = "https" + "://";
        String host = "script" + "." + "google" + "." + "com";
        String path = "/macros/s/" + SCRIPT_ID + "/exec";
        webView.loadUrl(proto + host + path);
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
