package app.falco.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Todo(
    override val id: String = "",
    val text: String = "",
    val isCompleted: Boolean = false,
    val ident: Int = 0,
    val autoCompleted: Boolean = false,
) : WithId
