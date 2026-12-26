@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teksosdoner.app.json.JSONObject
import kotlinx.coroutines.flow.MutableStateFlow

/* =====================================================================================
 * Bilgisayar düzeni (YemekPOS tarzı): menü yok, açılışta büyük kare düğmeler.
 * Sık kullanılanlar doğrudan ekranı açar; diğerleri klasör düğmesinin (ör. PERSONEL) altındadır.
 * Ana ekran dışındaki ekranlarda üstte ince bir şerit: Ana Ekran düğmesi, kullanıcı, saat.
 * ===================================================================================== */

private val SeritZemin = Color(0xFF151210)
private val KaroTuruncu = Color(0xFFE8590C)
private val KaroKoyu = Color(0xFF1C1917)
private val KaroGri = Color(0xFF57534E)

/** Sunucudaki menü (yetkiye göre süzülmüş); ana ekran ve klasörler ortak kullanır */
private object MasaustuMenu {
    val gruplar = MutableStateFlow<List<JSONObject>?>(null)
    suspend fun yukle() {
        runCatching { gruplar.value = Api.get("menu").optJSONArray("gruplar").nesneler() }
            .onFailure { if (gruplar.value == null) gruplar.value = emptyList() }
    }
}

private data class Hizli(val anahtar: String, val rota: String, val ad: String, val ikon: ImageVector)

/** Ana ekranda doğrudan açılan, her gün kullanılan bölümler (yetki varsa görünür) */
private val Hizlilar = listOf(
    Hizli("kasa", "kasa", "SATIŞ · KASA", Icons.Filled.PointOfSale),
    Hizli("siparisler", "siparisler", "SİPARİŞLER", Icons.Filled.ReceiptLong),
    Hizli("gider", "gider", "GİDER GİRİŞİ", Icons.Filled.Payments),
    Hizli("gunsonu", "gunsonu", "KASA KAPANIŞ (Z)", Icons.Filled.LockClock),
    Hizli("patron", "patron", "ÖZET", Icons.Filled.Dashboard),
)
private val HizliAnahtar = Hizlilar.map { it.anahtar }.toSet() + "pano"

/** Klasör adları ve simgeleri (sunucudaki menü gruplarından) */
private val KlasorAd = mapOf("Satış" to "MÜŞTERİ & KURYE", "Menü" to "MENÜ & ÜRÜNLER", "Raporlar" to "RAPORLAR",
    "Finans & Depo" to "FİNANS & DEPO", "Personel" to "PERSONEL", "Ayarlar" to "YÖNETİM", "Genel" to "GENEL")
private val KlasorIkon = mapOf("Satış" to Icons.Filled.DeliveryDining, "Menü" to Icons.Filled.RestaurantMenu, "Raporlar" to Icons.Filled.Insights,
    "Finans & Depo" to Icons.Filled.Warehouse, "Personel" to Icons.Filled.Badge, "Ayarlar" to Icons.Filled.Settings)

/** Bir grubun bilgisayarda gösterilecek öğeleri (telefona özgüler ve ana ekrandakiler hariç) */
private fun ogeler(grup: JSONObject): List<JSONObject> =
    grup.optJSONArray("ogeler").nesneler().filter { it.optString("anahtar") !in TelefonaOzel && it.optString("anahtar") !in HizliAnahtar }

private fun JSONObject.yerli(): String? = if (isNull("yerli")) null else optString("yerli").ifEmpty { null }

