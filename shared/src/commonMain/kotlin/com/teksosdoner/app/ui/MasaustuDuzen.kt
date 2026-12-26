@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.HorizontalDivider
import kotlinx.coroutines.flow.StateFlow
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
import androidx.compose.ui.draw.drawBehind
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
 * Bilgisayar düzeni — "kurumsal aydınlık" (Square / Toast tarzı)
 *  • Üstte beyaz uygulama çubuğu: logo, modül sekmeleri (Satış, Masalar, Paket, Online, Siparişler,
 *    Raporlar, Tüm menü), kullanıcı.
 *  • Ortada ekran içeriği (gri zemin, beyaz paneller).
 *  • Altta durum çubuğu: kasa, yazıcı/sunucu, şube · sürüm, tarih-saat.
 * ===================================================================================== */

private val KaroTuruncu = Color(0xFFEA580C)
private val KaroKoyu = Color(0xFF2563EB)
private val KaroGri = Color(0xFF6B7280)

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
    Hizli("kasa", "kasa", "Satış · Kasa", Icons.Filled.PointOfSale),
    Hizli("siparisler", "siparisler", "Siparişler", Icons.Filled.ReceiptLong),
    Hizli("gider", "gider", "Gider girişi", Icons.Filled.Payments),
    Hizli("gunsonu", "gunsonu", "Gün sonu (Z)", Icons.Filled.LockClock),
    Hizli("patron", "patron", "Patron özeti", Icons.Filled.Dashboard),
)
private val HizliAciklama = mapOf("kasa" to "Adisyon aç, ödeme al", "siparisler" to "Bugünkü ve geçmiş siparişler",
    "gider" to "Kasadan çıkan para", "gunsonu" to "Z raporu ve kasa sayımı", "patron" to "Canlı ciro ve kâr")
internal val HizliAnahtar = Hizlilar.map { it.anahtar }.toSet() + "pano"

/** Klasör adları ve simgeleri (sunucudaki menü gruplarından) */
private val KlasorAd = mapOf("Satış" to "MÜŞTERİ & KURYE", "Menü" to "MENÜ & ÜRÜNLER", "Raporlar" to "RAPORLAR",
    "Finans & Depo" to "FİNANS & DEPO", "Personel" to "PERSONEL", "Ayarlar" to "YÖNETİM", "Genel" to "GENEL")
private val KlasorIkon = mapOf("Satış" to Icons.Filled.DeliveryDining, "Menü" to Icons.Filled.RestaurantMenu, "Raporlar" to Icons.Filled.Insights,
    "Finans & Depo" to Icons.Filled.Warehouse, "Personel" to Icons.Filled.Badge, "Ayarlar" to Icons.Filled.Settings)

/** Bir grubun bilgisayarda gösterilecek öğeleri (telefona özgüler ve ana ekrandakiler hariç) */
private fun ogeler(grup: JSONObject): List<JSONObject> =
    grup.optJSONArray("ogeler").nesneler().filter { it.optString("anahtar") !in TelefonaOzel && it.optString("anahtar") !in HizliAnahtar }

private fun JSONObject.yerli(): String? = if (isNull("yerli")) null else optString("yerli").ifEmpty { null }


/* ---------- Canlı durum (üst sekmelerdeki sayılar, alt çubuk, ana sayfa kartları) ---------- */

class CanliDurum(
    val ciro: Double?, val satis: Int?, val acikAdet: Int?, val acikTutar: Double?,
    val masaDolu: Int, val paket: Int, val gelen: Int,
    val kasa: JSONObject?, val kasaGerekli: Boolean, val bagli: Boolean, val zaman: String,
)

