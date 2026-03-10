package com.happyappstudio.vntax.core.monetization

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdsManager {

    private const val TAG = "AdsManager"

    private var interstitialAd: InterstitialAd? = null

    private var calculateCount = 0

    private const val SHOW_AFTER = 7

    fun init(context: Context) {

        Log.d(TAG, "Initializing MobileAds")

        MobileAds.initialize(context) {
            Log.d(TAG, "MobileAds initialized")
        }

    }

    fun loadInterstitial(context: Context) {

        Log.d(TAG, "Loading interstitial...")

        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            context,
            //"ca-app-pub-3940256099942544/1033173712", // Test unit
            "ca-app-pub-8782602656272694/2762361569",
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {

                    Log.d(TAG, "Interstitial loaded SUCCESS")

                    interstitialAd = ad

                    ad.fullScreenContentCallback =
                        object : FullScreenContentCallback() {

                            override fun onAdShowedFullScreenContent() {
                                Log.d(TAG, "Ad SHOWED")
                            }

                            override fun onAdDismissedFullScreenContent() {
                                Log.d(TAG, "Ad DISMISSED")
                                interstitialAd = null
                                loadInterstitial(context)
                            }

                            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                                Log.e(TAG, "Ad FAILED to show: ${adError.message}")
                                interstitialAd = null
                            }
                        }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {

                    Log.e(TAG, "Ad failed to load")
                    Log.e(TAG, "Code: ${error.code}")
                    Log.e(TAG, "Message: ${error.message}")
                    Log.e(TAG, "Domain: ${error.domain}")

                    interstitialAd = null
                }
            }
        )

    }

    fun onCalculateClicked(activity: Activity) {

        calculateCount++

        Log.d(TAG, "Calculate clicked count = $calculateCount")

        if (calculateCount >= SHOW_AFTER) {

            calculateCount = 0

            Log.d(TAG, "Trying to show interstitial")

            showInterstitial(activity)

        }

    }

    private fun showInterstitial(activity: Activity) {

        if (PremiumState.isPremium.value) {
            Log.d(TAG, "User is premium → no ads")
            return
        }

        if (interstitialAd == null) {

            Log.d(TAG, "Interstitial not ready")

            loadInterstitial(activity)

            return
        }

        Log.d(TAG, "Showing interstitial")

        interstitialAd?.show(activity)

    }

}