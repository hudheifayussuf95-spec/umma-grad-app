package com.frostdev.kutako;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class PastPhotosActivity extends AppCompatActivity {

    private WebView photosWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_past_photos);

        photosWebView = new WebView(this);
        setContentView(photosWebView);

        WebSettings webSettings = photosWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        photosWebView.setWebViewClient(new WebViewClient());

        // TODO: Replace the link below with the correct Umma University photos gallery page
        photosWebView.loadUrl("https://www.google.com/search?sca_esv=df549bc08c278101&sxsrf=AE3TifNtsFTmKE05XsZI--Jd3U4qqiLXNw:1753356860616&q=umma+university+graduation+2025&udm=2&fbs=AIIjpHxU7SXXniUZfeShr2fp4giZ1Y6MJ25_tmWITc7uy4KIeuYzzFkfneXafNx6OMdA4MQRJc_t_TQjwHYrzlkIauOK_IaFSQcTHs2AgJbmYqOLNr-gBKF7I3dfcWHoQ8Rv9DjgCkddkmI70Eyfx6YeKCiQpQ6vp-564Wh7Ux48nEGedWNIKpMOjgODVmfE1geG6VKILIklDXLwRh1QTq_557DgED4jgQ&sa=X&ved=2ahUKEwiSud2ms9WOAxVA_7sIHX2dNSYQtKgLKAF6BAgTEAE&biw=1366&bih=645&dpr=1");
    }

    @Override
    public void onBackPressed() {
        if (photosWebView.canGoBack()) {
            photosWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
