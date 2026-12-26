@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Public
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teksosdoner.app.Api
import com.teksosdoner.app.ApiHata
import com.teksosdoner.app.Oturum
import com.teksosdoner.app.TR
import com.teksosdoner.app.nesneler
import com.teksosdoner.app.tarihSaat
import com.teksosdoner.app.tl
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.teksosdoner.app.json.JSONArray
import com.teksosdoner.app.json.JSONObject

/* ============================== VERİ ============================== */

data class Secim(val id: Int, val ad: String, val fiyat: Double, val slot: String)

data class Kalem(
    val anahtar: String = rastgeleKimlik(),
    val urunId: Int, val ad: String, val adet: Double, val taban: Double,
    val secimler: List<Secim> = emptyList(), val cikar: List<String> = emptyList(), val not: String = "",
) {
    val birim: Double get() = taban + secimler.sumOf { it.fiyat }
    val tutar: Double get() = birim * adet
    fun json(): JSONObject = JSONObject().put("product_id", urunId).put("qty", adet).put("note", not)
        .put("options", JSONArray(secimler.map { JSONObject().put("id", it.id).put("slot", it.slot) }))
        .put("removed", JSONArray(cikar))
}

/** Kasanın açılışta aldığı menü + yardımcı eşlemeler. */
class KasaVeri(val j: JSONObject) {
    val urunler: List<JSONObject> = j.optJSONArray("products").nesneler()
    val urun: Map<Int, JSONObject> = urunler.associateBy { it.optInt("id") }
    val kategoriler: List<JSONObject> = j.optJSONArray("categories").nesneler()
    val katRenk: Map<Int, String> = kategoriler.associate { it.optInt("id") to it.optString("color") }
    val grup: Map<Int, JSONObject> = j.optJSONArray("option_groups").nesneler().associateBy { it.optInt("id") }
    val yontemler: List<JSONObject> = j.optJSONArray("methods").nesneler()
    val kanallar: List<JSONObject> = j.optJSONArray("channels").nesneler()
    val giderKat: List<JSONObject> = j.optJSONArray("expense_categories").nesneler()
    val altGrup: JSONObject = j.optJSONObject("sub_groups") ?: JSONObject()
    val admin: Boolean = j.optJSONObject("user")?.optString("role") == "admin"
    fun fiyat(p: JSONObject?, tip: String): Double = p?.optJSONObject("prices")?.optDouble(tip, p.optDouble("price")) ?: 0.0
    fun altGruplar(urunId: Int): List<Int> = altGrup.optJSONArray(urunId.toString())?.let { a -> (0 until a.length()).map { a.optInt(it) } } ?: emptyList()
}

/** Ekranda düzenlenen adisyon. */
class Adisyon {
    var tip by mutableStateOf("takeaway")
    var id by mutableIntStateOf(0)
    var no by mutableStateOf("")
    var masaId by mutableIntStateOf(0)
    var masaAd by mutableStateOf("")
    var ad by mutableStateOf("")
    var tel by mutableStateOf("")
    var adres by mutableStateOf("")
    var kanal by mutableIntStateOf(0)
    var not by mutableStateOf("")
    val kalemler = mutableStateListOf<Kalem>()
    val ara: Double get() = kalemler.sumOf { it.tutar }
    val adet: Int get() = kalemler.sumOf { it.adet }.toInt()

    fun sifirla(yeniTip: String = "takeaway") {
        tip = yeniTip; id = 0; no = ""; masaId = 0; masaAd = ""; ad = ""; tel = ""; adres = ""; kanal = 0; not = ""; kalemler.clear()
    }

    fun govde(ek: JSONObject.() -> Unit = {}): JSONObject = JSONObject().apply {
        if (id > 0) put("order_id", id)
        put("type", tip)
        if (tip == "table") put("table_id", masaId)
        put("items", JSONArray(kalemler.map { it.json() }))
        put("customer", JSONObject().put("name", ad).put("phone", tel).put("address", adres))
        if (tip == "delivery" && kanal > 0) put("channel_id", kanal)
        put("note", not)
        ek()
    }

    fun yukle(o: JSONObject, v: KasaVeri) {
        sifirla(o.optString("type", "takeaway"))
        id = o.optInt("id"); no = o.optString("order_no")
        masaId = o.optInt("table_id"); masaAd = o.optString("table_name").let { if (it == "null") "" else it }
        ad = o.optString("customer_name").let { if (it == "null") "" else it }
        tel = o.optString("customer_phone").let { if (it == "null") "" else it }
        adres = o.optString("customer_address").let { if (it == "null") "" else it }
        kanal = o.optInt("channel_id"); not = o.optString("note").let { if (it == "null") "" else it }
        o.optJSONArray("items").nesneler().forEach { i ->
            val sec = i.optJSONArray("options").nesneler().map { Secim(it.optInt("id"), it.optString("name"), it.optDouble("price"), it.optString("slot")) }
            val cik = i.optJSONArray("removed")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList()
            kalemler.add(Kalem(urunId = i.optInt("product_id"), ad = i.optString("name"), adet = i.optDouble("qty"),
                taban = i.optDouble("price") - sec.sumOf { it.fiyat }, secimler = sec, cikar = cik, not = i.optString("note").let { if (it == "null") "" else it }))
        }
    }

    fun tipDegis(yeni: String, v: KasaVeri) {
        tip = yeni
        val eski = kalemler.toList(); kalemler.clear()
        eski.forEach { k -> kalemler.add(k.copy(taban = v.urun[k.urunId]?.let { v.fiyat(it, yeni) } ?: k.taban)) }
    }
}

private fun para(d: Double) = String.format(US, "%.2f", d)
private val TipAd = mapOf("takeaway" to "Al götür", "table" to "Masa", "delivery" to "Paket")

/* ============================== EKRAN ============================== */

@Composable
fun KasaEkrani(geri: (() -> Unit)?, siparisAc: (Int) -> Unit) {
    val kapsam = rememberCoroutineScope()
    var veri by remember { mutableStateOf<KasaVeri?>(null) }
    var hata by remember { mutableStateOf<String?>(null) }
    var mesaj by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var durum by remember { mutableStateOf(JSONObject()) }
    var kasaDurum by remember { mutableStateOf<JSONObject?>(null) }
    var gelen by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var sekme by rememberSaveable { mutableIntStateOf(0) }
    var pencere by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }
    var menuAcik by remember { mutableStateOf(false) }
    var tukenen by remember { mutableStateOf<Set<Int>>(emptySet()) }
    val ad = remember { Adisyon() }
    val kapat = { pencere = null }

    suspend fun durumYenile() {
        runCatching { durum = Api.kasa("status") }
        runCatching { kasaDurum = Api.kasa("cash_status") }
    }
    suspend fun yukle() {
        try {
            val b = Api.kasa("bootstrap")
            veri = KasaVeri(b); hata = null
            durum = b
            tukenen = b.optJSONArray("products").nesneler().filter { it.optBoolean("sold_out") }.map { it.optInt("id") }.toSet()
            kasaDurum = Api.kasa("cash_status")
        } catch (e: ApiHata) { hata = e.message }
    }
    fun islem(blok: suspend () -> String?) {
        kapsam.launch {
            try { blok()?.let { mesaj = it to false } } catch (e: ApiHata) { mesaj = (e.message ?: "Hata") to true }
            durumYenile()
        }
    }

    LaunchedEffect(Unit) { yukle() }
    // Bilgisayarda kasa bölümü üst sekmelerden seçilir (Satış / Masalar / Paket / Online)
    val yenileSayac by KasaBolum.yenile.collectAsState()
    LaunchedEffect(yenileSayac) { if (yenileSayac > 0) { yukle(); MasaustuDurum.yenile() } }
    val disSekme by KasaBolum.sekme.collectAsState()
    LaunchedEffect(disSekme) { if (!os.telefon) sekme = disSekme }
    LaunchedEffect(sekme) { if (!os.telefon) { KasaBolum.sekme.value = sekme; MasaustuDurum.yenile() } }
    LaunchedEffect(veri != null) {
        while (veri != null) {
            runCatching { gelen = Api.kasa("incoming").optJSONArray("orders").nesneler() }
            delay(25_000)
        }
    }

    fun odemeAc(v: KasaVeri, tur: String?) {
        pencere = {
            OdemePenceresi(v, ad, kapat, ilkTur = tur) { siparis ->
                pencere = null
                val no = siparis.optString("order_no"); val sid = siparis.optInt("id")
                ad.sifirla()
                mesaj = "Satış tamamlandı · #$no · " + tl(siparis.optDouble("total")) to false
                if (v.j.optBoolean("auto_print")) os.fisYazdir(sid, false)
                kapsam.launch { durumYenile() }
            }
        }
    }

    // Otomatik ekran turu (yalnızca test): örnek sepet doldur, istenirse ödeme ekranını aç
    val turOrnek by KasaBolum.turOrnek.collectAsState()
    LaunchedEffect(turOrnek, veri) {
        val vv = veri ?: return@LaunchedEffect
        if (turOrnek > 0 && ad.kalemler.isEmpty()) {
            vv.urunler.filter { (it.optJSONArray("groups")?.length() ?: 0) == 0 && it.optInt("id") !in tukenen }.take(4).forEachIndexed { i, p ->
                ad.kalemler.add(Kalem(urunId = p.optInt("id"), ad = p.optString("name"), adet = if (i == 0) 2.0 else 1.0, taban = vv.fiyat(p, ad.tip)))
            }
        }
        if (turOrnek == 2) odemeAc(vv, "cash")
        if (turOrnek == 3) { pencere = null; ad.sifirla() }
    }
    val v = veri
    Ekran(if (os.telefon) "Kasa" else listOf("Satış", "Masalar", "Paket · Al götür", "Online siparişler", "Bugünkü satışlar").getOrElse(sekme) { "Kasa" }, altBaslik = when {
        ad.id > 0 -> TipAd[ad.tip] + (if (ad.masaAd.isNotEmpty()) " · " + ad.masaAd else "") + " · #" + ad.no
        else -> kasaDurum?.optJSONObject("session")?.let { "Kasa açık · beklenen nakit " + tl(it.optDouble("expected")) } ?: "Yeni satış"
    }, geri = if (os.telefon) geri else null, tamGenislik = true, baslikGoster = os.telefon || sekme != 0, eylemler = {
        if (gelen.isNotEmpty()) BadgedBox(badge = { Badge { Text(gelen.size.toString()) } }, modifier = Modifier.padding(end = 8.dp).clickable { sekme = 3 }) {
            Icon(Icons.Filled.Inbox, "Gelen siparişler")
        }
        IconButton(onClick = { kapsam.launch { yukle() } }) { Icon(Icons.Filled.Refresh, "Yenile") }
        Box {
            IconButton(onClick = { menuAcik = true }) { Icon(Icons.Filled.MoreVert, "Menü") }
            DropdownMenu(expanded = menuAcik, onDismissRequest = { menuAcik = false }) {
                DropdownMenuItem(text = { Text("Kasadan gider öde") }, onClick = { menuAcik = false; if (v != null) pencere = { GiderPenceresi(v, kapat) { g -> pencere = null; islem { Api.kasa("expense_add", g); "Gider kaydedildi." } } } })
                kasaDurum?.optJSONObject("session")?.let { s ->
                    DropdownMenuItem(text = { Text("Kasayı kapat (sayım)") }, onClick = { menuAcik = false; pencere = { KasaKapatPenceresi(s, kapat) { g -> pencere = null; islem { val r = Api.kasa("cash_close", g); "Kasa kapandı · fark " + tl(r.optDouble("diff")) } } } })
                }
            }
        }
    }) {
        when {
            v == null && hata != null -> HataKutusu(hata!!) { kapsam.launch { yukle() } }
            v == null -> Yukleniyor()
            kasaDurum?.optBoolean("required") == true && kasaDurum?.isNull("session") == true ->
                KasaAcilis(kasaDurum!!) { tutar -> islem { Api.kasa("cash_open", JSONObject().put("amount", tutar)); "Kasa açıldı." } }
            else -> Column(Modifier.fillMaxSize()) {
                if (os.telefon) ScrollableTabRow(selectedTabIndex = sekme, edgePadding = 8.dp, containerColor = Yuzey, contentColor = Turuncu) {
                    listOf("Satış" + if (ad.adet > 0) " (${ad.adet})" else "", "Masalar", "Paket · Al götür", "Gelen" + if (gelen.isNotEmpty()) " (${gelen.size})" else "", "Bugün").forEachIndexed { i, t ->
                        Tab(selected = sekme == i, onClick = { sekme = i }, text = { Text(t, fontWeight = if (sekme == i) FontWeight.Bold else FontWeight.Normal, maxLines = 1) })
                    }
                }
                MesajSeridi(mesaj?.first, mesaj?.second ?: false) { mesaj = null }
                when (sekme) {
                    0 -> SatisGorunumu(v, ad, tukenen,
                        tukendiDegis = { p ->
                            val yeni = p.optInt("id") !in tukenen
                            pencere = { OnayPenceresi(p.optString("name"), if (yeni) "“Tükendi” olarak işaretlensin mi? Kasada ve TV’de satışa kapanır." else "Tekrar satışa açılsın mı?", if (yeni) "Tükendi" else "Satışa aç", tehlikeli = yeni, kapat = kapat) {
                                pencere = null
                                tukenen = if (yeni) tukenen + p.optInt("id") else tukenen - p.optInt("id")
                                islem { Api.kasa("sold_out", JSONObject().put("product_id", p.optInt("id")).put("value", yeni)); null }
                            } }
                        },
                        ac = { pencere = it }, kapat = kapat,
                        kaydet = {
                            islem {
                                val r = Api.kasa("save", ad.govde())
                                val o = r.optJSONObject("order") ?: JSONObject()
                                val mesajMetin = (TipAd[ad.tip] ?: "") + " adisyonu kaydedildi · #" + o.optString("order_no")
                                ad.sifirla(); sekme = if (o.optString("type") == "table") 1 else 2
                                mesajMetin
                            }
                        },
                        odeme = { odemeAc(v, null) },
                        odemeTurlu = { tur -> odemeAc(v, tur) },
                        araclar = {
                            KasaArac(Icons.Filled.Refresh, "Yenile") { kapsam.launch { yukle() } }
                            KasaArac(Icons.Filled.Payments, "Kasadan gider öde") { pencere = { GiderPenceresi(v, kapat) { g -> pencere = null; islem { Api.kasa("expense_add", g); "Gider kaydedildi." } } } }
                            kasaDurum?.optJSONObject("session")?.let { s ->
                                KasaArac(Icons.Filled.Lock, "Kasayı kapat (sayım)") { pencere = { KasaKapatPenceresi(s, kapat) { g -> pencere = null; islem { val r = Api.kasa("cash_close", g); "Kasa kapandı · fark " + tl(r.optDouble("diff")) } } } }
                            }
                        },
                        iptal = {
                            pencere = { NedenPenceresi("Adisyon iptal", "#" + ad.no + " iptal edilecek.", kapat) { neden ->
                                pencere = null
                                islem { Api.kasa("cancel", JSONObject().put("order_id", ad.id).put("reason", neden)); ad.sifirla(); "Adisyon iptal edildi." }
                            } }
                        },
                        masaTasi = {
                            pencere = { MasaSecPenceresi(durum, ad.masaId, kapat) { hedef ->
                                pencere = null
                                islem {
                                    val r = Api.kasa("move_table", JSONObject().put("order_id", ad.id).put("table_id", hedef))
                                    r.optJSONObject("order")?.let { ad.yukle(it, v) }
                                    if (r.optBoolean("merged")) "Adisyonlar birleştirildi." else "Masa taşındı."
                                }
                            } }
                        },
                        yazdir = { os.fisYazdir(ad.id, false) },
                        mutfak = { os.fisYazdir(ad.id, true) },
                    )
                    1 -> MasalarGorunumu(durum) { t ->
                        if (t.optInt("order_id") > 0) islem { ad.yukle(Api.kasa("order", null, mapOf("id" to t.optInt("order_id").toString())).optJSONObject("order")!!, v); sekme = 0; null }
                        else { ad.sifirla("table"); ad.masaId = t.optInt("id"); ad.masaAd = t.optString("name"); sekme = 0 }
                    }
                    2 -> PaketGorunumu(durum,
                        ac = { id -> islem { ad.yukle(Api.kasa("order", null, mapOf("id" to id.toString())).optJSONObject("order")!!, v); sekme = 0; null } },
                        durumDegis = { id, d -> islem { Api.kasa("delivery_status", JSONObject().put("order_id", id).put("status", d)); null } },
                        yeni = { t -> ad.sifirla(t); sekme = 0 })
                    3 -> GelenGorunumu(gelen,
                        kabul = { id -> islem { val r = Api.kasa("incoming_accept", JSONObject().put("id", id)); gelen = gelen.filter { it.optInt("id") != id }
                            if (r.optBoolean("auto_print")) r.optJSONObject("order")?.let { os.fisYazdir(it.optInt("id"), true) }; "Sipariş kabul edildi, adisyon açıldı." } },
                        red = { o -> pencere = { NedenPenceresi("Siparişi reddet", o.optString("platform_name") + " · " + o.optString("customer_name"), kapat) { n ->
                            pencere = null; islem { Api.kasa("incoming_reject", JSONObject().put("id", o.optInt("id")).put("reason", n)); gelen = gelen.filter { it.optInt("id") != o.optInt("id") }; "Sipariş reddedildi." } } } })
                    else -> BugunGorunumu(siparisAc, yazdir = { os.fisYazdir(it, false) })
                }
            }
        }
    }
    pencere?.invoke()
}

