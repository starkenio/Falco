package app.falco.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/** Number of text inputs currently in edit mode. */
object InputState {
    var editing by mutableIntStateOf(0)
}
