package app.falco

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import java.awt.GraphicsConfiguration
import java.awt.GraphicsEnvironment
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Rectangle
import java.awt.Toolkit

enum class Anchor { Cursor, Center, RightBottom }

private fun screenAt(point: Point?): GraphicsConfiguration {
    val env = GraphicsEnvironment.getLocalGraphicsEnvironment()
    val devices = env.screenDevices.map { it.defaultConfiguration }
    return devices.firstOrNull { point != null && it.bounds.contains(point) }
        ?: env.defaultScreenDevice.defaultConfiguration
}

/** Screen area without taskbar / panels. */
private fun usableBounds(config: GraphicsConfiguration): Rectangle {
    val bounds = config.bounds
    val insets = Toolkit.getDefaultToolkit().getScreenInsets(config)
    return Rectangle(
        bounds.x + insets.left,
        bounds.y + insets.top,
        bounds.width - insets.left - insets.right,
        bounds.height - insets.top - insets.bottom,
    )
}

fun usableScreenHeight(): Int {
    val pointer = MouseInfo.getPointerInfo()?.location
    return usableBounds(screenAt(pointer)).height
}

/**
 * Where to open the window: next to the mouse, centered, or at the lower-right of the usable screen.
 */
fun placeWindow(width: Int, height: Int, anchor: Anchor): WindowPosition.Absolute {
    val pointer = MouseInfo.getPointerInfo()?.location
    val usable = usableBounds(screenAt(pointer))

    var x: Int
    var y: Int

    when {
        anchor == Anchor.Cursor && pointer != null -> {
            x = pointer.x - width / 2
            y = if (pointer.y > usable.y + usable.height / 2) pointer.y - height - 8 else pointer.y + 8
        }
        anchor == Anchor.RightBottom -> {
            x = usable.x + usable.width - width
            y = usable.y + usable.height - height
        }
        else -> {
            x = usable.x + (usable.width - width) / 2
            y = usable.y + usable.height / 6
        }
    }

    x = x.coerceIn(usable.x, maxOf(usable.x, usable.x + usable.width - width))
    y = y.coerceIn(usable.y, maxOf(usable.y, usable.y + usable.height - height))

    return WindowPosition.Absolute(x.dp, y.dp)
}

/** Keeps the window inside the screen after its height changed. */
fun fitWindow(position: WindowPosition.Absolute, width: Int, height: Int): WindowPosition.Absolute {
    val x = position.x.value.toInt()
    val y = position.y.value.toInt()
    val usable = usableBounds(screenAt(Point(x + width / 2, y + 10)))

    val fittedY = y.coerceIn(usable.y, maxOf(usable.y, usable.y + usable.height - height))
    return WindowPosition.Absolute(x.dp, fittedY.dp)
}
