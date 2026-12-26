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
import com.teksosdoner.app.ui.MasaustuDurum
import com.teksosdoner.app.ui.Komut
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Notification
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.rememberTrayState

/** Teksos Döner — bilgisayar (Windows) programı. Ekranların hepsi telefondaki ortak koddan gelir. */
fun main() {
    masaustuBaslat(System.getProperty("teksos.surum") ?: "masaüstü")
    Guncelleme.baslat()
    val ikon = runCatching {
        Thread.currentThread().contextClassLoader.getResourceAsStream("ikon.png")?.use { os.resimCoz(it.readBytes()) }
    }.getOrNull()
    application {
        val durum = rememberWindowState(placement = if (Tur.acik) WindowPlacement.Floating else WindowPlacement.Maximized, size = if (Tur.acik) DpSize(1366.dp, 860.dp) else DpSize(1280.dp, 800.dp), position = WindowPosition.PlatformDefault)
        // Sistem tepsisi: yeni online siparişte Windows bildirimi + ses
        val tepsi = rememberTrayState()
        val canli by MasaustuDurum.durum.collectAsState()
        val gelen = canli?.gelen ?: 0
        var oncekiGelen by remember { mutableStateOf(-1) }
        LaunchedEffect(gelen) {
            if (oncekiGelen in 0 until gelen) {
                tepsi.sendNotification(Notification("Yeni online sipariş", "$gelen sipariş onay bekliyor. Kasa → Online sekmesinden onaylayın.", Notification.Type.Info))
                Ses.bildirim()
            }
            oncekiGelen = gelen
        }
        ikon?.let { Tray(icon = BitmapPainter(it), state = tepsi, tooltip = "Teksos Döner") }
        Window(
            onCloseRequest = { Guncelleme.kapanirken(); exitApplication() },
            state = durum,
            title = if (gelen > 0) "($gelen) Teksos Döner — online sipariş bekliyor" else "Teksos Döner",
            icon = ikon?.let { BitmapPainter(it) },
            onPreviewKeyEvent = { e ->
                if (e.type == KeyEventType.KeyDown && e.key == Key.F11) {
                    durum.placement = if (durum.placement == WindowPlacement.Fullscreen) WindowPlacement.Maximized else WindowPlacement.Fullscreen
                    true
                } else Komut.tus(e)
            },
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


/** Kısa "ding-dong" bildirim sesi (programın içinde gömülü) */
object Ses {
    fun bildirim() {
        Thread {
            runCatching {
                val akis = javax.sound.sampled.AudioSystem.getAudioInputStream(java.io.BufferedInputStream(Ses::class.java.getResourceAsStream("/bildirim.wav")!!))
                val klip = javax.sound.sampled.AudioSystem.getClip()
                klip.open(akis); klip.start()
                Thread.sleep(1500); klip.close()
            }
        }.apply { isDaemon = true }.start()
    }
}