object MasaustuDurum {
    private val _d = MutableStateFlow<CanliDurum?>(null)
    val durum: StateFlow<CanliDurum?> = _d
    suspend fun yenile() {
        val gecmis = runCatching { Api.kasa("history").optJSONObject("today") }
        val durum = runCatching { Api.kasa("status") }.getOrNull()
        val kasa = runCatching { Api.kasa("cash_status") }.getOrNull()
        val gelen = runCatching { Api.kasa("incoming").optJSONArray("orders").nesneler().size }.getOrNull()
        val masalar = durum?.optJSONArray("tables").nesneler().filter { it.optInt("order_id") > 0 }
        val paketler = durum?.let { it.optJSONArray("deliveries").nesneler() + it.optJSONArray("takeaways").nesneler() } ?: emptyList()
        val acik = (masalar ?: emptyList()).map { it.optDouble("total") } + paketler.map { it.optDouble("total") }
        val once = _d.value
        if (kasa == null && once != null) {
            // Ağ hatasında kasa bilgisini silme; son bilinen durumda kal
            _d.value = CanliDurum(gecmis.getOrNull()?.optDouble("total") ?: once.ciro, gecmis.getOrNull()?.optInt("count") ?: once.satis,
                if (durum != null) acik.size else once.acikAdet, if (durum != null) acik.sum() else once.acikTutar,
                if (durum != null) masalar?.size ?: 0 else once.masaDolu, if (durum != null) paketler.size else once.paket, gelen ?: once.gelen,
                once.kasa, once.kasaGerekli, bagli = gecmis.isSuccess || durum != null || kasa != null || gelen != null, zaman = yerelZaman())
            return
        }
        _d.value = CanliDurum(
            gecmis.getOrNull()?.optDouble("total"), gecmis.getOrNull()?.optInt("count"),
            if (durum != null) acik.size else null, if (durum != null) acik.sum() else null,
            masalar?.size ?: 0, paketler.size, gelen ?: 0,
            kasa?.optJSONObject("session"), kasa?.optBoolean("required") == true,
            bagli = gecmis.isSuccess || durum != null || kasa != null || gelen != null, zaman = yerelZaman(),
        )
    }
}

/** Kasa ekranının hangi bölümü açık (üst sekmelerden seçilir) */
object KasaBolum { val sekme = MutableStateFlow(0); val yenile = MutableStateFlow(0); val turOrnek = MutableStateFlow(0) }


