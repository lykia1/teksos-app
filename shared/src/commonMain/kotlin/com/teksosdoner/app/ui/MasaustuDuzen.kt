@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.filled.Lock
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
    val kilitli by Kilit.kilitli.collectAsState()
    LaunchedEffect(ben?.optString("sube")) { MasaustuMenu.yukle() }
    LaunchedEffect(ben?.optString("sube")) { while (true) { MasaustuDurum.yenile(); kotlinx.coroutines.delay(30_000) } }
    LaunchedEffect(Unit) { Kilit.etkinlik(); while (true) { kotlinx.coroutines.delay(30_000); Kilit.denetle() } }
    var saat by remember { mutableStateOf(yerelZaman()) }
    LaunchedEffect(Unit) { while (true) { saat = yerelZaman(); kotlinx.coroutines.delay(15_000) } }

    val anahtarlar = gruplar.orEmpty().flatMap { gr -> gr.optJSONArray("ogeler").nesneler().map { it.optString("anahtar") } }.toSet()
    val grupAdlari = gruplar.orEmpty().filter { ogeler(it).isNotEmpty() }.map { it.optString("ad") }.toSet()
    val admin = ben?.optBoolean("admin") == true
    val kasaVar = "kasa" in anahtarlar
    fun kasaAc(i: Int) { KasaBolum.sekme.value = i; Gezgin.git?.invoke("kasa") }
    var pinKur by remember { mutableStateOf(false) }
    fun kilitle() { if (Kilit.pinVar()) Kilit.kilitle() else pinKur = true }

    val paletAcik by Komut.acik.collectAsState()
    LaunchedEffect(anahtarlar, admin) {
        Komut.calistir = { k -> when (k) {
            "satis" -> if (kasaVar) kasaAc(0); "masalar" -> if (kasaVar) kasaAc(1); "paket" -> if (kasaVar) kasaAc(2); "online" -> if (kasaVar) kasaAc(3)
            "ana" -> anaEkran()
            "yenile" -> { KasaBolum.yenile.value++ }
            "kilitle" -> kilitle()
        } }
    }
    Box(Modifier.fillMaxSize().pointerInput(Unit) {
        // Her dokunuş / fare hareketi etkinlik sayılır (otomatik kilit için)
        awaitPointerEventScope { while (true) { awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial); Kilit.etkinlik() } }
    }) {
        Row(Modifier.fillMaxSize().background(Zemin)) {
            // ---------- Sol menü ----------
            Column(
                Modifier.width(80.dp).fillMaxHeight().background(RayZemin).padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).clickable(onClick = anaEkran),
                    contentAlignment = Alignment.Center
                ) { os.Logo(Modifier.size(46.dp)) }
                Spacer(Modifier.height(10.dp))
                val kasada = rota == "kasa"
                val klasorde = rota?.startsWith("klasor") == true
                if (kasaVar) {
                    RailOge("Satış", Icons.Filled.PointOfSale, kasada && kasaSekme == 0) { kasaAc(0) }
                    RailOge("Masalar", Icons.Filled.TableRestaurant, kasada && kasaSekme == 1, durum?.masaDolu ?: 0) { kasaAc(1) }
                    RailOge("Paket", Icons.Filled.DeliveryDining, kasada && kasaSekme == 2, durum?.paket ?: 0) { kasaAc(2) }
                    RailOge("Online", Icons.Filled.Public, kasada && kasaSekme == 3, durum?.gelen ?: 0, uyari = true) { kasaAc(3) }
                }
                if ("siparisler" in anahtarlar || admin) RailOge("Siparişler", Icons.Filled.ReceiptLong, rota == "siparisler") { Gezgin.git?.invoke("siparisler") }
                if ("raporlar" in anahtarlar || admin) RailOge("Raporlar", Icons.Filled.Insights, rota == "raporlar" || rota == "patron") { Gezgin.git?.invoke(if (admin) "patron" else "raporlar") }
                if ("Personel" in grupAdlari) RailOge("Personel", Icons.Filled.Badge, klasorde && Gezgin.sonKlasor == "Personel") { Gezgin.sonKlasor = "Personel"; Gezgin.git?.invoke("klasor/" + urlKodla("Personel")) }
                if ("Menü" in grupAdlari) RailOge("Menü", Icons.Filled.RestaurantMenu, klasorde && Gezgin.sonKlasor == "Menü") { Gezgin.sonKlasor = "Menü"; Gezgin.git?.invoke("klasor/" + urlKodla("Menü")) }
                RailOge("Tümü", Icons.Filled.Apps, rota == null || rota == "baslangic" || (klasorde && Gezgin.sonKlasor !in setOf("Personel", "Menü"))) { Gezgin.sonKlasor = ""; anaEkran() }
                Spacer(Modifier.weight(1f))
                RailOge("Kilitle", Icons.Filled.Lock, false) { kilitle() }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                // ---------- Üst çubuk ----------
                Row(
                    Modifier.fillMaxWidth().height(64.dp).background(Color.White).padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.width(380.dp).height(42.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF4F4F5))
                            .clickable { Komut.acik.value = true }.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Search, null, tint = Color(0xFFA1A1AA), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Ekran, rapor veya işlem ara…", fontSize = 14.sp, color = Color(0xFFA1A1AA), modifier = Modifier.weight(1f), maxLines = 1)
                        Tus("Ctrl K")
                    }
                    Spacer(Modifier.weight(1f))
                    val d = durum
                    when {
                        d?.bagli == false -> DurumOge(Kirmizi, "Sunucuya ulaşılamıyor")
                        d?.kasa != null -> DurumOge(Color(0xFF22C55E), "Kasa açık · " + tl(d.kasa.optDouble("expected")))
                        d?.kasaGerekli == true -> DurumOge(Kirmizi, "Kasa kapalı")
                        d != null -> DurumOge(Color(0xFF22C55E), "Bağlı")
                    }
                    Spacer(Modifier.width(18.dp))
                    Text(saat.substring(11, 16), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Murekkep)
                    Spacer(Modifier.width(18.dp))
                    Box(Modifier.width(1.dp).height(30.dp).background(Cizgi))
                    Spacer(Modifier.width(10.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(10.dp)).clickable { Gezgin.git?.invoke("profil") }.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val ad = ben?.optString("ad").orEmpty()
                        Box(Modifier.size(38.dp).background(Color(0xFFFED7AA), CircleShape), contentAlignment = Alignment.Center) {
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
                Box(Modifier.weight(1f).fillMaxWidth()) { icerik() }
            }
        }
        if (paletAcik) KomutPaleti(gruplar.orEmpty(), kasaVar, admin, anahtarlar, anaEkran, menuAc) { Komut.acik.value = false }
        if (pinKur) PinKurPenceresi({ pinKur = false }) { pin -> Kilit.pinKaydet(pin); pinKur = false; Kilit.kilitle() }
        if (kilitli) KilitEkrani(ben?.optString("ad").orEmpty(), saat)
    }
}

