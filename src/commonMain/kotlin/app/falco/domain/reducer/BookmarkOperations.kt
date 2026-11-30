package app.falco.domain.reducer

import app.falco.domain.model.Bookmark

internal fun createBookmark(id: String, uri: String = ""): Bookmark =
    Bookmark(id = id, uri = uri)

internal fun pasteBookmarks(
    bookmarks: List<Bookmark>,
    id: String,
    clipboard: String,
    newIds: List<String>,
): List<Bookmark> {
    val lines = clipboardLines(clipboard)
    if (lines.isEmpty()) return bookmarks
    require(newIds.size == lines.size - 1) { "One UUID is required for every pasted bookmark after the first line" }

    val index = bookmarks.indexOfFirst { it.id == id }
    if (index == -1) return bookmarks

    val updated = bookmarks[index].copy(uri = lines.first())
    var result: List<Bookmark> = bookmarks.toMutableList().also { it[index] = updated }

    lines.drop(1).zip(newIds).asReversed().forEach { (uri, newId) ->
        result = result.insertAfter(updated.id, createBookmark(id = newId, uri = uri))
    }
    return result
}
