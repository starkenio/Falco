package app.falco.model

import app.falco.util.generateId

// Port of modules/task/utils.tsx + modules/task/index.tsx (immutable instead of Immer).

internal fun createTodo(after: Todo? = null, text: String = ""): Todo =
    Todo(id = generateId("todo"), text = text, ident = after?.ident ?: 0)

internal fun createBookmark(uri: String = ""): Bookmark =
    Bookmark(id = generateId("bookmark"), uri = uri)

internal fun <T : WithId> List<T>.insertAfter(afterId: String?, item: T): List<T> {
    val insertAt = if (afterId != null) indexOfFirst { it.id == afterId } else -1
    return if (insertAt == -1) {
        this + item
    } else {
        toMutableList().apply { add(insertAt + 1, item) }
    }
}

internal fun <T : WithId> List<T>.move(id: String, by: Int): List<T> {
    val index = indexOfFirst { it.id == id }
    val newIndex = index + by
    if (index !in indices || newIndex !in indices) return this

    val result = toMutableList()
    val item = result.removeAt(index)
    result.add(newIndex, item)
    return result
}

private val LIST_PREFIX = Regex("""^[\W]*(-|\*) (\[( |x)\] )?""")

/** Splits pasted text into lines, stripping "- ", "* ", "- [ ] ", "- [x] " prefixes. */
internal fun clipboardLines(clipboard: String): List<String> =
    clipboard
        .split('\n')
        .map { it.replace(LIST_PREFIX, "") }
        .map { it.trim() }
        .filter { it.isNotEmpty() }

internal fun pasteTodos(todos: List<Todo>, id: String, clipboard: String): List<Todo> {
    val lines = clipboardLines(clipboard)
    if (lines.isEmpty()) return todos

    val index = todos.indexOfFirst { it.id == id }
    if (index == -1) return todos

    val updated = todos[index].copy(text = lines.first())
    var result: List<Todo> = todos.toMutableList().also { it[index] = updated }

    lines.drop(1).reversed().forEach { text ->
        result = result.insertAfter(updated.id, createTodo(after = updated, text = text))
    }
    return result
}

internal fun pasteBookmarks(bookmarks: List<Bookmark>, id: String, clipboard: String): List<Bookmark> {
    val lines = clipboardLines(clipboard)
    if (lines.isEmpty()) return bookmarks

    val index = bookmarks.indexOfFirst { it.id == id }
    if (index == -1) return bookmarks

    val updated = bookmarks[index].copy(uri = lines.first())
    var result: List<Bookmark> = bookmarks.toMutableList().also { it[index] = updated }

    lines.drop(1).reversed().forEach { text ->
        result = result.insertAfter(updated.id, createBookmark(uri = text))
    }
    return result
}

internal fun toggleTodo(todos: List<Todo>, id: String): List<Todo> {
    val index = todos.indexOfFirst { it.id == id }
    if (index == -1) return todos

    val result = todos.toMutableList()
    val todo = result[index].let { it.copy(isCompleted = !it.isCompleted, autoCompleted = false) }
    result[index] = todo

    // Completing (or re-opening) a todo propagates to the todos nested under it.
    for (i in index + 1 until result.size) {
        val other = result[i]

        if (other.ident <= todo.ident) break
        if (todo.isCompleted == other.isCompleted) continue

        if (todo.isCompleted) {
            result[i] = other.copy(isCompleted = true, autoCompleted = true)
        } else if (other.autoCompleted) {
            result[i] = other.copy(isCompleted = false, autoCompleted = false)
        }
    }

    return result
}

fun reduceTask(task: Task, action: TaskAction): Task = when (action) {
    is UpdateTaskTitle -> task.copy(title = action.title)

    is NewTodo -> task.copy(
        todos = task.todos.insertAfter(action.after?.id, createTodo(after = action.after)),
    )

    is PasteTodos -> task.copy(todos = pasteTodos(task.todos, action.id, action.clipboard))

    is ToggleTodo -> task.copy(todos = toggleTodo(task.todos, action.id))

    is UpdateTodoIdent -> task.copy(
        todos = task.todos.map {
            if (it.id == action.id) it.copy(ident = maxOf(0, it.ident + action.by)) else it
        },
    )

    is UpdateTodoText -> if (action.text.isNotEmpty()) {
        task.copy(todos = task.todos.map { if (it.id == action.id) it.copy(text = action.text) else it })
    } else {
        // Clearing the text of a todo removes it.
        task.copy(todos = task.todos.filter { it.id != action.id })
    }

    is RemoveTodo -> task.copy(todos = task.todos.filter { it.id != action.id })

    is MoveTodo -> task.copy(todos = task.todos.move(action.id, action.by))

    RemoveCompletedTodos -> task.copy(todos = task.todos.filter { !it.isCompleted })

    is NewBookmark -> task.copy(
        bookmarks = task.bookmarks.insertAfter(action.after?.id, createBookmark()),
    )

    is NewBookmarkBatch -> task.copy(
        bookmarks = action.uris
            .filter { it.isNotEmpty() }
            .fold(task.bookmarks) { list, uri -> list.insertAfter(null, createBookmark(uri)) },
    )

    is PasteBookmarks -> task.copy(bookmarks = pasteBookmarks(task.bookmarks, action.id, action.clipboard))

    is UpdateBookmark -> if (action.uri.isNotEmpty()) {
        task.copy(bookmarks = task.bookmarks.map { if (it.id == action.id) it.copy(uri = action.uri) else it })
    } else {
        task.copy(bookmarks = task.bookmarks.filter { it.id != action.id })
    }

    is RemoveBookmark -> task.copy(bookmarks = task.bookmarks.filter { it.id != action.id })

    is MoveBookmark -> task.copy(bookmarks = task.bookmarks.move(action.id, action.by))

    is UpdateNote -> task.copy(note = action.note)
}
