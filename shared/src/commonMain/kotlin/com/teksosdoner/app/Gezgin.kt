package com.teksosdoner.app

/** Ekranlar arası geçiş için dışarıdan erişim (bilgisayardaki otomatik ekran turu kullanır). */
object Gezgin {
    var git: ((String) -> Unit)? = null
    /** Bilgisayarda: ana ekrana dön (üst çubuktaki düğme) */
    var anaEkran: (() -> Unit)? = null
    /** Bilgisayar sol menüsünde hangi klasör seçili (Personel / Menü) */
    var sonKlasor: String = ""
}
