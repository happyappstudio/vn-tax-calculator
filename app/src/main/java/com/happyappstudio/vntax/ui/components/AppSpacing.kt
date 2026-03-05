package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object AppSpacing {
    val XS = 4.dp
    val S = 8.dp
    val M = 16.dp
    val L = 24.dp
    val XL = 32.dp
}

@Composable
fun SpacerH(size: Dp) = Spacer(Modifier.height(size))

@Composable
fun SpacerW(size: Dp) = Spacer(Modifier.width(size))