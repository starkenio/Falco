package app.falco.model

// Port of modules/tasks/index.ts: multiple tasks + per-task undo/redo history.

const val MAX_UNDO = 100

/**
 * Typing into a freshly created todo/bookmark must not create a second undo step:
 * `updateTodoText` right after `newTodo` is merged into the same step.
 */
private val UNDO_SKIP_ACTIONS = mapOf(
    "task/updateTodoText" to "task/newTodo",
    "task/updateBookmark" to "task/newBookmark",
)

fun reduceTasks(state: TasksState, action: Action): TasksState = when (action) {
    NewTask -> {
        val task = Task()
        TasksState(tasks = state.tasks + (task.id to task), selected = task.id)
    }

    is SelectTask -> if (!state.tasks.containsKey(action.id)) {
        state
    } else {
        TasksState(tasks = state.tasks, selected = action.id)
    }

    NextTask -> {
        val tasks = state.tasks.values.toList()
        val current = tasks.indexOfFirst { it.id == state.selected }
        if (tasks.size < 2 || current == -1) {
            state
        } else {
            val next = tasks.getOrNull(current + 1) ?: tasks.first()
            TasksState(tasks = state.tasks, selected = next.id)
        }
    }

    is DeleteTask -> if (!state.tasks.containsKey(action.id)) {
        state
    } else {
        var tasks = state.tasks - action.id
        var selected = state.selected

        if (selected == action.id) {
            val first = tasks.keys.firstOrNull()
            if (first != null) {
                selected = first
            } else {
                val fresh = Task(title = "Focus")
                tasks = tasks + (fresh.id to fresh)
                selected = fresh.id
            }
        }

        TasksState(tasks = tasks, selected = selected)
    }

    is ImportTask -> TasksState(
        tasks = state.tasks + (action.task.id to action.task),
        selected = action.task.id,
    )

    Undo -> {
        val (_, past, future) = state.undo
        if (past.isEmpty()) {
            state
        } else {
            state.copy(
                tasks = state.tasks + (state.selected to past.last()),
                undo = UndoState(
                    lastAction = "tasks/undo",
                    past = past.dropLast(1),
                    future = listOf(state.selectedTask) + future,
                ),
            )
        }
    }

    Redo -> {
        val (_, past, future) = state.undo
        if (future.isEmpty()) {
            state
        } else {
            state.copy(
                tasks = state.tasks + (state.selected to future.first()),
                undo = UndoState(
                    lastAction = "tasks/redo",
                    past = past + state.selectedTask,
                    future = future.drop(1),
                ),
            )
        }
    }

    is TaskAction -> forwardAction(state, action)

    else -> state
}

private fun forwardAction(state: TasksState, action: TaskAction): TasksState {
    val present = state.tasks[state.selected] ?: return state
    val updated = reduceTask(present, action)

    // Nothing changed -> no new undo step (the original relied on Immer returning the same reference).
    if (updated == present) return state

    val skipAfter = UNDO_SKIP_ACTIONS[action.type]
    val undo = if (skipAfter != null && skipAfter == state.undo.lastAction) {
        state.undo.copy(lastAction = action.type)
    } else {
        UndoState(
            lastAction = action.type,
            past = (state.undo.past + present).takeLast(MAX_UNDO),
            future = emptyList(),
        )
    }

    return state.copy(
        tasks = state.tasks + (updated.id to updated),
        undo = undo,
    )
}
