package com.neuro.collectivuschallenge.presentation.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class Dimens(
    val paddingXS: Dp = 4.dp,
    val paddingS: Dp = 8.dp,
    val paddingM: Dp = 16.dp,
    val paddingL: Dp = 24.dp,
    val paddingXL: Dp = 48.dp,
    val radiusS: Dp = 8.dp,
    val radiusM: Dp = 16.dp,
    val radiusL: Dp = 24.dp,
    val elevation0: Dp = 0.dp,
    val elevationS: Dp = 1.dp,
    val elevationM: Dp = 2.dp,
    val spacingM: Dp = 12.dp,
)

val LocalDimens = staticCompositionLocalOf { Dimens() }
