package app.falco.application.store

import app.falco.domain.model.AppState
import app.falco.domain.model.TasksState

internal fun AppState.sanitized(generateId: () -> String): AppState {
    if (tasks.tasks.isEmpty()) return copy(tasks = TasksState.initial(taskId = generateId()))
    if (!tasks.tasks.containsKey(tasks.selected)) {
        return copy(tasks = tasks.copy(selected = tasks.tasks.keys.first()))
    }
    return this
}
