package com.madebycommon.commonsimulator.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val FinTechColorScheme = darkColorScheme(
    primary = FinTechPrimary,
    onPrimary = FinTechOnPrimary,
    primaryContainer = FinTechPrimaryVariant,
    onPrimaryContainer = FinTechOnPrimary,
    
    secondary = FinTechSecondary,
    onSecondary = FinTechOnSecondary,
    secondaryContainer = FinTechSecondaryVariant,
    onSecondaryContainer = FinTechOnSecondary,
    
    background = FinTechBackground,
    onBackground = FinTechOnBackground,
    surface = FinTechSurface,
    onSurface = FinTechOnSurface,
    surfaceVariant = CardBackground,
    onSurfaceVariant = FinTechOnSurface,
    
    error = FinTechError,
    onError = FinTechOnError,
    
    outline = NeutralGray,
    outlineVariant = NeutralGray.copy(alpha = 0.4f)
)

@Composable
fun CommonSimulatorTheme(
    darkTheme: Boolean = true, // Force dark theme for fintech look
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FinTechColorScheme,
        typography = Typography,
        content = content
    )
}