package app.falco.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.falco.domain.action.ChangeGlobalShortcutKey
import app.falco.presentation.AppButton
import app.falco.presentation.Dimens
import app.falco.presentation.KeyCombo
import app.falco.presentation.LocalColors
import app.falco.presentation.LocalStore
import app.falco.presentation.ScreenTitle
import app.falco.presentation.Section
import app.falco.presentation.SettingsRow
import app.falco.presentation.SettingsTable
import app.falco.presentation.Type
import app.falco.presentation.cmdLabel

private fun row(description: String, vararg keys: String) = ShortcutRow(description, keys.toList())

private val CMD get() = cmdLabel
private const val SHIFT = "Shift"

/** Port of screens/shortcuts. */
@Composable
fun ShortcutsScreen() {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.xl),
    ) {
        Box(Modifier.padding(start = Dimens.gutter, end = Dimens.pageEnd + 30.dp)) { ScreenTitle("Shortcuts") }

        Section("\uD83C\uDF0E", "Global") {
            SettingsTable { GlobalShortcutRow() }
        }

        shortcutSection("\u2699\uFE0F", "General", listOf(
            row("Open shortcuts", CMD, "h"),
            row("Go back to task screen", "Esc"),
        ))

        shortcutSection("\uD83C\uDFAF", "Task", listOf(
            row("Focus on title", CMD, "e"),
            row("New todo", CMD, "t"),
            row("Focus on first incomplete todo", CMD, SHIFT, "t"),
            row("New bookmark", CMD, "b"),
            row("Focus on note", CMD, "n"),
            row("Open last bookmark", CMD, "0"),
            row("Open [1st-9th] bookmark", CMD, "[1-9]"),
            row("Undo", CMD, "z"),
            row("Redo", CMD, SHIFT, "z"),
            row("Focus on todo, bookmark or note", "Tab"),
            row("Switch between tasks", CMD, "`"),
        ))

        shortcutSection("\uD83D\uDD1C", "Todos", listOf(
            row("New todo", "Enter"),
            row("Remove empty todo", "Backspace"),
            row("Remove todo", CMD, "Backspace"),
            row("Blur current todo", "Esc"),
            row("Focus previous todo", "\u2191"),
            row("Focus next todo", "\u2193"),
            row("Move todo up", CMD, "\u2191"),
            row("Move todo down", CMD, "\u2193"),
            row("Decrease todo indentation", CMD, "["),
            row("Increase todo indentation", CMD, "]"),
            row("Toggle completion of todo", CMD, "click"),
            row("Toggle completion of todo", CMD, SHIFT, "c"),
        ))

        shortcutSection("\uD83D\uDCCC", "Bookmarks", listOf(
            row("New bookmark", "\u23CE Enter"),
            row("Remove empty bookmark", "Backspace"),
            row("Remove bookmark", CMD, "Backspace"),
            row("Blur current bookmark", "Esc"),
            row("Focus previous bookmark", "\u2191"),
            row("Focus next bookmark", "\u2193"),
            row("Move bookmark up", CMD, "\u2191"),
            row("Move bookmark down", CMD, "\u2193"),
            row("Open bookmark", CMD, "click"),
        ))
    }
}

@Composable
private fun shortcutSection(emoji: String, title: String, rows: List<ShortcutRow>) {
    Section(emoji, title) {
        SettingsTable {
            val colors = LocalColors.current
            rows.forEachIndexed { index, item ->
                SettingsRow(
                    isFirst = index == 0,
                    contentWidth = 190.dp,
                    description = { Text(item.description, style = Type.text, color = colors.text) },
                    content = { KeyCombo(*item.keys.toTypedArray()) },
                )
            }
        }
    }
}

private fun isKeyAcceptable(key: String) = key.length == 1 && key[0].isLetterOrDigit() && key[0].code < 128

@Composable
private fun GlobalShortcutRow() {
    val store = LocalStore.current
    val state by store.state.collectAsState()
    val colors = LocalColors.current
    val savedKey = state.preferences.globalShortcutKey

    var isEditing by remember { mutableStateOf(false) }
    var key by remember { mutableStateOf(savedKey) }

    fun save() {
        if (isKeyAcceptable(key)) {
            store.dispatch(ChangeGlobalShortcutKey(key.uppercase()))
            isEditing = false
        }
    }

    fun cancel() {
        key = savedKey
        isEditing = false
    }

    SettingsRow(
        isFirst = true,
        contentWidth = 190.dp,
        description = {
            if (isEditing) {
                val shape = RoundedCornerShape(Dimens.radius)
                val error = !isKeyAcceptable(key)
                BasicTextField(
                    value = key,
                    onValueChange = { key = it.take(1) },
                    singleLine = true,
                    textStyle = Type.text.copy(color = colors.text, textAlign = TextAlign.Center),
                    cursorBrush = SolidColor(colors.text),
                    modifier = Modifier
                        .width(34.dp)
                        .clip(shape)
                        .background(colors.boxBackground)
                        .border(BorderStroke(1.dp, if (error) Color.Red else colors.border), shape)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                                save()
                                true
                            } else {
                                false
                            }
                        },
                )
                AppButton("Save") { save() }
                AppButton("Cancel") { cancel() }
            } else {
                Text("Open Falco (global)", style = Type.text, color = colors.text)
                AppButton("change") { isEditing = true }
            }
        },
        content = {
            KeyCombo(cmdLabel, "Shift", (if (isEditing) key else savedKey).uppercase())
        },
    )
}
