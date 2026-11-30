package app.falco.domain.action

import app.falco.domain.model.Task

sealed interface TasksAction : Action

data class DeleteTask(val id: String, val fallbackTaskId: String) : TasksAction

data class ImportTask(val task: Task) : TasksAction

data class NewTask(val id: String) : TasksAction

data object NextTask : TasksAction

data object Redo : TasksAction

data class SelectTask(val id: String) : TasksAction

data object Undo : TasksAction
