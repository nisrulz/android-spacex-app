package com.nisrulz.example.spacexapi.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.res.colorResource
import com.nisrulz.example.spacexapi.presentation.R

@Composable
fun SpacexAPITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val background = colorResource(
        if (darkTheme) R.color.app_background_dark else R.color.app_background_light
    )
    val colorScheme = remember(darkTheme, background) {
        val palette = if (darkTheme) DarkVioletPalette else LightVioletPalette
        palette.copy(background = background, surface = background)
    }

    CompositionLocalProvider(LocalDimens provides Dimens()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
