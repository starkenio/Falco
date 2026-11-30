package app.falco.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.falco.domain.action.MoveTodo
import app.falco.domain.action.RemoveTodo
import app.falco.domain.action.ToggleTodo
import app.falco.domain.action.UpdateTodoIdent
import app.falco.domain.action.UpdateTodoText
import app.falco.domain.model.Todo
import app.falco.presentation.AddButton
import app.falco.presentation.Dimens
import app.falco.presentation.Input
import app.falco.presentation.LocalColors
import app.falco.presentation.LocalStore
import app.falco.presentation.ReorderableColumn
import app.falco.presentation.SortableRow
import app.falco.presentation.focusOnTodoWithIndex
import app.falco.presentation.isCmd

// --- todos -------------------------------------------------------------------------------------

@Composable
internal fun TaskTodos(todos: List<Todo>) {
    val store = LocalStore.current
    val colors = LocalColors.current

    Column(Modifier.fillMaxWidth()) {
        ReorderableColumn(
            items = todos,
            itemKey = { it.id },
            latestItems = { store.state.value.tasks.selectedTask.todos },
            onMove = { id, by -> store.dispatch(MoveTodo(id, by)) },
        ) { todo, i, dragHandle, isDragging ->
            SortableRow(
                dragHandle = dragHandle,
                isDragging = isDragging,
                indent = todo.ident,
                onCmdClick = { store.dispatch(ToggleTodo(todo.id)) },
            ) {
                TodoCheckbox(todo.isCompleted) { store.dispatch(ToggleTodo(todo.id)) }
                Input(
                    modifier = Modifier.weight(1f),
                    id = "todo-text-$i",
                    value = todo.text,
                    textColor = if (todo.isCompleted) colors.line else null,
                    strikethrough = todo.isCompleted,
                    onChange = { text ->
                        if (text.isEmpty() || text != todo.text) {
                            store.dispatch(UpdateTodoText(todo.id, text))
                        }
                    },
                    onPasteLines = { store.pasteTodos(todo.id, it) },
                    onKeyDown = { e, ctx ->
                        val cmd = e.isCmd
                        when {
                            e.key == Key.Backspace && (ctx.value.isEmpty() || cmd) -> {
                                store.dispatch(RemoveTodo(todo.id))
                                focusOnTodoWithIndex(i - 1)
                                true
                            }
                            e.key == Key.Enter -> {
                                store.newTodo(after = todo)
                                true
                            }
                            e.key == Key.Escape -> {
                                ctx.blur()
                                true
                            }
                            !cmd && e.key == Key.DirectionUp -> {
                                focusOnTodoWithIndex(i - 1)
                                true
                            }
                            !cmd && e.key == Key.DirectionDown -> {
                                focusOnTodoWithIndex(i + 1)
                                true
                            }
                            cmd && e.key == Key.DirectionUp -> {
                                store.dispatch(MoveTodo(todo.id, -1))
                                true
                            }
                            cmd && e.key == Key.DirectionDown -> {
                                store.dispatch(MoveTodo(todo.id, +1))
                                true
                            }
                            cmd && e.key == Key.LeftBracket -> {
                                store.dispatch(UpdateTodoIdent(todo.id, -1))
                                true
                            }
                            cmd && e.key == Key.RightBracket -> {
                                store.dispatch(UpdateTodoIdent(todo.id, 1))
                                true
                            }
                            cmd && e.isShiftPressed && e.key == Key.C -> {
                                store.dispatch(ToggleTodo(todo.id))
                                true
                            }
                            else -> false
                        }
                    },
                )
            }
        }

        Box(Modifier.padding(start = Dimens.gutter)) {
            AddButton(if (todos.isEmpty()) "todo" else "another") { store.newTodo() }
        }
    }
}

@Composable
private fun TodoCheckbox(isChecked: Boolean, onClick: () -> Unit) {
    val colors = LocalColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()

    if (isChecked) {
        Box(
            Modifier
                .size(Dimens.box)
                .clip(CircleShape)
                .background(colors.accent)
                .hoverable(interaction)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text("\u2713", fontSize = 14.sp, lineHeight = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    } else {
        val shape = RoundedCornerShape(Dimens.radius)
        Box(
            Modifier
                .size(Dimens.box)
                .clip(shape)
                .background(colors.boxBackground)
                .border(BorderStroke(1.dp, if (hovered) colors.accent else colors.border), shape)
                .hoverable(interaction)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        )
    }
}
