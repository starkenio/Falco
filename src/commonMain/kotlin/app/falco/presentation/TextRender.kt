package app.falco.presentation

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import app.falco.util.bookmarkTitle

enum class TextRender { MARKDOWN, LINK }

private val BOLD = Regex("""(\*\*[^*]+\*\*)""")

private fun renderMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    if (!text.contains("**")) {
        append(text)
        return@buildAnnotatedString
    }

    var last = 0
    for (match in BOLD.findAll(text)) {
        append(text.substring(last, match.range.first))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(match.value) }
        last = match.range.last + 1
    }
    append(text.substring(last))
}

private fun renderLink(text: String): AnnotatedString {
    var title = bookmarkTitle(text)
    if (title.length > 60) title = title.substring(0, 50) + "..."
    return AnnotatedString(title)
}

fun renderText(text: String, renderer: TextRender): AnnotatedString = when (renderer) {
    TextRender.MARKDOWN -> renderMarkdown(text)
    TextRender.LINK -> renderLink(text)
}
