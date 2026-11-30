package app.falco.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import app.falco.presentation.LocalPlatform
import app.falco.application.port.Platform
import app.falco.platform.fileDropTarget
import app.falco.application.store.AppStore
import app.falco.domain.action.OpenScreen
import app.falco.domain.model.Screen
import app.falco.domain.model.Theme
import app.falco.presentation.screens.AboutScreen
import app.falco.presentation.screens.ChangelogScreen
import app.falco.presentation.screens.PreferencesScreen
import app.falco.presentation.screens.ShortcutsScreen
import app.falco.presentation.screens.TaskScreen
import androidx.compose.ui.text.style.TextAlign

val LocalStore = staticCompositionLocalOf<AppStore> { error("AppStore not provided") }

/**
 * Root composable (screens/index.tsx + index.tsx).
 *
 * @param windowDragArea wraps the invisible drag strip on top of the window (`-webkit-app-region: drag`).
 */
@Composable
fun FalcoApp(
    store: AppStore,
    platform: Platform,
    windowDragArea: @Composable (@Composable () -> Unit) -> Unit = { it() },
) {
    val state by store.state.collectAsState()
    val isDark = state.preferences.theme?.let { it == Theme.DARK } ?: isSystemInDarkTheme()
    val colors = animatedColors(if (isDark) DarkColors else LightColors)
    val screen = state.selectedScreen

    var isDraggingFile by remember { mutableStateOf(false) }

    CompositionLocalProvider(
        LocalColors provides colors,
        LocalStore provides store,
        LocalPlatform provides platform,
    ) {
        val materialColors = if (isDark) {
            darkColorScheme(
                primary = colors.accent,
                onPrimary = colors.background,
                background = colors.background,
                surface = colors.boxBackground,
                onSurface = colors.text,
                outline = colors.border,
            )
        } else {
            lightColorScheme(
                primary = colors.accent,
                onPrimary = Color.White,
                background = colors.background,
                surface = colors.boxBackground,
                onSurface = colors.text,
                outline = colors.border,
            )
        }
        MaterialTheme(colorScheme = materialColors) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(colors.background)
                    .border(1.dp, colors.border)
                    .fileDropTarget(
                        enabled = screen == Screen.TASK,
                        onDragging = { isDraggingFile = it },
                        onDropped = { uris ->
                            store.newBookmarks(uris.map { platform.fileUriToPath(it) })
                        },
                    ),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 24.dp, top = 12.dp, end = 20.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        windowDragArea {
                            Row(
                                Modifier.weight(1f).height(42.dp),
                                horizontalArrangement = Arrangement.spacedBy(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier
                                        .background(colors.accent, CircleShape)
                                        .padding(horizontal = 11.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("F", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                                    Text("Falco", style = Type.subtitle, color = colors.text)
                                    Text(
                                        if (screen == Screen.TASK) {
                                            "Focus workspace"
                                        } else {
                                            "Personal productivity"
                                        },
                                        style = Type.text.copy(fontSize = 11.sp, lineHeight = 15.sp),
                                        color = colors.silent,
                                    )
                                }
                            }
                        }
                        if (screen == Screen.TASK) {
                            AppMenuButton()
                        } else {
                            BackButton(
                                onClick = { store.dispatch(OpenScreen(Screen.TASK)) },
                                modifier = Modifier.padding(2.dp),
                            )
                        }
                    }
                    HorizontalDivider(color = colors.border)

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 28.dp, vertical = 22.dp),
                    ) {
                        when (screen) {
                            Screen.TASK -> TaskScreen()
                            Screen.SHORTCUTS -> ShortcutsScreen()
                            Screen.PREFERENCES -> PreferencesScreen()
                            Screen.CHANGELOG -> ChangelogScreen()
                            Screen.ABOUT -> AboutScreen()
                        }
                    }
                }

                if (isDraggingFile) DragFileMessage()
            }
        }
    }
}

/** screens/task/DragFileMessage */
@Composable
private fun DragFileMessage() {
    Box(
        Modifier
            .fillMaxSize()
            .zIndex(10f)
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(Dimens.m),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "Drop to add a bookmark",
            style = Type.title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}