@Composable
fun MasaustuDuzen(rota: String?, menuAc: (String?, String, String) -> Unit, anaEkran: () -> Unit, icerik: @Composable () -> Unit) {
    val ben by Oturum.ben.collectAsState()
    val gruplar by MasaustuMenu.gruplar.collectAsState()
    val durum by MasaustuDurum.durum.collectAsState()
    val kasaSekme by KasaBolum.sekme.collectAsState()
    LaunchedEffect(ben?.optString("sube")) { MasaustuMenu.yukle() }
    LaunchedEffect(ben?.optString("sube")) { while (true) { MasaustuDurum.yenile(); kotlinx.coroutines.delay(30_000) } }
    var saat by remember { mutableStateOf(yerelZaman()) }
    LaunchedEffect(Unit) { while (true) { saat = yerelZaman(); kotlinx.coroutines.delay(15_000) } }

    val anahtarlar = gruplar.orEmpty().flatMap { gr -> gr.optJSONArray("ogeler").nesneler().map { it.optString("anahtar") } }.toSet()
    val admin = ben?.optBoolean("admin") == true
    val kasaVar = "kasa" in anahtarlar
    fun kasaAc(i: Int) { KasaBolum.sekme.value = i; Gezgin.git?.invoke("kasa") }

    val paletAcik by Komut.acik.collectAsState()
    LaunchedEffect(anahtarlar, admin) {
        Komut.calistir = { k -> when (k) {
            "satis" -> if (kasaVar) kasaAc(0); "masalar" -> if (kasaVar) kasaAc(1); "paket" -> if (kasaVar) kasaAc(2); "online" -> if (kasaVar) kasaAc(3)
            "ana" -> anaEkran()
            "yenile" -> { KasaBolum.yenile.value++ }
        } }
    }
    Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().background(Zemin)) {
        // ---------- Üst uygulama çubuğu ----------
        Row(
            Modifier.fillMaxWidth().height(60.dp).background(Color.White).padding(start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = anaEkran).padding(4.dp)) { os.Logo(Modifier.height(34.dp)) }
            Spacer(Modifier.width(16.dp))
            Row(Modifier.fillMaxHeight()) {
                if (kasaVar) {
                    UstSekme("Satış", Icons.Filled.PointOfSale, rota == "kasa" && kasaSekme == 0) { kasaAc(0) }
                    UstSekme("Masalar", Icons.Filled.TableRestaurant, rota == "kasa" && kasaSekme == 1, durum?.masaDolu ?: 0) { kasaAc(1) }
                    UstSekme("Paket", Icons.Filled.DeliveryDining, rota == "kasa" && kasaSekme == 2, durum?.paket ?: 0) { kasaAc(2) }
                    UstSekme("Online", Icons.Filled.Public, rota == "kasa" && kasaSekme == 3, durum?.gelen ?: 0, uyari = true) { kasaAc(3) }
                }
                if ("siparisler" in anahtarlar || admin) UstSekme("Siparişler", Icons.Filled.ReceiptLong, rota == "siparisler") { Gezgin.git?.invoke("siparisler") }
                if ("raporlar" in anahtarlar || admin) UstSekme("Raporlar", Icons.Filled.Insights, rota == "raporlar") { Gezgin.git?.invoke("raporlar") }
                UstSekme("Tüm menü", Icons.Filled.Apps, rota == null || rota == "baslangic" || rota.startsWith("klasor")) { anaEkran() }
            }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.width(230.dp).height(38.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFF9FAFB)).border(1.dp, Cizgi, RoundedCornerShape(10.dp))
                    .clickable { Komut.acik.value = true }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ekran veya işlem ara", fontSize = 13.sp, color = Color(0xFF9CA3AF), modifier = Modifier.weight(1f), maxLines = 1)
                Tus("Ctrl K")
            }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.width(1.dp).height(30.dp).background(Cizgi))
            Spacer(Modifier.width(6.dp))
            Row(
                Modifier.clip(RoundedCornerShape(10.dp)).clickable { Gezgin.git?.invoke("profil") }.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val ad = ben?.optString("ad").orEmpty()
                Box(Modifier.size(36.dp).background(Color(0xFFFFEDD5), CircleShape), contentAlignment = Alignment.Center) {
                    Text(ad.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }.uppercase(TR), color = TuruncuKoyu, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(ad, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Murekkep, maxLines = 1)
                    Text((if (admin) "Yönetici" else "Personel") + " · " + ben?.optString("sube_ad").orEmpty(), fontSize = 11.sp, color = Soluk, maxLines = 1)
                }
            }
        }
        HorizontalDivider(color = Cizgi)
        // ---------- İçerik ----------
        Box(Modifier.weight(1f).fillMaxWidth()) { icerik() }
        // ---------- Durum çubuğu ----------
        HorizontalDivider(color = Cizgi)
        Row(
            Modifier.fillMaxWidth().height(30.dp).background(Color.White).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val d = durum
            when {
                d?.kasa != null -> DurumOge(Yesil, "Kasa açık · çekmecede " + tl(d.kasa.optDouble("expected")))
                d?.kasaGerekli == true -> DurumOge(Kirmizi, "Kasa kapalı")
                d != null -> DurumOge(Yesil, "Kasa hazır")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (d?.bagli != false) Icons.Filled.Wifi else Icons.Filled.WifiOff, null, tint = if (d?.bagli != false) Soluk else Kirmizi, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (d?.bagli != false) "Sunucu bağlı" else "Sunucuya ulaşılamıyor", fontSize = 12.sp, color = if (d?.bagli != false) Soluk else Kirmizi)
            }
            if ((d?.gelen ?: 0) > 0) DurumOge(Kirmizi, "${d!!.gelen} online sipariş onay bekliyor")
            Spacer(Modifier.weight(1f))
            Text(ben?.optString("marka").orEmpty().ifEmpty { "Teksos Döner" } + " · Sürüm " + os.surum, fontSize = 12.sp, color = Soluk, maxLines = 1)
            Text(kisaTarih(saat.substring(0, 10)) + "." + saat.substring(0, 4) + " · " + saat.substring(11, 16), fontSize = 12.sp, color = Murekkep, fontWeight = FontWeight.SemiBold)
        }
    }
    if (paletAcik) KomutPaleti(gruplar.orEmpty(), kasaVar, admin, anahtarlar, anaEkran, menuAc) { Komut.acik.value = false }
    }
}

