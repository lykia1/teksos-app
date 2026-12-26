import org.jetbrains.compose.desktop.application.dsl.TargetFormat

/*
 * Bilgisayar (Windows) programı. Bütün ekranlar :shared modülünden gelir.
 * Kurulum dosyası: gradle :desktopApp:packageMsi  →  desktopApp/build/compose/binaries/main/msi/
 */
plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

val surum = rootProject.file("surum.txt").readText().trim()


dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
}

compose.desktop {
    application {
        mainClass = "com.teksosdoner.app.MainKt"
        jvmArgs += listOf("-Dteksos.surum=$surum", "-Dfile.encoding=UTF-8")
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "Teksos"
            packageVersion = surum
            description = "Teksos Döner kasa ve yönetim programı"
            vendor = "Teksos Döner"
            copyright = "2026 Teksos Döner"
            modules("java.net.http", "java.prefs", "java.desktop", "jdk.crypto.ec", "jdk.unsupported")
            windows {
                iconFile.set(project.file("ikon/teksos.ico"))
                menuGroup = "Teksos Döner"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "6f3c2a51-8e4b-4d27-9c1a-7b2e5f9d0a13"
            }
        }
    }
}
