package com.byeoltokki.block;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends Activity {
    private WebView web;
    private RewardedAd rewarded;
    private volatile boolean adReady;
    private boolean adLoading;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0F1330"));
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0F1330"));
        root.addView(web);
        setContentView(root);
        // 상태 표시줄과 내비게이션 바에 게임이 가리지 않게 한다
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            // 앱 안에서는 게임 화면만 연다
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");
        web.loadUrl("file:///android_asset/index.html");

        // 전체 이용가 광고만 받는다
        MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G).build());
        MobileAds.initialize(this, status -> {});
        loadAd();
    }

    private void loadAd() {
        if (adLoading || rewarded != null) return;
        adLoading = true;
        RewardedAd.load(this, getString(R.string.admob_rewarded_id), new AdRequest.Builder().build(),
                new RewardedAdLoadCallback() {
                    @Override public void onAdLoaded(RewardedAd ad) { rewarded = ad; adReady = true; adLoading = false; }
                    @Override public void onAdFailedToLoad(LoadAdError error) { adLoading = false; }
                });
    }

    // 끝까지 본 경우에만 게임에 보상을 알려 준다
    private void showAd(String kind) {
        if (rewarded == null) return;
        RewardedAd ad = rewarded;
        rewarded = null;
        adReady = false;
        final boolean[] earned = {false};
        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override public void onAdDismissedFullScreenContent() {
                if (earned[0]) web.evaluateJavascript("window.adReward('" + kind + "')", null);
                loadAd();
            }
            @Override public void onAdFailedToShowFullScreenContent(AdError error) { loadAd(); }
        });
        ad.show(this, reward -> earned[0] = true);
    }

    // 웹뷰에서 안 되는 공유와 복사를 앱이 대신 한다
    private class Bridge {
        @JavascriptInterface
        public boolean adReady() { return adReady; }

        @JavascriptInterface
        public void showAd(String kind) {
            // 정해진 두 가지 보상만 받는다
            if ("try".equals(kind) || "turns".equals(kind)) runOnUiThread(() -> MainActivity.this.showAd(kind));
        }

        @JavascriptInterface
        public void openPrivacy() {
            // 정해진 주소만 브라우저로 연다
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse("https://oneul-starblock.netlify.app/privacy.html"));
            runOnUiThread(() -> {
                try { startActivity(view); } catch (android.content.ActivityNotFoundException ignored) {}
            });
        }

        @JavascriptInterface
        public void shareText(String text) {
            Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text);
            runOnUiThread(() -> startActivity(Intent.createChooser(send, null)));
        }

        @JavascriptInterface
        public void shareImage(String base64, String text) {
            try (FileOutputStream out = new FileOutputStream(new File(getCacheDir(), CardProvider.NAME))) {
                out.write(Base64.decode(base64, Base64.DEFAULT));
            } catch (java.io.IOException e) {
                return;
            }
            Uri uri = Uri.parse("content://com.byeoltokki.block.card/" + CardProvider.NAME);
            Intent send = new Intent(Intent.ACTION_SEND).setType("image/png")
                    .putExtra(Intent.EXTRA_STREAM, uri).putExtra(Intent.EXTRA_TEXT, text)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri(null, uri));
            runOnUiThread(() -> startActivity(Intent.createChooser(send, null)));
        }

        @JavascriptInterface
        public void copy(String text) {
            runOnUiThread(() -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                    .setPrimaryClip(ClipData.newPlainText("별토끼 블록", text)));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // pauseTimers()는 광고 화면까지 멈추므로 쓰지 않는다. 소리만 멈춘다
        web.evaluateJavascript("window.appPause && window.appPause()", null);
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        web.evaluateJavascript("window.appResume && window.appResume()", null);
        loadAd();
    }

    // 뒤로 가기: 게임 중이면 첫 화면으로, 첫 화면이면 앱을 닫는다
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.appBack && window.appBack()", handled -> {
            if (!"true".equals(handled)) finish();
        });
    }
}
