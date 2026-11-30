package app.falco.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.falco.domain.action.ChangeTheme
import app.falco.domain.model.Theme
import app.falco.presentation.Dimens
import app.falco.presentation.LocalColors
import app.falco.presentation.LocalStore
import app.falco.presentation.ScreenTitle
import app.falco.presentation.Section
import app.falco.presentation.SettingsRow
import app.falco.presentation.SettingsTable
import app.falco.presentation.Type

/** Port of screens/preferences. */
@Composable
fun PreferencesScreen() {
    val colors = LocalColors.current

    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.xl),
    ) {
        Box(Modifier.padding(start = Dimens.gutter, end = Dimens.pageEnd + 30.dp)) { ScreenTitle("Preferences") }

        Section("\u2699\uFE0F", "General") {
            SettingsTable {
                SettingsRow(
                    isFirst = true,
                    description = { Text("Theme", style = Type.text, color = colors.text) },
                    content = { ThemeDropdown() },
                )
            }
        }
    }
}

@Composable
private fun ThemeDropdown() {
    val store = LocalStore.current
    val state by store.state.collectAsState()
    val colors = LocalColors.current
    val current = state.preferences.theme?.label?.replaceFirstChar { it.uppercase() } ?: "System"
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(Dimens.radius)

    Box {
        Text(
            "$current  \u25BE",
            style = Type.text,
            color = colors.text,
            modifier = Modifier
                .clip(shape)
                .background(colors.boxBackground)
                .border(BorderStroke(1.dp, colors.border), shape)
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 2.dp),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (listOf("System" to null) + Theme.entries.map { it.label.replaceFirstChar { first -> first.uppercase() } to it })
                .forEach { (label, theme) ->
                    DropdownMenuItem(
                        text = { Text(label, style = Type.text) },
                        onClick = {
                            expanded = false
                            store.dispatch(ChangeTheme(theme))
                        },
                    )
                }
        }
    }
}
