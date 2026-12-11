package com.rf7.simplemulti;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;

import org.json.JSONObject;
import org.json.JSONTokener;

/**
 * Basis activity WebView per slot akun. Tiap subclass (Slot01..Slot50)
 * jalan di prosesnya sendiri (:acct01..:acct50) dan memakai
 * WebView.setDataDirectorySuffix sendiri, jadi cookie/login tiap akun
 * tidak saling timpa.
 *
 * Mode siaran (extra "broadcast"=true, "pesan"=teks): halaman akun dibuka
 * di balik overlay "Mengirim...", lalu pesan dimasukkan ke komposer chat
 * Muse dan dikirim lewat JavaScript (cari komposer -> isi teks -> tekan
 * tombol kirim / Enter -> cek komposer kosong). Hasil dilaporkan lewat
 * setResult ("hasil"="ok"/"gagal", "alasan"=teks) lalu activity ditutup.
 * Implementasi ini ditulis sendiri dan jauh lebih sederhana daripada
 * mesin Broadcast RF7 (tanpa service, tanpa file, tanpa hitung kemunculan
 * teks di halaman; verifikasi hanya komposer kosong setelah kirim).
 */
public abstract class AccountActivity extends Activity {
    /** Index slot 0-49, diisi subclass. */
    protected abstract int slotIndex();

    private WebView webView;

    // --- Mode siaran ---
    private boolean broadcastMode;
    private String broadcastMsg;
    private boolean bcStarted;
    private boolean bcFinished;
    private int bcDetectTries;
    private final Handler bcHandler = new Handler(Looper.getMainLooper());

    /** Pencari komposer + deteksi login, dipakai semua langkah siaran. */
    private static final String BC_FIND =
            "function sVis(el){if(!el)return false;var r=el.getBoundingClientRect();"
            + "if(r.width<40||r.height<10)return false;"
            + "var s=getComputedStyle(el);return s.display!=='none'&&s.visibility!=='hidden';}"
            + "function sComposer(){"
            + "var sels=['textarea[data-testid*=\"composer\" i]',"
            + "'textarea[placeholder*=\"pesan\" i]','textarea[placeholder*=\"message\" i]',"
            + "'textarea[placeholder*=\"tulis\" i]','textarea[placeholder*=\"tanya\" i]',"
            + "'textarea[placeholder*=\"ask\" i]','textarea[aria-label*=\"pesan\" i]',"
            + "'textarea[aria-label*=\"message\" i]',"
            + "'[contenteditable=\"true\"][role=\"textbox\"]',"
            + "'[contenteditable=\"true\"][aria-label*=\"pesan\" i]',"
            + "'[contenteditable=\"true\"][aria-label*=\"message\" i]'];"
            + "for(var i=0;i<sels.length;i++){var els=document.querySelectorAll(sels[i]);"
            + "for(var j=0;j<els.length;j++){if(sVis(els[j]))return els[j];}}"
            + "var tas=document.querySelectorAll('textarea'),best=null,by=-1;"
            + "for(var k=0;k<tas.length;k++){if(!sVis(tas[k]))continue;"
            + "var y=tas[k].getBoundingClientRect().top;if(y>by){by=y;best=tas[k];}}"
            + "if(best)return best;"
            + "var ces=document.querySelectorAll('[contenteditable=\"true\"]'),b2=null,by2=-1;"
            + "for(var m=0;m<ces.length;m++){if(!sVis(ces[m]))continue;"
            + "var y2=ces[m].getBoundingClientRect().top;if(y2>by2){by2=y2;b2=ces[m];}}"
            + "return b2;}"
            + "function sLogin(){"
            + "var p=(location.pathname||'').toLowerCase();"
            + "if(p.indexOf('login')>=0||p.indexOf('signin')>=0||p.indexOf('sign-in')>=0||p.indexOf('/auth')>=0)return true;"
            + "if(document.querySelector('input[type=\"password\"]'))return true;"
            + "var ns=document.querySelectorAll('a,button');"
            + "for(var i=0;i<ns.length;i++){var t=(ns[i].textContent||'').trim().toLowerCase();"
            + "if(t==='masuk'||t==='login'||t==='log in'||t==='sign in')return true;}"
            + "return false;}"
            + "function sText(el){if(!el)return '';"
            + "return (el.value!==undefined&&el.value!==null)?el.value:(el.textContent||'');}";

