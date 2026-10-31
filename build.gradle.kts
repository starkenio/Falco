import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("multiplatform") version "2.1.0"
    kotlin("plugin.serialization") version "2.1.0"
    kotlin("plugin.compose") version "2.1.0"
    id("org.jetbrains.compose") version "1.7.3"
}

group = "app.falco"
version = "1.0.0"

kotlin {
    jvm("desktop")

    sourceSets {
        val desktopMain by getting

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation("com.mohamedrejeb.richeditor:richeditor-compose:1.0.0-rc10")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
            // Global (system wide) keyboard shortcut. Works on Windows, X11 and macOS (not on Wayland).
            implementation("com.github.kwhat:jnativehook:2.2.2")
        }
    }
}

compose.desktop {
    application {
        mainClass = "app.falco.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.Dmg)
            packageName = "Falco"
            packageVersion = "1.0.0"
            description = "Menu/tray app that helps you focus on a single task"
            vendor = "Falco"
            includeAllModules = true

            windows {
                iconFile.set(project.file("icons/icon.ico"))
                menuGroup = "Falco"
                shortcut = true
            }
            linux {
                iconFile.set(project.file("icons/icon.png"))
                shortcut = true
            }
        }
    }
}
