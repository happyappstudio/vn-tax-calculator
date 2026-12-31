package com.happyappstudio.vntax.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp

/** Cỡ chữ dùng chung. Không dùng chữ nhỏ hơn [Hint] cho nội dung cần đọc. */
object TextSize {
    val Hint = 15.sp
    val HintLine = 21.sp
    val Body = 16.sp
    val CardTitle = 19.sp
    val Title = 21.sp
}

internal val AppTypography = Typography().run {
    copy(
        bodyLarge = bodyLarge.copy(letterSpacing = 0.sp),
        bodyMedium = bodyMedium.copy(
            fontSize = TextSize.Body, lineHeight = 24.sp, letterSpacing = 0.sp
        ),
        labelLarge = labelLarge.copy(fontSize = TextSize.Body, letterSpacing = 0.sp)
    )
}
