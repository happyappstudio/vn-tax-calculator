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

/** Tải sẵn quảng cáo native dùng chung cho mọi màn hình. Chỉ gọi từ luồng chính. */
object NativeAdPool {

    private const val TAG = "NativeAdPool"

    /** Quảng cáo native hết hạn sau 1 giờ. */
    private const val MAX_AGE = 55 * 60_000L

    private val backoff = AdBackoff()
    private val shelf = AdShelf<NativeAd>(MAX_AGE) { it.destroy() }
    private var isLoading = false

    fun take(activity: Activity): AdShelf.Entry<NativeAd>? {
        val entry = shelf.take(SystemClock.elapsedRealtime())
        preload(activity)
        return entry
    }

    /** Màn hình đã đóng: chỉ giữ lại quảng cáo mà người dùng chưa nhìn thấy. */
    fun giveBack(entry: AdShelf.Entry<NativeAd>) {
        if (PremiumState.isPremium.value) entry.ad.destroy()
        else shelf.giveBack(entry, SystemClock.elapsedRealtime())
    }

    fun preload(activity: Activity) {

        val now = SystemClock.elapsedRealtime()

        if (!AdsManager.isReady || shelf.hasFresh || isLoading ||
            PremiumState.isPremium.value || !backoff.canRequest(now)
        ) return

        isLoading = true
        var entry: AdShelf.Entry<NativeAd>? = null

        AdLoader.Builder(activity, BuildConfig.ADMOB_NATIVE_ID)
            .forNativeAd {
                isLoading = false
                backoff.onLoaded()
                entry = shelf.put(it, SystemClock.elapsedRealtime())
                Log.d(TAG, "Native loaded")
            }
            .withAdListener(object : AdListener() {
                override fun onAdImpression() {
                    entry?.isSeen = true
                    Log.d(TAG, "Native impression")
                }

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
