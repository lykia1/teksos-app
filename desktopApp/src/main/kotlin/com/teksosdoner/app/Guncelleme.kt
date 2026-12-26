package com.teksosdoner.app

import androidx.compose.runtime.mutableStateOf
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.Duration
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/**
 * Otomatik güncelleme (yalnızca Windows kurulumunda):
 *  - Açılışta ve sonra 2 saatte bir yeni sürüm var mı bakar (indirme sayfasındaki derleme numarası).
 *  - Varsa kurulum dosyasını arka planda indirir.
 *  - Program yeni açıldıysa (ilk 3 dakika) hemen kurar ve yeniden başlatır; çalışırken bulduysa
 *    ekranın altında "Güncelle" düğmesi çıkar, basılmazsa program kapatılırken kurulur.
 */
object Guncelleme {
    private const val ADRES = "https://github.com/lykia1/teksos-app/releases/download/pc-son/"
    val derleme: Int = System.getProperty("teksos.derleme")?.toIntOrNull() ?: 0
    private val baslangic = System.currentTimeMillis()

    /** Ekranda gösterilecek durum: null = yok; dolu = "Yeni sürüm hazır" bandı */
    val hazir = mutableStateOf<Int?>(null)
    @Volatile private var dosya: File? = null

    private val http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).connectTimeout(Duration.ofSeconds(15)).build()

    private val windows = System.getProperty("os.name").orEmpty().lowercase().contains("win")

    fun baslat() {
        if (!windows || derleme == 0) return   // geliştirme ortamında / Linux'ta denetleme yok
        thread(isDaemon = true, name = "guncelleme") {
            while (true) {
                runCatching { denetle() }
                Thread.sleep(2 * 3600_000L)
            }
        }
    }

    private fun denetle() {
        if (dosya != null) return
        val uzak = http.send(HttpRequest.newBuilder(URI(ADRES + "derleme.txt")).timeout(Duration.ofSeconds(20)).build(), HttpResponse.BodyHandlers.ofString())
            .takeIf { it.statusCode() == 200 }?.body()?.trim()?.toIntOrNull() ?: return
        if (uzak <= derleme) return
        val hedef = File(System.getProperty("java.io.tmpdir"), "Teksos-Kurulum-$uzak.msi")
        if (!hedef.exists() || hedef.length() < 10_000_000) {
            val gecici = File(hedef.path + ".indiriliyor")
            val y = http.send(HttpRequest.newBuilder(URI(ADRES + "Teksos-Kurulum.msi")).timeout(Duration.ofMinutes(20)).build(), HttpResponse.BodyHandlers.ofFile(gecici.toPath()))
            if (y.statusCode() != 200 || gecici.length() < 10_000_000) { gecici.delete(); return }
            Files.move(gecici.toPath(), hedef.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
        dosya = hedef
        if (System.currentTimeMillis() - baslangic < 3 * 60_000L) kurVeYenidenBaslat() else hazir.value = uzak
    }

    /** Kurulumu başlatır, programı kapatır; kurulum bitince program yeniden açılır. */
    fun kurVeYenidenBaslat(yenidenAc: Boolean = true) {
        val msi = dosya ?: return
        val exe = ProcessHandle.current().info().command().orElse(null)
            ?.takeIf { it.lowercase().endsWith(".exe") && !it.lowercase().endsWith("java.exe") && !it.lowercase().endsWith("javaw.exe") }
            ?: (System.getenv("LOCALAPPDATA").orEmpty() + "\\Teksos\\Teksos.exe")
        val betik = File(System.getProperty("java.io.tmpdir"), "teksos_guncelle.cmd")
        betik.writeText(buildString {
            append("@echo off\r\n")
            append("timeout /t 2 /nobreak >nul\r\n")
            append("msiexec /i \"").append(msi.path).append("\" /passive /norestart\r\n")
            if (yenidenAc) append("start \"\" \"").append(exe).append("\"\r\n")
            append("del \"").append(msi.path).append("\" >nul 2>&1\r\n")
        }, Charsets.ISO_8859_1)
        runCatching {
            ProcessBuilder("cmd", "/c", betik.path).start()
            exitProcess(0)
        }
    }

    /** Program kapatılırken indirilmiş güncelleme varsa sessizce kurulur (yeniden açmadan). */
    fun kapanirken() {
        if (dosya != null) kurVeYenidenBaslat(yenidenAc = false)
    }
}
