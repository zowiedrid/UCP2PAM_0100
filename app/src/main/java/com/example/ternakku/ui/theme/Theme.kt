package com.example.ternakku.ui.theme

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
    primary = HijauMuda,
    onPrimary = HijauTua,
    primaryContainer = HijauTua,
    onPrimaryContainer = HijauMuda,
    secondary = OranyeMuda,
    onSecondary = Color(0xFF4A2500),
    error = MerahErrorMuda,
    onError = MerahError
)

private val LightColorScheme = lightColorScheme(
    primary = HijauUtama,
    onPrimary = Color.White,
    primaryContainer = HijauMuda,
    onPrimaryContainer = HijauTua,
    secondary = OranyeAksen,
    onSecondary = Color.White,
    secondaryContainer = OranyeMuda,
    onSecondaryContainer = Color(0xFF6B2D00),
    background = BackgroundKrem,
    onBackground = TeksGelap,
    surface = PutihCard,
    onSurface = TeksGelap,
    surfaceVariant = Color(0xFFEDF2EC),
    onSurfaceVariant = TeksAbu,
    error = MerahError,
    onError = Color.White,
    errorContainer = MerahErrorMuda,
    onErrorContainer = MerahError
)

@Composable
fun TernakKuTheme(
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
