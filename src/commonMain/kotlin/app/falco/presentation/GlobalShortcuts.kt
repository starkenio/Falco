package app.falco.presentation

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import app.falco.application.port.Platform
import app.falco.application.store.AppStore
import app.falco.domain.action.NextTask
import app.falco.domain.action.OpenScreen
import app.falco.domain.action.Redo
import app.falco.domain.action.Undo
import app.falco.domain.model.Bookmark
import app.falco.domain.model.Screen
import app.falco.util.bookmarkUri

fun openBookmark(bookmark: Bookmark?, platform: Platform) {
    if (bookmark == null) return
    bookmarkUri(bookmark.uri)?.let { platform.openUri(it) }
}

private val DIGIT_KEYS = listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine)

/** Port of hooks/useShortcuts.tsx (window level keyboard shortcuts). Returns true when handled. */
fun handleShortcut(event: KeyEvent, store: AppStore, platform: Platform): Boolean {
    if (event.type != KeyEventType.KeyDown) return false

    val state = store.state.value
    val cmd = event.isCmd
    val shift = event.isShiftPressed
    val notEditing = InputState.editing == 0

    if (state.selectedScreen != Screen.TASK) {
        if (event.key == Key.Escape) {
            store.dispatch(OpenScreen(Screen.TASK))
            return true
        }
        return false
    }

    val task = state.tasks.selectedTask

    when {
        cmd && shift && event.key == Key.T -> {
            val index = task.todos.indexOfFirst { !it.isCompleted }
            if (index == -1) store.newTodo() else focusOnTodoWithIndex(index)
        }
        cmd && !shift && event.key == Key.T -> store.newTodo()
        cmd && event.key == Key.B -> store.newBookmark()
        cmd && event.key == Key.N -> FocusRegistry.focusOn("note-text")
        cmd && event.key == Key.E -> FocusRegistry.focusOn("title-text")
        cmd && event.key == Key.H -> store.dispatch(OpenScreen(Screen.SHORTCUTS))
        cmd && event.key in DIGIT_KEYS ->
            openBookmark(task.bookmarks.getOrNull(DIGIT_KEYS.indexOf(event.key)), platform)
        cmd && event.key == Key.Zero -> openBookmark(task.bookmarks.lastOrNull(), platform)
        cmd && event.key == Key.Grave -> store.dispatch(NextTask)
        event.key == Key.Escape && notEditing -> platform.hideApp()
        cmd && event.key == Key.Z && notEditing -> store.dispatch(if (shift) Redo else Undo)
        else -> return false
    }
    return true
}
