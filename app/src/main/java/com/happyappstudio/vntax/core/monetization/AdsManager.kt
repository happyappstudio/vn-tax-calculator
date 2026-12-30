package com.happyappstudio.vntax.core.monetization

import android.app.Activity
import android.os.SystemClock
import android.util.Log
import android.webkit.WebView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.happyappstudio.vntax.BuildConfig

/** Khởi tạo SDK và quản lý quảng cáo toàn màn hình. Chỉ gọi từ luồng chính. */
object AdsManager {

    private const val TAG = "AdsManager"

    /** Khoảng cách tối thiểu giữa hai lần hiện quảng cáo toàn màn hình. */
    private const val MIN_INTERVAL = 2 * 60_000L

    /** Quảng cáo toàn màn hình hết hạn sau 1 giờ. */
    private const val MAX_AGE = 55 * 60_000L

    private val backoff = AdBackoff()
    private val pacer = InterstitialPacer(MIN_INTERVAL)

    private var interstitialAd: InterstitialAd? = null
    private var loadedAt = 0L
    private var isLoading = false
    private var isInitializing = false

    /** Chỉ gọi quảng cáo khi các mạng trung gian đã sẵn sàng. */
    var isReady by mutableStateOf(false)
        private set

    fun init(activity: Activity) {

        if (isReady) {
            preload(activity)
            return
        }
        if (isInitializing) return

        // SDK quảng cáo làm văng app nếu máy không có WebView (bị tắt hoặc đang cập nhật).
        if (WebView.getCurrentWebViewPackage() == null) {
            Log.w(TAG, "No WebView, ads disabled")
            return
        }

        isInitializing = true

        MobileAds.initialize(activity) {
            activity.runOnUiThread {
                Log.d(TAG, "MobileAds initialized")
                isReady = true
                preload(activity)
            }
        }
    }

    /** Tải trước quảng cáo còn thiếu; an toàn khi gọi nhiều lần. */
    fun preload(activity: Activity) {
        loadInterstitial(activity)
        NativeAdPool.preload(activity)
    }

    /** Người dùng vừa tính xong hoặc lưu xong một kết quả. */
    fun onTaskFinished() = pacer.onTaskFinished()

    /**
     * Người dùng quay về trang chủ: điểm nghỉ tự nhiên để hiện quảng cáo toàn màn hình.
     * Không hiện ngay khi bấm "Tính thuế" vì sẽ che mất kết quả.
     */
    fun onReturnHome(activity: Activity) {

        val now = SystemClock.elapsedRealtime()

        if (PremiumState.isPremium.value || !pacer.shouldShow(now)) return

        val ad = interstitialAd?.takeIf { now - loadedAt <= MAX_AGE }

        if (ad == null) {
            interstitialAd = null
            loadInterstitial(activity)
            return
        }

        ad.show(activity)
    }

    private fun loadInterstitial(activity: Activity) {

        if (!isReady || interstitialAd != null || isLoading ||
            PremiumState.isPremium.value ||
            !backoff.canRequest(SystemClock.elapsedRealtime())
        ) return

        isLoading = true

        InterstitialAd.load(
            activity,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial loaded")
                    isLoading = false
                    backoff.onLoaded()
                    loadedAt = SystemClock.elapsedRealtime()
                    interstitialAd = ad
                    ad.fullScreenContentCallback = callback(activity)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Interstitial failed: ${error.code} ${error.message}")
                    isLoading = false
                    backoff.onFailed(SystemClock.elapsedRealtime())
                }
            }
        )
    }

    private fun callback(activity: Activity) = object : FullScreenContentCallback() {

        override fun onAdShowedFullScreenContent() {
            Log.d(TAG, "Interstitial showed")
            pacer.onShown(SystemClock.elapsedRealtime())
        }

        override fun onAdDismissedFullScreenContent() {
            interstitialAd = null
            loadInterstitial(activity)
        }

        override fun onAdFailedToShowFullScreenContent(error: AdError) {
            Log.w(TAG, "Interstitial failed to show: ${error.message}")
            interstitialAd = null
            loadInterstitial(activity)
        }
    }
}
