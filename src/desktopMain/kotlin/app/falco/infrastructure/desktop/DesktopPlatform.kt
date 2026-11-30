package app.falco.infrastructure.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.loadSvgPainter
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.Density
import app.falco.application.port.Platform
import app.falco.domain.model.Task
import app.falco.util.exportTask
import app.falco.util.importTask
import app.falco.util.isFilePathUri
import app.falco.util.isUri
import java.awt.Desktop
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.net.URI
import java.net.URLDecoder
import java.nio.file.Paths
import java.time.Instant
import javax.swing.JOptionPane

/** Windows / Linux / macOS implementation of everything the Electron shell did. */
class DesktopPlatform(
    private val onHide: () -> Unit,
    private val onQuit: () -> Unit,
) : Platform {

    private val os = System.getProperty("os.name").orEmpty().lowercase()

    override val appVersion: String = System.getProperty("jpackage.app-version") ?: "dev"

    override fun hideApp() = onHide()

    override fun quit() = onQuit()

    // --- open links / files ----------------------------------------------------------------

    override fun openUri(uri: String) {
        if (!isUri(uri)) return

        Thread {
            try {
                val desktop = if (Desktop.isDesktopSupported()) Desktop.getDesktop() else null
                if (isFilePathUri(uri)) {
                    if (desktop != null && desktop.isSupported(Desktop.Action.OPEN)) {
                        desktop.open(File(uri))
                    } else {
                        openWithSystemCommand(uri)
                    }
                } else {
                    if (desktop != null && desktop.isSupported(Desktop.Action.BROWSE)) {
                        desktop.browse(URI(uri))
                    } else {
                        openWithSystemCommand(uri)
                    }
                }
            } catch (e: Exception) {
                runCatching { openWithSystemCommand(uri) }
            }
        }.start()
    }

    private fun openWithSystemCommand(target: String) {
        val command = when {
            "win" in os -> listOf("rundll32", "url.dll,FileProtocolHandler", target)
            "mac" in os -> listOf("open", target)
            else -> listOf("xdg-open", target)
        }
        ProcessBuilder(command).start()
    }

    override fun fileUriToPath(uri: String): String =
        runCatching { Paths.get(URI(uri)).toString() }.getOrElse {
            URLDecoder.decode(uri.removePrefix("file://").removePrefix("file:"), "UTF-8")
        }

    // --- dialogs / files -------------------------------------------------------------------

    override fun confirm(message: String, detail: String?, onYes: () -> Unit) {
        val text = if (detail.isNullOrEmpty()) message else "$message\n\n$detail"
        val answer = JOptionPane.showConfirmDialog(null, text, "Falco", JOptionPane.YES_NO_CANCEL_OPTION)
        if (answer == JOptionPane.YES_OPTION) onYes()
    }

    override fun saveTaskToFile(task: Task) {
        val fileName = task.title.lowercase().replace(Regex("\\W+"), "_") + ".json"

        val dialog = FileDialog(null as Frame?, "Save As...", FileDialog.SAVE)
        File(System.getProperty("user.home"), "Desktop").takeIf { it.isDirectory }?.let { dialog.directory = it.absolutePath }
        dialog.file = fileName
        dialog.isVisible = true

        val chosen = dialog.file ?: return
        val target = File(dialog.directory ?: "", chosen)

        try {
            target.writeText(exportTask(task, Instant.now().toString()))
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(null, "An error occurred while writing the file: ${e.message}")
        }
    }

    override fun readTaskFromFile(): Task? {
        val dialog = FileDialog(null as Frame?, "Import...", FileDialog.LOAD)
        dialog.setFilenameFilter { _, name -> name.endsWith(".json", ignoreCase = true) }
        dialog.isVisible = true

        val chosen = dialog.file ?: return null
        val source = File(dialog.directory ?: "", chosen)

        return try {
            importTask(source.readText()).also {
                if (it == null) JOptionPane.showMessageDialog(null, "This file is not a Falco export.")
            }
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(null, "An error occurred while reading the file: ${e.message}")
            null
        }
    }

    // --- resources -------------------------------------------------------------------------

    override fun svgPainter(path: String, density: Density): Painter =
        useResource(path) { loadSvgPainter(it, density) }

    override fun logo(): ImageBitmap = useResource("logo.png", ::loadImageBitmap)

    override fun changelog(): String =
        Thread.currentThread().contextClassLoader
            ?.getResourceAsStream("CHANGELOG.md")
            ?.bufferedReader()
            ?.use { it.readText() }
            .orEmpty()
}
