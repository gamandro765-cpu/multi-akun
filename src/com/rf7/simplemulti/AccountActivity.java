package com.rf7.simplemulti;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;

/**
 * Basis activity WebView per slot akun. Tiap subclass (Slot01..Slot50)
 * jalan di prosesnya sendiri (:acct01..:acct50) dan memakai
 * WebView.setDataDirectorySuffix sendiri, jadi cookie/login tiap akun
 * tidak saling timpa.
 */
public abstract class AccountActivity extends Activity {
    /** Index slot 0-49, diisi subclass. */
    protected abstract int slotIndex();

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            WebView.setDataDirectorySuffix("acct" + slotIndex());
        } catch (IllegalStateException ignored) {
            // proses sudah pernah set suffix yang sama
        }
        setContentView(R.layout.activity_account);

        String nama = getIntent().getStringExtra("nama");
        String url = getIntent().getStringExtra("url");
        if (url == null || url.isEmpty()) {
            AccountStore.Account a = AccountStore.load(this, slotIndex());
            if (a != null) {
                nama = a.name;
                url = a.url;
            }
        }
        if (url == null || url.isEmpty()) {
            finish();
            return;
        }

        TextView tvJudul = (TextView) findViewById(R.id.tv_judul);
        tvJudul.setText(nama == null || nama.isEmpty() ? "Akun" : nama);
        Button btnKembali = (Button) findViewById(R.id.btn_kembali);
        btnKembali.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        Button btnReload = (Button) findViewById(R.id.btn_reload);
        btnReload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (webView != null) webView.reload();
            }
        });

        webView = (WebView) findViewById(R.id.webview);
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setSupportZoom(true);
        ws.setBuiltInZoomControls(false);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String u) {
                view.loadUrl(u);
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                if (request.isForMainFrame()) {
                    view.loadData("<html><body style='font-family:sans-serif;padding:24px'>"
                            + "<h3>Tidak bisa memuat halaman</h3>"
                            + "<p>Periksa koneksi internet, lalu ketuk Muat ulang.</p>"
                            + "</body></html>", "text/html", "UTF-8");
                }
            }
        });
        webView.loadUrl(url);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
