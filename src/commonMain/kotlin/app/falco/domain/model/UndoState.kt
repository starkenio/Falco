package app.falco.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class UndoState(
    val lastAction: String? = null,
    val past: List<Task> = emptyList(),
    val future: List<Task> = emptyList(),
)
