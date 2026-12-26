@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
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
private val KaroKoyu = Color(0xFFFF8A3D)
private val KaroGri = Color(0xFF94A3B8)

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
    Column(Modifier.fillMaxSize().masaustuZemin()) {
        Box(Modifier.weight(1f).fillMaxWidth()) { icerik() }
    }
}

/** Ana ekrandaki canlı durum kartları için veri (her dakika yenilenir). */
private class AnaDurum(val ciro: Double?, val satis: Int?, val acikAdet: Int?, val acikTutar: Double?, val kasa: JSONObject?, val kasaGerekli: Boolean, val gelen: Int?)

private suspend fun anaDurumYukle(): AnaDurum {
    val gecmis = runCatching { Api.kasa("history").optJSONObject("today") }.getOrNull()
    val durum = runCatching { Api.kasa("status") }.getOrNull()
    val kasa = runCatching { Api.kasa("cash_status") }.getOrNull()
    val gelen = runCatching { Api.kasa("incoming").optJSONArray("orders").nesneler().size }.getOrNull()
    val acik = durum?.let { d ->
        d.optJSONArray("tables").nesneler().filter { it.optInt("order_id") > 0 }.map { it.optDouble("total") } +
            d.optJSONArray("deliveries").nesneler().map { it.optDouble("total") } + d.optJSONArray("takeaways").nesneler().map { it.optDouble("total") }
    }
    return AnaDurum(gecmis?.optDouble("total"), gecmis?.optInt("count"), acik?.size, acik?.sum(),
        kasa?.optJSONObject("session"), kasa?.optBoolean("required") == true, gelen)
}

/** Bilgisayar açılış ekranı: üstte karşılama bandı + canlı durum, altta büyük kare düğmeler */
@Composable
fun MasaustuAnaSayfa(ac: (String) -> Unit, klasorAc: (String) -> Unit, menuAc: (String?, String, String) -> Unit) {
    val ben by Oturum.ben.collectAsState()
    val gruplar by MasaustuMenu.gruplar.collectAsState()
    var saat by remember { mutableStateOf(yerelZaman()) }
    var durum by remember { mutableStateOf<AnaDurum?>(null) }
    LaunchedEffect(Unit) { while (true) { saat = yerelZaman(); kotlinx.coroutines.delay(20_000) } }
    LaunchedEffect(ben?.optString("sube")) { while (true) { durum = anaDurumYukle(); kotlinx.coroutines.delay(60_000) } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Karşılama bandı
        Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent)))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 26.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.background(Yuzey, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 10.dp)) { os.Logo(Modifier.height(52.dp)) }
                Spacer(Modifier.width(22.dp))
                Column(Modifier.weight(1f)) {
                    Text(selamla(saat) + ", " + ben?.optString("ad").orEmpty().substringBefore(' '), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Filled.Storefront, null, tint = Color(0xFFFDBA74), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(ben?.optString("sube_ad").orEmpty().ifEmpty { "Teksos Döner" }, color = Color(0xFFD6D3D1), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(saat.substring(11, 16), fontSize = 46.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 48.sp)
                    Text(kisaTarih(saat.substring(0, 10)) + "." + saat.substring(0, 4) + " · " + gunAdi(saat.substring(0, 10)), color = Color(0xFFD6D3D1), fontSize = 14.sp)
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 24.dp)) {
            // Canlı durum
            val d = durum
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                DurumKutusu("Bugünkü ciro", d?.ciro?.let { tl(it) } ?: "—", d?.satis?.let { "$it satış" }, Icons.Filled.TrendingUp, Yesil, Modifier.weight(1f)) { ac("kasa") }
                DurumKutusu("Açık adisyon", d?.acikAdet?.toString() ?: "—", d?.acikTutar?.let { tl(it) + " bekliyor" }, Icons.Filled.ReceiptLong, Sari, Modifier.weight(1f)) { ac("kasa") }
                DurumKutusu("Kasa", when { d == null -> "—"; d.kasa != null -> "Açık"; d.kasaGerekli -> "Kapalı"; else -> "Hazır" },
                    d?.kasa?.let { "Çekmecede " + tl(it.optDouble("expected")) }, Icons.Filled.PointOfSale,
                    if (d?.kasa == null && d?.kasaGerekli == true) Kirmizi else Mavi, Modifier.weight(1f)) { ac("kasa") }
                DurumKutusu("Online bekleyen", d?.gelen?.toString() ?: "—", if ((d?.gelen ?: 0) > 0) "Onay bekliyor" else "Yeni sipariş yok", Icons.Filled.NotificationsActive,
                    if ((d?.gelen ?: 0) > 0) Kirmizi else Color(0xFF7C3AED), Modifier.weight(1f)) { ac("kasa") }
            }
            Spacer(Modifier.height(30.dp))
            val g = gruplar
            if (g == null) {
                Yukleniyor()
            } else {
                val anahtarlar = g.flatMap { gr -> gr.optJSONArray("ogeler").nesneler().map { it.optString("anahtar") } }.toSet()
                val admin = ben?.optBoolean("admin") == true
                val hizli = Hizlilar.filter { it.anahtar in anahtarlar || (it.anahtar == "patron" && admin) }
                val klasorler = g.filter { ogeler(it).isNotEmpty() }
                BolumEtiketi("HIZLI İŞLEMLER")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    hizli.forEach { h ->
                        val rozet = when (h.anahtar) { "kasa" -> d?.acikAdet?.takeIf { it > 0 }; "siparisler" -> d?.gelen?.takeIf { it > 0 }; else -> null }
                        KareDugme(h.ad, h.ikon, KaroTuruncu, rozet = rozet) { ac(h.rota) }
                    }
                }
                Spacer(Modifier.height(30.dp))
                BolumEtiketi("BÖLÜMLER")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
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
}

