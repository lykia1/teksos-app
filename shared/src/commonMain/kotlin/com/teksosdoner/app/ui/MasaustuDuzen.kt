package com.teksosdoner.app.ui

import com.teksosdoner.app.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teksosdoner.app.json.JSONObject

private val KenarZemin = Color(0xFF151210)
private val KenarYazi = Color(0xFFD6D3D1)
private val KenarSoluk = Color(0xFF8A817A)
private val KenarSecili = Color(0xFF2A2420)

/**
 * Bilgisayar düzeni: solda sabit menü (ana sekmeler + bütün bölümler), sağda seçili ekran.
 * Telefondaki alt sekme çubuğu ve "Menü" kutucukları yerine geçer.
 */
@Composable
fun MasaustuDuzen(
    rota: String?,
    sekmeler: List<Triple<String, String, ImageVector>>,
    sekmeAc: (String) -> Unit,
    menuAc: (yerli: String?, url: String, ad: String) -> Unit,
    icerik: @Composable () -> Unit,
) {
    val ben by Oturum.ben.collectAsState()
    var gruplar by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    val kapali = remember { mutableStateMapOf<String, Boolean>() }
    LaunchedEffect(ben?.optString("sube")) {
        runCatching { gruplar = Api.get("menu").optJSONArray("gruplar").nesneler() }
    }

    Row(Modifier.fillMaxSize().background(Zemin)) {
        Column(Modifier.width(256.dp).fillMaxHeight().background(KenarZemin)) {
            // Logo ve kullanıcı
            Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 12.dp)) {
                Box(Modifier.background(Color.White, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                    os.Logo(Modifier.height(34.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(ben?.optString("ad").orEmpty(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(ben?.optString("sube_ad").orEmpty().ifEmpty { "Teksos Döner" }, color = KenarSoluk, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 4.dp)) {
                sekmeler.filter { it.first != "profil" }.forEach { (r, ad, ikon) ->
                    KenarOge(ad, ikon, secili = rota == r, buyuk = true) { sekmeAc(r) }
                }
                val anaRotalar = sekmeler.map { it.first }.toSet()
                gruplar.forEach { grup ->
                    val gAd = grup.optString("ad")
                    val ogeler = grup.optJSONArray("ogeler").nesneler().filter {
                        it.optString("anahtar") !in TelefonaOzel && it.optString("yerli") !in anaRotalar
                    }
                    if (ogeler.isEmpty()) return@forEach
                    val acik = kapali[gAd] != true
                    Row(
                        Modifier.fillMaxWidth().clickable { kapali[gAd] = acik }.padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(gAd.uppercase(TR), color = KenarSoluk, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, modifier = Modifier.weight(1f))
                        Text(if (acik) "–" else "+", color = KenarSoluk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    if (acik) ogeler.forEach { o ->
                        val yerli = if (o.isNull("yerli")) null else o.optString("yerli").ifEmpty { null }
                        KenarOge(o.optString("ad"), Ikonlar[o.optString("anahtar")] ?: Icons.Filled.Widgets, secili = yerli != null && rota == yerli) {
                            menuAc(yerli, o.optString("url"), o.optString("ad"))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            sekmeler.firstOrNull { it.first == "profil" }?.let { (r, ad, ikon) ->
                Box(Modifier.fillMaxWidth().background(Color(0xFF1E1A17)).padding(10.dp)) {
                    KenarOge(ad, ikon, secili = rota == r, buyuk = true) { sekmeAc(r) }
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) { icerik() }
    }
}

@Composable
private fun KenarOge(ad: String, ikon: ImageVector, secili: Boolean, buyuk: Boolean = false, tikla: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp)
            .background(if (secili) KenarSecili else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = tikla)
            .padding(horizontal = 12.dp, vertical = if (buyuk) 10.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = if (secili) Turuncu else KenarSoluk, modifier = Modifier.size(if (buyuk) 20.dp else 18.dp))
        Spacer(Modifier.width(12.dp))
        Text(ad, color = if (secili) Color.White else KenarYazi, fontSize = if (buyuk) 14.sp else 13.sp,
            fontWeight = if (secili || buyuk) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
