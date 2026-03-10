package com.happyappstudio.vntax.core.monetization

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
            //"ca-app-pub-3940256099942544/2247696110"//Test unit
            "ca-app-pub-8782602656272694/2234768014"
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