@Composable
private fun UstSekme(ad: String, ikon: ImageVector, secili: Boolean, sayi: Int = 0, uyari: Boolean = false, tikla: () -> Unit) {
    val renk = if (secili) Murekkep else Color(0xFF4B5563)
    val cizgi = Turuncu
    Box(Modifier.fillMaxHeight().clickable(onClick = tikla).drawBehind {
        if (secili) drawRect(cizgi, topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - 2.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx()))
    }) {
        Row(Modifier.fillMaxHeight().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(ikon, null, tint = if (secili) Turuncu else Color(0xFF6B7280), modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
            Text(ad, fontSize = 14.sp, fontWeight = if (secili) FontWeight.SemiBold else FontWeight.Medium, color = renk)
            if (sayi > 0) {
                Spacer(Modifier.width(7.dp))
                Box(
                    Modifier.background(if (uyari) KirmiziAcik else Color(0xFFF3F4F6), RoundedCornerShape(10.dp)).padding(horizontal = 7.dp, vertical = 2.dp)
                ) { Text(sayi.toString(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (uyari) Color(0xFFB91C1C) else Color(0xFF374151)) }
            }
        }
    }
}

@Composable
private fun DurumOge(renk: Color, metin: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).background(renk, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(metin, fontSize = 12.sp, color = Soluk, maxLines = 1)
    }
}

/* ---------- Ortak sayfa parçaları ---------- */

/** Sayfa başlığı (gri zemin üstünde): isteğe bağlı geri, başlık, alt başlık, sağda eylemler */
@Composable
fun SayfaBasligi(baslik: String, altBaslik: String? = null, geri: (() -> Unit)? = null, eylemler: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        if (geri != null) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color.White).border(1.dp, Cizgi, RoundedCornerShape(10.dp)).clickable(onClick = geri),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = Murekkep, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.width(14.dp))
        }
        Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
            Text(baslik, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Murekkep, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!altBaslik.isNullOrEmpty()) {
                Spacer(Modifier.width(10.dp))
                Text(altBaslik, fontSize = 13.sp, color = Soluk, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
        androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides Color(0xFF374151)) {
            Row(verticalAlignment = Alignment.CenterVertically, content = eylemler)
        }
    }
}

/** Beyaz, ince kenarlı panel */
@Composable
fun Panel(modifier: Modifier = Modifier, dolgu: androidx.compose.ui.unit.Dp = 18.dp, icerik: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Cizgi, RoundedCornerShape(12.dp)).padding(dolgu), content = icerik)
}

/* ---------- Tüm menü (açılış) ---------- */

