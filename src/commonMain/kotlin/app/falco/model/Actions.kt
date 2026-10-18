package app.falco.model

sealed interface Action

// --- app level ---------------------------------------------------------------------------------

data class OpenScreen(val screen: Screen) : Action
data class ChangeTheme(val theme: Theme?) : Action
data class ChangeGlobalShortcutKey(val key: String) : Action

// --- tasks level (modules/tasks) ---------------------------------------------------------------

sealed interface TasksAction : Action

data object NewTask : TasksAction
data class SelectTask(val id: String) : TasksAction
data object NextTask : TasksAction
data class DeleteTask(val id: String) : TasksAction
data class ImportTask(val task: Task) : TasksAction
data object Undo : TasksAction
data object Redo : TasksAction

// --- single task level (modules/task) ----------------------------------------------------------

sealed interface TaskAction : Action {
    /** Same names as the Redux action types; used by the undo "merge" rules. */
    val type: String
}

data class UpdateTaskTitle(val title: String) : TaskAction {
    override val type get() = "task/updateTaskTitle"
}

data class NewTodo(val after: Todo? = null) : TaskAction {
    override val type get() = "task/newTodo"
}

data class PasteTodos(val id: String, val clipboard: String) : TaskAction {
    override val type get() = "task/pasteTasks"
}

data class ToggleTodo(val id: String) : TaskAction {
    override val type get() = "task/toggleTodo"
}

data class UpdateTodoIdent(val id: String, val by: Int) : TaskAction {
    override val type get() = "task/updateTodoIdent"
}

data class UpdateTodoText(val id: String, val text: String) : TaskAction {
    override val type get() = "task/updateTodoText"
}

data class RemoveTodo(val id: String) : TaskAction {
    override val type get() = "task/removeTodo"
}

data class MoveTodo(val id: String, val by: Int) : TaskAction {
    override val type get() = "task/moveTodo"
}

data object RemoveCompletedTodos : TaskAction {
    override val type get() = "task/removeCompletedTodos"
}

data class NewBookmark(val after: Bookmark? = null) : TaskAction {
    override val type get() = "task/newBookmark"
}

data class NewBookmarkBatch(val uris: List<String>) : TaskAction {
    override val type get() = "task/newBookmarkBatch"
}

data class PasteBookmarks(val id: String, val clipboard: String) : TaskAction {
    override val type get() = "task/pasteBookmarks"
}

data class UpdateBookmark(val id: String, val uri: String) : TaskAction {
    override val type get() = "task/updateBookmark"
}

data class RemoveBookmark(val id: String) : TaskAction {
    override val type get() = "task/removeBookmark"
}

data class MoveBookmark(val id: String, val by: Int) : TaskAction {
    override val type get() = "task/moveBookmark"
}

data class UpdateNote(val note: String) : TaskAction {
    override val type get() = "task/updateNote"
}
