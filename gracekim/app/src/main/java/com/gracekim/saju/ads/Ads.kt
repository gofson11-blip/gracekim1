package com.gracekim.saju.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.gracekim.saju.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object Ads {
    @Volatile
    private var initialized = false

    /** 앱 시작 시 한 번 호출. 메인 스레드를 막지 않도록 백그라운드에서 초기화합니다. */
    fun initialize(context: Context) {
        if (initialized) return
        initialized = true
        val appContext = context.applicationContext
        Thread {
            MobileAds.initialize(appContext) {
                // 초기화가 끝나면 보상형 광고를 미리 불러 둡니다.
                RewardedAds.load(appContext)
            }
        }.start()
    }
}

/** 화면 하단에 붙는 적응형 배너 광고 */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    val widthDp = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        factory = { ctx ->
            AdView(ctx).apply {
                adUnitId = BuildConfig.ADMOB_BANNER_ID
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, widthDp))
                loadAd(AdRequest.Builder().build())
            }
        },
        onRelease = { it.destroy() },
    )
}

/**
 * 보상형 광고 (앱 전체에서 하나를 공유).
 * 앱 시작 때 미리 불러 두고, 한 번 보여 준 뒤에는 바로 다음 광고를 불러 둡니다.
 */
object RewardedAds {
    private const val WAIT_MS = 5_000L

    private val main = Handler(Looper.getMainLooper())
    private var appContext: Context? = null
    private var ad: RewardedAd? = null
    private var loading = false

    /** 광고를 기다리는 중인 요청 (광고가 늦게 오면 이 요청에 보여 줍니다) */
    private var waiting: Pair<Activity, () -> Unit>? = null
    private val giveUp = Runnable {
        val w = waiting ?: return@Runnable
        waiting = null
        w.second()
    }

    fun load(context: Context) {
        main.post {
            appContext = context.applicationContext
            if (ad != null || loading) return@post
            loading = true
            RewardedAd.load(
                context.applicationContext,
                BuildConfig.ADMOB_REWARDED_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(loaded: RewardedAd) {
                        ad = loaded
                        loading = false
                        val w = waiting
                        if (w != null) {
                            waiting = null
                            main.removeCallbacks(giveUp)
                            show(w.first, w.second)
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        ad = null
                        loading = false
                        val w = waiting
                        if (w != null) {
                            waiting = null
                            main.removeCallbacks(giveUp)
                            w.second()
                        }
                    }
                },
            )
        }
    }

    /**
     * 광고를 보여 줍니다. 아직 불러오는 중이면 최대 5초 기다립니다.
     * 광고를 받을 수 없으면(인터넷 없음 등) 사용자가 막히지 않도록 바로 보상을 줍니다.
     */
    fun show(activity: Activity, onReward: () -> Unit) {
        val current = ad
        if (current == null) {
            if (waiting != null) return // 이미 기다리는 중 (버튼 연타)
            waiting = activity to onReward
            Toast.makeText(activity, if (com.gracekim.saju.core.I18n.isEn) "Loading the ad…" else "광고를 불러오는 중이에요…", Toast.LENGTH_SHORT).show()
            main.postDelayed(giveUp, WAIT_MS)
            load(activity)
            return
        }
        ad = null
        var rewarded = false
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                load(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                if (!rewarded) {
                    rewarded = true
                    onReward()
                }
                load(activity)
            }
        }
        current.show(activity) {
            if (!rewarded) {
                rewarded = true
                onReward()
            }
        }
    }
}

/** 화면에서 쓰는 보상형 광고 손잡이: 끝까지 보면 [show] 의 onReward 가 호출됩니다. */
class RewardedAdController(private val context: Context) {
    fun load() = RewardedAds.load(context)

    fun show(onReward: () -> Unit) {
        val activity = context.findActivity()
        if (activity == null) {
            onReward()
            return
        }
        RewardedAds.show(activity, onReward)
    }
}

@Composable
fun rememberRewardedAd(): RewardedAdController {
    val context = LocalContext.current
    val controller = remember(context) { RewardedAdController(context) }
    DisposableEffect(controller) {
        controller.load()
        onDispose { }
    }
    return controller
}

private fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
