package com.happyappstudio.vntax.core.monetization

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.widget.Button
import androidx.compose.ui.graphics.toArgb
import com.google.android.gms.ads.nativead.NativeAd
import com.happyappstudio.vntax.ui.theme.PrimaryBlue
import com.happyappstudio.vntax.ui.theme.TextPrimary
import com.happyappstudio.vntax.ui.theme.TextSecondary

internal val AD_TEXT_PRIMARY = TextPrimary.toArgb()
internal val AD_TEXT_SECONDARY = TextSecondary.toArgb()

/** Nút của quảng cáo: nền nhạt để không lẫn với nút chính của app. */
internal fun adButton(context: Context, ad: NativeAd) = Button(context).apply {
    text = ad.callToAction ?: "Xem thêm"
    textSize = 15f
    isAllCaps = false
    maxLines = 1
    stateListAnimator = null
    setTextColor(PrimaryBlue.toArgb())
    background = GradientDrawable().apply {
        setColor(PrimaryBlue.copy(alpha = 0.1f).toArgb())
        cornerRadius = dp(context, 10).toFloat()
    }
    setPadding(dp(context, 12), 0, dp(context, 12), 0)
}
