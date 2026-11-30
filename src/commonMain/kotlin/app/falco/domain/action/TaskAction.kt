package app.falco.domain.action

import app.falco.domain.model.Bookmark
import app.falco.domain.model.Todo

sealed interface TaskAction : Action {
    /** Same names as the Redux action types; used by the undo "merge" rules. */
    val type: String
}

data class MoveBookmark(val id: String, val by: Int) : TaskAction {
    override val type get() = "task/moveBookmark"
}

data class MoveTodo(val id: String, val by: Int) : TaskAction {
    override val type get() = "task/moveTodo"
}

data class NewBookmark(val id: String, val after: Bookmark? = null) : TaskAction {
    override val type get() = "task/newBookmark"
}

data class NewBookmarkBatch(val bookmarks: List<Bookmark>) : TaskAction {
    override val type get() = "task/newBookmarkBatch"
}

data class NewTodo(val id: String, val after: Todo? = null) : TaskAction {
    override val type get() = "task/newTodo"
}

data class PasteBookmarks(val id: String, val clipboard: String, val newIds: List<String>) : TaskAction {
    override val type get() = "task/pasteBookmarks"
}

data class PasteTodos(val id: String, val clipboard: String, val newIds: List<String>) : TaskAction {
    override val type get() = "task/pasteTasks"
}

data class RemoveBookmark(val id: String) : TaskAction {
    override val type get() = "task/removeBookmark"
}

data object RemoveCompletedTodos : TaskAction {
    override val type get() = "task/removeCompletedTodos"
}

data class RemoveTodo(val id: String) : TaskAction {
    override val type get() = "task/removeTodo"
}

data class ToggleTodo(val id: String) : TaskAction {
    override val type get() = "task/toggleTodo"
}

data class UpdateBookmark(val id: String, val uri: String) : TaskAction {
    override val type get() = "task/updateBookmark"
}

data class UpdateNote(val note: String) : TaskAction {
    override val type get() = "task/updateNote"
}

data class UpdateTaskTitle(val title: String) : TaskAction {
    override val type get() = "task/updateTaskTitle"
}

data class UpdateTodoIdent(val id: String, val by: Int) : TaskAction {
    override val type get() = "task/updateTodoIdent"
}

data class UpdateTodoText(val id: String, val text: String) : TaskAction {
    override val type get() = "task/updateTodoText"
}
