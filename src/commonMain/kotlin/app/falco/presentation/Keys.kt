package app.falco.presentation

import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import app.falco.platform.isMacOs

/** "Cmd" of the original: Meta on macOS, Ctrl on Windows and Linux. */
val KeyEvent.isCmd: Boolean
    get() = if (isMacOs) isMetaPressed else isCtrlPressed

val PointerKeyboardModifiers.isCmd: Boolean
    get() = if (isMacOs) isMetaPressed else isCtrlPressed

val cmdLabel: String get() = if (isMacOs) "\u2318 Cmd" else "Ctrl"

fun focusOnTodoWithIndex(index: Int) = FocusRegistry.focusOn("todo-text-$index")

fun focusOnBookmarkWithIndex(index: Int) = FocusRegistry.focusOn("bookmark-$index")
