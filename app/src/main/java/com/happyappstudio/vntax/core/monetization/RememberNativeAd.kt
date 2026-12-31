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

    var entry by remember { mutableStateOf<AdShelf.Entry<NativeAd>?>(null) }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // NativeAdPool tự giãn thời gian giữa các lần gọi AdMob.
            while (entry == null) {
                entry = NativeAdPool.take(activity)
                if (entry == null) delay(1_000)
            }
        }
    }

    DisposableEffect(entry) {
        val shown = entry
        onDispose { shown?.let(NativeAdPool::giveBack) }
    }

    return entry?.ad
}
