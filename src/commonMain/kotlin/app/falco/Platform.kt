package app.falco

import androidx.compose.ui.unit.Density
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.runtime.staticCompositionLocalOf

import app.falco.model.Task

/** Everything the original app did through Electron (`utils/electron`). */
interface Platform {
    val appVersion: String

    fun openUri(uri: String)
    fun fileUriToPath(uri: String): String

    fun hideApp()
    fun quit()

    fun confirm(message: String, detail: String? = null, onYes: () -> Unit)
    fun saveTaskToFile(task: Task)
    fun readTaskFromFile(): Task?

    fun svgPainter(path: String, density: Density): Painter
    fun logo(): ImageBitmap
    fun changelog(): String
}

val LocalPlatform = staticCompositionLocalOf<Platform> { 
    error("Platform not provided") 
}
