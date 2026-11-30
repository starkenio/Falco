package app.falco.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: String = "",
    val title: String = "",
    val todos: List<Todo> = emptyList(),
    val bookmarks: List<Bookmark> = emptyList(),
    val note: String = "",
)