    /** Langkah 1: ada komposer / halaman login / belum ada. */
    private static final String BC_DETECT_JS = "(function(){ " + BC_FIND
            + " if(sComposer())return 'composer';"
            + " if(sLogin())return 'login'; return 'none'; })()";

    /** Langkah 2: isi komposer dengan teks (__TEXT__ diganti pesan, JSON-quoted). */
    private static final String BC_INSERT_JS = "(function(){ " + BC_FIND
            + " var el=sComposer(); if(!el)return 'fail'; var text=__TEXT__; el.focus();"
            + " if(el.tagName==='TEXTAREA'||el.tagName==='INPUT'){"
            + " try{var pr=el.tagName==='TEXTAREA'?HTMLTextAreaElement.prototype:HTMLInputElement.prototype;"
            + " var d=Object.getOwnPropertyDescriptor(pr,'value');"
            + " if(d&&d.set)d.set.call(el,text);else el.value=text;}catch(e){el.value=text;}"
            + " try{el.dispatchEvent(new InputEvent('input',{bubbles:true,cancelable:true,inputType:'insertText',data:text}));}"
            + " catch(e){el.dispatchEvent(new Event('input',{bubbles:true}));}"
            + " }else{"
            + " var done=false;"
            + " try{var sel=getSelection();var r=document.createRange();r.selectNodeContents(el);"
            + " sel.removeAllRanges();sel.addRange(r);done=document.execCommand('insertText',false,text);}catch(e){}"
            + " if(!done){el.textContent=text;"
            + " try{el.dispatchEvent(new InputEvent('input',{bubbles:true,cancelable:true,inputType:'insertText',data:text}));}"
            + " catch(e){el.dispatchEvent(new Event('input',{bubbles:true}));}}"
            + " }"
            + " var now=sText(el);"
            + " return (now&&now.indexOf(text)>=0)?'ok':'fail'; })()";

    /** Langkah 3: klik tombol kirim di dekat komposer, atau tekan Enter. */
    private static final String BC_SEND_JS = "(function(){ " + BC_FIND
            + " var el=sComposer(); if(!el)return 'fail';"
            + " function sLab(b){return ((b.getAttribute('aria-label')||'')+' '+(b.getAttribute('title')||'')+' '+(b.getAttribute('data-testid')||'')+' '+(b.textContent||'')).toLowerCase();}"
            + " function sVisB(b){return sVis(b)&&!b.disabled&&b.getAttribute('aria-disabled')!=='true';}"
            + " var sc=[];var f=el.closest('form');if(f)sc.push(f);"
            + " var c=el.parentElement;for(var i=0;i<4&&c;i++){sc.push(c);c=c.parentElement;}"
            + " sc.push(document);"
            + " for(var s=0;s<sc.length;s++){"
            + " var bs=sc[s].querySelectorAll('button,[role=\"button\"],input[type=\"submit\"]');"
            + " for(var j=0;j<bs.length;j++){var l=sLab(bs[j]);"
            + " if(l.indexOf('send')>=0||l.indexOf('kirim')>=0||bs[j].getAttribute('type')==='submit'){"
            + " if(sVisB(bs[j])){bs[j].click();return 'ok';}}}}"
            + " el.focus();"
            + " var o={key:'Enter',code:'Enter',keyCode:13,which:13,bubbles:true,cancelable:true};"
            + " el.dispatchEvent(new KeyboardEvent('keydown',o));"
            + " el.dispatchEvent(new KeyboardEvent('keypress',o));"
            + " el.dispatchEvent(new KeyboardEvent('keyup',o));"
            + " return 'ok'; })()";

