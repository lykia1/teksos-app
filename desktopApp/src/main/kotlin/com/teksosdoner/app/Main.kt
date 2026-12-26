package com.teksosdoner.app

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
    val ikon = runCatching {
        Thread.currentThread().contextClassLoader.getResourceAsStream("ikon.png")?.use { os.resimCoz(it.readBytes()) }
    }.getOrNull()
    application {
        val durum = rememberWindowState(placement = WindowPlacement.Maximized, size = DpSize(1280.dp, 800.dp), position = WindowPosition.PlatformDefault)
        Window(
            onCloseRequest = ::exitApplication,
            state = durum,
            title = "Teksos Döner",
            icon = ikon?.let { BitmapPainter(it) },
        ) {
            window.minimumSize = java.awt.Dimension(900, 600)
            Uygulama()
        }
    }
}
