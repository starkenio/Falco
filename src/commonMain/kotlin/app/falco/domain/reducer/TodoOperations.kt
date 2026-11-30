package app.falco.domain.reducer

import app.falco.domain.model.Todo

internal fun createTodo(id: String, after: Todo? = null, text: String = ""): Todo =
    Todo(id = id, text = text, ident = after?.ident ?: 0)

internal fun pasteTodos(todos: List<Todo>, id: String, clipboard: String, newIds: List<String>): List<Todo> {
    val lines = clipboardLines(clipboard)
    if (lines.isEmpty()) return todos
    require(newIds.size == lines.size - 1) { "One UUID is required for every pasted todo after the first line" }

    val index = todos.indexOfFirst { it.id == id }
    if (index == -1) return todos

    val updated = todos[index].copy(text = lines.first())
    var result: List<Todo> = todos.toMutableList().also { it[index] = updated }

    lines.drop(1).zip(newIds).asReversed().forEach { (text, newId) ->
        result = result.insertAfter(updated.id, createTodo(id = newId, after = updated, text = text))
    }
    return result
}

internal fun toggleTodo(todos: List<Todo>, id: String): List<Todo> {
    val index = todos.indexOfFirst { it.id == id }
    if (index == -1) return todos

    val result = todos.toMutableList()
    val todo = result[index].let { it.copy(isCompleted = !it.isCompleted, autoCompleted = false) }
    result[index] = todo

    for (i in index + 1 until result.size) {
        val other = result[i]
        if (other.ident <= todo.ident) break
        if (todo.isCompleted == other.isCompleted) continue

        result[i] = when {
            todo.isCompleted -> other.copy(isCompleted = true, autoCompleted = true)
            other.autoCompleted -> other.copy(isCompleted = false, autoCompleted = false)
            else -> other
        }
    }

    return result
}
