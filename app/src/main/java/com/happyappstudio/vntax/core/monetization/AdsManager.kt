package com.happyappstudio.vntax.core.monetization

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdsManager {

    private var interstitialAd: InterstitialAd? = null

    private var calculateCount = 0

    private const val SHOW_AFTER = 7

    fun init(context: Context) {

        MobileAds.initialize(context)

    }

    fun loadInterstitial(context: Context) {

        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            context,
            //"ca-app-pub-3940256099942544/1033173712", //Test unit
            "ca-app-pub-8782602656272694/2762361569",
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {

                    interstitialAd = ad

                }

                override fun onAdFailedToLoad(p0: LoadAdError) {

                    interstitialAd = null

                }

            }
        )

    }

    fun onCalculateClicked(activity: Activity) {

        calculateCount++

        if (calculateCount >= SHOW_AFTER) {

            calculateCount = 0

            showInterstitial(activity)

        }

    }

    private fun showInterstitial(activity: Activity) {

        if (PremiumState.isPremium.value) return

        interstitialAd?.show(activity)

        interstitialAd = null

        loadInterstitial(activity)

    }

}