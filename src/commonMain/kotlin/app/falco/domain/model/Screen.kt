package app.falco.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Screen {
    @SerialName("task") TASK,
    @SerialName("shortcuts") SHORTCUTS,
    @SerialName("preferences") PREFERENCES,
    @SerialName("changelog") CHANGELOG,
    @SerialName("about") ABOUT,
}
