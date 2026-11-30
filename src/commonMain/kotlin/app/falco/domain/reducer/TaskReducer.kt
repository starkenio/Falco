package app.falco.domain.reducer

import app.falco.domain.action.MoveBookmark
import app.falco.domain.action.MoveTodo
import app.falco.domain.action.NewBookmark
import app.falco.domain.action.NewBookmarkBatch
import app.falco.domain.action.NewTodo
import app.falco.domain.action.PasteBookmarks
import app.falco.domain.action.PasteTodos
import app.falco.domain.action.RemoveBookmark
import app.falco.domain.action.RemoveCompletedTodos
import app.falco.domain.action.RemoveTodo
import app.falco.domain.action.TaskAction
import app.falco.domain.action.ToggleTodo
import app.falco.domain.action.UpdateBookmark
import app.falco.domain.action.UpdateNote
import app.falco.domain.action.UpdateTaskTitle
import app.falco.domain.action.UpdateTodoIdent
import app.falco.domain.action.UpdateTodoText
import app.falco.domain.model.Task

fun reduceTask(task: Task, action: TaskAction): Task = when (action) {
    is UpdateTaskTitle -> task.copy(title = action.title)
    is NewTodo -> task.copy(
        todos = task.todos.insertAfter(action.after?.id, createTodo(id = action.id, after = action.after)),
    )
    is PasteTodos -> task.copy(todos = pasteTodos(task.todos, action.id, action.clipboard, action.newIds))
    is ToggleTodo -> task.copy(todos = toggleTodo(task.todos, action.id))
    is UpdateTodoIdent -> task.copy(
        todos = task.todos.map {
            if (it.id == action.id) it.copy(ident = maxOf(0, it.ident + action.by)) else it
        },
    )
    is UpdateTodoText -> if (action.text.isNotEmpty()) {
        task.copy(todos = task.todos.map { if (it.id == action.id) it.copy(text = action.text) else it })
    } else {
        task.copy(todos = task.todos.filter { it.id != action.id })
    }
    is RemoveTodo -> task.copy(todos = task.todos.filter { it.id != action.id })
    is MoveTodo -> task.copy(todos = task.todos.move(action.id, action.by))
    RemoveCompletedTodos -> task.copy(todos = task.todos.filter { !it.isCompleted })
    is NewBookmark -> task.copy(
        bookmarks = task.bookmarks.insertAfter(action.after?.id, createBookmark(id = action.id)),
    )
    is NewBookmarkBatch -> task.copy(
        bookmarks = task.bookmarks + action.bookmarks.filter { it.uri.isNotEmpty() },
    )
    is PasteBookmarks -> task.copy(
        bookmarks = pasteBookmarks(task.bookmarks, action.id, action.clipboard, action.newIds),
    )
    is UpdateBookmark -> if (action.uri.isNotEmpty()) {
        task.copy(bookmarks = task.bookmarks.map { if (it.id == action.id) it.copy(uri = action.uri) else it })
    } else {
        task.copy(bookmarks = task.bookmarks.filter { it.id != action.id })
    }
    is RemoveBookmark -> task.copy(bookmarks = task.bookmarks.filter { it.id != action.id })
    is MoveBookmark -> task.copy(bookmarks = task.bookmarks.move(action.id, action.by))
    is UpdateNote -> task.copy(note = action.note)
}
