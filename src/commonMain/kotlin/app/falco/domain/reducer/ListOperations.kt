package app.falco.domain.reducer

import app.falco.domain.model.WithId

internal fun <T : WithId> List<T>.insertAfter(afterId: String?, item: T): List<T> {
    val insertAt = if (afterId != null) indexOfFirst { it.id == afterId } else -1
    return if (insertAt == -1) {
        this + item
    } else {
        toMutableList().apply { add(insertAt + 1, item) }
    }
}

internal fun <T : WithId> List<T>.move(id: String, by: Int): List<T> {
    val index = indexOfFirst { it.id == id }
    val newIndex = index + by
    if (index !in indices || newIndex !in indices) return this

    return toMutableList().apply {
        add(newIndex, removeAt(index))
    }
}
