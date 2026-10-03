package com.example.ecofood.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = EcoVerdeClaro,
    secondary = EcoVerde,
    tertiary = EcoVerdeClaro
)

private val LightColorScheme = lightColorScheme(
    primary = EcoVerde,
    onPrimary = Color.White,
    primaryContainer = EcoVerdeContenedor,
    onPrimaryContainer = EcoVerdeOscuro,

    secondary = EcoVerdeClaro,
    onSecondary = Color.White,

    background = EcoFondo,
    onBackground = Color(0xFF1A1C19),
    surface = EcoSuperficie,
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = EcoSuperficieVariante,
    onSurfaceVariant = Color(0xFF5C6B5A)

)

@Composable
fun EcoFoodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}