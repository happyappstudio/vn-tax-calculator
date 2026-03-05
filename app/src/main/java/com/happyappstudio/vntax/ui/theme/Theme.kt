package com.happyappstudio.vntax.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(

    primary = PrimaryBlue,
    secondary = PrimaryBlueLight,

    background = BackgroundLight,
    surface = CardSurface,

    onPrimary = Color.White,
    onSurface = TextPrimary,

    onSurfaceVariant = TextSecondary,

    outlineVariant = Divider
)

@Composable
fun VNTaxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}