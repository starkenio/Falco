package app.falco.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import app.falco.isMacOs

/** "Cmd" of the original: Meta on macOS, Ctrl on Windows and Linux. */
val KeyEvent.isCmd: Boolean
    get() = if (isMacOs) isMetaPressed else isCtrlPressed

val PointerKeyboardModifiers.isCmd: Boolean
    get() = if (isMacOs) isMetaPressed else isCtrlPressed

val cmdLabel: String get() = if (isMacOs) "\u2318 Cmd" else "Ctrl"

/**
 * Replacement for `document.getElementById(id).click()` (utils/focusOn.tsx).
 * Inputs register themselves while they are in "display" mode; focusing = start editing.
 */
object FocusRegistry {
    private val handlers = mutableMapOf<String, () -> Unit>()

    fun register(id: String, handler: () -> Unit) {
        handlers[id] = handler
    }

    fun unregister(id: String, handler: () -> Unit) {
        if (handlers[id] === handler) handlers.remove(id)
    }

    fun focusOn(id: String) {
        handlers[id]?.invoke()
    }
}

fun focusOnTodoWithIndex(index: Int) = FocusRegistry.focusOn("todo-text-$index")

fun focusOnBookmarkWithIndex(index: Int) = FocusRegistry.focusOn("bookmark-$index")

/** Number of text inputs currently in edit mode (the original checked `e.target` was a TEXTAREA/INPUT). */
object InputState {
    var editing by mutableIntStateOf(0)
}
