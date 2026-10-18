package app.falco.model

import app.falco.util.generateId
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

interface WithId {
    val id: String
}

@Serializable
data class Todo(
    override val id: String = generateId("todo"),
    val text: String = "",
    val isCompleted: Boolean = false,
    val ident: Int = 0,
    val autoCompleted: Boolean = false,
) : WithId

@Serializable
data class Bookmark(
    override val id: String = generateId("bookmark"),
    val uri: String = "",
) : WithId

@Serializable
data class Task(
    val id: String = generateId("task"),
    val title: String = "",
    val todos: List<Todo> = emptyList(),
    val bookmarks: List<Bookmark> = emptyList(),
    val note: String = "",
)

@Serializable
data class UndoState(
    val lastAction: String? = null,
    val past: List<Task> = emptyList(),
    val future: List<Task> = emptyList(),
)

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
        fun initial(): TasksState {
            val task = Task()
            return TasksState(tasks = mapOf(task.id to task), selected = task.id)
        }
    }
}

@Serializable
enum class Screen {
    @SerialName("task") TASK,
    @SerialName("shortcuts") SHORTCUTS,
    @SerialName("preferences") PREFERENCES,
    @SerialName("changelog") CHANGELOG,
    @SerialName("about") ABOUT,
}

@Serializable
enum class Theme(val label: String) {
    @SerialName("light") LIGHT("light"),
    @SerialName("dark") DARK("dark"),
}

@Serializable
data class Preferences(
    /** null = follow the OS (the original picked the OS theme on first start). */
    val theme: Theme? = null,
    /** Key used together with Ctrl+Shift (Cmd+Shift on macOS) for the global "open" shortcut. */
    val globalShortcutKey: String = "F",
)

@Serializable
data class AppState(
    val tasks: TasksState = TasksState.initial(),
    val selectedScreen: Screen = Screen.TASK,
    val preferences: Preferences = Preferences(),
)
