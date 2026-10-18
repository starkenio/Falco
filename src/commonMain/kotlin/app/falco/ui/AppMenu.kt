package app.falco.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import app.falco.LocalPlatform
import app.falco.model.DeleteTask
import app.falco.model.ImportTask
import app.falco.model.NewTask
import app.falco.model.OpenScreen
import app.falco.model.RemoveCompletedTodos
import app.falco.model.Screen
import app.falco.model.SelectTask

/** Port of components/AppMenu (the native context menu of the gear icon). */
@Composable
fun AppMenuButton(modifier: Modifier = Modifier) {
    val store = LocalStore.current
    val platform = LocalPlatform.current
    val colors = LocalColors.current
    val state by store.state.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    var tasksOpen by remember { mutableStateOf(false) }

    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val shape = RoundedCornerShape(Dimens.radius)

    Box(modifier) {
        Box(
            Modifier
                .size(38.dp)
                .background(if (hovered) colors.accentSoft else colors.boxBackground, shape)
                .border(1.dp, if (hovered) colors.accent else colors.border, shape)
                .clip(shape)
                .hoverable(interaction)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(interactionSource = interaction, indication = null) {
                    tasksOpen = false
                    expanded = true
                },
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            SvgIcon("preferences.svg", 19.dp, if (hovered) colors.accent else colors.line)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            @Composable
            fun Item(label: String, keepOpen: Boolean = false, onClick: () -> Unit) {
                DropdownMenuItem(
                    text = { Text(label, style = Type.text) },
                    onClick = {
                        if (!keepOpen) expanded = false
                        onClick()
                    },
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                )
            }

            val selected = state.tasks.selectedTask

            Item("New") { store.dispatch(NewTask) }
            Item(if (tasksOpen) "Open  \u25BE" else "Open  \u25B8", keepOpen = true) { tasksOpen = !tasksOpen }
            if (tasksOpen) {
                state.tasks.tasks.values.forEach { task ->
                    val mark = if (task.id == selected.id) "\u2713" else "\u2003"
                    Item("   $mark  ${task.title.ifEmpty { "(untitled)" }}") { store.dispatch(SelectTask(task.id)) }
                }
                HorizontalDivider()
                Item("   New") { store.dispatch(NewTask) }
            }
            Item("Delete") {
                platform.confirm("Are you sure?", "Your current task data will be erased.") {
                    store.dispatch(DeleteTask(selected.id))
                }
            }
            Item("Save As...") { platform.saveTaskToFile(selected) }
            Item("Import...") { platform.readTaskFromFile()?.let { store.dispatch(ImportTask(it)) } }
            HorizontalDivider()
            Item("Clear Completed Todos") { store.dispatch(RemoveCompletedTodos) }
            HorizontalDivider()
            Item("About") { store.dispatch(OpenScreen(Screen.ABOUT)) }
            Item("Changelog") { store.dispatch(OpenScreen(Screen.CHANGELOG)) }
            Item("Preferences") { store.dispatch(OpenScreen(Screen.PREFERENCES)) }
            Item("Shortcuts") { store.dispatch(OpenScreen(Screen.SHORTCUTS)) }
            HorizontalDivider()
            Item("Quit") { platform.quit() }
        }
    }
}
