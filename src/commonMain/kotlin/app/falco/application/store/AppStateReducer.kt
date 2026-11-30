package app.falco.application.store

import app.falco.domain.action.Action
import app.falco.domain.action.ChangeGlobalShortcutKey
import app.falco.domain.action.ChangeTheme
import app.falco.domain.action.OpenScreen
import app.falco.domain.model.AppState
import app.falco.domain.reducer.reduceTasks

internal fun reduceAppState(state: AppState, action: Action): AppState = when (action) {
    is OpenScreen -> state.copy(selectedScreen = action.screen)
    is ChangeTheme -> state.copy(preferences = state.preferences.copy(theme = action.theme))
    is ChangeGlobalShortcutKey -> state.copy(preferences = state.preferences.copy(globalShortcutKey = action.key))
    else -> state.copy(tasks = reduceTasks(state.tasks, action))
}
