package com.happyappstudio.vntax.core.monetization
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.happyappstudio.vntax.R

@Composable
fun NativeAdMedium() {

    val context = LocalContext.current
    val isPremium by PremiumState.isPremium.collectAsState()

    if (isPremium) return

    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(Unit) {
        NativeAdLoader.load(context) {
            nativeAd = it
        }
    }

    DisposableEffect(nativeAd) {
        onDispose { nativeAd?.destroy() }
    }

    nativeAd?.let { ad ->

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),

            factory = { ctx ->

                val adView = NativeAdView(ctx)

                val container = LinearLayout(ctx).apply {

                    orientation = LinearLayout.VERTICAL
                    setPadding(24,24,24,24)

                    background = GradientDrawable().apply {
                        setColor(ContextCompat.getColor(ctx, android.R.color.white))
                        setStroke(2, android.graphics.Color.LTGRAY)
                        cornerRadius = 16f
                    }
                }

                adView.addView(container)

                populateNativeMedium(ctx, adView, container, ad)

                adView
            }
        )
    }
}

fun populateNativeMedium(
    context: Context,
    adView: NativeAdView,
    container: LinearLayout,
    ad: NativeAd
) {

    container.removeAllViews()

    // ROW 1
    val rowTop = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    val icon = ImageView(context).apply {
        setImageDrawable(ad.icon?.drawable)
        layoutParams = LinearLayout.LayoutParams(80,80)
    }

    val textColumn = LinearLayout(context).apply {

        orientation = LinearLayout.VERTICAL

        layoutParams = LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            1f
        )

        setPadding(16,0,16,0)
    }

    val adLabel = TextView(context).apply {
        text = "Ad"
        textSize = 10f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.GRAY)
    }

    val headline = TextView(context).apply {
        text = ad.headline
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        maxLines = 1
    }

    val cta = Button(context).apply {
        text = ad.callToAction ?: "Install"
    }

    textColumn.addView(adLabel)
    textColumn.addView(headline)

    rowTop.addView(icon)
    rowTop.addView(textColumn)
    rowTop.addView(cta)

    // BODY
    val body = TextView(context).apply {
        text = ad.body
        textSize = 13f
        maxLines = 2
        setPadding(0,8,0,8)
    }

    // MEDIA
    val media = MediaView(context).apply {

        setMediaContent(ad.mediaContent)

        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(context,160)
        )
    }

    container.addView(rowTop)
    container.addView(body)
    container.addView(media)

    adView.iconView = icon
    adView.headlineView = headline
    adView.bodyView = body
    adView.mediaView = media
    adView.callToActionView = cta

    adView.setNativeAd(ad)
}

fun dp(context: Context, value: Int): Int {
    return (value * context.resources.displayMetrics.density).toInt()
}