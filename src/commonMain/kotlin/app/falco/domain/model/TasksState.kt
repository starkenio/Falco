package app.falco.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class TasksState(
    /** Insertion ordered (the order is used by "next task"). */
    val tasks: Map<String, Task>,
    val selected: String,
    val undo: UndoState = UndoState(),
) {
    val selectedTask: Task
        get() = tasks[selected] ?: tasks.values.first()

    companion object {
        fun initial(taskId: String): TasksState {
            val task = Task(id = taskId)
            return TasksState(tasks = mapOf(task.id to task), selected = task.id)
        }
    }
}
