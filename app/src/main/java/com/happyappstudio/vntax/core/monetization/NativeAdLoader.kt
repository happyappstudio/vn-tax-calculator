package com.happyappstudio.vntax.core.monetization

import com.happyappstudio.vntax.BuildConfig
import android.content.Context
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.NativeAd

object NativeAdLoader {

    fun load(
        context: Context,
        onAdLoaded: (NativeAd) -> Unit
    ) {

        val loader = AdLoader.Builder(
            context,
            BuildConfig.ADMOB_NATIVE_ID
        )
            .forNativeAd {
                onAdLoaded(it)
            }
            .build()

        loader.loadAd(
            AdRequest.Builder().build()
        )
    }
}