private val RayZemin = Color(0xFF18181B)

@Composable
private fun RailOge(ad: String, ikon: ImageVector, secili: Boolean, sayi: Int = 0, uyari: Boolean = false, tikla: () -> Unit) {
    val etkilesim = remember { MutableInteractionSource() }
    val ustunde by etkilesim.collectIsHoveredAsState()
    Box(
        Modifier.size(width = 64.dp, height = 60.dp).clip(RoundedCornerShape(12.dp))
            .background(if (secili) Color(0xFFEA580C) else if (ustunde) Color(0xFF27272A) else Color.Transparent)
            .hoverable(etkilesim).clickable(onClick = tikla)
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(ikon, null, tint = if (secili) Color.White else Color(0xFFA1A1AA), modifier = Modifier.size(23.dp))
            Spacer(Modifier.height(4.dp))
            Text(ad, fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = if (secili) Color.White else Color(0xFFA1A1AA), maxLines = 1)
        }
        if (sayi > 0) Box(
            Modifier.align(Alignment.TopEnd).padding(top = 5.dp, end = 8.dp).heightIn(min = 17.dp).widthIn(min = 17.dp)
                .background(if (uyari) Color(0xFFEF4444) else if (secili) Color(0xFF18181B) else Color(0xFF52525B), RoundedCornerShape(9.dp)).padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) { Text(sayi.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
    }
}

/* ---------- Kasa kilidi (bu bilgisayara özel PIN) ---------- */

object Kilit {
    val kilitli = MutableStateFlow(false)
    private var son = 0L
    private const val SURE_MS = 15 * 60_000L
    fun pinVar() = !os.depo.metin("kasa_pin").isNullOrEmpty()
    fun pinKaydet(p: String) = os.depo.metinYaz("kasa_pin", p)
    fun dogru(p: String) = os.depo.metin("kasa_pin") == p
    fun kilitle() { kilitli.value = true }
    fun etkinlik() { son = simdiMs() }
    /** 15 dk işlem yoksa (PIN tanımlıysa) kendiliğinden kilitlenir */
    fun denetle() { if (pinVar() && son > 0 && simdiMs() - son > SURE_MS) kilitli.value = true }
}

@Composable
private fun PinTusTakimi(bas: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫")).forEach { satir ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                satir.forEach { t ->
                    Box(
                        Modifier.size(72.dp).clip(CircleShape).background(if (t.isEmpty()) Color.Transparent else Color(0xFF27272A))
                            .then(if (t.isEmpty()) Modifier else Modifier.clickable { bas(t) }),
                        contentAlignment = Alignment.Center
                    ) { Text(t, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Medium) }
                }
            }
        }
    }
}

@Composable
private fun PinNoktalari(n: Int, hata: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(4) { i ->
            Box(Modifier.size(16.dp).clip(CircleShape).background(if (hata) Color(0xFFEF4444) else if (i < n) Color(0xFFEA580C) else Color(0xFF3F3F46)))
        }
    }
}

