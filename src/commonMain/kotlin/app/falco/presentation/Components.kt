package app.falco.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.falco.presentation.LocalPlatform

@Composable
fun SvgIcon(path: String, size: Dp, tint: Color, modifier: Modifier = Modifier) {
    val platform = LocalPlatform.current
    val density = LocalDensity.current
    val painter = remember(path, density) { platform.svgPainter(path, density) }
    Icon(painter = painter, contentDescription = null, modifier = modifier.size(size), tint = tint)
}

/** Components/Section */
@Composable
fun Section(
    emoji: String,
    title: String,
    paddedContent: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = LocalColors.current
    val shape = RoundedCornerShape(Dimens.radius)
    Column(Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.boxBackground)
                .border(BorderStroke(1.dp, colors.border), shape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.accentSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emoji, style = Type.text.copy(fontSize = 14.sp))
                }
                Text(title, style = Type.subtitle, color = colors.text)
            }
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .then(if (paddedContent) Modifier.padding(horizontal = 2.dp) else Modifier),
            ) { content() }
        }
    }
}

/** Components/Title */
@Composable
fun ScreenTitle(title: String) {
    Text(title, style = Type.title, color = LocalColors.current.text)
}

/** Components/AddButton */
@Composable
fun AddButton(subject: String, onClick: () -> Unit) {
    val colors = LocalColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()

    Text(
        "+  Add $subject",
        style = Type.text.copy(fontWeight = FontWeight.Medium),
        color = if (hovered) colors.accent else colors.line,
        modifier = Modifier
            .clip(RoundedCornerShape(Dimens.radius))
            .background(if (hovered) colors.accentSoft else colors.iconHoverBackground)
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

/** Components/Button */
@Composable
fun AppButton(text: String, onClick: () -> Unit) {
    val colors = LocalColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val shape = RoundedCornerShape(Dimens.radius)

    Text(
        text,
        style = Type.text.copy(fontSize = 13.sp),
        color = if (hovered) colors.accent else colors.text,
        modifier = Modifier
            .clip(shape)
            .background(if (hovered) colors.iconHoverBackground else colors.boxBackground)
            .border(BorderStroke(1.dp, if (hovered) colors.accent else colors.border), shape)
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(start = 10.dp, end = 10.dp, top = 1.dp, bottom = 2.dp),
    )
}

/** Components/BackButton: round "x" button in the top right corner of the secondary screens. */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()

    Box(
        modifier
            .size(36.dp)
            .clip(RoundedCornerShape(Dimens.radius))
            .background(if (hovered) colors.iconHoverBackground else colors.boxBackground)
            .border(1.dp, if (hovered) colors.accent else colors.border, RoundedCornerShape(Dimens.radius))
            .hoverable(interaction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text("\u2190", color = colors.text, style = Type.subtitle)
    }
}

/** Components/Table: two columns, description + (right aligned) content. */
@Composable
fun SettingsTable(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) { content() }
}

@Composable
fun SettingsRow(
    isFirst: Boolean = false,
    contentWidth: Dp = 160.dp,
    description: @Composable RowScope.() -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = LocalColors.current
    Column {
        if (!isFirst) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).padding(horizontal = 13.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.m),
            ) { description() }
            Box(Modifier.width(1.dp).height(24.dp).background(colors.border))
            Row(
                Modifier.width(contentWidth).padding(horizontal = 13.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) { content() }
        }
    }
}

/** Shortcut key cap (screens/shortcuts `.key`). */
@Composable
fun KeyCap(label: String) {
    val colors = LocalColors.current
    Text(
        label,
        color = colors.boxBackground,
        fontSize = 12.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(Dimens.radius))
            .background(colors.text)
            .padding(horizontal = 5.dp),
    )
}

@Composable
fun KeyCombo(vararg keys: String) {
    val colors = LocalColors.current
    keys.forEachIndexed { index, key ->
        if (index > 0) Text("+", style = Type.text, color = colors.text)
        KeyCap(key)
    }
}
