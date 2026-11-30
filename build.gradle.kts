import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("multiplatform") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
    kotlin("plugin.compose") version "2.4.21"
    id("org.jetbrains.compose") version "1.12.2"
}

group = "app.falco"
version = "1.0.0"

kotlin {
    jvmToolchain(21)

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    sourceSets {
        val desktopMain = getByName("desktopMain")

        commonMain.dependencies {
            implementation("org.jetbrains.compose.runtime:runtime:1.12.2")
            implementation("org.jetbrains.compose.foundation:foundation:1.12.2")
            implementation("org.jetbrains.compose.material3:material3:1.12.0-alpha03")
            implementation("org.jetbrains.compose.ui:ui:1.12.2")
            implementation("com.mohamedrejeb.richeditor:richeditor-compose:1.2.1")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")
            // Global (system wide) keyboard shortcut. Works on Windows, X11 and macOS (not on Wayland).
            implementation("com.github.kwhat:jnativehook:2.2.2")
        }
    }
}

compose.desktop {
    application {
        mainClass = "app.falco.infrastructure.bootstrap.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Rpm)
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