@Composable
fun MasaustuDuzen(rota: String?, anaEkran: () -> Unit, icerik: @Composable () -> Unit) {
    val ben by Oturum.ben.collectAsState()
    LaunchedEffect(ben?.optString("sube")) { MasaustuMenu.yukle() }
    Column(Modifier.fillMaxSize().background(Zemin)) {
        if (rota != null && rota != "baslangic") {
            var saat by remember { mutableStateOf(yerelZaman()) }
            LaunchedEffect(Unit) { while (true) { saat = yerelZaman(); kotlinx.coroutines.delay(20_000) } }
            Row(Modifier.fillMaxWidth().height(56.dp).background(SeritZemin).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.background(KaroTuruncu, RoundedCornerShape(12.dp)).clickable(onClick = anaEkran).padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Home, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ANA EKRAN", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(ben?.optString("ad").orEmpty() + " · " + ben?.optString("sube_ad").orEmpty().ifEmpty { "Teksos Döner" },
                    color = Color(0xFFD6D3D1), fontSize = 14.sp)
                Spacer(Modifier.width(18.dp))
                Text(saat.substring(11, 16), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) { icerik() }
    }
}

/** Bilgisayar açılış ekranı: büyük kare düğmeler */
@Composable
fun MasaustuAnaSayfa(ac: (String) -> Unit, klasorAc: (String) -> Unit, menuAc: (String?, String, String) -> Unit) {
    val ben by Oturum.ben.collectAsState()
    val gruplar by MasaustuMenu.gruplar.collectAsState()
    var saat by remember { mutableStateOf(yerelZaman()) }
    LaunchedEffect(Unit) { while (true) { saat = yerelZaman(); kotlinx.coroutines.delay(20_000) } }

    Column(Modifier.fillMaxSize().background(Zemin).verticalScroll(rememberScrollState()).padding(32.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.background(Color.White, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp)) { os.Logo(Modifier.height(48.dp)) }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text("Hoş geldiniz, " + ben?.optString("ad").orEmpty().substringBefore(' '), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Murekkep)
                Text(ben?.optString("sube_ad").orEmpty().ifEmpty { "Teksos Döner" }, color = Soluk, fontSize = 15.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(saat.substring(11, 16), fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Murekkep)
                Text(kisaTarih(saat.substring(0, 10)) + "." + saat.substring(0, 4) + " " + gunAdi(saat.substring(0, 10)), color = Soluk, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(28.dp))
        val g = gruplar
        if (g == null) {
            Yukleniyor()
        } else {
            val anahtarlar = g.flatMap { gr -> gr.optJSONArray("ogeler").nesneler().map { it.optString("anahtar") } }.toSet()
            val admin = ben?.optBoolean("admin") == true
            val hizli = Hizlilar.filter { it.anahtar in anahtarlar || (it.anahtar == "patron" && admin) }
            val klasorler = g.filter { ogeler(it).isNotEmpty() }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                hizli.forEach { h -> KareDugme(h.ad, h.ikon, KaroTuruncu) { ac(h.rota) } }
                klasorler.forEach { gr ->
                    val ad = gr.optString("ad")
                    val icindekiler = ogeler(gr)
                    KareDugme(KlasorAd[ad] ?: ad.uppercase(TR), KlasorIkon[ad] ?: Icons.Filled.Widgets, KaroKoyu,
                        alt = if (icindekiler.size > 1) "${icindekiler.size} bölüm" else null) {
                        // Tek öğeli klasör doğrudan açılır
                        if (icindekiler.size == 1) icindekiler[0].let { menuAc(it.yerli(), it.optString("url"), it.optString("ad")) } else klasorAc(ad)
                    }
                }
                KareDugme("PROFİL", Icons.Filled.AccountCircle, KaroGri) { ac("profil") }
                KareDugme("KULLANICI DEĞİŞTİR", Icons.Filled.SwitchAccount, KaroGri) { Oturum.cikis() }
            }
        }
    }
}

/** Klasör (ör. PERSONEL): içindeki bölümler büyük kare düğmeler halinde */
@Composable
fun MasaustuKlasor(grupAd: String, geri: () -> Unit, menuAc: (String?, String, String) -> Unit) {
    val gruplar by MasaustuMenu.gruplar.collectAsState()
    Column(Modifier.fillMaxSize().background(Zemin).verticalScroll(rememberScrollState()).padding(32.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.background(Color.White, RoundedCornerShape(12.dp)).clickable(onClick = geri).padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Murekkep)
                Spacer(Modifier.width(8.dp))
                Text("Geri", fontWeight = FontWeight.Bold, color = Murekkep)
            }
            Spacer(Modifier.width(18.dp))
            Text(KlasorAd[grupAd] ?: grupAd.uppercase(TR), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Murekkep)
        }
        Spacer(Modifier.height(28.dp))
        val grup = gruplar?.firstOrNull { it.optString("ad") == grupAd }
        if (grup == null) {
            Yukleniyor()
        } else {
            val renk = GrupRenk[grupAd] ?: KaroKoyu
            FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                ogeler(grup).forEach { o ->
                    KareDugme(o.optString("ad").uppercase(TR), Ikonlar[o.optString("anahtar")] ?: Icons.Filled.Widgets, renk) {
                        menuAc(o.yerli(), o.optString("url"), o.optString("ad"))
                    }
                }
            }
        }
    }
}

@Composable
private fun KareDugme(ad: String, ikon: ImageVector, renk: Color, alt: String? = null, tikla: () -> Unit) {
    Column(
        Modifier.size(210.dp)
            .shadow(10.dp, RoundedCornerShape(24.dp), clip = false)
            .background(renk, RoundedCornerShape(24.dp))
            .clickable(onClick = tikla)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(ikon, null, tint = Color.White, modifier = Modifier.size(80.dp))
        Spacer(Modifier.height(16.dp))
        Text(ad, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, textAlign = TextAlign.Center, lineHeight = 20.sp, maxLines = 2)
        if (alt != null) Text(alt, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
