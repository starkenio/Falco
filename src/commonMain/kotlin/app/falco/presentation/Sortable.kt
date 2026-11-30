package app.falco.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * Replacement for the hand written `SortableHOC`.
 *
 * Drag a row by its handle; whenever the dragged row passes the middle of its neighbour the
 * list is reordered with `onMove(id, +1 / -1)` (the same `moveTodo({id, by})` actions the
 * keyboard shortcuts use, so undo/redo works for drag & drop too).
 */
@Composable
fun <T> ReorderableColumn(
    items: List<T>,
    itemKey: (T) -> String,
    latestItems: () -> List<T>,
    onMove: (id: String, by: Int) -> Unit,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: T, index: Int, dragHandle: Modifier, isDragging: Boolean) -> Unit,
) {
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val heights = remember { mutableStateMapOf<String, Int>() }

    val currentOnMove by rememberUpdatedState(onMove)
    val currentLatest by rememberUpdatedState(latestItems)
    val currentKey by rememberUpdatedState(itemKey)

    Column(modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val id = itemKey(item)

            key(id) {
                val isDragging = draggingId == id

                val dragHandle = Modifier.pointerInput(id) {
                    detectDragGestures(
                        onDragStart = {
                            draggingId = id
                            dragOffset = 0f
                        },
                        onDragEnd = {
                            draggingId = null
                            dragOffset = 0f
                        },
                        onDragCancel = {
                            draggingId = null
                            dragOffset = 0f
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            dragOffset += amount.y

                            val list = currentLatest()
                            val position = list.indexOfFirst { currentKey(it) == id }
                            if (position == -1) return@detectDragGestures

                            if (dragOffset > 0 && position < list.lastIndex) {
                                val next = heights[currentKey(list[position + 1])] ?: 0
                                if (next > 0 && dragOffset > next / 2f) {
                                    currentOnMove(id, +1)
                                    dragOffset -= next
                                }
                            } else if (dragOffset < 0 && position > 0) {
                                val previous = heights[currentKey(list[position - 1])] ?: 0
                                if (previous > 0 && -dragOffset > previous / 2f) {
                                    currentOnMove(id, -1)
                                    dragOffset += previous
                                }
                            }
                        },
                    )
                }

                Box(
                    Modifier
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer { translationY = if (isDragging) dragOffset else 0f }
                        .onSizeChanged { heights[id] = it.height },
                ) {
                    itemContent(item, index, dragHandle, isDragging)
                }
            }
        }
    }
}

/** Components/Sortable `Item`: row with a drag handle that is only visible on hover. */
@Composable
fun SortableRow(
    dragHandle: Modifier,
    isDragging: Boolean,
    indent: Int = 0,
    onCmdClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = LocalColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val indentation = Dimens.gutter * indent

    Box(
        Modifier
            .fillMaxWidth()
            .then(if (isDragging) Modifier.background(colors.background).alpha(0.95f) else Modifier)
            .hoverable(interaction)
            .cmdClick(onCmdClick),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = Dimens.gutter + indentation, end = Dimens.pageEnd),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(Dimens.m),
            content = content,
        )
        DragHandle(
            visible = hovered || isDragging,
            dragHandle = dragHandle,
            modifier = Modifier.padding(start = 4.dp + indentation, top = 1.dp),
        )
    }
}

@Composable
private fun BoxScope.DragHandle(visible: Boolean, dragHandle: Modifier, modifier: Modifier) {
    val colors = LocalColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()

    Box(
        modifier
            .align(Alignment.TopStart)
            .size(Dimens.box)
            .then(dragHandle)
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand),
    ) {
        if (visible) {
            SvgIcon("drag.svg", Dimens.box, if (hovered) colors.hover else colors.line)
        }
    }
}

/** `onClick` with the Cmd/Ctrl key held (toggle todo / open bookmark); swallows the click. */
fun Modifier.cmdClick(onCmdClick: (() -> Unit)?): Modifier {
    if (onCmdClick == null) return this
    return composed {
        val callback by rememberUpdatedState(onCmdClick)
        pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.type == PointerEventType.Press && event.keyboardModifiers.isCmd) {
                        event.changes.forEach { it.consume() }
                        callback()
                    }
                }
            }
        }
    }
}
