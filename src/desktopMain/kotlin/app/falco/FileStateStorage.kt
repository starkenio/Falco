package app.falco

import app.falco.model.AppState
import app.falco.util.AppJson
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Replacement for `localStorage` (utils/storage + utils/stateRestore).
 *
 * Windows: %APPDATA%\Falco\state.json
 * Linux:   $XDG_CONFIG_HOME/Falco/state.json (default ~/.config/Falco)
 * macOS:   ~/Library/Application Support/Falco/state.json
 */
class FileStateStorage {
    @Serializable
    private data class StoredState(val version: Int, val store: AppState)

    private val dir: File = dataDir()
    private val file = File(dir, "state.json")
    private val legacyFile = File(legacyDataDir(), "state.json")

    fun load(): AppState? = runCatching {
        val source = when {
            file.exists() -> file
            legacyFile.exists() -> legacyFile
            else -> return null
        }
        val stored = AppJson.decodeFromString<StoredState>(source.readText())
        if (stored.version == VERSION) stored.store else null
    }.getOrNull()

    @Synchronized
    fun save(state: AppState) {
        runCatching {
            dir.mkdirs()
            val tmp = File(dir, "state.json.tmp")
            tmp.writeText(AppJson.encodeToString(StoredState(VERSION, state)))
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private companion object {
        const val VERSION = 3

        fun dataDir(): File {
            val os = System.getProperty("os.name").orEmpty().lowercase()
            val home = System.getProperty("user.home")
            return when {
                "win" in os -> File(System.getenv("APPDATA") ?: "$home\\AppData\\Roaming", "Falco")
                "mac" in os -> File(home, "Library/Application Support/Falco")
                else -> File(System.getenv("XDG_CONFIG_HOME") ?: "$home/.config", "Falco")
            }
        }

        fun legacyDataDir(): File {
            val os = System.getProperty("os.name").orEmpty().lowercase()
            val home = System.getProperty("user.home")
            return when {
                "win" in os -> File(System.getenv("APPDATA") ?: "$home\\AppData\\Roaming", "FocusedTask")
                "mac" in os -> File(home, "Library/Application Support/FocusedTask")
                else -> File(System.getenv("XDG_CONFIG_HOME") ?: "$home/.config", "FocusedTask")
            }
        }
    }
}
