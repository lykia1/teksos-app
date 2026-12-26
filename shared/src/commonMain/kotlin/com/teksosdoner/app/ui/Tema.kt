package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.background
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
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

// Bilgisayar: "kurumsal aydınlık" (gri zemin, beyaz paneller, lacivert-gri yazı, tek vurgu turuncu)
val Turuncu: Color get() = if (pc) Color(0xFFEA580C) else Color(0xFFE8590C)
val TuruncuAcik: Color get() = if (pc) Color(0xFFFFF7ED) else Color(0xFFFFF4EC)
val TuruncuKoyu: Color get() = Color(0xFF9A3412)
val Koyu: Color get() = if (pc) Color(0xFF111827) else Color(0xFF14110F)
val Koyu2: Color get() = if (pc) Color(0xFF1F2937) else Color(0xFF292524)
val Zemin: Color get() = if (pc) Color(0xFFF3F4F6) else Color(0xFFF6F3EE)
/** Kart / panel yüzeyi */
val Yuzey: Color get() = Color.White
/** Yüzey içindeki hafif dolgu (satır, çip, segment zemini) */
val Yuzey2: Color get() = if (pc) Color(0xFFF3F4F6) else Color(0xFFF5F5F4)
val Cizgi: Color get() = if (pc) Color(0xFFE5E7EB) else Color(0xFFE7E1D8)
val Soluk: Color get() = if (pc) Color(0xFF6B7280) else Color(0xFF78716C)
val Murekkep: Color get() = if (pc) Color(0xFF111827) else Color(0xFF1C1917)
val Yesil: Color get() = if (pc) Color(0xFF16A34A) else Color(0xFF15803D)
val YesilAcik: Color get() = if (pc) Color(0xFFDCFCE7) else Color(0xFFDCFCE7)
val Kirmizi: Color get() = Color(0xFFDC2626)
val KirmiziAcik: Color get() = Color(0xFFFEE2E2)
val Sari: Color get() = Color(0xFFB45309)
val SariAcik: Color get() = Color(0xFFFEF3C7)
val Mavi: Color get() = if (pc) Color(0xFF2563EB) else Color(0xFF1D4ED8)
val MaviAcik: Color get() = Color(0xFFDBEAFE)

/** Bilgisayar arka planı: koyu grafit üzerinde yumuşak turuncu ve lacivert ışık halkaları. */
fun Modifier.masaustuZemin(): Modifier = this.background(Zemin)

@Composable
fun TeksosTema(content: @Composable () -> Unit) {
    val renkler = if (pc) lightColorScheme(
        primary = Turuncu, onPrimary = Color.White, primaryContainer = TuruncuAcik, onPrimaryContainer = TuruncuKoyu,
        secondary = Koyu, onSecondary = Color.White, secondaryContainer = TuruncuAcik, onSecondaryContainer = TuruncuKoyu,
        background = Zemin, onBackground = Murekkep, surface = Color.White, onSurface = Murekkep,
        surfaceVariant = Yuzey2, onSurfaceVariant = Soluk, surfaceContainer = Color.White, surfaceContainerHigh = Color.White,
        surfaceContainerHighest = Color(0xFFF9FAFB), surfaceContainerLow = Color.White, surfaceContainerLowest = Color.White,
        outline = Color(0xFFD1D5DB), outlineVariant = Cizgi, error = Kirmizi,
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
