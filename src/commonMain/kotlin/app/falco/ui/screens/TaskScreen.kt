package app.falco.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.BasicRichTextEditor
import app.falco.LocalPlatform
import app.falco.model.Bookmark
import app.falco.model.MoveBookmark
import app.falco.model.MoveTodo
import app.falco.model.NewBookmark
import app.falco.model.NewTodo
import app.falco.model.PasteBookmarks
import app.falco.model.PasteTodos
import app.falco.model.RemoveBookmark
import app.falco.model.RemoveTodo
import app.falco.model.Task
import app.falco.model.Todo
import app.falco.model.ToggleTodo
import app.falco.model.UpdateBookmark
import app.falco.model.UpdateNote
import app.falco.model.UpdateTaskTitle
import app.falco.model.UpdateTodoIdent
import app.falco.model.UpdateTodoText
import app.falco.ui.AddButton
import app.falco.ui.Dimens
import app.falco.ui.FocusRegistry
import app.falco.ui.Input
import app.falco.ui.InputState
import app.falco.ui.LocalColors
import app.falco.ui.LocalStore
import app.falco.ui.ReorderableColumn
import app.falco.ui.Section
import app.falco.ui.SortableRow
import app.falco.ui.TextRender
import app.falco.ui.Type
import app.falco.ui.focusOnBookmarkWithIndex
import app.falco.ui.focusOnTodoWithIndex
import app.falco.ui.isCmd
import app.falco.util.bookmarkUri
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop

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
private fun TaskTitle(task: Task) {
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

// --- todos -------------------------------------------------------------------------------------

@Composable
private fun TaskTodos(todos: List<Todo>) {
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
                    onPasteLines = { store.dispatch(PasteTodos(todo.id, it)) },
                    onKeyDown = { e, ctx ->
                        val cmd = e.isCmd
                        when {
                            e.key == Key.Backspace && (ctx.value.isEmpty() || cmd) -> {
                                store.dispatch(RemoveTodo(todo.id))
                                focusOnTodoWithIndex(i - 1)
                                true
                            }
                            e.key == Key.Enter -> {
                                store.dispatch(NewTodo(after = todo))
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
            AddButton(if (todos.isEmpty()) "todo" else "another") { store.dispatch(NewTodo()) }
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

// --- bookmarks ---------------------------------------------------------------------------------

@Composable
private fun TaskBookmarks(bookmarks: List<Bookmark>) {
    val store = LocalStore.current
    val platform = LocalPlatform.current

    Column(Modifier.fillMaxWidth()) {
        ReorderableColumn(
            items = bookmarks,
            itemKey = { it.id },
            latestItems = { store.state.value.tasks.selectedTask.bookmarks },
            onMove = { id, by -> store.dispatch(MoveBookmark(id, by)) },
        ) { bookmark, i, dragHandle, isDragging ->
            SortableRow(
                dragHandle = dragHandle,
                isDragging = isDragging,
                onCmdClick = bookmarkUri(bookmark.uri)?.let { uri -> { platform.openUri(uri) } },
            ) {
                BookmarkOpenLink(bookmark, index = i + 1)
                Input(
                    modifier = Modifier.weight(1f),
                    id = "bookmark-$i",
                    value = bookmark.uri,
                    placeholder = "https://example.com",
                    textRender = TextRender.LINK,
                    onChange = { store.dispatch(UpdateBookmark(bookmark.id, it)) },
                    onPasteLines = { store.dispatch(PasteBookmarks(bookmark.id, it)) },
                    onKeyDown = { e, ctx ->
                        val cmd = e.isCmd
                        when {
                            e.key == Key.Backspace && (ctx.value.isEmpty() || cmd) -> {
                                store.dispatch(RemoveBookmark(bookmark.id))
                                focusOnBookmarkWithIndex(i - 1)
                                true
                            }
                            e.key == Key.Enter -> {
                                store.dispatch(NewBookmark(after = bookmark))
                                true
                            }
                            e.key == Key.Escape -> {
                                ctx.blur()
                                true
                            }
                            !cmd && e.key == Key.DirectionUp -> {
                                focusOnBookmarkWithIndex(i - 1)
                                true
                            }
                            !cmd && e.key == Key.DirectionDown -> {
                                focusOnBookmarkWithIndex(i + 1)
                                true
                            }
                            cmd && e.key == Key.DirectionUp -> {
                                store.dispatch(MoveBookmark(bookmark.id, -1))
                                true
                            }
                            cmd && e.key == Key.DirectionDown -> {
                                store.dispatch(MoveBookmark(bookmark.id, +1))
                                true
                            }
                            else -> false
                        }
                    },
                )
            }
        }

        Box(Modifier.padding(start = Dimens.gutter)) {
            AddButton(if (bookmarks.isEmpty()) "bookmark" else "another") { store.dispatch(NewBookmark()) }
        }
    }
}

/** screens/task/Bookmarks/OpenLink: numbered box, shows an arrow on hover. */
@Composable
private fun BookmarkOpenLink(bookmark: Bookmark, index: Int) {
    val colors = LocalColors.current
    val platform = LocalPlatform.current
    val uri = bookmarkUri(bookmark.uri)
    val shape = RoundedCornerShape(Dimens.radius)
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()

    val base = Modifier
        .size(Dimens.box)
        .clip(shape)
        .background(colors.boxBackground)

    if (uri == null) {
        Box(base.border(BorderStroke(1.dp, colors.border), shape))
        return
    }

    Box(
        base
            .border(BorderStroke(1.dp, if (hovered) colors.accent else colors.border), shape)
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interaction, indication = null) { platform.openUri(uri) },
        contentAlignment = Alignment.Center,
    ) {
        if (hovered) {
            Text("\u2197", fontSize = 15.sp, lineHeight = 16.sp, color = colors.hover)
        } else {
            Text(index.toString(), fontSize = 10.sp, lineHeight = 12.sp, color = colors.text)
        }
    }
}

// --- note --------------------------------------------------------------------------------------

private const val RICH_NOTE_MARKER = "<!-- focused-task-rich-note -->\n"
private const val NOTE_HISTORY_LIMIT = 100

private val NOTE_COLORS = listOf(
    "Default" to Color.Unspecified,
    "Red" to Color(0xFFD32F2F),
    "Blue" to Color(0xFF1976D2),
    "Green" to Color(0xFF388E3C),
    "Orange" to Color(0xFFEF6C00),
)

@OptIn(FlowPreview::class)
@Composable
private fun TaskNote(note: String) {
    val store = LocalStore.current
    val colors = LocalColors.current
    val richTextState = rememberRichTextState()
    val focusRequester = remember { FocusRequester() }
    val history = remember { mutableStateListOf<String>() }
    var editorFocused by remember { mutableStateOf(false) }
    var historyIndex by remember { mutableIntStateOf(-1) }
    var currentHtml by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }
    var showColors by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var linkUrl by remember { mutableStateOf("") }
    var linkError by remember { mutableStateOf(false) }

    DisposableEffect(focusRequester) {
        val handler = { focusRequester.requestFocus() }
        FocusRegistry.register("note-text", handler)
        onDispose { FocusRegistry.unregister("note-text", handler) }
    }

    DisposableEffect(editorFocused) {
        if (editorFocused) InputState.editing += 1
        onDispose { if (editorFocused) InputState.editing -= 1 }
    }

    fun saveSnapshot(html: String) {
        if (html == currentHtml) return
        while (history.lastIndex > historyIndex) history.removeAt(history.lastIndex)
        history.add(html)
        if (history.size > NOTE_HISTORY_LIMIT) history.removeAt(0)
        historyIndex = history.lastIndex
        currentHtml = html
        store.dispatch(UpdateNote(html))
    }

    LaunchedEffect(richTextState, note) {
        if (!initialized || note != currentHtml) {
            if (note.startsWith(RICH_NOTE_MARKER)) {
                richTextState.setHtml(note.removePrefix(RICH_NOTE_MARKER))
            } else {
                richTextState.setMarkdown(note)
            }

            currentHtml = RICH_NOTE_MARKER + richTextState.toHtml()
            history.clear()
            history.add(currentHtml)
            historyIndex = 0
            initialized = true
        }

        snapshotFlow { RICH_NOTE_MARKER + richTextState.toHtml() }
            .drop(1)
            .debounce(350)
            .collect(::saveSnapshot)
    }

    fun restoreHistory(index: Int) {
        if (index !in history.indices || index == historyIndex) return
        historyIndex = index
        currentHtml = history[index]
        richTextState.setHtml(history[index].removePrefix(RICH_NOTE_MARKER))
        store.dispatch(UpdateNote(history[index]))
    }

    fun undo() {
        saveSnapshot(RICH_NOTE_MARKER + richTextState.toHtml())
        restoreHistory(historyIndex - 1)
    }

    fun redo() = restoreHistory(historyIndex + 1)

    Column(verticalArrangement = Arrangement.spacedBy(Dimens.s)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            NoteToolbarButton("B") {
                richTextState.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
            }
            NoteToolbarButton("I") {
                richTextState.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
            }
            NoteToolbarButton("H1") {
                richTextState.toggleSpanStyle(SpanStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
                richTextState.toggleParagraphStyle(ParagraphStyle(lineHeight = 30.sp))
            }
            NoteToolbarButton("H2") {
                richTextState.toggleSpanStyle(SpanStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold))
                richTextState.toggleParagraphStyle(ParagraphStyle(lineHeight = 25.sp))
            }
            NoteToolbarButton("\u2022") { richTextState.toggleUnorderedList() }
            NoteToolbarButton("1.") { richTextState.toggleOrderedList() }
            Box {
                NoteToolbarButton("A") { showColors = true }
                DropdownMenu(expanded = showColors, onDismissRequest = { showColors = false }) {
                    NOTE_COLORS.forEach { (label, color) ->
                        DropdownMenuItem(
                            text = { Text(label, color = if (color == Color.Unspecified) colors.text else color) },
                            onClick = {
                                val currentColor = richTextState.currentSpanStyle.color
                                if (currentColor != Color.Unspecified) {
                                    richTextState.removeSpanStyle(SpanStyle(color = currentColor))
                                }
                                if (color != Color.Unspecified) {
                                    richTextState.addSpanStyle(SpanStyle(color = color))
                                }
                                showColors = false
                            },
                        )
                    }
                }
            }
            NoteToolbarButton("\uD83D\uDD17") {
                linkUrl = ""
                linkError = false
                showLinkDialog = true
            }
            NoteToolbarButton("Undo", enabled = historyIndex > 0, onClick = ::undo)
            NoteToolbarButton("Redo", enabled = historyIndex < history.lastIndex, onClick = ::redo)
        }

        val shape = RoundedCornerShape(Dimens.radius)
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp)
                .clip(shape)
                .background(colors.boxBackground)
                .border(1.dp, colors.border, shape)
                .padding(10.dp),
        ) {
            BasicRichTextEditor(
                state = richTextState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { editorFocused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.isCmd && event.key == Key.Z) {
                            if (event.isShiftPressed) redo() else undo()
                            true
                        } else {
                            false
                        }
                    },
                textStyle = Type.text.copy(color = colors.text),
            )
        }
    }

    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Insert link") },
            text = {
                Column {
                    OutlinedTextField(
                        value = linkUrl,
                        onValueChange = {
                            linkUrl = it
                            linkError = false
                        },
                        label = { Text("URL") },
                        singleLine = true,
                        isError = linkError,
                    )
                    if (linkError) Text("Enter a valid URL", color = Color(0xFFD32F2F))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (linkUrl.startsWith("https://") || linkUrl.startsWith("http://")) {
                        richTextState.addLinkToSelection(linkUrl)
                        showLinkDialog = false
                    } else {
                        linkError = true
                    }
                }) { Text("Insert") }
            },
            dismissButton = {
                TextButton(onClick = { showLinkDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun NoteToolbarButton(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = LocalColors.current
    val shape = RoundedCornerShape(Dimens.radius)
    Text(
        text = label,
        style = Type.text,
        color = if (enabled) colors.text else colors.silent,
        modifier = Modifier
            .clip(shape)
            .background(colors.boxBackground)
            .border(1.dp, colors.border, shape)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}