    /** Langkah 4: komposer kosong setelah kirim = pesan jalan. */
    private static final String BC_VERIFY_JS = "(function(){ " + BC_FIND
            + " var el=sComposer(); if(!el)return 'cleared';"
            + " var t=sText(el); return (!t||t.trim()==='')?'cleared':'notcleared'; })()";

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

        broadcastMode = getIntent().getBooleanExtra("broadcast", false);
        broadcastMsg = getIntent().getStringExtra("pesan");
        if (broadcastMode && (broadcastMsg == null || broadcastMsg.trim().isEmpty())) {
            finish();
            return;
        }
        if (broadcastMode) {
            findViewById(R.id.header_akun).setVisibility(View.GONE);
            findViewById(R.id.overlay_kirim).setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tv_kirim)).setText(
                    "Mengirim pesan ke " + (nama == null || nama.isEmpty() ? "akun" : nama) + "…");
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

            @Override
            public void onPageFinished(WebView view, String url) {
                if (broadcastMode && !bcStarted) {
                    bcStarted = true;
                    bcHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            bcDetect();
                        }
                    }, 1500);
                    bcHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            bcFinish(false, "timeout");
                        }
                    }, 45000);
                }
            }
        });
        webView.loadUrl(url);
    }

    @Override
    public void onBackPressed() {
        if (broadcastMode) {
            // Selama siaran, tombol kembali langsung menutup (hasil: dibatalkan).
            finish();
            return;
        }
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        bcHandler.removeCallbacksAndMessages(null);
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    // --- Mesin kirim siaran (4 langkah, via evaluateJavascript) ---

    private void bcDetect() {
        if (bcFinished || webView == null) return;
        webView.evaluateJavascript(BC_DETECT_JS, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (bcFinished) return;
                String v = bcUnquote(value);
                if ("composer".equals(v)) {
                    bcInsert();
                } else if ("login".equals(v)) {
                    bcFinish(false, "belum login");
                } else if (bcDetectTries++ < 8) {
                    bcHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            bcDetect();
                        }
                    }, 1500);
                } else {
                    bcFinish(false, "komposer tidak ditemukan");
                }
            }
        });
    }

    private void bcInsert() {
        if (bcFinished || webView == null) return;
        String js = BC_INSERT_JS.replace("__TEXT__", JSONObject.quote(broadcastMsg));
        webView.evaluateJavascript(js, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (bcFinished) return;
                if ("ok".equals(bcUnquote(value))) {
                    bcSend();
                } else {
                    bcFinish(false, "gagal memasukkan pesan");
                }
            }
        });
    }

    private void bcSend() {
        if (bcFinished || webView == null) return;
        webView.evaluateJavascript(BC_SEND_JS, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (bcFinished) return;
                if ("ok".equals(bcUnquote(value))) {
                    bcHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            bcVerify();
                        }
                    }, 1500);
                } else {
                    bcFinish(false, "gagal mengirim");
                }
            }
        });
    }

    private void bcVerify() {
        if (bcFinished || webView == null) return;
        webView.evaluateJavascript(BC_VERIFY_JS, new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (bcFinished) return;
                if ("cleared".equals(bcUnquote(value))) {
                    bcFinish(true, null);
                } else {
                    bcFinish(false, "tidak terverifikasi");
                }
            }
        });
    }

    private void bcFinish(boolean ok, String alasan) {
        if (bcFinished) return;
        bcFinished = true;
        bcHandler.removeCallbacksAndMessages(null);
        Intent data = new Intent();
        data.putExtra("hasil", ok ? "ok" : "gagal");
        if (alasan != null) data.putExtra("alasan", alasan);
        setResult(RESULT_OK, data);
        finish();
    }

    /** Buka hasil evaluateJavascript (string JSON-quoted) jadi teks biasa. */
    private static String bcUnquote(String v) {
        if (v == null) return "";
        v = v.trim();
        if (v.length() >= 2 && v.charAt(0) == '"' && v.charAt(v.length() - 1) == '"') {
            try {
                Object o = new JSONTokener(v).nextValue();
                return o == null ? "" : o.toString();
            } catch (Exception e) {
                return v.substring(1, v.length() - 1);
            }
        }
        return v;
    }
}
