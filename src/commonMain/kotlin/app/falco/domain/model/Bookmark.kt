package app.falco.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Bookmark(
    override val id: String = "",
    val uri: String = "",
) : WithId
