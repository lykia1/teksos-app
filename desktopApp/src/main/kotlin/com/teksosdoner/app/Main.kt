package com.teksosdoner.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.teksosdoner.app.ui.Uygulama

/** Teksos Döner — bilgisayar (Windows) programı. Ekranların hepsi telefondaki ortak koddan gelir. */
fun main() {
    masaustuBaslat(System.getProperty("teksos.surum") ?: "masaüstü")
    Guncelleme.baslat()
    val ikon = runCatching {
        Thread.currentThread().contextClassLoader.getResourceAsStream("ikon.png")?.use { os.resimCoz(it.readBytes()) }
    }.getOrNull()
    application {
        val durum = rememberWindowState(placement = if (Tur.acik) WindowPlacement.Floating else WindowPlacement.Maximized, size = if (Tur.acik) DpSize(1366.dp, 860.dp) else DpSize(1280.dp, 800.dp), position = WindowPosition.PlatformDefault)
        Window(
            onCloseRequest = { Guncelleme.kapanirken(); exitApplication() },
            state = durum,
            title = "Teksos Döner",
            icon = ikon?.let { BitmapPainter(it) },
        ) {
            window.minimumSize = java.awt.Dimension(900, 600)
            val pencere = window
            androidx.compose.runtime.LaunchedEffect(Unit) { if (Tur.acik) Tur.baslat { pencere } }
            Box(Modifier.fillMaxSize()) {
                Uygulama()
                // Yeni sürüm indirildiyse altta bant
                Guncelleme.hazir.value?.let {
                    Row(
                        Modifier.align(Alignment.BottomEnd).padding(16.dp)
                            .background(Color(0xFF1C1917), RoundedCornerShape(14.dp)).padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Yeni sürüm hazır", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(14.dp))
                        Button(onClick = { Guncelleme.kurVeYenidenBaslat() }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8590C))) {
                            Text("Şimdi güncelle")
                        }
                        Spacer(Modifier.width(6.dp))
                        TextButton(onClick = { Guncelleme.hazir.value = null }) { Text("Kapanırken", color = Color(0xFFD6D3D1)) }
                    }
                }
            }
        }
    }
}
