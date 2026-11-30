package app.falco.platform

import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable

/** Wall clock in epoch milliseconds (used for id generation). */
expect fun currentTimeMillis(): Long

expect fun secureRandomBytes(size: Int): ByteArray

/** True on macOS. On macOS "Cmd" is the Meta key, on Windows/Linux it is Ctrl. */
expect val isMacOs: Boolean

/**
 * Accepts files dragged from the OS file manager onto the window.
 * [onDropped] receives file URIs (`file:/...`), [onDragging] tells whether a drag is over the window.
 */
@Composable
expect fun Modifier.fileDropTarget(
    enabled: Boolean,
    onDragging: (Boolean) -> Unit,
    onDropped: (List<String>) -> Unit,
): Modifier
