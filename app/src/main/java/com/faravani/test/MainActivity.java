
package com.faravani.test;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.webkit.WebResourceRequest;
import android.net.Uri;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return openExternal(url);
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !request.isForMainFrame() || openExternal(request.getUrl().toString());
            }
        });

        webView.loadUrl("file:///android_asset/index.html");
    }

    private boolean openExternal(String url) {
        if ("file:///android_asset/index.html".equals(url)) return false;
        Uri uri = Uri.parse(url);
        if ("mailto:madmetaverse@gmail.com".equals(url)) {
            try {
                startActivity(new Intent(Intent.ACTION_SENDTO, uri));
            } catch (ActivityNotFoundException ignored) {
                android.widget.Toast.makeText(this, "No email app available / madmetaverse@gmail.com", android.widget.Toast.LENGTH_LONG).show();
            }
            return true;
        }
        if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException ignored) {
                android.widget.Toast.makeText(this, "No browser available", android.widget.Toast.LENGTH_SHORT).show();
            }
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
