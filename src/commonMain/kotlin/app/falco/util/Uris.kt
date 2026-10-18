package app.falco.util

// Port of utils/isURI.tsx and utils/bookmarks.ts.
// The original only knew macOS style paths (/Users/...). Windows paths (C:\..., C:/..., \\server\...)
// are added so dropped files work on Windows.

private val IS_URL = Regex("""^https?://[^ ]+\.[^ ]+$""")
private val IS_LOCALHOST = Regex("""^https?://localhost.*$""")
private val IS_FILE_PATH = Regex("""^(/|[A-Za-z]:[\\/]|\\\\).*$""")
private val IS_X_CALLBACK = Regex("""^[a-z]+://x-callback-url/.*$""")

private val MATCHERS = listOf(IS_URL, IS_LOCALHOST, IS_X_CALLBACK, IS_FILE_PATH)

fun isUri(uri: String): Boolean = uri.isNotEmpty() && MATCHERS.any { it.containsMatchIn(uri) }

fun isFilePathUri(uri: String): Boolean = IS_FILE_PATH.containsMatchIn(uri)

private val FILE_PATH = Regex("""(^| )(/|[A-Za-z]:[\\/]|\\\\).*$""")

const val LINK_ARROW = "\u2197\uFE0F" // ↗️

fun bookmarkUri(uri: String): String? {
    FILE_PATH.find(uri)?.let { return it.value.trim() }

    var candidate = uri
    if (candidate.contains(' ')) {
        candidate = candidate.split(' ').lastOrNull() ?: ""
    }

    return if (isUri(candidate)) candidate else null
}

fun bookmarkTitle(text: String): String {
    FILE_PATH.find(text)?.let { match ->
        if (match.value.first() == ' ') {
            return text.replaceFirst(match.value, " $LINK_ARROW")
        }
    }

    if (text.contains(' ')) {
        val chunks = text.split(' ').toMutableList()
        val last = chunks.removeAt(chunks.lastIndex)
        if (isUri(last)) {
            return chunks.joinToString(" ") + " $LINK_ARROW"
        }
    }

    return text
}
