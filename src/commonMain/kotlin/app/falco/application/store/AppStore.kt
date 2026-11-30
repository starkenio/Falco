package app.falco.application.store

import app.falco.domain.action.Action
import app.falco.domain.action.DeleteTask
import app.falco.domain.action.NewBookmark
import app.falco.domain.action.NewBookmarkBatch
import app.falco.domain.action.NewTask
import app.falco.domain.action.NewTodo
import app.falco.domain.action.PasteBookmarks
import app.falco.domain.action.PasteTodos
import app.falco.domain.model.AppState
import app.falco.domain.model.Bookmark
import app.falco.domain.model.Todo
import app.falco.domain.reducer.clipboardLines
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import app.falco.util.generateUuidV7

class AppStore(
    initial: AppState? = null,
    private val generateId: () -> String = ::generateUuidV7,
) {
    private val _state = MutableStateFlow((initial ?: initialAppState(generateId)).sanitized(generateId))
    val state: StateFlow<AppState> = _state.asStateFlow()

    fun dispatch(action: Action) {
        _state.update { reduceAppState(it, action) }
    }

    fun newTask() = dispatch(NewTask(generateId()))

    fun deleteTask(id: String) = dispatch(DeleteTask(id, generateId()))

    fun newTodo(after: Todo? = null) = dispatch(NewTodo(generateId(), after))

    fun newBookmark(after: Bookmark? = null) = dispatch(NewBookmark(generateId(), after))

    fun newBookmarks(uris: List<String>) = dispatch(
        NewBookmarkBatch(uris.filter { it.isNotEmpty() }.map { Bookmark(id = generateId(), uri = it) }),
    )

    fun pasteTodos(id: String, clipboard: String) = dispatch(
        PasteTodos(id, clipboard, clipboardLines(clipboard).drop(1).map { generateId() }),
    )

    fun pasteBookmarks(id: String, clipboard: String) = dispatch(
        PasteBookmarks(id, clipboard, clipboardLines(clipboard).drop(1).map { generateId() }),
    )
}
