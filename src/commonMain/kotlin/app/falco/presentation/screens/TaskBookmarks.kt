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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.falco.domain.action.MoveBookmark
import app.falco.domain.action.RemoveBookmark
import app.falco.domain.action.UpdateBookmark
import app.falco.domain.model.Bookmark
import app.falco.presentation.LocalPlatform
import app.falco.presentation.AddButton
import app.falco.presentation.Dimens
import app.falco.presentation.Input
import app.falco.presentation.LocalColors
import app.falco.presentation.LocalStore
import app.falco.presentation.ReorderableColumn
import app.falco.presentation.SortableRow
import app.falco.presentation.TextRender
import app.falco.presentation.focusOnBookmarkWithIndex
import app.falco.presentation.isCmd
import app.falco.util.bookmarkUri

// --- bookmarks ---------------------------------------------------------------------------------

@Composable
internal fun TaskBookmarks(bookmarks: List<Bookmark>) {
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
                    onPasteLines = { store.pasteBookmarks(bookmark.id, it) },
                    onKeyDown = { e, ctx ->
                        val cmd = e.isCmd
                        when {
                            e.key == Key.Backspace && (ctx.value.isEmpty() || cmd) -> {
                                store.dispatch(RemoveBookmark(bookmark.id))
                                focusOnBookmarkWithIndex(i - 1)
                                true
                            }
                            e.key == Key.Enter -> {
                                store.newBookmark(after = bookmark)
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
            AddButton(if (bookmarks.isEmpty()) "bookmark" else "another") { store.newBookmark() }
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