@Composable
fun MasaustuAnaSayfa(ac: (String) -> Unit, klasorAc: (String) -> Unit, menuAc: (String?, String, String) -> Unit) {
    val ben by Oturum.ben.collectAsState()
    val gruplar by MasaustuMenu.gruplar.collectAsState()
    val d by MasaustuDurum.durum.collectAsState()
    val saat = d?.zaman ?: yerelZaman()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 22.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(selamla(saat) + ", " + ben?.optString("ad").orEmpty().substringBefore(' '), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Murekkep)
                Text(gunAdi(saat.substring(0, 10)) + ", " + kisaTarih(saat.substring(0, 10)) + "." + saat.substring(0, 4) + " · " + ben?.optString("sube_ad").orEmpty(), fontSize = 14.sp, color = Soluk)
            }
        }
        Spacer(Modifier.height(18.dp))
        // Metrik kartları
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            val v = d
            Metrik("Bugünkü ciro", v?.ciro?.let { tl(it) } ?: "—", v?.satis?.let { "$it satış" } ?: "", Icons.Filled.TrendingUp, Yesil, Modifier.weight(1f)) { ac("raporlar") }
            Metrik("Açık adisyon", v?.acikAdet?.toString() ?: "—", v?.acikTutar?.let { tl(it) + " tahsil edilecek" } ?: "", Icons.Filled.ReceiptLong, Sari, Modifier.weight(1f)) { KasaBolum.sekme.value = 1; ac("kasa") }
            Metrik("Kasa", when { v == null -> "—"; v.kasa != null -> "Açık"; v.kasaGerekli -> "Kapalı"; else -> "Hazır" },
                v?.kasa?.let { "Çekmecede " + tl(it.optDouble("expected")) } ?: "", Icons.Filled.PointOfSale, Mavi, Modifier.weight(1f)) { KasaBolum.sekme.value = 0; ac("kasa") }
            Metrik("Online bekleyen", (v?.gelen ?: 0).toString(), if ((v?.gelen ?: 0) > 0) "Onay bekliyor" else "Yeni sipariş yok", Icons.Filled.NotificationsActive,
                if ((v?.gelen ?: 0) > 0) Kirmizi else Color(0xFF7C3AED), Modifier.weight(1f)) { KasaBolum.sekme.value = 3; ac("kasa") }
        }
        Spacer(Modifier.height(26.dp))
        val g = gruplar
        if (g == null) Yukleniyor() else {
            val anahtarlar = g.flatMap { gr -> gr.optJSONArray("ogeler").nesneler().map { it.optString("anahtar") } }.toSet()
            val admin = ben?.optBoolean("admin") == true
            val hizli = Hizlilar.filter { it.anahtar in anahtarlar || (it.anahtar == "patron" && admin) }
            BolumEtiketi("Hızlı işlemler")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                hizli.forEach { h -> ModulKarti(h.ad, HizliAciklama[h.anahtar], h.ikon, KaroTuruncu, vurgu = true) { if (h.anahtar == "kasa") KasaBolum.sekme.value = 0; ac(h.rota) } }
            }
            Spacer(Modifier.height(26.dp))
            BolumEtiketi("Tüm bölümler")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                g.filter { ogeler(it).isNotEmpty() }.forEach { gr ->
                    val ad = gr.optString("ad")
                    val icindekiler = ogeler(gr)
                    ModulKarti(guzelAd(KlasorAd[ad] ?: ad), if (icindekiler.size > 1) icindekiler.take(3).joinToString(" · ") { it.optString("ad") } else icindekiler[0].optString("ad"),
                        KlasorIkon[ad] ?: Icons.Filled.Widgets, GrupRenk[ad] ?: KaroKoyu, sayi = icindekiler.size) {
                        if (icindekiler.size == 1) icindekiler[0].let { menuAc(it.yerli(), it.optString("url"), it.optString("ad")) } else klasorAc(ad)
                    }
                }
                ModulKarti("Profil ve ayarlarım", "Şifre, cihaz, bildirim", Icons.Filled.AccountCircle, KaroGri) { ac("profil") }
                ModulKarti("Kullanıcı değiştir", "Oturumu kapat", Icons.Filled.SwitchAccount, KaroGri) { Oturum.cikis() }
            }
        }
    }
}

