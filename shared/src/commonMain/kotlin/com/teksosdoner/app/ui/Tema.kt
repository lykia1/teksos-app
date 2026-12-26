package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.background
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/*
 * Renk belirteçleri. Telefonda açık (krem) tema; bilgisayarda "gece grafit + kor turuncu" koyu tema.
 * Tüm ekranlar bu adları kullandığı için tema tek yerden değişir.
 */
private val pc: Boolean get() = !os.telefon

val Turuncu: Color get() = if (pc) Color(0xFFFF7A1A) else Color(0xFFE8590C)
val TuruncuAcik: Color get() = if (pc) Color(0xFF3A2112) else Color(0xFFFFF4EC)
val TuruncuKoyu: Color get() = if (pc) Color(0xFFFFB27A) else Color(0xFF9A3412)
val Koyu: Color get() = if (pc) Color(0xFF2A1C14) else Color(0xFF14110F)
val Koyu2: Color get() = if (pc) Color(0xFF221F1C) else Color(0xFF292524)
val Zemin: Color get() = if (pc) Color(0xFF0C0E12) else Color(0xFFF6F3EE)
/** Kart / panel yüzeyi */
val Yuzey: Color get() = if (pc) Color(0xFF15181E) else Color.White
/** Yüzey içindeki hafif dolgu (satır, çip, segment zemini) */
val Yuzey2: Color get() = if (pc) Color(0xFF1D2128) else Color(0xFFF5F5F4)
val Cizgi: Color get() = if (pc) Color(0xFF272B33) else Color(0xFFE7E1D8)
val Soluk: Color get() = if (pc) Color(0xFF8B93A1) else Color(0xFF78716C)
val Murekkep: Color get() = if (pc) Color(0xFFF2F4F7) else Color(0xFF1C1917)
val Yesil: Color get() = if (pc) Color(0xFF22C55E) else Color(0xFF15803D)
val YesilAcik: Color get() = if (pc) Color(0xFF0E2A1B) else Color(0xFFDCFCE7)
val Kirmizi: Color get() = if (pc) Color(0xFFF87171) else Color(0xFFDC2626)
val KirmiziAcik: Color get() = if (pc) Color(0xFF3A1518) else Color(0xFFFEE2E2)
val Sari: Color get() = if (pc) Color(0xFFFBBF24) else Color(0xFFB45309)
val SariAcik: Color get() = if (pc) Color(0xFF33270D) else Color(0xFFFEF3C7)
val Mavi: Color get() = if (pc) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
val MaviAcik: Color get() = if (pc) Color(0xFF13233F) else Color(0xFFDBEAFE)

/** Bilgisayar arka planı: koyu grafit üzerinde yumuşak turuncu ve lacivert ışık halkaları. */
fun Modifier.masaustuZemin(): Modifier = this.background(Color(0xFF0B0D11)).drawBehind {
    drawRect(Brush.radialGradient(listOf(Color(0x33FF7A1A), Color.Transparent), center = Offset(size.width * 0.08f, 0f), radius = size.maxDimension * 0.55f))
    drawRect(Brush.radialGradient(listOf(Color(0x22406BFF), Color.Transparent), center = Offset(size.width, size.height), radius = size.maxDimension * 0.6f))
    drawRect(Brush.radialGradient(listOf(Color(0x14FFB27A), Color.Transparent), center = Offset(size.width * 0.75f, size.height * 0.15f), radius = size.maxDimension * 0.35f))
}

@Composable
fun TeksosTema(content: @Composable () -> Unit) {
    val renkler = if (pc) darkColorScheme(
        primary = Turuncu, onPrimary = Color.White,
        primaryContainer = TuruncuAcik, onPrimaryContainer = TuruncuKoyu,
        secondary = Color(0xFFFFB27A), onSecondary = Color(0xFF1A0E06),
        secondaryContainer = TuruncuAcik, onSecondaryContainer = TuruncuKoyu,
        background = Zemin, onBackground = Murekkep,
        surface = Yuzey, onSurface = Murekkep,
        surfaceVariant = Yuzey2, onSurfaceVariant = Soluk,
        surfaceContainer = Yuzey, surfaceContainerHigh = Color(0xFF1B1E25), surfaceContainerHighest = Color(0xFF22262E),
        surfaceContainerLow = Yuzey, surfaceContainerLowest = Zemin,
        outline = Color(0xFF353A44), outlineVariant = Cizgi,
        error = Kirmizi, inverseSurface = Murekkep, inverseOnSurface = Zemin,
    ) else lightColorScheme(
        primary = Turuncu,
        onPrimary = Color.White,
        primaryContainer = TuruncuAcik,
        onPrimaryContainer = Color(0xFF9A3412),
        secondary = Koyu,
        onSecondary = Color.White,
        secondaryContainer = TuruncuAcik,
        onSecondaryContainer = Color(0xFF9A3412),
        background = Zemin,
        onBackground = Murekkep,
        surface = Color.White,
        onSurface = Murekkep,
        surfaceVariant = Color(0xFFF5F5F4),
        onSurfaceVariant = Soluk,
        surfaceContainer = Color.White,
        surfaceContainerHigh = Color.White,
        surfaceContainerLow = Color.White,
        outline = Cizgi,
        outlineVariant = Cizgi,
        error = Kirmizi,
    )
    MaterialTheme(
        colorScheme = renkler,
        typography = os.yaziTipi?.let { yt -> Typography().yaziTipiyle(yt) } ?: Typography(),
    ) {
        CompositionLocalProvider(LocalContentColor provides Murekkep, content = content)
    }
}

private fun Typography.yaziTipiyle(f: FontFamily) = copy(
    displayLarge = displayLarge.copy(fontFamily = f), displayMedium = displayMedium.copy(fontFamily = f), displaySmall = displaySmall.copy(fontFamily = f),
    headlineLarge = headlineLarge.copy(fontFamily = f), headlineMedium = headlineMedium.copy(fontFamily = f), headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f), titleMedium = titleMedium.copy(fontFamily = f), titleSmall = titleSmall.copy(fontFamily = f),
    bodyLarge = bodyLarge.copy(fontFamily = f), bodyMedium = bodyMedium.copy(fontFamily = f), bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f), labelMedium = labelMedium.copy(fontFamily = f), labelSmall = labelSmall.copy(fontFamily = f),
)