private val RakamTuslari = listOf(
    androidx.compose.ui.input.key.Key.Zero, androidx.compose.ui.input.key.Key.One, androidx.compose.ui.input.key.Key.Two, androidx.compose.ui.input.key.Key.Three,
    androidx.compose.ui.input.key.Key.Four, androidx.compose.ui.input.key.Key.Five, androidx.compose.ui.input.key.Key.Six, androidx.compose.ui.input.key.Key.Seven,
    androidx.compose.ui.input.key.Key.Eight, androidx.compose.ui.input.key.Key.Nine,
)
private val NumpadTuslari = listOf(
    androidx.compose.ui.input.key.Key.NumPad0, androidx.compose.ui.input.key.Key.NumPad1, androidx.compose.ui.input.key.Key.NumPad2, androidx.compose.ui.input.key.Key.NumPad3,
    androidx.compose.ui.input.key.Key.NumPad4, androidx.compose.ui.input.key.Key.NumPad5, androidx.compose.ui.input.key.Key.NumPad6, androidx.compose.ui.input.key.Key.NumPad7,
    androidx.compose.ui.input.key.Key.NumPad8, androidx.compose.ui.input.key.Key.NumPad9,
)

@Composable
private fun KilitEkrani(ad: String, saat: String) {
    var pin by remember { mutableStateOf("") }
    var hata by remember { mutableStateOf(false) }
    fun bas(t: String) {
        hata = false
        pin = if (t == "⌫") pin.dropLast(1) else (pin + t).take(4)
        if (pin.length == 4) {
            if (Kilit.dogru(pin)) { Kilit.kilitli.value = false; Kilit.etkinlik() } else { hata = true; pin = "" }
        }
    }
    val odak = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { runCatching { odak.requestFocus() } }
    Box(
        Modifier.fillMaxSize().background(Color(0xFF09090B)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .focusRequester(odak).focusable()
            .onPreviewKeyEvent { e ->
                if (e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val r = RakamTuslari.indexOf(e.key).takeIf { it >= 0 } ?: NumpadTuslari.indexOf(e.key)
                when {
                    r >= 0 -> bas(r.toString())
                    e.key == androidx.compose.ui.input.key.Key.Backspace -> bas("⌫")
                }
                true
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(84.dp).clip(RoundedCornerShape(22.dp)).background(Color.White), contentAlignment = Alignment.Center) { os.Logo(Modifier.size(72.dp)) }
            Spacer(Modifier.height(22.dp))
            Text(saat.substring(11, 16), color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
            Text(gunAdi(saat.substring(0, 10)) + ", " + kisaTarih(saat.substring(0, 10)), color = Color(0xFFA1A1AA), fontSize = 15.sp)
            Spacer(Modifier.height(30.dp))
            Text("Kasa kilitli · $ad", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(if (hata) "PIN yanlış, tekrar deneyin" else "Açmak için 4 haneli PIN'i girin", color = if (hata) Color(0xFFF87171) else Color(0xFFA1A1AA), fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
            PinNoktalari(pin.length, hata)
            Spacer(Modifier.height(26.dp))
            PinTusTakimi(::bas)
            Spacer(Modifier.height(22.dp))
            Text("Kullanıcı değiştir", color = Color(0xFFFB923C), fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { Kilit.kilitli.value = false; Oturum.cikis() }.padding(horizontal = 12.dp, vertical = 8.dp))
        }
    }
}

@Composable
private fun PinKurPenceresi(kapat: () -> Unit, tamam: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var ilk by remember { mutableStateOf<String?>(null) }
    var hata by remember { mutableStateOf(false) }
    androidx.compose.ui.window.Dialog(onDismissRequest = kapat) {
        Column(Modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF18181B)).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (ilk == null) "Kasa kilidi PIN'i belirleyin" else "PIN'i tekrar girin", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(if (hata) "PIN'ler aynı değil, baştan girin" else "Bu bilgisayara özel. 15 dk işlem olmazsa kasa kendiliğinden kilitlenir.",
                color = if (hata) Color(0xFFF87171) else Color(0xFFA1A1AA), fontSize = 13.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp).widthIn(max = 280.dp))
            PinNoktalari(pin.length, false)
            Spacer(Modifier.height(22.dp))
            PinTusTakimi { t ->
                hata = false
                pin = if (t == "⌫") pin.dropLast(1) else (pin + t).take(4)
                if (pin.length == 4) {
                    val i = ilk
                    when {
                        i == null -> { ilk = pin; pin = "" }
                        i == pin -> tamam(pin)
                        else -> { hata = true; ilk = null; pin = "" }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Vazgeç", color = Color(0xFFA1A1AA), fontSize = 14.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = kapat).padding(10.dp))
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
        if (Kilit.kilitli.value) return false
        return when {
            e.isCtrlPressed && k == androidx.compose.ui.input.key.Key.L -> { c("kilitle"); true }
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
                Text("F1 Satış · F2 Masalar · F3 Paket · F4 Online · F5 Yenile · Ctrl+L Kilitle", fontSize = 12.sp, color = Soluk)
            }
        }
    }
}
