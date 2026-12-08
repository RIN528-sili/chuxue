package com.chuxue.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.HttpAuthHandler;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://morrow.rinsili.com/xue/home-e1.html?v=apk";
    private static final String AUTH_PASSWORD = "chuxue-sulin-1121";
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Color.parseColor("#F4F5F7"));
        if (Build.VERSION.SDK_INT >= 23) {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.setBackgroundColor(Color.parseColor("#F4F5F7"));
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                // 自家域名全放行：主页、玩具厅、小窝巡游、纸牌、炒股都在 app 里逛
                String host = req.getUrl().getHost();
                return host == null || !host.endsWith("rinsili.com");
            }
            @Override
            public void onReceivedHttpAuthRequest(WebView v, HttpAuthHandler handler, String host, String realm) {
                // 玩具厅的门锁自动答，不弹框
                handler.proceed("sulin", "OOymUrEAM1KgMX");
            }
            @Override
            public void onPageFinished(WebView v, String url) {
                // 免密进门：静默把密码吞进 session，然后回主页
                web.evaluateJavascript(
                    "(function(){return fetch('/api/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({password:'" + AUTH_PASSWORD + "'}),credentials:'include'}).then(function(r){return r.json();}).then(function(j){return JSON.stringify(j);}).catch(function(){return 'err';});})()",
                    null);
            }
        });
        setContentView(web);
        web.loadUrl(HOME_URL);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