private fun selamla(saat: String): String = when (saat.substring(11, 13).toIntOrNull() ?: 12) {
    in 5..11 -> "Günaydın"
    in 12..17 -> "İyi günler"
    else -> "İyi akşamlar"
}

@Composable
private fun BolumEtiketi(metin: String) {
    Text(metin, color = Soluk, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
private fun DurumKutusu(baslik: String, deger: String, alt: String?, ikon: ImageVector, renk: Color, modifier: Modifier, tikla: () -> Unit) {
    Row(
        modifier.fillMaxHeight().clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(Color(0xE61A1E25), Color(0xE613161B))))
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(20.dp))
            .clickable(onClick = tikla).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(52.dp).background(renk.copy(alpha = 0.16f), RoundedCornerShape(14.dp)).border(1.dp, renk.copy(alpha = 0.35f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(ikon, null, tint = renk, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(baslik, color = Soluk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(deger, color = Murekkep, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (alt != null) Text(alt, color = Soluk, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Klasör (ör. PERSONEL): içindeki bölümler büyük kare düğmeler halinde */
@Composable
fun MasaustuKlasor(grupAd: String, geri: () -> Unit, menuAc: (String?, String, String) -> Unit) {
    val gruplar by MasaustuMenu.gruplar.collectAsState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(36.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.background(Yuzey, RoundedCornerShape(12.dp)).clickable(onClick = geri).padding(horizontal = 14.dp, vertical = 10.dp),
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
            val renk = androidx.compose.ui.graphics.lerp(GrupRenk[grupAd] ?: KaroKoyu, Color.White, 0.35f)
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
private fun KareDugme(ad: String, ikon: ImageVector, renk: Color, alt: String? = null, rozet: Int? = null, tikla: () -> Unit) {
    val sekil = RoundedCornerShape(24.dp)
    // Turuncu = ana işlem (dolu, parlayan); diğerleri = cam kart + renkli ikon
    val dolu = renk == KaroTuruncu
    val etkilesim = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val ustunde by etkilesim.collectIsHoveredAsState()
    Box(
        Modifier.size(196.dp)
            .graphicsLayer { val k = if (ustunde) 1.03f else 1f; scaleX = k; scaleY = k }
            .shadow(if (dolu) 18.dp else 6.dp, sekil, clip = false, ambientColor = renk, spotColor = if (dolu) renk else Color.Black)
    ) {
        Column(
            Modifier.fillMaxSize().clip(sekil)
                .background(
                    if (dolu) Brush.linearGradient(listOf(Color(0xFFFF9A4D), Color(0xFFFF6A1A), Color(0xFFD9480F)))
                    else Brush.linearGradient(listOf(if (ustunde) Color(0xFF232832) else Color(0xFF1B1F26), Color(0xFF14171C)))
                )
                .border(1.dp, if (dolu) Color(0x33FFFFFF) else if (ustunde) renk.copy(alpha = 0.6f) else Color(0x14FFFFFF), sekil)
                .clickable(interactionSource = etkilesim, indication = androidx.compose.foundation.LocalIndication.current, onClick = tikla)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(84.dp)
                    .background(if (dolu) Color.White.copy(alpha = 0.18f) else renk.copy(alpha = 0.14f), CircleShape)
                    .border(1.dp, if (dolu) Color.White.copy(alpha = 0.25f) else renk.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(ikon, null, tint = if (dolu) Color.White else renk, modifier = Modifier.size(46.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(ad, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, textAlign = TextAlign.Center, lineHeight = 18.sp, maxLines = 2, letterSpacing = 0.4.sp)
            if (alt != null) Text(alt, color = if (dolu) Color.White.copy(alpha = 0.8f) else Soluk, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }
        if (rozet != null) Box(
            Modifier.align(Alignment.TopEnd).padding(12.dp).heightIn(min = 30.dp).widthIn(min = 30.dp)
                .background(Color.White, RoundedCornerShape(15.dp)).padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) { Text(rozet.toString(), color = Color(0xFFD9480F), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp) }
    }
}

private fun Color.karart(k: Float) = Color(red * k, green * k, blue * k, alpha)
