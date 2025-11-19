package com.frostdev.kutako;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class WatchLivestreamActivity extends AppCompatActivity {

    private WebView livestreamWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watch_livestream);

        livestreamWebView = findViewById(R.id.livestreamWebView);

        // Enable JavaScript and load the YouTube URL
        WebSettings webSettings = livestreamWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        livestreamWebView.setWebViewClient(new WebViewClient());
        livestreamWebView.loadUrl("https://www.youtube.com/watch?v=4V-46UInRZ4");
    }

    @Override
    public void onBackPressed() {
        if (livestreamWebView.canGoBack()) {
            livestreamWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