/** "MÜŞTERİ & KURYE" → "Müşteri & Kurye" */
private fun guzelAd(s: String): String = s.lowercase(TR).split(' ').joinToString(" ") { w -> w.replaceFirstChar { it.titlecase(TR) } }
    .replace("(z)", "(Z)")

private fun selamla(saat: String): String = when (saat.substring(11, 13).toIntOrNull() ?: 12) {
    in 5..11 -> "Günaydın"
    in 12..17 -> "İyi günler"
    else -> "İyi akşamlar"
}

@Composable
private fun BolumEtiketi(metin: String) {
    Text(metin, color = Murekkep, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 12.dp))
}

@Composable
private fun Metrik(baslik: String, deger: String, alt: String, ikon: ImageVector, renk: Color, modifier: Modifier, tikla: () -> Unit) {
    Column(
        modifier.fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Cizgi, RoundedCornerShape(12.dp))
            .clickable(onClick = tikla).padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(baslik, color = Soluk, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Box(Modifier.size(32.dp).background(renk.copy(alpha = 0.1f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Icon(ikon, null, tint = renk, modifier = Modifier.size(18.dp))
            }
        }
        Text(deger, color = Murekkep, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, letterSpacing = (-0.3).sp)
        Text(alt, color = Soluk, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
    }
}

/** Modül kartı: beyaz kart, renkli ikon kutusu, başlık + açıklama; üstüne gelince kenar vurgulanır */
@Composable
private fun ModulKarti(ad: String, alt: String?, ikon: ImageVector, renk: Color, sayi: Int = 0, vurgu: Boolean = false, tikla: () -> Unit) {
    val etkilesim = remember { MutableInteractionSource() }
    val ustunde by etkilesim.collectIsHoveredAsState()
    val sekil = RoundedCornerShape(12.dp)
    Column(
        Modifier.width(236.dp).height(132.dp).clip(sekil).background(Color.White)
            .border(if (ustunde) 1.5.dp else 1.dp, if (ustunde) renk.copy(alpha = 0.6f) else Cizgi, sekil)
            .hoverable(etkilesim).clickable(onClick = tikla).padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).background(if (vurgu) renk else renk.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(ikon, null, tint = if (vurgu) Color.White else renk, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.weight(1f))
            if (sayi > 1) Text("$sayi bölüm", fontSize = 11.sp, color = Soluk, fontWeight = FontWeight.Medium)
            else Icon(Icons.Filled.ChevronRight, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
        }
        Column {
            Text(ad, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Murekkep, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (alt != null) Text(alt, fontSize = 12.sp, color = Soluk, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/** Klasör (ör. Personel): içindeki bölümler kart olarak */
@Composable
fun MasaustuKlasor(grupAd: String, geri: () -> Unit, menuAc: (String?, String, String) -> Unit) {
    val gruplar by MasaustuMenu.gruplar.collectAsState()
    val grup = gruplar?.firstOrNull { it.optString("ad") == grupAd }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SayfaBasligi(guzelAd(KlasorAd[grupAd] ?: grupAd), grup?.let { "${ogeler(it).size} bölüm" }, geri)
        if (grup == null) Yukleniyor() else {
            val renk = GrupRenk[grupAd] ?: KaroKoyu
            FlowRow(Modifier.padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ogeler(grup).forEach { o ->
                    ModulKarti(o.optString("ad"), null, Ikonlar[o.optString("anahtar")] ?: Icons.Filled.Widgets, renk) {
                        menuAc(o.yerli(), o.optString("url"), o.optString("ad"))
                    }
                }
            }
        }
    }
}


/* ---------- Komut paleti (Ctrl+K) ve klavye kısayolları ---------- */

object Komut {
    val acik = MutableStateFlow(false)
    /** "satis", "masalar", "paket", "online", "ana", "yenile" */
    var calistir: ((String) -> Unit)? = null

    /** Pencerenin tuş olayları (bilgisayar programı çağırır). true = tüketildi */
    fun tus(e: androidx.compose.ui.input.key.KeyEvent): Boolean {
        if (e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return false
        val k = e.key
        val c = calistir ?: return false
        return when {
            e.isCtrlPressed && k == androidx.compose.ui.input.key.Key.K -> { acik.value = !acik.value; true }
            k == androidx.compose.ui.input.key.Key.Escape && acik.value -> { acik.value = false; true }
            k == androidx.compose.ui.input.key.Key.F1 -> { c("satis"); true }
            k == androidx.compose.ui.input.key.Key.F2 -> { c("masalar"); true }
            k == androidx.compose.ui.input.key.Key.F3 -> { c("paket"); true }
            k == androidx.compose.ui.input.key.Key.F4 -> { c("online"); true }
            k == androidx.compose.ui.input.key.Key.F5 -> { c("yenile"); true }
            k == androidx.compose.ui.input.key.Key.Home && e.isCtrlPressed -> { c("ana"); true }
            else -> false
        }
    }
}

@Composable
private fun Tus(metin: String, koyu: Boolean = false) {
    Text(metin, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = if (koyu) Color(0xFFD1D5DB) else Color(0xFF6B7280),
        modifier = Modifier.border(1.dp, if (koyu) Color(0xFF4B5563) else Cizgi, RoundedCornerShape(5.dp)).background(if (koyu) Color.Transparent else Color.White, RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 1.dp))
}

private data class KomutOge(val ad: String, val alt: String, val ikon: ImageVector, val tus: String?, val calis: () -> Unit)

private fun katla(s: String) = s.lowercase(TR).replace('ı', 'i').replace('ş', 's').replace('ğ', 'g').replace('ü', 'u').replace('ö', 'o').replace('ç', 'c').replace('İ', 'i')

@Composable
private fun KomutPaleti(
    gruplar: List<JSONObject>, kasaVar: Boolean, admin: Boolean, anahtarlar: Set<String>,
    anaEkran: () -> Unit, menuAc: (String?, String, String) -> Unit, kapat: () -> Unit,
) {
    var ara by remember { mutableStateOf("") }
    var secili by remember { mutableStateOf(0) }
    val odak = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { runCatching { odak.requestFocus() } }
    val hepsi = remember(gruplar, kasaVar, admin) {
        buildList {
            fun k(i: Int) { KasaBolum.sekme.value = i; Gezgin.git?.invoke("kasa") }
            if (kasaVar) {
                add(KomutOge("Satış ekranı", "Kasa", Icons.Filled.PointOfSale, "F1") { k(0) })
                add(KomutOge("Masalar", "Kasa", Icons.Filled.TableRestaurant, "F2") { k(1) })
                add(KomutOge("Paket · Al götür", "Kasa", Icons.Filled.DeliveryDining, "F3") { k(2) })
                add(KomutOge("Online siparişler", "Kasa", Icons.Filled.Public, "F4") { k(3) })
                add(KomutOge("Bugünkü satışlar", "Kasa", Icons.Filled.ReceiptLong, null) { k(4) })
            }
            add(KomutOge("Tüm menü", "Ana sayfa", Icons.Filled.Apps, "Ctrl Home") { anaEkran() })
            Hizlilar.filter { it.anahtar != "kasa" && (it.anahtar in anahtarlar || (it.anahtar == "patron" && admin)) }
                .forEach { h -> add(KomutOge(h.ad, "Hızlı işlem", h.ikon, null) { Gezgin.git?.invoke(h.rota) }) }
            gruplar.forEach { g ->
                val grupAd = guzelAd(KlasorAd[g.optString("ad")] ?: g.optString("ad"))
                ogeler(g).forEach { o -> add(KomutOge(o.optString("ad"), grupAd, Ikonlar[o.optString("anahtar")] ?: Icons.Filled.Widgets, null) { menuAc(o.yerli(), o.optString("url"), o.optString("ad")) }) }
            }
            add(KomutOge("Profil ve ayarlarım", "Hesap", Icons.Filled.AccountCircle, null) { Gezgin.git?.invoke("profil") })
            add(KomutOge("Kullanıcı değiştir", "Hesap", Icons.Filled.SwitchAccount, null) { Oturum.cikis() })
        }
    }
    val sonuc = remember(ara, hepsi) {
        val q = katla(ara.trim())
        if (q.isEmpty()) hepsi else hepsi.filter { katla(it.ad).contains(q) || katla(it.alt).contains(q) }
    }
    if (secili >= sonuc.size) secili = 0
    fun sec(o: KomutOge) { kapat(); o.calis() }

    Box(
        Modifier.fillMaxSize().background(Color(0x66111827)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = kapat),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier.padding(top = 90.dp).width(600.dp).shadow(24.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(Color.White)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
        ) {
            Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Search, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                androidx.compose.foundation.text.BasicTextField(
                    ara, { ara = it; secili = 0 }, singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, color = Murekkep, fontFamily = os.yaziTipi),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(Turuncu),
                    modifier = Modifier.weight(1f).focusRequester(odak).onPreviewKeyEvent { e ->
                        if (e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (e.key) {
                            androidx.compose.ui.input.key.Key.DirectionDown -> { if (sonuc.isNotEmpty()) secili = (secili + 1) % sonuc.size; true }
                            androidx.compose.ui.input.key.Key.DirectionUp -> { if (sonuc.isNotEmpty()) secili = (secili - 1 + sonuc.size) % sonuc.size; true }
                            androidx.compose.ui.input.key.Key.Enter, androidx.compose.ui.input.key.Key.NumPadEnter -> { sonuc.getOrNull(secili)?.let { sec(it) }; true }
                            androidx.compose.ui.input.key.Key.Escape -> { kapat(); true }
                            else -> false
                        }
                    },
                    decorationBox = { alan -> Box { if (ara.isEmpty()) Text("Ekran, rapor veya işlem adı yazın…", fontSize = 16.sp, color = Color(0xFF9CA3AF)); alan() } }
                )
                Tus("Esc")
            }
            HorizontalDivider(color = Cizgi)
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()).padding(8.dp)) {
                if (sonuc.isEmpty()) Text("Sonuç yok", color = Soluk, fontSize = 14.sp, modifier = Modifier.padding(16.dp))
                sonuc.take(40).forEachIndexed { i, o ->
                    val sec = i == secili
                    Row(
                        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp)).background(if (sec) TuruncuAcik else Color.Transparent)
                            .clickable { sec(o) }.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(30.dp).background(if (sec) Color.White else Color(0xFFF3F4F6), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                            Icon(o.ikon, null, tint = if (sec) Turuncu else Color(0xFF6B7280), modifier = Modifier.size(17.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(o.ad, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Murekkep, maxLines = 1)
                        Spacer(Modifier.width(8.dp))
                        Text(o.alt, fontSize = 12.sp, color = Soluk, maxLines = 1, modifier = Modifier.weight(1f))
                        if (o.tus != null) Tus(o.tus)
                    }
                }
            }
            HorizontalDivider(color = Cizgi)
            Row(Modifier.fillMaxWidth().background(Color(0xFFF9FAFB)).padding(horizontal = 18.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) { Tus("↑↓"); Spacer(Modifier.width(6.dp)); Text("seç", fontSize = 12.sp, color = Soluk) }
                Row(verticalAlignment = Alignment.CenterVertically) { Tus("Enter"); Spacer(Modifier.width(6.dp)); Text("aç", fontSize = 12.sp, color = Soluk) }
                Spacer(Modifier.weight(1f))
                Text("F1 Satış · F2 Masalar · F3 Paket · F4 Online · F5 Yenile", fontSize = 12.sp, color = Soluk)
            }
        }
    }
}
