package app.falco.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import app.falco.presentation.LocalPlatform
import app.falco.presentation.Dimens
import app.falco.presentation.LocalColors
import app.falco.presentation.Type

/** Port of screens/about (without the Electron auto-updater). */
@Composable
fun AboutScreen() {
    val platform = LocalPlatform.current
    val colors = LocalColors.current

    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.m),
    ) {
        Image(platform.logo(), contentDescription = "Logo", modifier = Modifier.size(100.dp))
        Text("Falco", style = Type.text, color = colors.text, fontWeight = FontWeight.Bold)
        Text("Version ${platform.appVersion}", style = Type.text, color = colors.text)
        Text("Project by Ivan Ivanov and Starken", style = Type.text, color = colors.text)
        Text("Based on FocusedTask by Radoslav Stankov", style = Type.text, color = colors.silent)
        Row {
            LinkText("Source Code", "https://github.com/rstankov/FocusedTask")
            Text("  |  ", style = Type.text, color = colors.text)
            LinkText("Releases", "https://github.com/rstankov/FocusedTask/releases")
        }
        Text("Kotlin / Compose Multiplatform port", style = Type.text, color = colors.silent)
    }
}

@Composable
private fun LinkText(text: String, url: String) {
    val platform = LocalPlatform.current
    val colors = LocalColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()

    Text(
        text,
        style = Type.text,
        color = colors.text,
        textDecoration = if (hovered) TextDecoration.Underline else null,
        modifier = Modifier
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interaction, indication = null) { platform.openUri(url) },
    )
}
