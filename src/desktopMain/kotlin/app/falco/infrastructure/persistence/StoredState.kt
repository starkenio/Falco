package app.falco.infrastructure.persistence

import app.falco.domain.model.AppState
import kotlinx.serialization.Serializable

@Serializable
internal data class StoredState(val version: Int, val store: AppState)
