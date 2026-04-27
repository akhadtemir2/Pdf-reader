package com.sagyndyk.pdfreader.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF6557FF),
    onPrimary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFFE4E0FF),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF20105E),
    secondary = androidx.compose.ui.graphics.Color(0xFF7C5CFA),
    onSecondary = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFFECE7FF),
    background = androidx.compose.ui.graphics.Color(0xFFF6F7FB),
    onBackground = androidx.compose.ui.graphics.Color(0xFF11131A),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF),
    onSurface = androidx.compose.ui.graphics.Color(0xFF11131A),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEEF1F7),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF5D6472),
    outline = androidx.compose.ui.graphics.Color(0xFFD7DBE6),
)

private val DarkColors = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFFC5BCFF),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF2A1C73),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF3B2D8E),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFE8E2FF),
    secondary = androidx.compose.ui.graphics.Color(0xFFD6CFFF),
    onSecondary = androidx.compose.ui.graphics.Color(0xFF2F215D),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFF433572),
    background = androidx.compose.ui.graphics.Color(0xFF0A0C12),
    onBackground = androidx.compose.ui.graphics.Color(0xFFF4F2FF),
    surface = androidx.compose.ui.graphics.Color(0xFF11131B),
    onSurface = androidx.compose.ui.graphics.Color(0xFFF4F2FF),
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFF1A1E2A),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFBAC1D3),
    outline = androidx.compose.ui.graphics.Color(0xFF31374A),
)

@Composable
fun PdfReaderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) {
        DarkColors
    } else {
        LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        content = content,
    )
}
