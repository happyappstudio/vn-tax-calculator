package com.happyappstudio.vntax.core.monetization

import android.os.SystemClock
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.happyappstudio.vntax.BuildConfig
import kotlinx.coroutines.delay

private const val TAG = "BannerAd"

/** Banner cố định ở đáy, dùng chung cho cả app nên chuyển màn hình không gọi lại quảng cáo. */
class BannerAdState internal constructor(
    internal val adView: AdView?,
    private val loaded: State<Boolean>
) {
    val isLoaded: Boolean get() = adView != null && loaded.value
}

@Composable
fun rememberBannerAdState(): BannerAdState {

    val activity = LocalActivity.current
    val isPremium by PremiumState.isPremium.collectAsState()
    val width = LocalConfiguration.current.screenWidthDp
    val enabled = AdsManager.isReady && !isPremium && BuildConfig.ADMOB_BANNER_ID.isNotEmpty()

    val loaded = remember(width, enabled) { mutableStateOf(false) }
    val backoff = remember { AdBackoff() }
    var isLoading by remember(width, enabled) { mutableStateOf(false) }

    val adView = remember(activity, width, enabled) {
        if (activity == null || !enabled) null
        else AdView(activity).apply {
            adUnitId = BuildConfig.ADMOB_BANNER_ID
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, width))
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    Log.d(TAG, "Banner loaded")
                    isLoading = false
                    backoff.onLoaded()
                    loaded.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    backoff.onFailed(SystemClock.elapsedRealtime())
                    Log.w(TAG, "Banner failed: ${error.code} ${error.message}")
                }
            }
        }
    }

    // Thử lại cho tới khi có banner đầu tiên; sau đó AdMob tự làm mới theo cài đặt.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(adView, lifecycleOwner) {
        if (adView == null) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (!loaded.value) {
                if (!isLoading && backoff.canRequest(SystemClock.elapsedRealtime())) {
                    isLoading = true
                    adView.loadAd(AdRequest.Builder().build())
                }
                delay(1_000)
            }
        }
    }

    DisposableEffect(adView) {
        onDispose { adView?.destroy() }
    }

    LifecycleResumeEffect(adView) {
        adView?.resume()
        onPauseOrDispose { adView?.pause() }
    }

    return remember(adView, loaded) { BannerAdState(adView, loaded) }
}

@Composable
fun BannerAd(state: BannerAdState) {

    val adView = state.adView ?: return
    val height = adView.adSize?.height ?: return

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .height(height.dp),
        factory = {
            (adView.parent as? ViewGroup)?.removeView(adView)
            adView
        }
    )
}
