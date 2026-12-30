package com.happyappstudio.vntax.core.monetization

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.happyappstudio.vntax.R

@Composable
fun NativeAdSmall() {

    rememberNativeAd()?.let { ad ->

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(vertical = 8.dp),

            factory = { ctx ->

                val adView = NativeAdView(ctx)

                val root = LinearLayout(ctx).apply {

                    orientation = LinearLayout.HORIZONTAL
                    setPadding(24,16,24,16)
                    gravity = Gravity.CENTER_VERTICAL

                    background = GradientDrawable().apply {
                        setColor(ContextCompat.getColor(ctx, android.R.color.white))
                        setStroke(2, android.graphics.Color.LTGRAY)
                        cornerRadius = 16f
                    }
                }

                adView.addView(root)

                populateNativeSmall(ctx, adView, root, ad)

                adView
            }
        )
    }
}

fun populateNativeSmall(
    context: Context,
    adView: NativeAdView,
    root: LinearLayout,
    ad: NativeAd
) {

    root.removeAllViews()

    val icon = ImageView(context).apply {

        setImageDrawable(ad.icon?.drawable)

        layoutParams = LinearLayout.LayoutParams(96,96)
    }

    val textContainer = LinearLayout(context).apply {

        orientation = LinearLayout.VERTICAL

        layoutParams = LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        )

        setPadding(24,0,24,0)
    }

    val adLabel = TextView(context).apply {

        text = "Quảng cáo"

        textSize = 10f

        setTypeface(null, Typeface.BOLD)

        setTextColor(Color.GRAY)
    }

    val headline = TextView(context).apply {

        text = ad.headline

        textSize = 14f

        setTypeface(null, Typeface.BOLD)
    }

    val body = TextView(context).apply {

        text = ad.body

        textSize = 12f

        maxLines = 2
    }

    val cta = Button(context).apply {

        text = ad.callToAction ?: "Xem thêm"
    }

    textContainer.addView(adLabel)
    textContainer.addView(headline)
    textContainer.addView(body)

    root.addView(icon)
    root.addView(textContainer)
    root.addView(cta)

    adView.iconView = icon
    adView.headlineView = headline
    adView.bodyView = body
    adView.callToActionView = cta

    adView.setNativeAd(ad)
}