/* ============================== KASA AÇILIŞ ============================== */

@Composable
private fun KasaAcilis(d: JSONObject, ac: (Double) -> Unit) {
    var tutar by remember { mutableStateOf(para(d.optDouble("suggest")).replace('.', ',')) }
    Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
        Kart(Modifier.widthIn(max = 420.dp)) {
            IkonRozet(Icons.Filled.Lock, Turuncu, 52)
            Spacer(Modifier.height(12.dp))
            Text("Kasa kapalı", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text("Satışa başlamadan önce çekmecedeki nakdi sayıp yazın.", color = Soluk)
            d.optJSONObject("last")?.let { Text("Son kapanış: " + tarihSaat(it.optString("closed_at")) + " · sayılan " + tl(it.optDouble("counted_cash")), color = Soluk, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp)) }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(tutar, { tutar = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Açılış nakdi (₺)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Button(onClick = { ac(tutar.replace(',', '.').toDoubleOrNull() ?: 0.0) }, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Turuncu)) {
                Text("Kasayı aç", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

/* ============================== SATIŞ ============================== */

@Composable
private fun SatisGorunumu(
    v: KasaVeri, ad: Adisyon, tukenen: Set<Int>, tukendiDegis: (JSONObject) -> Unit,
    ac: ((@Composable () -> Unit)) -> Unit, kapat: () -> Unit,
    kaydet: () -> Unit, odeme: () -> Unit, iptal: () -> Unit, masaTasi: () -> Unit, yazdir: () -> Unit, mutfak: () -> Unit,
    odemeTurlu: (String?) -> Unit = { odeme() }, araclar: @Composable ColumnScope.() -> Unit = {},
) {
    var kat by rememberSaveable { mutableIntStateOf(0) }
    var ara by rememberSaveable { mutableStateOf("") }
    var sepetAcik by remember { mutableStateOf(false) }
    val urunler = remember(kat, ara, v) {
        v.urunler.filter { p -> (kat == 0 || p.optInt("category_id") == kat) && (ara.isBlank() || p.optString("name").contains(ara.trim(), ignoreCase = true) || p.optString("sku") == ara.trim()) }
    }
    fun ekle(p: JSONObject) {
        val gruplar = p.optJSONArray("groups")?.length() ?: 0
        val icerik = p.optJSONArray("ingredients")?.length() ?: 0
        if (gruplar > 0 || icerik > 0) ac { SecenekPenceresi(v, p, ad.tip, null, kapat) { k -> ad.kalemler.add(k); kapat() } }
        else {
            val i = ad.kalemler.indexOfFirst { it.urunId == p.optInt("id") && it.secimler.isEmpty() && it.cikar.isEmpty() && it.not.isEmpty() }
            if (i >= 0) ad.kalemler[i] = ad.kalemler[i].let { it.copy(adet = it.adet + 1) }
            else ad.kalemler.add(Kalem(urunId = p.optInt("id"), ad = p.optString("name"), adet = 1.0, taban = v.fiyat(p, ad.tip)))
        }
    }
    if (!os.telefon) {
        SatisMasaustu(v, ad, tukenen, urunler, kat, { kat = it }, ara, { ara = it }, ::ekle, tukendiDegis, araclar) {
            MasaustuAdisyon(v, ad, ac, kapat, kaydet, odemeTurlu, iptal, masaTasi, yazdir, mutfak)
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val genis = maxWidth >= 760.dp
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                SiparisBasligi(v, ad)
                LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { Cip2(kat == 0, "Tümü") { kat = 0 } }
                    items(v.kategoriler, key = { it.optInt("id") }) { c -> Cip2(kat == c.optInt("id"), c.optString("name")) { kat = c.optInt("id") } }
                }
                OutlinedTextField(ara, { ara = it }, placeholder = { Text("Ürün ara / barkod") }, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = { if (ara.isNotEmpty()) IconButton(onClick = { ara = "" }) { Icon(Icons.Filled.Close, "Temizle") } },
                    shape = RoundedCornerShape(14.dp), colors = alanRenkleri(), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(if (genis) 132.dp else 104.dp),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = if (genis) 16.dp else 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)
                ) {
                    gridItems(urunler, key = { it.optInt("id") }) { p ->
                        val yok = p.optInt("id") in tukenen
                        val renk = renkCoz(v.katRenk[p.optInt("category_id")], Turuncu)
                        val sepette = ad.kalemler.filter { it.urunId == p.optInt("id") }.sumOf { it.adet }
                        Box(
                            Modifier.height(if (genis) 96.dp else 88.dp).background(if (yok) Yuzey2 else Yuzey, RoundedCornerShape(14.dp))
                                .border(if (sepette > 0) 2.dp else 1.dp, if (sepette > 0) Turuncu else Cizgi, RoundedCornerShape(14.dp))
                                .combinedClickable(onClick = { if (!yok) ekle(p) }, onLongClick = { tukendiDegis(p) })
                        ) {
                            Box(Modifier.padding(start = 8.dp, top = 8.dp).size(width = 22.dp, height = 4.dp).background(renk, RoundedCornerShape(2.dp)))
                            Column(Modifier.fillMaxSize().padding(start = 9.dp, end = 9.dp, top = 16.dp, bottom = 8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Text(p.optString("name"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 15.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, color = if (yok) Soluk else Murekkep)
                                Text(if (yok) "TÜKENDİ" else tl(v.fiyat(p, ad.tip)), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = if (yok) Kirmizi else Murekkep)
                            }
                            if (sepette > 0) Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(22.dp).background(Turuncu, CircleShape), contentAlignment = Alignment.Center) {
                                Text(sepette.toInt().toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            if (genis) Box(Modifier.width(370.dp).fillMaxHeight().background(Yuzey)) {
                SepetPaneli(v, ad, ac, kapat, kaydet, odeme, iptal, masaTasi, yazdir, mutfak)
            }
        }
        if (!genis) {
            if (ad.kalemler.isNotEmpty()) Button(
                onClick = { sepetAcik = true }, colors = ButtonDefaults.buttonColors(containerColor = Koyu), shape = RoundedCornerShape(18.dp),
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp).height(60.dp)
            ) {
                Icon(Icons.Filled.ShoppingCart, null); Spacer(Modifier.width(10.dp))
                Text("${ad.adet} ürün", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(tl(ad.ara), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
            if (sepetAcik) ModalBottomSheet(onDismissRequest = { sepetAcik = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Yuzey) {
                Box(Modifier.fillMaxHeight(0.92f)) {
                    SepetPaneli(v, ad, ac, kapat, kaydet = { sepetAcik = false; kaydet() }, odeme = { sepetAcik = false; odeme() }, iptal = { sepetAcik = false; iptal() },
                        masaTasi = { sepetAcik = false; masaTasi() }, yazdir = yazdir, mutfak = mutfak)
                }
            }
        }
    }
}

@Composable
private fun SiparisBasligi(v: KasaVeri, ad: Adisyon) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        if (ad.id == 0) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf("takeaway", "table", "delivery").forEachIndexed { i, t ->
                    SegmentedButton(selected = ad.tip == t, onClick = { if (t != "table") { ad.masaId = 0; ad.masaAd = "" }; ad.tipDegis(t, v) },
                        shape = SegmentedButtonDefaults.itemShape(i, 3),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = TuruncuAcik, activeContentColor = Turuncu)) {
                        Text(TipAd[t] + if (t == "table" && ad.masaAd.isNotEmpty()) " · " + ad.masaAd else "", maxLines = 1)
                    }
                }
            }
            if (ad.tip == "table" && ad.masaId == 0) Text("Masalar sekmesinden bir masa seçin.", color = Sari, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }
        if (ad.tip == "delivery") MusteriAlani(v, ad)
    }
}

@Composable
private fun MusteriAlani(v: KasaVeri, ad: Adisyon) {
    var oneriler by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    LaunchedEffect(ad.tel) {
        val t = ad.tel.filter { it.isDigit() }
        if (t.length >= 4 && ad.id == 0) { delay(350); oneriler = runCatching { Api.kasa("customer_lookup", null, mapOf("phone" to t)).optJSONArray("customers").nesneler() }.getOrDefault(emptyList()) }
        else oneriler = emptyList()
    }
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(ad.tel, { ad.tel = it }, label = { Text("Telefon") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = alanRenkleri(), modifier = Modifier.weight(1f))
            OutlinedTextField(ad.ad, { ad.ad = it }, label = { Text("Ad") }, singleLine = true, colors = alanRenkleri(), modifier = Modifier.weight(1f))
        }
        oneriler.filter { it.optString("phone") != ad.tel }.take(4).forEach { c ->
            Row(Modifier.fillMaxWidth().background(MaviAcik, RoundedCornerShape(10.dp)).clickable {
                ad.tel = c.optString("phone"); ad.ad = c.optString("name"); if (c.optString("address").isNotEmpty() && c.optString("address") != "null") ad.adres = c.optString("address"); oneriler = emptyList()
            }.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text(c.optString("name") + " · " + c.optString("phone"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Text("${c.optInt("order_count")} sipariş", color = Soluk, fontSize = 12.sp)
            }
        }
        OutlinedTextField(ad.adres, { ad.adres = it }, label = { Text("Adres (harita linki de olur)") }, minLines = 2, colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
        if (v.kanallar.isNotEmpty()) LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { Cip2(ad.kanal == 0, "Telefon / kendi") { ad.kanal = 0 } }
            items(v.kanallar) { c -> Cip2(ad.kanal == c.optInt("id"), c.optString("name")) { ad.kanal = c.optInt("id") } }
        }
    }
}

@Composable
private fun SepetPaneli(
    v: KasaVeri, ad: Adisyon, ac: ((@Composable () -> Unit)) -> Unit, kapat: () -> Unit,
    kaydet: () -> Unit, odeme: () -> Unit, iptal: () -> Unit, masaTasi: () -> Unit, yazdir: () -> Unit, mutfak: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (ad.id > 0) "Adisyon #" + ad.no else "Sepet", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(TipAd[ad.tip] + (if (ad.masaAd.isNotEmpty()) " · " + ad.masaAd else "") + (if (ad.ad.isNotEmpty()) " · " + ad.ad else ""), color = Soluk, fontSize = 12.sp)
            }
            if (ad.id > 0) {
                IconButton(onClick = yazdir) { Icon(Icons.Filled.Print, "Adisyon yazdır") }
                if (ad.tip == "table") IconButton(onClick = masaTasi) { Icon(Icons.Filled.TableRestaurant, "Masa taşı") }
                IconButton(onClick = { ad.sifirla() }) { Icon(Icons.Filled.Close, "Adisyonu kapat (yeni satış)") }
            } else if (ad.kalemler.isNotEmpty()) IconButton(onClick = { ad.kalemler.clear() }) { Icon(Icons.Filled.Delete, "Sepeti boşalt", tint = Soluk) }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (ad.kalemler.isEmpty()) item {
                if (os.telefon) Text("Sepet boş. Ürüne dokunarak ekleyin.", color = Soluk, modifier = Modifier.padding(16.dp))
                else Column(Modifier.fillMaxWidth().padding(top = 70.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(96.dp).background(TuruncuAcik, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ShoppingCart, null, tint = Turuncu, modifier = Modifier.size(46.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Adisyon boş", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Murekkep)
                    Text("Soldan ürüne tıklayarak ekleyin.\nÜrüne basılı tutarak “tükendi” yapabilirsiniz.", color = Soluk, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
                }
            }
            items(ad.kalemler, key = { it.anahtar }) { k ->
                Row(Modifier.fillMaxWidth().background(if (os.telefon) Zemin else Yuzey2, RoundedCornerShape(12.dp)).clickable {
                    val p = v.urun[k.urunId]
                    if (p != null && ((p.optJSONArray("groups")?.length() ?: 0) > 0 || (p.optJSONArray("ingredients")?.length() ?: 0) > 0))
                        ac { SecenekPenceresi(v, p, ad.tip, k, kapat) { yeni -> val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) ad.kalemler[i] = yeni.copy(anahtar = k.anahtar); kapat() } }
                    else ac { FormPenceresi(k.ad, listOf(Alan("not", "Not (mutfağa)", deger = k.not)), kapat = kapat) { m -> val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) ad.kalemler[i] = k.copy(not = m["not"].orEmpty()); kapat() } }
                }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(k.ad, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        val alt = k.secimler.map { it.ad + if (it.fiyat > 0) " +" + tl(it.fiyat) else "" } + k.cikar.map { "−$it" } + listOfNotNull(k.not.ifEmpty { null }?.let { "📝 $it" })
                        if (alt.isNotEmpty()) Text(alt.joinToString(" · "), color = Soluk, fontSize = 11.sp, lineHeight = 13.sp)
                        Text(tl(k.tutar), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    IconButton(onClick = { val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) { if (k.adet <= 1) ad.kalemler.removeAt(i) else ad.kalemler[i] = k.copy(adet = k.adet - 1) } }, modifier = Modifier.size(36.dp)) {
                        Icon(if (k.adet <= 1) Icons.Filled.Delete else Icons.Filled.Remove, "Azalt", tint = Soluk)
                    }
                    Text(if (k.adet % 1.0 == 0.0) k.adet.toInt().toString() else String.format(TR, "%.2f", k.adet), fontWeight = FontWeight.ExtraBold, modifier = Modifier.widthIn(min = 22.dp), textAlign = TextAlign.Center)
                    IconButton(onClick = { val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) ad.kalemler[i] = k.copy(adet = k.adet + 1) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Add, "Artır", tint = Turuncu)
                    }
                }
            }
            if (ad.kalemler.isNotEmpty()) item {
                OutlinedTextField(ad.not, { ad.not = it }, label = { Text("Adisyon notu") }, singleLine = true, colors = alanRenkleri(), modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            }
        }
        Column(Modifier.fillMaxWidth().background(Yuzey).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Toplam", color = Soluk, modifier = Modifier.weight(1f))
                Text(tl(ad.ara), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            }
            val bos = ad.kalemler.isEmpty() || (ad.tip == "table" && ad.masaId == 0)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (ad.tip != "takeaway" || ad.id > 0) OutlinedButton(onClick = kaydet, enabled = !bos, modifier = Modifier.weight(1f).height(54.dp), shape = RoundedCornerShape(14.dp)) {
                    Text(if (ad.id > 0) "Güncelle" else "Kaydet", fontWeight = FontWeight.Bold, color = if (bos) Soluk else Murekkep)
                }
                Button(onClick = odeme, enabled = !bos, modifier = Modifier.weight(1.4f).height(54.dp), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Yesil)) { Text("Ödeme al", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) }
            }
            if (ad.id > 0) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = mutfak, modifier = Modifier.weight(1f)) { Text("Mutfak fişi", color = Mavi) }
                TextButton(onClick = iptal, modifier = Modifier.weight(1f)) { Text("Adisyonu iptal et", color = Kirmizi) }
            }
        }
    }
}

/* ============================== SEÇENEKLER ============================== */

@Composable
private fun SecenekPenceresi(v: KasaVeri, p: JSONObject, tip: String, mevcut: Kalem?, kapat: () -> Unit, tamam: (Kalem) -> Unit) {
    val pid = p.optInt("id")
    val gruplar = p.optJSONArray("groups")?.let { a -> (0 until a.length()).mapNotNull { v.grup[a.optInt(it)] } } ?: emptyList()
    val tekrar = p.optJSONObject("repeat") ?: JSONObject()
    val icerik = p.optJSONArray("ingredients")?.let { a -> (0 until a.length()).map { a.optString(it) } } ?: emptyList()
    val secili = remember { mutableStateMapOf<String, List<Int>>().apply { mevcut?.secimler?.groupBy { it.slot }?.forEach { (s, l) -> put(s, l.map { it.id }) } } }
    var cikar by remember { mutableStateOf(mevcut?.cikar?.toSet() ?: emptySet()) }
    var not by remember { mutableStateOf(mevcut?.not ?: "") }
    var adet by remember { mutableIntStateOf(mevcut?.adet?.toInt()?.coerceAtLeast(1) ?: 1) }
    var uyari by remember { mutableStateOf<String?>(null) }

    fun secenek(g: JSONObject, id: Int): JSONObject? = g.optJSONArray("options").nesneler().firstOrNull { it.optInt("id") == id }
    fun dokun(slot: String, g: JSONObject, o: JSONObject) {
        val l = secili[slot].orEmpty(); val id = o.optInt("id"); val max = g.optInt("max")
        if (id in l) {
            secili[slot] = l - id
            secili.keys.filter { it.startsWith("$slot>$id>") }.forEach { secili.remove(it) }
        } else if (max == 1) {
            l.forEach { eski -> secili.keys.filter { it.startsWith("$slot>$eski>") }.forEach { secili.remove(it) } }
            secili[slot] = listOf(id)
        } else if (max > 0 && l.size >= max) uyari = "“${g.optString("name")}” için en fazla $max seçim yapılabilir."
        else secili[slot] = l + id
        if (uyari != null && !(max > 0 && l.size >= max && id !in l)) uyari = null
    }
    // Sıralı slot listesi: üst slot, ardından seçilen ürün-seçeneklerinin alt slotları
    data class Slot(val anahtar: String, val g: JSONObject, val etiket: String, val alt: Boolean)
    val slotlar = buildList<Slot> {
        gruplar.forEach { g ->
            val n = tekrar.optInt(g.optInt("id").toString(), 1).coerceAtLeast(1)
            for (k in 1..n) {
                val s = "${g.optInt("id")}:$k"
                add(Slot(s, g, (if (n > 1) "$k. " else "") + g.optString("name"), false))
                secili[s].orEmpty().forEach { oid ->
                    val o = secenek(g, oid)
                    val altPid = o?.optInt("product_id") ?: 0
                    if (altPid > 0) v.altGruplar(altPid).mapNotNull { v.grup[it] }.forEach { ag ->
                        add(Slot("$s>$oid>${ag.optInt("id")}", ag, "↳ " + o!!.optString("name") + " · " + ag.optString("name"), true))
                    }
                }
            }
        }
    }
    val ekFiyat = slotlar.sumOf { sl -> secili[sl.anahtar].orEmpty().sumOf { secenek(sl.g, it)?.optDouble("price") ?: 0.0 } }
    val taban = v.fiyat(p, tip)

    AlertDialog(
        onDismissRequest = kapat,
        title = {
            Column {
                Text(p.optString("name"), fontWeight = FontWeight.ExtraBold)
                Text(tl((taban + ekFiyat) * adet), color = Turuncu, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                slotlar.forEach { sl ->
                    val g = sl.g; val min = g.optInt("min"); val max = g.optInt("max"); val n = secili[sl.anahtar].orEmpty().size
                    Column(if (sl.alt) Modifier.padding(start = 12.dp) else Modifier) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(sl.etiket, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(when { min > 0 && n < min -> "zorunlu"; max > 0 -> "$n/$max"; else -> "isteğe bağlı" }, fontSize = 11.sp, color = if (min > 0 && n < min) Kirmizi else Soluk)
                        }
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            g.optJSONArray("options").nesneler().forEach { o ->
                                val s = o.optInt("id") in secili[sl.anahtar].orEmpty()
                                FilterChip(selected = s, onClick = { dokun(sl.anahtar, g, o) },
                                    label = { Text((if (g.optBoolean("removal")) "Çıkar: " else "") + o.optString("name") + if (o.optDouble("price") > 0) " +" + tl(o.optDouble("price")) else "") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TuruncuAcik, selectedLabelColor = Turuncu))
                            }
                        }
                    }
                }
                if (icerik.isNotEmpty()) Column {
                    Text("İçindekiler (çıkarmak için dokunun)", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        icerik.forEach { m ->
                            FilterChip(selected = m in cikar, onClick = { cikar = if (m in cikar) cikar - m else cikar + m },
                                label = { Text(if (m in cikar) "− $m" else m) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = KirmiziAcik, selectedLabelColor = Kirmizi))
                        }
                    }
                }
                OutlinedTextField(not, { not = it }, label = { Text("Not (mutfağa)") }, singleLine = true, colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    OutlinedIconButton(onClick = { if (adet > 1) adet-- }) { Icon(Icons.Filled.Remove, "Azalt") }
                    Text(adet.toString(), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, modifier = Modifier.padding(horizontal = 20.dp))
                    OutlinedIconButton(onClick = { adet++ }) { Icon(Icons.Filled.Add, "Artır") }
                }
                uyari?.let { Text(it, color = Kirmizi, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            Button(onClick = {
                val eksik = slotlar.firstOrNull { !it.alt && secili[it.anahtar].orEmpty().size < it.g.optInt("min") }
                if (eksik != null) uyari = "“${eksik.etiket}” seçimi zorunlu."
                else {
                val sec = slotlar.flatMap { sl -> secili[sl.anahtar].orEmpty().mapNotNull { id -> secenek(sl.g, id)?.let { o ->
                    Secim(id, (if (sl.alt) "↳ " else "") + (if (sl.g.optBoolean("removal")) "Çıkar: " else "") + o.optString("name"), o.optDouble("price"), sl.anahtar) } } }
                tamam(Kalem(urunId = pid, ad = p.optString("name"), adet = adet.toDouble(), taban = taban, secimler = sec, cikar = icerik.filter { it in cikar }, not = not.trim()))
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Turuncu)) { Text(if (mevcut == null) "Sepete ekle" else "Güncelle", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = kapat) { Text("Vazgeç", color = Soluk) } }
    )
}

/* ============================== ÖDEME ============================== */

@Composable
private fun OdemePenceresi(v: KasaVeri, ad: Adisyon, kapat: () -> Unit, ilkTur: String? = null, bitti: (JSONObject) -> Unit) {
    val kapsam = rememberCoroutineScope()
    var ara by remember { mutableDoubleStateOf(ad.ara) }
    var kampanyalar by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var sadakat by remember { mutableStateOf<JSONObject?>(null) }
    var kampanya by remember { mutableIntStateOf(0) }
    var sadakatKullan by remember { mutableStateOf(false) }
    var kod by remember { mutableStateOf("") }
    var elle by remember { mutableStateOf("") }
    val odemeler = remember { mutableStateListOf<Pair<Int, Double>>() }
    var alinan by remember { mutableStateOf("") }
    var hata by remember { mutableStateOf<String?>(null) }
    var calisiyor by remember { mutableStateOf(false) }
    val ref = remember { rastgeleKimlik() }

    suspend fun kampanyaHesapla() {
        runCatching {
            val r = Api.kasa("campaign_eval", JSONObject().put("type", ad.tip).put("phone", ad.tel).put("code", kod)
                .put("items", JSONArray(ad.kalemler.map { JSONObject().put("product_id", it.urunId).put("qty", it.adet).put("price", it.birim) })))
            kampanyalar = r.optJSONArray("campaigns").nesneler()
            sadakat = r.optJSONObject("loyalty")?.takeIf { it.optBoolean("reward") }
            if (kampanya == 0) kampanyalar.firstOrNull { it.optBoolean("auto") }?.let { kampanya = it.optInt("id") }
            if (kampanya != 0 && kampanyalar.none { it.optInt("id") == kampanya }) kampanya = 0
        }
    }
    var hazir by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { kampanyaHesapla(); hazir = true }

    val kampInd = kampanyalar.firstOrNull { it.optInt("id") == kampanya }?.optDouble("discount") ?: 0.0
    val sadInd = if (sadakatKullan) sadakat?.optDouble("reward_amount") ?: 0.0 else 0.0
    val elleInd = elle.replace(',', '.').toDoubleOrNull() ?: 0.0
    val indirim = kotlin.math.round(minOf(ara, kampInd + sadInd + elleInd) * 100) / 100.0
    val toplam = kotlin.math.round((ara - indirim) * 100) / 100.0
    val odenen = kotlin.math.round(odemeler.sumOf { it.second } * 100) / 100.0
    val kalan = kotlin.math.round((toplam - odenen) * 100) / 100.0
    // Bilgisayarda "Nakit" / "Kart" düğmesiyle açıldıysa tutarın tamamı o yönteme yazılır
    LaunchedEffect(hazir) {
        if (hazir && ilkTur != null && odemeler.isEmpty()) {
            val m = v.yontemler.filter { it.optString("kind") == ilkTur }.let { l -> l.firstOrNull { it.optString("name").contains("Kredi", true) } ?: l.firstOrNull() }
            if (m != null && toplam > 0) odemeler.add(m.optInt("id") to toplam)
        }
    }
    val nakitVar = odemeler.any { o -> v.yontemler.firstOrNull { it.optInt("id") == o.first }?.optString("kind") == "cash" }

    fun tamamla() {
        if (calisiyor) return
        calisiyor = true; hata = null
        kapsam.launch {
            try {
                val g = ad.govde {
                    put("discount", indirim)
                    put("campaign_id", kampanya)
                    put("loyalty_use", sadakatKullan)
                    put("client_ref", ref)
                    put("payments", JSONArray(odemeler.map { JSONObject().put("method_id", it.first).put("amount", it.second) }))
                }
                bitti(Api.kasa("checkout", g).optJSONObject("order") ?: JSONObject())
            } catch (e: ApiHata) { hata = e.message } finally { calisiyor = false }
        }
    }

    if (!os.telefon) {
        MasaustuOdeme(
            v, ad, ara, toplam, indirim, kalan, odemeler, kampanyalar, kampanya, { kampanya = it }, kod, { kod = it }, { kapsam.launch { kampanyaHesapla() } },
            sadakat, sadakatKullan, { sadakatKullan = it }, elle, { elle = it }, alinan, { alinan = it }, nakitVar, hata, calisiyor, kapat, ::tamamla,
        )
        return
    }
    AlertDialog(
        onDismissRequest = { if (!calisiyor) kapat() },
        title = { Text("Ödeme · " + TipAd[ad.tip], fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(Modifier.heightIn(max = 600.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BilgiSatir("Ara toplam", tl(ara))
                if (kampanyalar.isNotEmpty()) Column {
                    Text("Kampanya", fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Cip2(kampanya == 0, "Yok") { kampanya = 0 }
                        kampanyalar.forEach { c -> Cip2(kampanya == c.optInt("id"), c.optString("name") + " −" + tl(c.optDouble("discount"))) { kampanya = c.optInt("id") } }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(kod, { kod = it.uppercase(TR) }, label = { Text("Kupon kodu") }, singleLine = true, colors = alanRenkleri(), modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { kapsam.launch { kampanyaHesapla() } }) { Text("Uygula") }
                }
                sadakat?.let { s ->
                    Row(Modifier.fillMaxWidth().background(YesilAcik, RoundedCornerShape(12.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("🎁 Sadakat ödülü hazır", fontWeight = FontWeight.Bold, color = Yesil)
                            Text(s.optString("reward_text") + " · −" + tl(s.optDouble("reward_amount")), fontSize = 12.sp)
                        }
                        Switch(checked = sadakatKullan, onCheckedChange = { sadakatKullan = it }, colors = SwitchDefaults.colors(checkedTrackColor = Yesil))
                    }
                }
                OutlinedTextField(elle, { elle = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Ek indirim (₺)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
                if (indirim > 0) BilgiSatir("İndirim", "−" + tl(indirim), renk = Kirmizi)
                Row(Modifier.fillMaxWidth().background(Koyu, RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ödenecek", color = Color(0xFFD6D3D1), modifier = Modifier.weight(1f))
                    Text(tl(toplam), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                }
                Text("Ödeme yöntemi " + if (odemeler.isEmpty()) "(dokununca kalan tutar eklenir)" else "", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    v.yontemler.forEach { m ->
                        Button(onClick = { if (kalan > 0) odemeler.add(m.optInt("id") to kalan) }, enabled = kalan > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = if (m.optString("kind") == "cash") Yesil else Mavi), shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(50.dp)) { Text(m.optString("name"), fontWeight = FontWeight.Bold) }
                    }
                }
                odemeler.forEachIndexed { i, (mid, tutar) ->
                    var duzen by remember(i, mid) { mutableStateOf(para(tutar).replace('.', ',')) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(v.yontemler.firstOrNull { it.optInt("id") == mid }?.optString("name") ?: "?", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        OutlinedTextField(duzen, { y -> duzen = y.filter { c -> c.isDigit() || c == ',' || c == '.' }; y.replace(',', '.').toDoubleOrNull()?.let { odemeler[i] = mid to it } },
                            singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = alanRenkleri(), modifier = Modifier.width(120.dp))
                        IconButton(onClick = { odemeler.removeAt(i) }) { Icon(Icons.Filled.Close, "Kaldır", tint = Soluk) }
                    }
                }
                if (kalan > 0.009 && odemeler.isNotEmpty()) Text("Kalan: " + tl(kalan), color = Sari, fontWeight = FontWeight.Bold)
                if (kalan < -0.009) Text("Fazla: " + tl(-kalan) + " — tutarları düzeltin", color = Kirmizi, fontWeight = FontWeight.Bold)
                if (nakitVar) {
                    val nakit = odemeler.filter { o -> v.yontemler.firstOrNull { it.optInt("id") == o.first }?.optString("kind") == "cash" }.sumOf { it.second }
                    Text("Para üstü hesabı", fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(50, 100, 200, 500, 1000).filter { it >= nakit }.take(4).forEach { b -> Cip2(alinan == b.toString(), "$b ₺") { alinan = b.toString() } }
                    }
                    OutlinedTextField(alinan, { alinan = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Müşteriden alınan nakit") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
                    alinan.replace(',', '.').toDoubleOrNull()?.takeIf { it >= nakit }?.let { Text("Para üstü: " + tl(it - nakit), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Yesil) }
                }
                hata?.let { Text(it, color = Kirmizi, fontWeight = FontWeight.SemiBold) }
            }
        },
        confirmButton = {
            Button(onClick = { tamamla() }, enabled = odemeler.isNotEmpty() && kotlin.math.abs(kalan) < 0.01 && !calisiyor,
                colors = ButtonDefaults.buttonColors(containerColor = Yesil), modifier = Modifier.height(50.dp)) {
                if (calisiyor) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Tahsil et · " + tl(toplam), fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = { TextButton(onClick = kapat, enabled = !calisiyor) { Text("Vazgeç", color = Soluk) } }
    )
}

/* ============================== MASALAR / PAKET / GELEN / BUGÜN ============================== */

@Composable
private fun MasalarGorunumu(durum: JSONObject, sec: (JSONObject) -> Unit) {
    val masalar = durum.optJSONArray("tables").nesneler()
    if (!os.telefon) { MasaPlani(masalar, sec); return }
    LazyColumn(contentPadding = PaddingValues(if (os.telefon) 12.dp else 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        if (masalar.isEmpty()) item { BosKutu("Masa tanımlı değil.") }
        masalar.groupBy { it.optString("area").let { a -> if (a.isEmpty() || a == "null") "Salon" else a } }.forEach { (bolge, l) ->
            item { BolumBaslik(bolge + " · " + l.count { it.optInt("order_id") > 0 } + "/" + l.size + " dolu") }
            item {
                BoxWithConstraints {
                    val sutun = (maxWidth / (if (os.telefon) 112.dp else 170.dp)).toInt().coerceIn(3, 10)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), maxItemsInEachRow = sutun) {
                        l.forEach { t ->
                            val dolu = t.optInt("order_id") > 0
                            Column(
                                Modifier.weight(1f).height(if (os.telefon) 86.dp else 124.dp).background(if (dolu) TuruncuAcik else Yuzey, RoundedCornerShape(14.dp))
                                    .border(if (dolu) 2.dp else 1.dp, if (dolu) Turuncu else Cizgi, RoundedCornerShape(14.dp)).clickable { sec(t) }.padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(t.optString("name"), fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                if (dolu) {
                                    Text(tl(t.optDouble("total")), fontWeight = FontWeight.Bold, color = Turuncu, fontSize = 13.sp)
                                    Text(t.optString("opened_at").let { if (it.length >= 16) it.substring(11, 16) else "" } + " · ${t.optInt("item_count")} ürün", color = Soluk, fontSize = 11.sp, maxLines = 1)
                                } else Text("boş · ${t.optInt("seats")} kişi", color = Soluk, fontSize = 11.sp)
                            }
                        }
                        repeat((sutun - l.size % sutun) % sutun) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private val PaketDurum = listOf("preparing" to "Hazırlanıyor", "on_way" to "Yolda", "delivered" to "Teslim")

@Composable
private fun PaketGorunumu(durum: JSONObject, ac: (Int) -> Unit, durumDegis: (Int, String) -> Unit, yeni: (String) -> Unit) {
    val paket = durum.optJSONArray("deliveries").nesneler()
    val al = durum.optJSONArray("takeaways").nesneler()
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { yeni("delivery") }, colors = ButtonDefaults.buttonColors(containerColor = Turuncu), modifier = Modifier.weight(1f)) { Icon(Icons.Filled.DeliveryDining, null); Spacer(Modifier.width(6.dp)); Text("Yeni paket") }
                OutlinedButton(onClick = { yeni("takeaway") }, modifier = Modifier.weight(1f)) { Text("Yeni al götür", color = Murekkep) }
            }
        }
        item { BolumBaslik("Açık paketler · ${paket.size}") }
        if (paket.isEmpty()) item { BosKutu("Açık paket sipariş yok.") }
        items(paket, key = { "p" + it.optInt("id") }) { o ->
            Kart(onClick = { ac(o.optInt("id")) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("#" + o.optString("order_no") + " · " + o.optString("customer_name").let { if (it == "null") "" else it }, fontWeight = FontWeight.Bold)
                        Text(listOfNotNull(o.optString("channel_name").takeIf { it.isNotEmpty() && it != "null" }, o.optString("courier_name").takeIf { it.isNotEmpty() && it != "null" }?.let { "🛵 $it" },
                            o.optString("created_at").let { if (it.length >= 16) it.substring(11, 16) else null }).joinToString(" · "), color = Soluk, fontSize = 12.sp)
                        o.optString("customer_address").takeIf { it.isNotEmpty() && it != "null" }?.let { Text(it, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                    }
                    Text(tl(o.optDouble("total")), fontWeight = FontWeight.ExtraBold)
                }
                Spacer(Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    PaketDurum.forEachIndexed { i, (k, ad) ->
                        SegmentedButton(selected = o.optString("delivery_status") == k, onClick = { durumDegis(o.optInt("id"), k) }, shape = SegmentedButtonDefaults.itemShape(i, 3),
                            colors = SegmentedButtonDefaults.colors(activeContainerColor = if (k == "on_way") MaviAcik else if (k == "delivered") YesilAcik else SariAcik)) { Text(ad, fontSize = 12.sp, maxLines = 1) }
                    }
                }
            }
        }
        item { BolumBaslik("Açık al götür · ${al.size}") }
        items(al, key = { "a" + it.optInt("id") }) { o ->
            Kart(onClick = { ac(o.optInt("id")) }) {
                Row {
                    Text("#" + o.optString("order_no") + " " + o.optString("customer_name").let { if (it == "null") "" else it }, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(tl(o.optDouble("total")), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun GelenGorunumu(gelen: List<JSONObject>, kabul: (Int) -> Unit, red: (JSONObject) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        if (gelen.isEmpty()) item { BosKutu("Bekleyen online sipariş yok. Yeni sipariş gelince burada ve üstteki zil simgesinde görünür.") }
        items(gelen, key = { it.optInt("id") }) { o ->
            Kart {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(o.optString("platform_name") + " · " + o.optString("customer_name"), fontWeight = FontWeight.ExtraBold)
                        Text(listOfNotNull(o.optString("table_name").takeIf { it.isNotEmpty() && it != "null" }?.let { "Masa $it" }, o.optString("phone").takeIf { it.isNotEmpty() && it != "null" },
                            if (o.optBoolean("paid_online")) "online ödendi" else o.optString("payment").ifEmpty { null }, tarihSaat(o.optString("created_at"))).joinToString(" · "), color = Soluk, fontSize = 12.sp)
                    }
                    Text(tl(o.optDouble("total")), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
                o.optString("address").takeIf { it.isNotEmpty() && it != "null" }?.let { Text("📍 $it", fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp)) }
                Spacer(Modifier.height(6.dp))
                o.optJSONArray("items").nesneler().forEach { i ->
                    Text("${i.optDouble("qty").let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }} × " + i.optString("name") + (if (!i.optBoolean("matched")) " ⚠" else "") +
                        (if (i.optString("note").isNotEmpty() && i.optString("note") != "null") " · " + i.optString("note") else ""), fontSize = 14.sp)
                }
                o.optString("note").takeIf { it.isNotEmpty() && it != "null" }?.let { Text("📝 $it", color = Sari, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp)) }
                Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { red(o) }, modifier = Modifier.weight(1f)) { Text("Reddet", color = Kirmizi) }
                    Button(onClick = { kabul(o.optInt("id")) }, colors = ButtonDefaults.buttonColors(containerColor = Yesil), modifier = Modifier.weight(2f)) { Text("Kabul et", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun BugunGorunumu(ac: (Int) -> Unit, yazdir: (Int) -> Unit) {
    var veri by remember { mutableStateOf<JSONObject?>(null) }
    LaunchedEffect(Unit) { veri = runCatching { Api.kasa("history") }.getOrNull() }
    val v = veri ?: run { Yukleniyor(); return }
    val bugun = v.optJSONObject("today") ?: JSONObject()
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
        item {
            Row(Modifier.fillMaxWidth().background(Koyu, RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Bugün (iş günü)", color = Color(0xFFD6D3D1), fontSize = 12.sp)
                    Text(tl(bugun.optDouble("total")), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                }
                Text("${bugun.optInt("count")} satış", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        items(v.optJSONArray("orders").nesneler(), key = { it.optInt("id") }) { o ->
            val iptal = o.optString("status") == "cancelled"
            Row(Modifier.fillMaxWidth().background(Yuzey, RoundedCornerShape(12.dp)).clickable { ac(o.optInt("id")) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("#" + o.optString("order_no") + " · " + (TipAd[o.optString("type")] ?: "") + (o.optString("table_name").takeIf { it.isNotEmpty() && it != "null" }?.let { " $it" } ?: ""),
                        fontWeight = FontWeight.Bold, color = if (iptal) Soluk else Murekkep)
                    Text(o.optString("closed_at").let { if (it.length >= 16) it.substring(11, 16) else "" } + " · " + (if (iptal) "İPTAL" else o.optString("methods").let { if (it == "null") "" else it }),
                        color = if (iptal) Kirmizi else Soluk, fontSize = 12.sp)
                }
                Text(tl(o.optDouble("total")), fontWeight = FontWeight.ExtraBold, color = if (iptal) Soluk else Murekkep)
                if (!iptal) IconButton(onClick = { yazdir(o.optInt("id")) }) { Icon(Icons.Filled.Print, "Fiş", tint = Soluk) }
            }
        }
    }
}

/* ============================== PENCERELER ============================== */

@Composable
private fun NedenPenceresi(baslik: String, metin: String, kapat: () -> Unit, tamam: (String) -> Unit) {
    var n by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = kapat, title = { Text(baslik, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(metin)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Müşteri vazgeçti", "Yanlış giriş", "Ürün kalmadı", "Yoğunluk").forEach { Cip2(n == it, it) { n = it } }
                }
                OutlinedTextField(n, { n = it }, label = { Text("Neden") }, singleLine = true, colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { tamam(n.trim()) }, colors = ButtonDefaults.buttonColors(containerColor = Kirmizi)) { Text("Onayla", fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = kapat) { Text("Vazgeç", color = Soluk) } })
}

@Composable
private fun MasaSecPenceresi(durum: JSONObject, mevcut: Int, kapat: () -> Unit, sec: (Int) -> Unit) {
    AlertDialog(onDismissRequest = kapat, title = { Text("Hangi masaya?", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) {
                Text("Dolu masa seçerseniz iki adisyon birleştirilir.", color = Soluk, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    durum.optJSONArray("tables").nesneler().filter { it.optInt("id") != mevcut }.forEach { t ->
                        Cip2(false, t.optString("name") + if (t.optInt("order_id") > 0) " · dolu" else "") { sec(t.optInt("id")) }
                    }
                }
            }
        },
        confirmButton = {}, dismissButton = { TextButton(onClick = kapat) { Text("Vazgeç", color = Soluk) } })
}

@Composable
private fun GiderPenceresi(v: KasaVeri, kapat: () -> Unit, kaydet: (JSONObject) -> Unit) {
    FormPenceresi("Kasadan gider öde", listOf(
        Alan("category_id", "Kategori", AlanTip.SECIM, secenekler = v.giderKat.map { it.optInt("id").toString() to it.optString("name") }),
        Alan("amount", "Tutar (₺)", AlanTip.SAYI),
        Alan("description", "Ne için?"),
        Alan("supplier", "Kime ödendi? (isteğe bağlı)"),
    ), dugme = "Kasadan öde", kapat = kapat) { m -> kaydet(JSONObject().apply { m.forEach { (k, d) -> put(k, d) } }) }
}

@Composable
private fun KasaKapatPenceresi(s: JSONObject, kapat: () -> Unit, kaydet: (JSONObject) -> Unit) {
    var sayilan by remember { mutableStateOf("") }
    var not by remember { mutableStateOf("") }
    val beklenen = s.optDouble("expected")
    val fark = sayilan.replace(',', '.').toDoubleOrNull()?.let { it - beklenen }
    AlertDialog(onDismissRequest = kapat, title = { Text("Kasa kapanışı", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BilgiSatir("Açılış (" + tarihSaat(s.optString("opened_at")) + ")", tl(s.optDouble("opening")))
                BilgiSatir("Nakit satış", "+" + tl(s.optDouble("cash_sales")))
                BilgiSatir("Kasadan gider", "−" + tl(s.optDouble("cash_expenses")))
                BilgiSatir("Kart / diğer (bilgi)", tl(s.optDouble("other_sales")), alt = "${s.optInt("orders")} satış")
                BilgiSatir("Çekmecede olması gereken", tl(beklenen), kalin = true)
                OutlinedTextField(sayilan, { sayilan = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Sayılan nakit (₺)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
                fark?.let { Text(if (kotlin.math.abs(it) < 0.01) "Kasa tutuyor ✓" else (if (it < 0) "Açık: " else "Fazla: ") + tl(kotlin.math.abs(it)),
                    fontWeight = FontWeight.ExtraBold, color = if (kotlin.math.abs(it) < 0.01) Yesil else if (it < 0) Kirmizi else Sari) }
                OutlinedTextField(not, { not = it }, label = { Text("Not") }, singleLine = true, colors = alanRenkleri(), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { Button(onClick = { kaydet(JSONObject().put("counted", sayilan.replace(',', '.').toDoubleOrNull() ?: 0.0).put("note", not)) }, enabled = sayilan.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = Turuncu)) { Text("Kasayı kapat", fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = kapat) { Text("Vazgeç", color = Soluk) } })
}


/* ============================== BİLGİSAYAR (kurumsal kasa düzeni) ============================== */

private val Gri50 = Color(0xFFF9FAFB)
private val Gri100 = Color(0xFFF3F4F6)
private val Gri400 = Color(0xFF9CA3AF)
private val Gri600 = Color(0xFF4B5563)
private val Gri700 = Color(0xFF374151)

@Composable
private fun KasaArac(ikon: androidx.compose.ui.graphics.vector.ImageVector, ad: String, tikla: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = tikla).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = Gri400, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(10.dp))
        Text(ad, fontSize = 13.sp, color = Gri600, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SatisMasaustu(
    v: KasaVeri, ad: Adisyon, tukenen: Set<Int>, urunler: List<JSONObject>,
    kat: Int, katSec: (Int) -> Unit, ara: String, araDegis: (String) -> Unit,
    ekle: (JSONObject) -> Unit, tukendiDegis: (JSONObject) -> Unit,
    araclar: @Composable ColumnScope.() -> Unit,
    adisyon: @Composable () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).fillMaxHeight()) {
            // Üst: sipariş türü, arama, kasa işlemleri
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (ad.id == 0) { TipSecici(ad, v); Spacer(Modifier.width(12.dp)) }
                AramaKutusu(ara, araDegis, Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                Box {
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Cizgi, RoundedCornerShape(12.dp)).clickable { menu = true },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.MoreHoriz, "Kasa işlemleri", tint = Gri600) }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = Color.White) {
                        Column(Modifier.width(230.dp).padding(horizontal = 6.dp).pointerInput(Unit) {
                            awaitPointerEventScope { while (true) { val e = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Final); if (e.type == androidx.compose.ui.input.pointer.PointerEventType.Release) menu = false } }
                        }, content = araclar)
                    }
                }
            }
            // Kategoriler: renkli kartlar
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 14.dp)) {
                item { KategoriKarti("Tümü", v.urunler.size, Icons.Filled.Apps, Color(0xFF18181B), kat == 0) { katSec(0) } }
                items(v.kategoriler, key = { it.optInt("id") }) { c ->
                    val id = c.optInt("id")
                    KategoriKarti(c.optString("name"), v.urunler.count { it.optInt("category_id") == id }, yemekIkon(c.optString("name")), renkCoz(c.optString("color"), Turuncu), kat == id) { katSec(id) }
                }
            }
            if (ad.id == 0 && ad.tip == "table" && ad.masaId == 0) UyariSerit("Masa seçilmedi — soldaki “Masalar”dan masayı seçin.")
            if (ad.tip == "delivery") Box(Modifier.padding(horizontal = 20.dp).padding(bottom = 8.dp)) { MusteriAlani(v, ad) }
            if (urunler.isEmpty()) Box(Modifier.padding(horizontal = 20.dp)) { BosKutu(if (ara.isNotBlank()) "“$ara” ile eşleşen ürün yok." else "Bu kategoride ürün yok.") }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(172.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)
            ) {
                gridItems(urunler, key = { it.optInt("id") }) { p ->
                    UrunKarti(v, ad, p, p.optInt("id") in tukenen, { ekle(p) }, { tukendiDegis(p) })
                }
            }
        }
        // Sağ: adisyon
        Box(Modifier.width(400.dp).fillMaxHeight().background(Color.White).drawBehind {
            drawLine(Cizgi, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(0f, size.height), 1f)
        }) { adisyon() }
    }
}

/** Kategori / ürün adından uygun yemek simgesi */
private fun yemekIkon(ad: String): androidx.compose.ui.graphics.vector.ImageVector {
    val s = ad.lowercase(TR).replace('ı', 'i').replace('ş', 's').replace('ğ', 'g').replace('ü', 'u').replace('ö', 'o').replace('ç', 'c')
    return when {
        listOf("icecek", "ayran", "kola", "pepsi", "su ", "soda", "gazoz", "fanta", "sprite", "salgam", "limonata").any { s.contains(it) } || s == "su" -> Icons.Filled.LocalDrink
        listOf("tatli", "kunefe", "sutlac", "baklava", "puding", "trilece", "kek").any { s.contains(it) } -> Icons.Filled.Cake
        listOf("dondurma", "algida").any { s.contains(it) } -> Icons.Filled.Icecream
        listOf("kampanya", "indirim", "firsat").any { s.contains(it) } -> Icons.Filled.LocalOffer
        listOf("corba").any { s.contains(it) } -> Icons.Filled.SoupKitchen
        listOf("sebze", "vegan", "vejet", "salata").any { s.contains(it) } -> Icons.Filled.Spa
        listOf("pilav").any { s.contains(it) } -> Icons.Filled.RiceBowl
        listOf("ekmek", "tombik", "sandvic", "lavas").any { s.contains(it) } -> Icons.Filled.BakeryDining
        listOf("patates", "kizartma", "cips").any { s.contains(it) } -> Icons.Filled.Fastfood
        listOf("menu", "kisilik").any { s.contains(it) } -> Icons.Filled.Fastfood
        listOf("iskender", "porsiyon", "beyti").any { s.contains(it) } -> Icons.Filled.DinnerDining
        listOf("ekstra", "sos", "ilave", "farkla").any { s.contains(it) } -> Icons.Filled.AddCircleOutline
        listOf("doner", "durum", "burrito", "tavuk", "et ").any { s.contains(it) } -> Icons.Filled.LunchDining
        else -> Icons.Filled.Restaurant
    }
}

private fun Color.koyult(k: Float) = Color(red * k, green * k, blue * k, alpha)
private fun Color.acik(k: Float) = Color(red + (1 - red) * k, green + (1 - green) * k, blue + (1 - blue) * k, alpha)

/** Fotoğraf varsa fotoğraf, yoksa kategori renginde degrade + simge */
@Composable
private fun UrunGorseli(v: KasaVeri, p: JSONObject?, ad: String, katId: Int, modifier: Modifier, ikonBoyut: androidx.compose.ui.unit.Dp) {
    val renk = renkCoz(v.katRenk[katId], Turuncu)
    val gorsel = p?.optString("image")?.takeIf { it.isNotBlank() && it != "null" }?.let { if (it.startsWith("http")) it else Api.sunucu + it.trimStart('/') }
    Box(modifier.background(Brush.linearGradient(listOf(renk.acik(0.25f), renk.koyult(0.78f)))), contentAlignment = Alignment.Center) {
        Icon(yemekIkon(ad).let { if (it == Icons.Filled.Restaurant) yemekIkon(v.kategoriler.firstOrNull { c -> c.optInt("id") == katId }?.optString("name").orEmpty()) else it },
            null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(ikonBoyut))
        if (gorsel != null) UzakResim(gorsel, Modifier.fillMaxSize(), ContentScale.Crop)
    }
}

@Composable
private fun KategoriKarti(ad: String, adet: Int, ikon: androidx.compose.ui.graphics.vector.ImageVector, renk: Color, secili: Boolean, tikla: () -> Unit) {
    val sekil = RoundedCornerShape(14.dp)
    Column(
        Modifier.width(128.dp).height(88.dp).clip(sekil).background(if (secili) renk else Color.White)
            .border(1.dp, if (secili) renk else Cizgi, sekil).clickable(onClick = tikla).padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(ikon, null, tint = if (secili) Color.White else renk, modifier = Modifier.size(22.dp))
        Column {
            Text(ad, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, color = if (secili) Color.White else Murekkep, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$adet ürün", fontSize = 11.sp, lineHeight = 14.sp, color = if (secili) Color.White.copy(alpha = 0.8f) else Gri400)
        }
    }
}

@Composable
private fun UrunKarti(v: KasaVeri, ad: Adisyon, p: JSONObject, yok: Boolean, tikla: () -> Unit, uzun: () -> Unit) {
    val sepette = ad.kalemler.filter { it.urunId == p.optInt("id") }.sumOf { it.adet }
    val secenekli = (p.optJSONArray("groups")?.length() ?: 0) > 0
    val sekil = RoundedCornerShape(16.dp)
    val etkilesim = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val ustunde by etkilesim.collectIsHoveredAsState()
    Box(
        Modifier.height(184.dp).clip(sekil).background(Color.White)
            .border(if (sepette > 0) 2.dp else 1.dp, if (sepette > 0) Turuncu else if (ustunde) Color(0xFFD4D4D8) else Cizgi, sekil)
            .hoverable(etkilesim)
            .combinedClickable(onClick = { if (!yok) tikla() }, onLongClick = uzun)
    ) {
        Column(Modifier.fillMaxSize()) {
            UrunGorseli(v, p, p.optString("name"), p.optInt("category_id"), Modifier.fillMaxWidth().height(96.dp), 38.dp)
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Text(p.optString("name"), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = if (yok) Gri400 else Murekkep)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (yok) Text("Tükendi", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Kirmizi,
                        modifier = Modifier.background(KirmiziAcik, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp))
                    else Text(tl(v.fiyat(p, ad.tip)).replace(",00 ", " "), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Murekkep)
                    Spacer(Modifier.weight(1f))
                    if (!yok) Box(
                        Modifier.size(30.dp).background(if (ustunde || sepette > 0) Turuncu else Color(0xFF18181B), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) { Icon(if (secenekli) Icons.Filled.Tune else Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(17.dp)) }
                }
            }
        }
        if (yok) Box(Modifier.fillMaxWidth().height(96.dp).background(Color.White.copy(alpha = 0.55f)))
        if (sepette > 0) Box(
            Modifier.align(Alignment.TopEnd).padding(8.dp).heightIn(min = 26.dp).widthIn(min = 26.dp).shadow(4.dp, RoundedCornerShape(13.dp))
                .background(Turuncu, RoundedCornerShape(13.dp)).padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) { Text(adetYaz(sepette), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold) }
    }
}

private fun adetYaz(a: Double) = if (a % 1.0 == 0.0) a.toInt().toString() else String.format(TR, "%.2f", a)

/** Sağdaki adisyon: başlık, müşteri, kalemler (görselli), toplam, Nakit / Kart */
@Composable
private fun MasaustuAdisyon(
    v: KasaVeri, ad: Adisyon, ac: ((@Composable () -> Unit)) -> Unit, kapat: () -> Unit,
    kaydet: () -> Unit, odeme: (String?) -> Unit, iptal: () -> Unit, masaTasi: () -> Unit, yazdir: () -> Unit, mutfak: () -> Unit,
) {
    val ben by Oturum.ben.collectAsState()
    var saat by remember { mutableStateOf(yerelZaman().substring(11, 16)) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); saat = yerelZaman().substring(11, 16) } }
    var menu by remember { mutableStateOf(false) }
    val bos = ad.kalemler.isEmpty() || (ad.tip == "table" && ad.masaId == 0)
    val kdv = ad.kalemler.sumOf { k -> val r = v.urun[k.urunId]?.optDouble("tax_rate", 10.0) ?: 10.0; k.tutar * r / (100 + r) }
    fun kalemDuzenle(k: Kalem) {
        val p = v.urun[k.urunId]
        if (p != null && ((p.optJSONArray("groups")?.length() ?: 0) > 0 || (p.optJSONArray("ingredients")?.length() ?: 0) > 0))
            ac { SecenekPenceresi(v, p, ad.tip, k, kapat) { yeni -> val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) ad.kalemler[i] = yeni.copy(anahtar = k.anahtar); kapat() } }
        else ac { FormPenceresi(k.ad, listOf(Alan("not", "Not (mutfağa)", deger = k.not)), kapat = kapat) { m -> val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) ad.kalemler[i] = k.copy(not = m["not"].orEmpty()); kapat() } }
    }
    Column(Modifier.fillMaxSize()) {
        // Başlık
        Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp, top = 16.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(TuruncuAcik, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(when (ad.tip) { "table" -> Icons.Filled.TableRestaurant; "delivery" -> Icons.Filled.DeliveryDining; else -> Icons.Filled.ShoppingBag }, null, tint = Turuncu, modifier = Modifier.size(23.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text((TipAd[ad.tip] ?: "") + (if (ad.masaAd.isNotEmpty()) " · " + ad.masaAd else "") + (if (ad.id > 0) " · #" + ad.no else ""),
                    fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Murekkep, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text((if (ad.id > 0) "Kayıtlı adisyon" else "Yeni adisyon · $saat") + " · " + ben?.optString("ad").orEmpty().substringBefore(' '), fontSize = 12.sp, color = Soluk, maxLines = 1)
            }
            Box {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).clickable { menu = true }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.MoreHoriz, "Adisyon işlemleri", tint = Gri600)
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = Color.White) {
                    val kayitli = ad.id > 0
                    DropdownMenuItem(text = { Text("Adisyon notu") }, leadingIcon = { Icon(Icons.Filled.EditNote, null) }, onClick = {
                        menu = false
                        ac { FormPenceresi("Adisyon notu", listOf(Alan("not", "Not (fişe ve mutfağa yazılır)", deger = ad.not)), kapat = kapat) { m -> ad.not = m["not"].orEmpty(); kapat() } }
                    })
                    DropdownMenuItem(text = { Text("Mutfağa gönder") }, leadingIcon = { Icon(Icons.Filled.Restaurant, null) }, enabled = kayitli, onClick = { menu = false; mutfak() })
                    DropdownMenuItem(text = { Text("Adisyon yazdır") }, leadingIcon = { Icon(Icons.Filled.Print, null) }, enabled = kayitli, onClick = { menu = false; yazdir() })
                    if (ad.tip == "table") DropdownMenuItem(text = { Text("Masa taşı / birleştir") }, leadingIcon = { Icon(Icons.Filled.SwapHoriz, null) }, enabled = kayitli, onClick = { menu = false; masaTasi() })
                    DropdownMenuItem(text = { Text(if (kayitli) "Yeni adisyon aç" else "Adisyonu temizle") }, leadingIcon = { Icon(Icons.Filled.Close, null) },
                        onClick = { menu = false; if (kayitli) ad.sifirla() else ad.kalemler.clear() })
                    DropdownMenuItem(text = { Text("Adisyonu iptal et", color = if (kayitli) Kirmizi else Gri400) }, leadingIcon = { Icon(Icons.Filled.Block, null, tint = if (kayitli) Kirmizi else Gri400) },
                        enabled = kayitli, onClick = { menu = false; iptal() })
                }
            }
        }
        // Müşteri
        Row(
            Modifier.padding(horizontal = 18.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .then(if (ad.ad.isEmpty() && ad.tel.isEmpty()) Modifier.border(1.dp, Color(0xFFD4D4D8), RoundedCornerShape(12.dp)) else Modifier.background(Gri50))
                .clickable {
                    ac {
                        FormPenceresi("Müşteri", listOf(Alan("tel", "Telefon", deger = ad.tel), Alan("ad", "Ad soyad", deger = ad.ad)), kapat = kapat) { m ->
                            ad.tel = m["tel"].orEmpty(); ad.ad = m["ad"].orEmpty(); kapat()
                        }
                    }
                }.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(if (ad.ad.isEmpty() && ad.tel.isEmpty()) Icons.Filled.PersonAdd else Icons.Filled.Person, null, tint = Gri600, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            if (ad.ad.isEmpty() && ad.tel.isEmpty()) Text("Müşteri ekle — sadakat puanı ve kampanya için", fontSize = 13.sp, color = Soluk, maxLines = 1)
            else Text(listOf(ad.ad, ad.tel).filter { it.isNotEmpty() }.joinToString(" · "), fontSize = 13.sp, color = Murekkep, fontWeight = FontWeight.Medium, maxLines = 1)
        }
        if (ad.not.isNotEmpty()) Text("Not: " + ad.not, fontSize = 12.sp, color = Sari, modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp), maxLines = 2)
        // Kalemler
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
            if (ad.kalemler.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(top = 56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(64.dp).background(Gri100, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ReceiptLong, null, tint = Gri400, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Adisyon boş", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Murekkep)
                    Text("Ürüne tıklayarak ekleyin. Basılı tutarsanız\n“tükendi” olarak işaretlenir.", color = Soluk, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            items(ad.kalemler, key = { it.anahtar }) { k ->
                val etkilesim = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                val ustunde by etkilesim.collectIsHoveredAsState()
                val p = v.urun[k.urunId]
                Column {
                    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.Top) {
                        UrunGorseli(v, p, k.ad, p?.optInt("category_id") ?: 0, Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)), 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).hoverable(etkilesim).clickable { kalemDuzenle(k) }) {
                            Text(k.ad, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (ustunde) Turuncu else Murekkep)
                            val alt = k.secimler.map { it.ad + if (it.fiyat > 0) " +" + tl(it.fiyat) else "" } + k.cikar.map { "$it yok" } + listOfNotNull(k.not.ifEmpty { null }?.let { "Not: $it" })
                            if (alt.isNotEmpty()) Text(alt.joinToString(" · "), color = Soluk, fontSize = 12.sp, lineHeight = 16.sp)
                            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                AdetDugme(if (k.adet <= 1) Icons.Filled.Delete else Icons.Filled.Remove, "Azalt") {
                                    val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) { if (k.adet <= 1) ad.kalemler.removeAt(i) else ad.kalemler[i] = k.copy(adet = k.adet - 1) }
                                }
                                Text(adetYaz(k.adet), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Murekkep, textAlign = TextAlign.Center,
                                    modifier = Modifier.widthIn(min = 30.dp).clip(RoundedCornerShape(6.dp))
                                        .clickable { ac { AdetPenceresi(k, kapat) { yeni -> val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) ad.kalemler[i] = k.copy(adet = yeni); kapat() } } }
                                        .padding(horizontal = 4.dp, vertical = 2.dp))
                                AdetDugme(Icons.Filled.Add, "Artır") { val i = ad.kalemler.indexOfFirst { it.anahtar == k.anahtar }; if (i >= 0) ad.kalemler[i] = k.copy(adet = k.adet + 1) }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(tl(k.tutar), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Murekkep)
                    }
                    HorizontalDivider(color = Gri100)
                }
            }
        }
        // Toplam ve ödeme
        Column(Modifier.fillMaxWidth().background(Color(0xFFFAFAFA)).drawBehind {
            drawLine(Cizgi, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(size.width, 0f), 1f)
        }.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 18.dp)) {
            Row { Text("Ara toplam · ${adetYaz(ad.kalemler.sumOf { it.adet })} ürün", fontSize = 13.sp, color = Soluk, modifier = Modifier.weight(1f)); Text(tl(ad.ara), fontSize = 13.sp, color = Soluk) }
            Row(Modifier.padding(top = 2.dp)) { Text("KDV dahil", fontSize = 13.sp, color = Soluk, modifier = Modifier.weight(1f)); Text(tl(kdv), fontSize = 13.sp, color = Soluk) }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)) {
                Text("Toplam", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Murekkep, modifier = Modifier.weight(1f))
                Text(tl(ad.ara), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Murekkep, letterSpacing = (-0.5).sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OdemeDugme(Icons.Filled.Payments, "Nakit", Yesil, !bos, Modifier.weight(1f)) { odeme("cash") }
                OdemeDugme(Icons.Filled.CreditCard, "Kart", Color(0xFF18181B), !bos, Modifier.weight(1f)) { odeme("card") }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (ad.tip != "takeaway" || ad.id > 0) IkinciDugme(Icons.Filled.Save, if (ad.id > 0) "Kaydet" else "Kaydet · sonra öde", !bos, Modifier.weight(1f), kaydet)
                IkinciDugme(Icons.Filled.CallSplit, "Böl · Yemek kartı · İndirim", !bos, Modifier.weight(if (ad.tip != "takeaway" || ad.id > 0) 1.3f else 1f)) { odeme(null) }
            }
        }
    }
}

@Composable
private fun IkinciDugme(ikon: androidx.compose.ui.graphics.vector.ImageVector, ad: String, aktif: Boolean, modifier: Modifier, tikla: () -> Unit) {
    Row(
        modifier.height(46.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Cizgi, RoundedCornerShape(12.dp)).clickable(enabled = aktif, onClick = tikla).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = if (aktif) Gri700 else Gri400, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(8.dp))
        Text(ad, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (aktif) Murekkep else Gri400, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AramaKutusu(ara: String, degis: (String) -> Unit, modifier: Modifier) {
    androidx.compose.foundation.text.BasicTextField(
        ara, degis, singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Murekkep, fontFamily = os.yaziTipi),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(Turuncu),
        modifier = modifier,
        decorationBox = { alan ->
            Row(
                Modifier.height(40.dp).clip(RoundedCornerShape(10.dp)).background(Color.White).border(1.dp, Cizgi, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, null, tint = Gri400, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (ara.isEmpty()) Text("Ürün ara veya barkod okut", fontSize = 14.sp, color = Gri400)
                    alan()
                }
                if (ara.isNotEmpty()) Icon(Icons.Filled.Close, "Temizle", tint = Gri400, modifier = Modifier.size(18.dp).clickable { degis("") })
            }
        }
    )
}

@Composable
private fun TipSecici(ad: Adisyon, v: KasaVeri) {
    Row(Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFE5E7EB)).padding(3.dp)) {
        listOf(Triple("takeaway", Icons.Filled.ShoppingBag, "Al götür"), Triple("table", Icons.Filled.TableRestaurant, "Masa"), Triple("delivery", Icons.Filled.DeliveryDining, "Paket")).forEach { (t, ikon, etiket) ->
            val secili = ad.tip == t
            Row(
                Modifier.height(34.dp).clip(RoundedCornerShape(8.dp)).background(if (secili) Color.White else Color.Transparent)
                    .clickable { if (t != "table") { ad.masaId = 0; ad.masaAd = "" }; ad.tipDegis(t, v) }.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(ikon, null, tint = if (secili) Murekkep else Gri600, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(etiket + if (t == "table" && ad.masaAd.isNotEmpty()) " · " + ad.masaAd else "", fontSize = 13.sp,
                    fontWeight = if (secili) FontWeight.SemiBold else FontWeight.Medium, color = if (secili) Murekkep else Gri600)
            }
        }
    }
}

@Composable
private fun UyariSerit(metin: String) {
    Row(
        Modifier.padding(horizontal = 20.dp).padding(bottom = 10.dp).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(SariAcik)
            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp)).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.TableRestaurant, null, tint = Sari, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(metin, fontSize = 13.sp, color = Color(0xFF92400E), fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun KategoriSatiri(ad: String, adet: Int, renk: Color, secili: Boolean, tikla: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(8.dp))
            .background(if (secili) TuruncuAcik else Color.Transparent).clickable(onClick = tikla).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).background(renk, CircleShape))
        Spacer(Modifier.width(10.dp))
        Text(ad, color = if (secili) TuruncuKoyu else Gri700, fontWeight = if (secili) FontWeight.SemiBold else FontWeight.Medium, fontSize = 14.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Text(adet.toString(), color = if (secili) Turuncu else Gri400, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}


@Composable
private fun AdisyonCip(ikon: androidx.compose.ui.graphics.vector.ImageVector, metin: String, tikla: (() -> Unit)? = null) {
    Row(
        Modifier.height(30.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Cizgi, RoundedCornerShape(8.dp))
            .then(if (tikla != null) Modifier.clickable(onClick = tikla) else Modifier).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = Gri600, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(metin, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Gri700, maxLines = 1)
    }
}

@Composable
private fun AdetDugme(ikon: androidx.compose.ui.graphics.vector.ImageVector, ad: String, tikla: () -> Unit) {
    Box(
        Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)).border(1.dp, Cizgi, RoundedCornerShape(7.dp)).clickable(onClick = tikla),
        contentAlignment = Alignment.Center
    ) { Icon(ikon, ad, tint = Gri600, modifier = Modifier.size(15.dp)) }
}

@Composable
private fun IslemDugme(ikon: androidx.compose.ui.graphics.vector.ImageVector, ad: String, aktif: Boolean, modifier: Modifier, tikla: () -> Unit, tehlike: Boolean = false) {
    val renk = when { !aktif -> Color(0xFFD1D5DB); tehlike -> Kirmizi; else -> Color(0xFF6B7280) }
    Column(
        modifier.height(54.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, Cizgi, RoundedCornerShape(10.dp)).clickable(enabled = aktif, onClick = tikla),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Icon(ikon, null, tint = renk, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(3.dp))
        Text(ad, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (!aktif) Gri400 else if (tehlike) Kirmizi else Gri700)
    }
}

@Composable
private fun OdemeDugme(ikon: androidx.compose.ui.graphics.vector.ImageVector, ad: String, renk: Color, aktif: Boolean, modifier: Modifier, tikla: () -> Unit) {
    Row(
        modifier.height(56.dp).clip(RoundedCornerShape(12.dp)).background(if (aktif) renk else Color(0xFFE5E7EB)).clickable(enabled = aktif, onClick = tikla),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = if (aktif) Color.White else Gri400, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(ad, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (aktif) Color.White else Gri400)
    }
}


/* ---------- Bilgisayar ödeme ekranı ---------- */

@Composable
private fun MasaustuOdeme(
    v: KasaVeri, ad: Adisyon, ara: Double, toplam: Double, indirim: Double, kalan: Double,
    odemeler: androidx.compose.runtime.snapshots.SnapshotStateList<Pair<Int, Double>>,
    kampanyalar: List<JSONObject>, kampanya: Int, kampanyaSec: (Int) -> Unit,
    kod: String, kodDegis: (String) -> Unit, kodUygula: () -> Unit,
    sadakat: JSONObject?, sadakatKullan: Boolean, sadakatDegis: (Boolean) -> Unit,
    elle: String, elleDegis: (String) -> Unit, alinan: String, alinanDegis: (String) -> Unit,
    nakitVar: Boolean, hata: String?, calisiyor: Boolean, kapat: () -> Unit, tamamla: () -> Unit,
) {
    val hazir = odemeler.isNotEmpty() && kotlin.math.abs(kalan) < 0.01 && !calisiyor
    val nakit = odemeler.filter { o -> v.yontemler.firstOrNull { it.optInt("id") == o.first }?.optString("kind") == "cash" }.sumOf { it.second }
    val alinanSayi = alinan.replace(',', '.').toDoubleOrNull()
    androidx.compose.ui.window.Dialog(
        onDismissRequest = { if (!calisiyor) kapat() },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Row(
            Modifier.width(980.dp).heightIn(max = 680.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)
                .onPreviewKeyEvent { e ->
                    if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && (e.key == androidx.compose.ui.input.key.Key.Enter || e.key == androidx.compose.ui.input.key.Key.NumPadEnter) && hazir) { tamamla(); true } else false
                }
        ) {
            // Sol: adisyon özeti ve indirimler
            Column(Modifier.width(380.dp).fillMaxHeight().background(Gri50).padding(22.dp)) {
                Text("Ödeme", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Murekkep)
                Text((TipAd[ad.tip] ?: "") + (if (ad.masaAd.isNotEmpty()) " · " + ad.masaAd else "") + (if (ad.no.isNotEmpty()) " · #" + ad.no else ""), fontSize = 13.sp, color = Soluk)
                Spacer(Modifier.height(14.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    ad.kalemler.forEach { k ->
                        Row(Modifier.padding(vertical = 5.dp)) {
                            Text(adetYaz(k.adet) + "×", fontSize = 13.sp, color = Soluk, modifier = Modifier.width(32.dp))
                            Text(k.ad, fontSize = 13.sp, color = Murekkep, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(tl(k.tutar), fontSize = 13.sp, color = Murekkep)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (kampanyalar.isNotEmpty()) {
                        Text("Kampanya", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Gri600)
                        FlowRow(Modifier.padding(top = 6.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Cip2(kampanya == 0, "Yok") { kampanyaSec(0) }
                            kampanyalar.forEach { c -> Cip2(kampanya == c.optInt("id"), c.optString("name") + " −" + tl(c.optDouble("discount"))) { kampanyaSec(c.optInt("id")) } }
                        }
                    }
                    sadakat?.let { s ->
                        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).background(YesilAcik, RoundedCornerShape(10.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Sadakat ödülü hazır", fontWeight = FontWeight.SemiBold, color = Yesil, fontSize = 13.sp)
                                Text(s.optString("reward_text") + " · −" + tl(s.optDouble("reward_amount")), fontSize = 12.sp, color = Gri600)
                            }
                            Switch(checked = sadakatKullan, onCheckedChange = sadakatDegis, colors = SwitchDefaults.colors(checkedTrackColor = Yesil))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(kod, { kodDegis(it.uppercase(TR)) }, label = { Text("Kupon kodu") }, singleLine = true, colors = alanRenkleri(), modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = kodUygula, shape = RoundedCornerShape(10.dp), modifier = Modifier.height(52.dp).padding(top = 6.dp)) { Text("Uygula", color = Gri700) }
                    }
                    OutlinedTextField(elle, { elleDegis(it.filter { c -> c.isDigit() || c == ',' || c == '.' }) }, label = { Text("Ek indirim (₺)") }, singleLine = true,
                        colors = alanRenkleri(), modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                }
                HorizontalDivider(color = Cizgi, modifier = Modifier.padding(vertical = 12.dp))
                Row { Text("Ara toplam", fontSize = 13.sp, color = Soluk, modifier = Modifier.weight(1f)); Text(tl(ara), fontSize = 13.sp, color = Soluk) }
                if (indirim > 0) Row(Modifier.padding(top = 3.dp)) { Text("İndirim", fontSize = 13.sp, color = Kirmizi, modifier = Modifier.weight(1f)); Text("−" + tl(indirim), fontSize = 13.sp, color = Kirmizi) }
                Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ödenecek", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Murekkep, modifier = Modifier.weight(1f))
                    Text(tl(toplam), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Murekkep, letterSpacing = (-0.5).sp)
                }
            }
            // Sağ: yöntemler, tutarlar, nakit tuş takımı
            Column(Modifier.weight(1f).fillMaxHeight().padding(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ödeme yöntemi", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Murekkep, modifier = Modifier.weight(1f))
                    Text(if (odemeler.isEmpty()) "Seçince kalan tutar yazılır · bölmek için birden fazla seçin" else "", fontSize = 12.sp, color = Soluk)
                }
                FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    v.yontemler.forEach { m ->
                        val tur = m.optString("kind")
                        val renk = when (tur) { "cash" -> Yesil; "card" -> Mavi; else -> Gri600 }
                        val kullanildi = odemeler.any { it.first == m.optInt("id") }
                        Row(
                            Modifier.height(46.dp).clip(RoundedCornerShape(10.dp)).background(if (kullanildi) renk.copy(alpha = 0.08f) else Color.White)
                                .border(if (kullanildi) 1.5.dp else 1.dp, if (kullanildi) renk else Cizgi, RoundedCornerShape(10.dp))
                                .clickable(enabled = kalan > 0.009) { odemeler.add(m.optInt("id") to kalan) }.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(when (tur) { "cash" -> Icons.Filled.Payments; "card" -> Icons.Filled.CreditCard; else -> Icons.Filled.Public }, null, tint = renk, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(m.optString("name"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Gri700)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                odemeler.forEachIndexed { i, (mid, tutar) ->
                    var duzen by remember(i, mid) { mutableStateOf(para(tutar).replace('.', ',')) }
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(RoundedCornerShape(10.dp)).background(Gri50).padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(v.yontemler.firstOrNull { it.optInt("id") == mid }?.optString("name") ?: "?", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Murekkep, modifier = Modifier.weight(1f))
                        OutlinedTextField(duzen, { y -> duzen = y.filter { c -> c.isDigit() || c == ',' || c == '.' }; y.replace(',', '.').toDoubleOrNull()?.let { odemeler[i] = mid to it } },
                            singleLine = true, colors = alanRenkleri(), modifier = Modifier.width(130.dp).padding(vertical = 4.dp))
                        IconButton(onClick = { odemeler.removeAt(i) }) { Icon(Icons.Filled.Close, "Kaldır", tint = Gri400) }
                    }
                }
                if (kalan > 0.009 && odemeler.isNotEmpty()) Text("Kalan: " + tl(kalan) + " — bir yöntem daha seçin", color = Sari, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (kalan < -0.009) Text("Fazla: " + tl(-kalan) + " — tutarları düzeltin", color = Kirmizi, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                if (nakitVar) {
                    // Para üstü: banknotlar + tuş takımı
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text("Müşteriden alınan", fontSize = 12.sp, color = Soluk)
                            Text(if (alinan.isEmpty()) "—" else alinan + " ₺", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Murekkep)
                            Spacer(Modifier.height(8.dp))
                            Text("Para üstü", fontSize = 12.sp, color = Soluk)
                            val ustu = alinanSayi?.let { it - nakit }
                            Text(when { ustu == null -> "—"; ustu < -0.009 -> "Eksik " + tl(-ustu); else -> tl(ustu) }, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold,
                                color = if (ustu != null && ustu < -0.009) Kirmizi else Yesil)
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                (listOf(nakit) + listOf(50.0, 100.0, 200.0, 500.0, 1000.0).filter { it > nakit }.take(4)).forEach { b ->
                                    Box(
                                        Modifier.height(38.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Cizgi, RoundedCornerShape(8.dp))
                                            .clickable { alinanDegis(if (b % 1.0 == 0.0) b.toInt().toString() else para(b).replace('.', ',')) }.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) { Text(if (b == nakit) "Tam tutar" else tl(b).replace(",00", ""), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Gri700) }
                                }
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                        TusTakimi(Modifier.width(240.dp)) { t ->
                            alinanDegis(when (t) {
                                "⌫" -> alinan.dropLast(1)
                                "C" -> ""
                                "," -> if (alinan.contains(',')) alinan else (alinan.ifEmpty { "0" }) + ","
                                else -> (alinan + t).let { if (it.startsWith("0") && !it.startsWith("0,")) it.trimStart('0') else it }.take(9)
                            })
                        }
                    }
                }
                hata?.let { Text(it, color = Kirmizi, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = kapat, enabled = !calisiyor, modifier = Modifier.height(56.dp).width(130.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Color(0xFFD1D5DB))) {
                        Text("Vazgeç", color = Gri700, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(12.dp)).background(if (hazir) Yesil else Color(0xFFE5E7EB)).clickable(enabled = hazir, onClick = tamamla).padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (calisiyor) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        else Icon(Icons.Filled.Check, null, tint = if (hazir) Color.White else Gri400)
                        Spacer(Modifier.width(10.dp))
                        Text("Tahsil et", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (hazir) Color.White else Gri400, modifier = Modifier.weight(1f))
                        Text(tl(toplam), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = if (hazir) Color.White else Gri400)
                        Spacer(Modifier.width(10.dp))
                        Text("Enter", fontSize = 11.sp, color = if (hazir) Color.White.copy(alpha = 0.8f) else Gri400,
                            modifier = Modifier.border(1.dp, if (hazir) Color.White.copy(alpha = 0.5f) else Cizgi, RoundedCornerShape(5.dp)).padding(horizontal = 5.dp, vertical = 1.dp))
                    }
                }
            }
        }
    }
}

/** 3×4 sayı tuş takımı */
@Composable
private fun TusTakimi(modifier: Modifier = Modifier, bas: (String) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(listOf("7", "8", "9"), listOf("4", "5", "6"), listOf("1", "2", "3"), listOf(",", "0", "⌫")).forEach { satir ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                satir.forEach { t ->
                    Box(
                        Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(10.dp)).background(Gri100).clickable { bas(t) },
                        contentAlignment = Alignment.Center
                    ) { Text(t, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Murekkep) }
                }
            }
        }
    }
}

/** Kalemin adedini tuş takımıyla gir (ör. 3 veya 0,5 kg) */
@Composable
private fun AdetPenceresi(k: Kalem, kapat: () -> Unit, tamam: (Double) -> Unit) {
    var deger by remember { mutableStateOf(adetYaz(k.adet).replace('.', ',')) }
    var ilk by remember { mutableStateOf(true) }
    val sayi = deger.replace(',', '.').toDoubleOrNull()
    androidx.compose.ui.window.Dialog(onDismissRequest = kapat) {
        Column(Modifier.width(320.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(20.dp)
            .onPreviewKeyEvent { e ->
                if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && (e.key == androidx.compose.ui.input.key.Key.Enter || e.key == androidx.compose.ui.input.key.Key.NumPadEnter) && sayi != null && sayi > 0) { tamam(sayi); true } else false
            }) {
            Text("Adet", fontSize = 13.sp, color = Soluk)
            Text(k.ad, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Murekkep, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(Modifier.fillMaxWidth().padding(vertical = 14.dp).height(64.dp).clip(RoundedCornerShape(12.dp)).background(Gri50).border(1.dp, Cizgi, RoundedCornerShape(12.dp)), contentAlignment = Alignment.CenterEnd) {
                Text(deger.ifEmpty { "0" }, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Murekkep, modifier = Modifier.padding(horizontal = 16.dp))
            }
            TusTakimi(Modifier.fillMaxWidth()) { t ->
                deger = when (t) {
                    "⌫" -> deger.dropLast(1)
                    "," -> if (deger.contains(',')) deger else (if (ilk) "0" else deger.ifEmpty { "0" }) + ","
                    else -> (if (ilk) t else deger + t).take(6)
                }
                ilk = false
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = kapat, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(10.dp)) { Text("Vazgeç", color = Gri700) }
                Button(onClick = { if (sayi != null && sayi > 0) tamam(sayi) }, enabled = sayi != null && sayi > 0, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Turuncu)) { Text("Uygula", fontWeight = FontWeight.Bold) }
            }
        }
    }
}


/* ---------- Bilgisayar: salon planı ---------- */

/** "yyyy-MM-dd HH:mm:ss" → dakika (karşılaştırma için) */
private fun dakikaDegeri(z: String): Long? = runCatching {
    val y = z.substring(0, 4).toInt(); val a = z.substring(5, 7).toInt(); val g = z.substring(8, 10).toInt()
    val s = z.substring(11, 13).toInt(); val d = z.substring(14, 16).toInt()
    // Gün sayısı (sivil takvim → gün)
    val yy = if (a <= 2) y - 1 else y
    val era = yy / 400; val yoe = yy - era * 400
    val doy = (153 * (a + (if (a > 2) -3 else 9)) + 2) / 5 + g - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    val gun = era * 146097L + doe
    gun * 1440 + s * 60 + d
}.getOrNull()

@Composable
private fun MasaPlani(masalar: List<JSONObject>, sec: (JSONObject) -> Unit) {
    var simdi by remember { mutableStateOf(yerelZaman()) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); simdi = yerelZaman() } }
    val simdiDk = dakikaDegeri(simdi)
    val dolu = masalar.filter { it.optInt("order_id") > 0 }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 18.dp)) {
            OzetKutusu("Dolu masa", "${dolu.size} / ${masalar.size}")
            OzetKutusu("Açık tutar", tl(dolu.sumOf { it.optDouble("total") }))
            OzetKutusu("Boş masa", (masalar.size - dolu.size).toString())
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.align(Alignment.CenterVertically)) {
                Lejant(Yesil, "Boş"); Lejant(Turuncu, "Dolu"); Lejant(Sari, "45 dk+"); Lejant(Kirmizi, "90 dk+")
            }
        }
        if (masalar.isEmpty()) BosKutu("Masa tanımlı değil. Yönetim → Masalar bölümünden ekleyebilirsiniz.")
        masalar.groupBy { it.optString("area").let { a -> if (a.isEmpty() || a == "null") "Salon" else a } }.forEach { (bolge, l) ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                Text(bolge, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Murekkep)
                Spacer(Modifier.width(8.dp))
                Text("${l.count { it.optInt("order_id") > 0 }}/${l.size} dolu", fontSize = 13.sp, color = Soluk)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 22.dp)) {
                l.forEach { t ->
                    val acik = t.optInt("order_id") > 0
                    val sure = if (acik) dakikaDegeri(t.optString("opened_at"))?.let { a -> simdiDk?.let { (it - a).coerceAtLeast(0) } } else null
                    val renk = when { !acik -> Yesil; (sure ?: 0) >= 90 -> Kirmizi; (sure ?: 0) >= 45 -> Sari; else -> Turuncu }
                    val etkilesim = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    val ustunde by etkilesim.collectIsHoveredAsState()
                    Column(
                        Modifier.width(176.dp).height(132.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)
                            .border(if (ustunde || acik) 1.5.dp else 1.dp, if (acik) renk.copy(alpha = if (ustunde) 1f else 0.6f) else if (ustunde) Color(0xFFD1D5DB) else Cizgi, RoundedCornerShape(12.dp))
                            .hoverable(etkilesim).clickable { sec(t) }
                    ) {
                        Box(Modifier.fillMaxWidth().height(4.dp).background(renk))
                        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(t.optString("name"), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Murekkep, maxLines = 1, modifier = Modifier.weight(1f))
                                Text(if (acik) "Dolu" else "Boş", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (acik) renk else Yesil,
                                    modifier = Modifier.background((if (acik) renk else Yesil).copy(alpha = 0.1f), RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 2.dp))
                            }
                            if (acik) {
                                Text(tl(t.optDouble("total")), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Murekkep)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Schedule, null, tint = renk, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(sure?.let { if (it >= 60) "${it / 60} sa ${it % 60} dk" else "$it dk" } ?: "—", fontSize = 12.sp, color = renk, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.weight(1f))
                                    Text("${t.optInt("item_count")} ürün", fontSize = 12.sp, color = Soluk)
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Person, null, tint = Gri400, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${t.optInt("seats")} kişilik · adisyon aç", fontSize = 12.sp, color = Soluk)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OzetKutusu(baslik: String, deger: String) {
    Column(Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).border(1.dp, Cizgi, RoundedCornerShape(12.dp)).padding(horizontal = 18.dp, vertical = 12.dp)) {
        Text(baslik, fontSize = 12.sp, color = Soluk)
        Text(deger, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Murekkep)
    }
}

@Composable
private fun Lejant(renk: Color, ad: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(renk, RoundedCornerShape(3.dp)))
        Spacer(Modifier.width(6.dp))
        Text(ad, fontSize = 12.sp, color = Soluk)
    }
}
