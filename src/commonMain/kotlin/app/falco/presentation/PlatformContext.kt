package app.falco.presentation

import androidx.compose.runtime.staticCompositionLocalOf
import app.falco.application.port.Platform

val LocalPlatform = staticCompositionLocalOf<Platform> {
    error("Platform not provided")
}
