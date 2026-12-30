package com.vidula.billledger.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Vidula's apps brand, "Plum & gold" (see claude/brand.md in the project): plum brand surfaces, ivory page,
 * charcoal text, gold brand marks, and jade as Bill Ledger's own accent. Red is kept for warnings only.
 */
@Immutable
data class Ledger(
    val page: Color, val panel: Color, val card: Color, val ink: Color, val mute: Color, val line: Color,
    val hero: Color, val onHero: Color, val bar: Color,
    val accent: Color, val accentStrong: Color, val gold: Color, val warn: Color,
    val up: Color, val down: Color,
) {
    // older names, kept so every screen reads the same palette
    val onInk: Color get() = onHero
    val red: Color get() = warn
}

private val LightLedger = Ledger(
    page = Color(0xFFFAF7F3), panel = Color(0xFFEFE8F0), card = Color.White, ink = Color(0xFF221C26), mute = Color(0xFF6B6170),
    line = Color(0xFFE7E1E8), hero = Color(0xFF3B1F4A), onHero = Color(0xFFFAF7F3), bar = Color(0xFF3B1F4A),
    accent = Color(0xFF3E9C8F), accentStrong = Color(0xFF2A7A6F), gold = Color(0xFFE7A93A), warn = Color(0xFFC8372D),
    up = Color(0xFFFF9C8F), down = Color(0xFF7FD1C4),
)
private val DarkLedger = Ledger(
    page = Color(0xFF1B141F), panel = Color(0xFF2A2030), card = Color(0xFF231A28), ink = Color(0xFFF3EEF5), mute = Color(0xFFB3A8B8),
    line = Color(0xFF3A2F40), hero = Color(0xFF4A2B5C), onHero = Color(0xFFFAF7F3), bar = Color(0xFFCDBFD6),
    accent = Color(0xFF5BB8AA), accentStrong = Color(0xFF2A7A6F), gold = Color(0xFFE7A93A), warn = Color(0xFFF08A7E),
    up = Color(0xFFFF9C8F), down = Color(0xFF7FD1C4),
)

val LocalLedger = staticCompositionLocalOf { LightLedger }

@Composable
fun BillLedgerTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val l = if (dark) DarkLedger else LightLedger
    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFFE5D6EE), onPrimary = Color(0xFF2A1A33), secondary = l.accent, onSecondary = Color(0xFF0E2E2A),
        secondaryContainer = Color(0xFF1F4A44), onSecondaryContainer = Color(0xFFD5F0EB),
        background = l.page, surface = l.page, surfaceVariant = l.panel, onSurface = l.ink, onBackground = l.ink, onSurfaceVariant = l.mute,
        error = l.warn, outline = l.line,
    ) else lightColorScheme(
        primary = l.hero, onPrimary = l.onHero, secondary = l.accentStrong, onSecondary = Color.White,
        secondaryContainer = Color(0xFFDDEFEB), onSecondaryContainer = Color(0xFF1F5A52),
        background = l.page, surface = l.page, surfaceVariant = l.panel, onSurface = l.ink, onBackground = l.ink, onSurfaceVariant = l.mute,
        error = l.warn, outline = l.line,
    )
    val base = Typography()
    val type = base.copy(
        headlineLarge = TextStyle(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
        headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
        titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
        labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalLedger provides l) {
        MaterialTheme(colorScheme = scheme, typography = type, content = content)
    }
}
