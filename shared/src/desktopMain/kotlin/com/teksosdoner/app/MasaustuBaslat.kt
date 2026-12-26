package com.teksosdoner.app

/** Bilgisayar programı açılırken bir kez çağrılır. */
fun masaustuBaslat(surum: String) {
    os = MasaustuPlatform(surum)
    Oturum.baslat()
}
