package app.falco.presentation

/** Inputs register while in display mode so keyboard shortcuts can focus them for editing. */
object FocusRegistry {
    private val handlers = mutableMapOf<String, () -> Unit>()

    fun register(id: String, handler: () -> Unit) {
        handlers[id] = handler
    }

    fun unregister(id: String, handler: () -> Unit) {
        if (handlers[id] === handler) handlers.remove(id)
    }

    fun focusOn(id: String) {
        handlers[id]?.invoke()
    }
}
