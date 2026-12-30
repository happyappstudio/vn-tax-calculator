package com.happyappstudio.vntax.core.monetization

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.ads.nativead.NativeAd
import kotlinx.coroutines.delay

/** Lấy một quảng cáo native, chờ nếu chưa có sẵn; null khi chưa có hoặc đã mua gói bỏ quảng cáo. */
@Composable
internal fun rememberNativeAd(): NativeAd? {

    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPremium by PremiumState.isPremium.collectAsState()

    if (isPremium || activity == null) return null

    var ad by remember { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // NativeAdPool tự giãn thời gian giữa các lần gọi AdMob.
            while (ad == null) {
                ad = NativeAdPool.take(activity)
                if (ad == null) delay(1_000)
            }
        }
    }

    DisposableEffect(ad) {
        val shown = ad
        onDispose { shown?.destroy() }
    }

    return ad
}
