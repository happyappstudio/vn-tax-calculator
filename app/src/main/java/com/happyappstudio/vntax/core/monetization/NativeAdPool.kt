package com.happyappstudio.vntax.core.monetization

import android.app.Activity
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.happyappstudio.vntax.BuildConfig

/** Tải sẵn một quảng cáo native dùng chung cho mọi màn hình. Chỉ gọi từ luồng chính. */
object NativeAdPool {

    private const val TAG = "NativeAdPool"

    /** Quảng cáo native hết hạn sau 1 giờ. */
    private const val MAX_AGE = 55 * 60_000L

    private val backoff = AdBackoff()
    private var ready: NativeAd? = null
    private var loadedAt = 0L
    private var isLoading = false

    fun take(activity: Activity): NativeAd? {

        if (SystemClock.elapsedRealtime() - loadedAt > MAX_AGE) {
            ready?.destroy()
            ready = null
        }

        val ad = ready
        ready = null
        preload(activity)
        return ad
    }

    fun preload(activity: Activity) {

        val now = SystemClock.elapsedRealtime()

        if (!AdsManager.isReady || ready != null || isLoading ||
            PremiumState.isPremium.value || !backoff.canRequest(now)
        ) return

        isLoading = true

        AdLoader.Builder(activity, BuildConfig.ADMOB_NATIVE_ID)
            .forNativeAd {
                isLoading = false
                backoff.onLoaded()
                loadedAt = SystemClock.elapsedRealtime()
                ready = it
                Log.d(TAG, "Native loaded")
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    backoff.onFailed(SystemClock.elapsedRealtime())
                    Log.w(TAG, "Native failed: ${error.code} ${error.message}")
                }
            })
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()
            .loadAd(AdRequest.Builder().build())
    }
}
