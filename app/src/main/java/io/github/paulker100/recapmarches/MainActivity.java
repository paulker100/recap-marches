package io.github.paulker100.recapmarches;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.WindowInsets;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.webkit.WebViewAssetLoader;

/** Affiche les pages livrées dans l'appli. Seul le récap (data.json) vient d'Internet. */
public class MainActivity extends Activity {
    private static final String HOTE = WebViewAssetLoader.DEFAULT_DOMAIN;
    private static final String PAGE = "https://" + HOTE + "/assets/www/index.html";
    private static final long RAFRAICHIR_APRES_MS = 30 * 60 * 1000;

    private WebView web;
    private long quitteA;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        web = new WebView(this);
        FrameLayout cadre = new FrameLayout(this);
        cadre.setBackgroundColor(0xFF0A0A0A);
        cadre.addView(web);
        setContentView(cadre);

        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            cadre.setOnApplyWindowInsetsListener((v, i) -> {
                android.graphics.Insets b = i.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(b.left, b.top, b.right, b.bottom);
                return WindowInsets.CONSUMED;
            });
        }

        WebSettings r = web.getSettings();
        r.setJavaScriptEnabled(true);
        r.setDomStorageEnabled(true);
        r.setAllowFileAccess(false);
        r.setAllowContentAccess(false);

        WebViewAssetLoader fichiers = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest q) {
                return fichiers.shouldInterceptRequest(q.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest q) {
                Uri u = q.getUrl();
                if (HOTE.equals(u.getHost())) return false;
                if ("https".equals(u.getScheme())) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, u));
                    } catch (ActivityNotFoundException ignore) {
                        // Aucun navigateur installé : on reste dans l'appli.
                    }
                }
                return true;
            }
        });
        if (etat == null || web.restoreState(etat) == null) web.loadUrl(PAGE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        quitteA = SystemClock.elapsedRealtime();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (quitteA > 0 && SystemClock.elapsedRealtime() - quitteA > RAFRAICHIR_APRES_MS) web.reload();
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        web.saveState(etat);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
