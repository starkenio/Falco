package app.falco.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.falco.presentation.LocalPlatform
import app.falco.presentation.Dimens
import app.falco.presentation.LocalColors
import app.falco.presentation.ScreenTitle
import app.falco.presentation.TextRender
import app.falco.presentation.Type
import app.falco.presentation.renderText

/** Port of screens/changelog: minimal Markdown (headings, bullets, **bold**). */
@Composable
fun ChangelogScreen() {
    val platform = LocalPlatform.current
    val colors = LocalColors.current
    val markdown = remember { platform.changelog().replace(Regex("^# .*\\R\\R"), "") }

    Column(
        Modifier.fillMaxWidth().padding(start = Dimens.gutter, end = Dimens.pageEnd),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(Modifier.padding(end = 30.dp, bottom = Dimens.m)) { ScreenTitle("Changelog") }

        markdown.lines().forEach { line ->
            when {
                line.isBlank() -> Box(Modifier.height(4.dp))
                line.startsWith("## ") -> Text(
                    line.removePrefix("## "),
                    style = Type.subtitle,
                    color = colors.text,
                    modifier = Modifier.padding(top = Dimens.m),
                )
                line.startsWith("### ") -> Text(
                    line.removePrefix("### "),
                    style = Type.text,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                    modifier = Modifier.padding(top = Dimens.s),
                )
                line.trimStart().startsWith("- ") || line.trimStart().startsWith("* ") -> Text(
                    renderText("\u2022  " + line.trimStart().drop(2), TextRender.MARKDOWN),
                    style = Type.text.copy(fontSize = 13.sp),
                    color = colors.text,
                    modifier = Modifier.padding(start = Dimens.m),
                )
                else -> Text(renderText(line, TextRender.MARKDOWN), style = Type.text, color = colors.text)
            }
        }
    }
}
