package app.falco.infrastructure.bootstrap

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberTrayState
import androidx.compose.ui.window.rememberWindowState
import app.falco.application.store.AppStore
import app.falco.infrastructure.desktop.DesktopPlatform
import app.falco.infrastructure.desktop.GlobalHotkey
import app.falco.infrastructure.desktop.window.Anchor
import app.falco.infrastructure.desktop.window.fitWindow
import app.falco.infrastructure.desktop.window.placeWindow
import app.falco.infrastructure.desktop.window.usableScreenHeight
import app.falco.infrastructure.persistence.FileStateStorage
import app.falco.presentation.FalcoApp
import app.falco.presentation.handleShortcut
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.withContext
import java.awt.SystemTray
import javax.swing.SwingUtilities

private const val WINDOW_WIDTH = 760

@OptIn(FlowPreview::class)
fun main() {
    val storage = FileStateStorage()
    val store = AppStore(storage.load())

    // Make sure the last state is written even when the process is killed by the OS shutting down
    Runtime.getRuntime().addShutdownHook(Thread { storage.save(store.state.value) })

    application {
        val traySupported = remember { SystemTray.isSupported() }

        var visible by remember { mutableStateOf(!traySupported) }
        var showTick by remember { mutableIntStateOf(0) }
        var screenHeight by remember { mutableStateOf(usableScreenHeight().dp) }

        val windowState = rememberWindowState(
            size = DpSize(WINDOW_WIDTH.dp, screenHeight),
            position = placeWindow(WINDOW_WIDTH, screenHeight.value.toInt(), Anchor.Center),
        )
        val trayState = rememberTrayState()

        val platform = remember {
            DesktopPlatform(
                // Without a tray (e.g. GNOME without the AppIndicator extension) hiding == minimizing
                onHide = { if (traySupported) visible = false else windowState.isMinimized = true },
                onQuit = { exitApplication() },
            )
        }

        val show: (Anchor) -> Unit = { anchor ->
            screenHeight = usableScreenHeight().dp
            windowState.position = placeWindow(WINDOW_WIDTH, screenHeight.value.toInt(), anchor)
            windowState.isMinimized = false
            visible = true
            showTick += 1
        }

        val appIcon = remember { BitmapPainter(useResource("logo.png", ::loadImageBitmap)) }
        val trayIcon = remember { BitmapPainter(useResource("tray.png", ::loadImageBitmap)) }

        // --- state persistence (debounced) ---
        LaunchedEffect(Unit) {
            store.state.debounce(300).collect { state ->
                withContext(Dispatchers.IO) { storage.save(state) }
            }
        }

        // --- global shortcut ---
        DisposableEffect(Unit) {
            GlobalHotkey.start(
                keyProvider = { store.state.value.preferences.globalShortcutKey },
                onTrigger = { SwingUtilities.invokeLater { show(Anchor.Center) } },
            )
            onDispose { GlobalHotkey.stop() }
        }

        // Use the monitor's work area so the window ends above the taskbar or desktop panel.
        val targetHeight = screenHeight
        LaunchedEffect(targetHeight) {
            windowState.size = DpSize(WINDOW_WIDTH.dp, targetHeight)
            val position = windowState.position
            if (position is WindowPosition.Absolute) {
                windowState.position = fitWindow(position, WINDOW_WIDTH, targetHeight.value.toInt())
            }
        }

        if (traySupported) {
            Tray(
                icon = trayIcon,
                state = trayState,
                tooltip = "Falco",
                onAction = {
                    if (visible && !windowState.isMinimized) visible = false else show(Anchor.RightBottom)
                },
                menu = {
                    Item("Open Falco", onClick = { show(Anchor.RightBottom) })
                    Separator()
                    Item("Quit", onClick = { exitApplication() })
                },
            )
        }

        Window(
            onCloseRequest = { platform.hideApp() },
            state = windowState,
            visible = visible,
            title = "Falco",
            icon = appIcon,
            undecorated = true,
            resizable = false,
            onPreviewKeyEvent = { handleShortcut(it, store, platform) },
        ) {
            LaunchedEffect(showTick) {
                if (visible) {
                    window.toFront()
                    window.requestFocus()
                }
            }

            FalcoApp(
                store = store,
                platform = platform,
                windowDragArea = { content -> WindowDraggableArea { content() } },
            )
        }
    }
}
