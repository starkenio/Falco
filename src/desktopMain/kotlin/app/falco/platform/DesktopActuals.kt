package app.falco.platform

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.dragData
import java.security.SecureRandom

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

private val secureRandom = SecureRandom()

actual fun secureRandomBytes(size: Int): ByteArray = ByteArray(size).also(secureRandom::nextBytes)

actual val isMacOs: Boolean = System.getProperty("os.name").orEmpty().lowercase().contains("mac")

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
actual fun Modifier.fileDropTarget(
    enabled: Boolean,
    onDragging: (Boolean) -> Unit,
    onDropped: (List<String>) -> Unit,
): Modifier {
    val dragging by rememberUpdatedState(onDragging)
    val dropped by rememberUpdatedState(onDropped)

    val target = remember {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) = dragging(true)
            override fun onExited(event: DragAndDropEvent) = dragging(false)
            override fun onEnded(event: DragAndDropEvent) = dragging(false)

            override fun onDrop(event: DragAndDropEvent): Boolean {
                dragging(false)
                val data = event.dragData()
                if (data is DragData.FilesList) {
                    dropped(data.readFiles())
                    return true
                }
                return false
            }
        }
    }

    if (!enabled) return this

    return this.dragAndDropTarget(
        shouldStartDragAndDrop = { event -> event.dragData() is DragData.FilesList },
        target = target,
    )
}
