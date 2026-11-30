package app.falco.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.unit.dp
import app.falco.domain.action.UpdateTaskTitle
import app.falco.domain.model.Task
import app.falco.presentation.Dimens
import app.falco.presentation.Input
import app.falco.presentation.LocalStore
import app.falco.presentation.Section
import app.falco.presentation.Type

/** Port of screens/task. */
@Composable
fun TaskScreen() {
    val store = LocalStore.current
    val state by store.state.collectAsState()
    val task = state.tasks.selectedTask

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.xl),
    ) {
        key(task.id) {
            TaskTitle(task)
            Section("\uD83D\uDD1C", "Todos", paddedContent = false) { TaskTodos(task.todos) }
            Section("\uD83D\uDCCC", "Bookmarks", paddedContent = false) { TaskBookmarks(task.bookmarks) }
            Section("\uD83D\uDCDD", "Notes") { TaskNote(task.note) }
        }
    }
}

@Composable
internal fun TaskTitle(task: Task) {
    val store = LocalStore.current

    Row(Modifier.padding(start = Dimens.gutter, end = Dimens.pageEnd + 30.dp)) {
        Input(
            id = "title-text",
            value = task.title,
            textStyle = Type.title,
            placeholder = "Title...",
            tabbable = false,
            offsetY = 0.dp,
            onChange = { store.dispatch(UpdateTaskTitle(it.ifEmpty { "Untitled" })) },
            onKeyDown = { event, context ->
                if (event.key == Key.Escape) {
                    context.blur()
                    true
                } else {
                    false
                }
            },
        )
    }
}
