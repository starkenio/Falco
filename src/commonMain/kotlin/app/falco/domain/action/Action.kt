package app.falco.domain.action

import app.falco.domain.model.Screen
import app.falco.domain.model.Theme

sealed interface Action

data class ChangeGlobalShortcutKey(val key: String) : Action

data class ChangeTheme(val theme: Theme?) : Action

data class OpenScreen(val screen: Screen) : Action
