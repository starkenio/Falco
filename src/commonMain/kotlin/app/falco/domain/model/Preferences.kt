package app.falco.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Preferences(
    /** null = follow the OS (the original picked the OS theme on first start). */
    val theme: Theme? = null,
    /** Key used together with Ctrl+Shift (Cmd+Shift on macOS) for the global "open" shortcut. */
    val globalShortcutKey: String = "F",
)
