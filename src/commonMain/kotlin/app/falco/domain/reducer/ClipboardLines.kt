package app.falco.domain.reducer

private val LIST_PREFIX = Regex("""^[\W]*(-|\*) (\[( |x)\] )?""")

internal fun clipboardLines(clipboard: String): List<String> =
    clipboard
        .split('\n')
        .map { it.replace(LIST_PREFIX, "") }
        .map { it.trim() }
        .filter { it.isNotEmpty() }
