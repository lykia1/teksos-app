package com.teksosdoner.app

import com.teksosdoner.app.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Rectangle
import java.awt.Robot
import java.io.File
import javax.imageio.ImageIO
import kotlin.system.exitProcess

/**
 * Otomatik ekran turu (yalnızca GitHub derlemesinde, tasarımı kontrol etmek için):
 * TEKSOS_TUR_KULLANICI / TEKSOS_TUR_SIFRE ile deneme şubesine girer, ekranları sırayla açar,
 * her birinin görüntüsünü TEKSOS_TUR_KLASOR'e kaydeder ve kapanır.
 */
object Tur {
    val acik: Boolean get() = System.getenv("TEKSOS_TUR_KLASOR") != null

    private val ekranlar = listOf(
        "baslangic", "kasa", "siparisler", "patron", "raporlar", "gunsonu", "gider", "stok", "musteriler",
        "y_kuryeler", "klasor/Personel", "personeller", "mesai", "y_vardiya", "y_talepler", "y_maas",
        "klasor/Menü", "y_urunler", "y_kategoriler", "klasor/Ayarlar", "y_ayarlar", "y_masalar", "profil", "kasa:1", "kasa:2", "kasa:3", "ornek_sepet", "ornek_odeme", "palet", "kilit",
    )

    @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
    fun baslat(pencere: () -> java.awt.Window?) {
        val klasor = File(System.getenv("TEKSOS_TUR_KLASOR") ?: return).apply { mkdirs() }
        GlobalScope.launch(Dispatchers.IO) {
            fun cek(ad: String) {
                runCatching {
                    val w = pencere() ?: return
                    val r = Rectangle(w.locationOnScreen, w.size)
                    ImageIO.write(Robot().createScreenCapture(r), "png", File(klasor, ad.replace('/', '_') + ".png"))
                }.onFailure { File(klasor, "hata.txt").appendText("$ad: $it\n") }
            }
            delay(6000)
            cek("00_giris")
            runCatching {
                val j = Api.post("giris", JSONObject().put("kullanici_adi", System.getenv("TEKSOS_TUR_KULLANICI") ?: "")
                    .put("sifre", System.getenv("TEKSOS_TUR_SIFRE") ?: "").put("sube", "").put("cihaz", Oturum.cihaz))
                withContext(Dispatchers.Main) { Oturum.girisYap(j.getString("anahtar"), j.getJSONObject("ben")) }
            }.onFailure { File(klasor, "hata.txt").appendText("giris: ${it.message}\n") }
            delay(5000)
            ekranlar.forEachIndexed { i, r ->
                val rota = if (r.startsWith("klasor/")) "klasor/" + urlKodla(r.removePrefix("klasor/")) else r
                withContext(Dispatchers.Main) {
                    runCatching {
                        val kb = com.teksosdoner.app.ui.KasaBolum
                        when (r) {
                            "ornek_sepet" -> { kb.sekme.value = 0; Gezgin.git?.invoke("kasa"); kb.turOrnek.value = 1 }
                            "ornek_odeme" -> kb.turOrnek.value = 2
                            "palet" -> { kb.turOrnek.value = 3; com.teksosdoner.app.ui.Komut.acik.value = true }
                            "kilit" -> { com.teksosdoner.app.ui.Komut.acik.value = false; com.teksosdoner.app.ui.Kilit.kilitle() }
                        }
                        if (r.startsWith("ornek") || r == "palet" || r == "kilit") Unit
                        else if (r.startsWith("kasa:")) { com.teksosdoner.app.ui.KasaBolum.sekme.value = r.substringAfter(':').toInt(); Gezgin.git?.invoke("kasa") }
                        else { if (r == "kasa") com.teksosdoner.app.ui.KasaBolum.sekme.value = 0; Gezgin.git?.invoke(rota) }
                    }
                }
                delay(4500)
                cek("%02d_%s".format(i + 1, r))
            }
            exitProcess(0)
        }
    }
}
