package app.falco.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AppState(
    val tasks: TasksState,
    val selectedScreen: Screen = Screen.TASK,
    val preferences: Preferences = Preferences(),
)
