package app.falco.application.store

import app.falco.domain.model.AppState
import app.falco.domain.model.TasksState
import app.falco.util.generateUuidV7

fun initialAppState(generateId: () -> String = ::generateUuidV7): AppState =
    AppState(tasks = TasksState.initial(taskId = generateId()))
