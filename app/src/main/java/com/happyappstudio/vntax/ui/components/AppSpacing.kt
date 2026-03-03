package com.happyappstudio.vntax.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

object AppSpacing {
    val XS = 4.dp
    val S = 8.dp
    val M = 16.dp
    val L = 24.dp
    val XL = 32.dp
}

@Composable
fun SpacerXS() = Spacer(Modifier.height(AppSpacing.XS))

@Composable
fun SpacerS() = Spacer(Modifier.height(AppSpacing.S))

@Composable
fun SpacerM() = Spacer(Modifier.height(AppSpacing.M))

@Composable
fun SpacerL() = Spacer(Modifier.height(AppSpacing.L))

@Composable
fun SpacerXL() = Spacer(Modifier.height(AppSpacing.XL))