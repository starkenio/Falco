package app.falco.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

fun reduce(state: AppState, action: Action): AppState = when (action) {
    is OpenScreen -> state.copy(selectedScreen = action.screen)
    is ChangeTheme -> state.copy(preferences = state.preferences.copy(theme = action.theme))
    is ChangeGlobalShortcutKey -> state.copy(preferences = state.preferences.copy(globalShortcutKey = action.key))
    else -> state.copy(tasks = reduceTasks(state.tasks, action))
}

/** Redux store replacement: single immutable state + `dispatch`. */
class AppStore(initial: AppState = AppState()) {
    private val _state = MutableStateFlow(initial.sanitized())
    val state: StateFlow<AppState> = _state.asStateFlow()

    fun dispatch(action: Action) {
        _state.update { reduce(it, action) }
    }
}

/** Protects against a hand-edited / corrupted state file. */
private fun AppState.sanitized(): AppState {
    if (tasks.tasks.isEmpty()) return copy(tasks = TasksState.initial())
    if (!tasks.tasks.containsKey(tasks.selected)) {
        return copy(tasks = tasks.copy(selected = tasks.tasks.keys.first()))
    }
    return this
}
