package app.falco.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Theme(val label: String) {
    @SerialName("light") LIGHT("light"),
    @SerialName("dark") DARK("dark"),
}
