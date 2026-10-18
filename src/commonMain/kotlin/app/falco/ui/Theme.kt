package app.falco.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// CSS variables from index.css

data class AppColors(
    val background: Color,
    val silent: Color,
    val line: Color,
    val hover: Color,
    val text: Color,
    val boxBackground: Color,
    val border: Color,
    val iconHoverBackground: Color,
    val accent: Color,
    val accentSoft: Color,
)

val LightColors = AppColors(
    background = Color(0xFFF4F6FA),
    silent = Color(0xFF7D8796),
    line = Color(0xFF657187),
    hover = Color(0xFF1D2939),
    text = Color(0xFF202939),
    boxBackground = Color.White,
    border = Color(0xFFE2E7EF),
    iconHoverBackground = Color(0xFFF0F3F9),
    accent = Color(0xFF4F63D9),
    accentSoft = Color(0xFFEEF0FF),
)

val DarkColors = AppColors(
    background = Color(0xFF151922),
    silent = Color(0xFF8993A5),
    line = Color(0xFF8993A5),
    hover = Color(0xFFF3F5FA),
    text = Color(0xFFE4E8F0),
    boxBackground = Color(0xFF202633),
    border = Color(0xFF303949),
    iconHoverBackground = Color(0xFF2A3342),
    accent = Color(0xFF9AA8FF),
    accentSoft = Color(0xFF2A3152),
)

val LocalColors = staticCompositionLocalOf { LightColors }

object Dimens {
    val box = 22.dp
    val radius = 10.dp
    val s = 6.dp
    val m = 12.dp
    val l = 22.dp
    val xl = 28.dp

    /** Left gutter of the page: room for the drag handle of the sortable rows. */
    val gutter = 24.dp
    val pageEnd = 20.dp
}

object Type {
    val text = TextStyle(fontSize = 14.sp, lineHeight = 22.sp)
    val title = TextStyle(fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
    val subtitle = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
}

/** `transition: all 350ms linear` on body. */
@Composable
fun animatedColors(target: AppColors): AppColors {
    val spec = tween<Color>(durationMillis = 350, easing = LinearEasing)
    return AppColors(
        background = animateColorAsState(target.background, spec).value,
        silent = animateColorAsState(target.silent, spec).value,
        line = animateColorAsState(target.line, spec).value,
        hover = animateColorAsState(target.hover, spec).value,
        text = animateColorAsState(target.text, spec).value,
        boxBackground = animateColorAsState(target.boxBackground, spec).value,
        border = animateColorAsState(target.border, spec).value,
        iconHoverBackground = animateColorAsState(target.iconHoverBackground, spec).value,
        accent = animateColorAsState(target.accent, spec).value,
        accentSoft = animateColorAsState(target.accentSoft, spec).value,
    )
}
