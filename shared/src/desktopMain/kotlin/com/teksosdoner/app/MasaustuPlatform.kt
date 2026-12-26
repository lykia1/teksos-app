package com.teksosdoner.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.dp
import com.teksosdoner.app.ui.Ekran
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.net.URI
import java.util.prefs.Preferences

/** Bilgisayar (Windows) sürümü: kasa, yönetim ve raporlar. Kamera, konum ve telefon bildirimi yok. */
class MasaustuPlatform(override val surum: String) : Platform {
    override val ad = "Windows"
    override val telefon = false
    override val yaziTipi: androidx.compose.ui.text.font.FontFamily? by lazy {
        runCatching {
            fun yt(dosya: String, kalinlik: androidx.compose.ui.text.font.FontWeight) =
                androidx.compose.ui.text.platform.Font("Inter-$dosya", javaClass.getResourceAsStream("/fonts/Inter-$dosya.ttf")!!.readBytes(), kalinlik)
            androidx.compose.ui.text.font.FontFamily(
                yt("Regular", androidx.compose.ui.text.font.FontWeight.Normal),
                yt("Medium", androidx.compose.ui.text.font.FontWeight.Medium),
                yt("SemiBold", androidx.compose.ui.text.font.FontWeight.SemiBold),
                yt("Bold", androidx.compose.ui.text.font.FontWeight.Bold),
                yt("ExtraBold", androidx.compose.ui.text.font.FontWeight.ExtraBold),
            )
        }.getOrNull()
    }
    private val kapsam = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val depo: Depo = object : Depo {
        private val p = Preferences.userRoot().node("com/teksosdoner/app")
        override fun metin(k: String): String? = p.get(k, null)
        override fun metinYaz(k: String, v: String?) {
            if (v == null) p.remove(k) else p.put(k, v)
            runCatching { p.flush() }
        }
        override fun sayi(k: String): Long = p.getLong(k, 0L)
        override fun sayiYaz(k: String, v: Long) {
            p.putLong(k, v)
            runCatching { p.flush() }
        }
    }

    private fun tarayicidaAc(uri: URI) {
        runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) Desktop.getDesktop().browse(uri)
            else Runtime.getRuntime().exec(arrayOf("rundll32", "url.dll,FileProtocolHandler", uri.toString()))
        }
    }

    override fun ac(url: String) {
        val tam = if (url.startsWith("http") || url.contains(':')) url else Api.sunucu + url.trimStart('/')
        tarayicidaAc(URI(tam))
    }

    override fun paylas(metin: String) = kopyala(metin)
    override fun kopyala(metin: String) {
        runCatching { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(metin), null) }
    }
    override fun titret() {}

    /** Fiş tarayıcıda açılır; sayfa kendiliğinden yazdırma penceresini açar (bilgisayara bağlı yazıcı). */
    override fun fisYazdir(siparisId: Int, mutfak: Boolean) {
        kapsam.launch {
            runCatching {
                val sube = Oturum.sube?.let { "&_sube=$it" } ?: ""
                val html = Api.http.get(Api.sunucu + "kasa/fis.php?id=" + siparisId + (if (mutfak) "&kitchen=1" else "") + sube) {
                    header("User-Agent", Api.UA)
                    Oturum.anahtar?.let { header("Cookie", "teksos_app=$it") }
                }.bodyAsText()
                val tabanli = html.replaceFirst("<head>", "<head><base href=\"" + Api.sunucu + "kasa/\">")
                val dosya = File(System.getProperty("java.io.tmpdir"), "teksos_fis_$siparisId.html")
                dosya.writeText(tabanli, Charsets.UTF_8)
                tarayicidaAc(dosya.toURI())
            }
        }
    }

    override fun cerezTemizle() {}

    override fun bildirimGiris(kimlik: String) {}
    override fun bildirimCikis() {}
    override fun bildirimIzniIste(ayaraGotur: Boolean) {}
    override fun bildirimAcik(): Boolean = false

    override fun konumCalisiyor(): Boolean = false
    override fun konumIzniVar(): Boolean = false
    @Composable
    override fun konumIzniIsteyici(sonuc: (Boolean) -> Unit): () -> Unit = { sonuc(false) }
    override fun konumBaslat(url: String, kod: String): Boolean = false
    override fun konumDurdur() {}
    override val pilAyariVar = false
    override fun pilSerbest(): Boolean = true
    override fun pilIzniIste() {}
    override fun ayarlariAc() {}

    override fun qrOku(sonuc: (String?) -> Unit) = sonuc(null)
    override fun fotoCek(onKamera: Boolean, sonuc: (String?) -> Unit) = sonuc(null)
    override fun konumAl(sonuc: (String?) -> Unit) = sonuc(null)

    override fun resimCoz(bayt: ByteArray): ImageBitmap? =
        runCatching { org.jetbrains.skia.Image.makeFromEncoded(bayt).toComposeImageBitmap() }.getOrNull()

    private val logoResmi: ImageBitmap? by lazy {
        runCatching { javaClass.getResourceAsStream("/logo.png")?.use { resimCoz(it.readBytes()) } }.getOrNull()
    }

    @Composable
    override fun Logo(modifier: Modifier) {
        logoResmi?.let { Image(it, "Teksos", modifier) }
    }

    /** Bilgisayarda web sayfaları tarayıcıda açılır */
    @Composable
    override fun WebEkrani(url: String, baslik: String, geri: (() -> Unit)?) {
        val tam = if (url.startsWith("http")) url else Api.sunucu + url.trimStart('/')
        Ekran(baslik, geri = geri) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Bu sayfa bilgisayarda tarayıcıda açılır.")
                Button(onClick = { ac(tam) }) { Text("Tarayıcıda aç") }
            }
        }
    }
}
