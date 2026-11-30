package app.falco.infrastructure.desktop

import com.github.kwhat.jnativehook.GlobalScreen
import com.github.kwhat.jnativehook.NativeInputEvent
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener
import app.falco.platform.isMacOs
import java.util.logging.Level
import java.util.logging.Logger

/**
 * System wide shortcut: Ctrl+Shift+<key> (Cmd+Shift+<key> on macOS).
 *
 * Works on Windows, X11 and macOS (needs the Accessibility permission).
 * It cannot work on a pure Wayland session (the compositor does not allow global key listeners);
 * in that case [start] returns false and the tray icon is the way to open the window.
 */
object GlobalHotkey {
    private var listener: NativeKeyListener? = null

    fun start(keyProvider: () -> String, onTrigger: () -> Unit): Boolean {
        if (listener != null) return true

        return try {
            Logger.getLogger("com.github.kwhat.jnativehook").apply {
                level = Level.OFF
                useParentHandlers = false
            }

            GlobalScreen.registerNativeHook()

            val modifierMask = if (isMacOs) NativeInputEvent.META_MASK else NativeInputEvent.CTRL_MASK

            val keyListener = object : NativeKeyListener {
                override fun nativeKeyPressed(event: NativeKeyEvent) {
                    val modifiers = event.modifiers
                    val hasModifier = modifiers and modifierMask != 0
                    val hasShift = modifiers and NativeInputEvent.SHIFT_MASK != 0
                    if (hasModifier && hasShift &&
                        NativeKeyEvent.getKeyText(event.keyCode).equals(keyProvider(), ignoreCase = true)
                    ) {
                        onTrigger()
                    }
                }

                override fun nativeKeyReleased(event: NativeKeyEvent) {}
                override fun nativeKeyTyped(event: NativeKeyEvent) {}
            }

            GlobalScreen.addNativeKeyListener(keyListener)
            listener = keyListener
            true
        } catch (t: Throwable) {
            false
        }
    }

    fun stop() {
        listener?.let { runCatching { GlobalScreen.removeNativeKeyListener(it) } }
        listener = null
        runCatching { GlobalScreen.unregisterNativeHook() }
    }
}
