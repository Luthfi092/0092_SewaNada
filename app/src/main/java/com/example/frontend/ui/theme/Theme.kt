package com.example.frontend.ui.theme


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFFF5F5F5)       // teks utama: putih
private val InkSoft = Color(0xFFA1A1AA)   // teks sekunder: abu terang
private val Line = Color(0xFF3F3F46)      // garis/outline
private val Card = Color(0xFF1F1F1F)      // latar kartu
private val Bg = Color(0xFF121212)        // latar layar: hitam

private val Dark = darkColorScheme(
    primary = Color.White,
    onPrimary = Color(0xFF111111),
    primaryContainer = Color(0xFF2E2E2E),
    onPrimaryContainer = Ink,
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF111111),
    secondaryContainer = Color(0xFF2E2E2E),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFFD4D4D8),
    background = Bg,
    onBackground = Ink,
    surface = Bg,
    onSurface = Ink,
    surfaceVariant = Card,
    onSurfaceVariant = InkSoft,
    surfaceContainerLowest = Bg,
    surfaceContainerLow = Bg,
    surfaceContainer = Card,
    surfaceContainerHigh = Card,
    surfaceContainerHighest = Card,
    outline = Line,
    outlineVariant = Line
)

@Composable
fun SewaNadaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Dark, content = content)
}