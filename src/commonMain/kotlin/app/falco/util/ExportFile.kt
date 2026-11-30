package app.falco.util

import app.falco.domain.model.Task
import kotlinx.serialization.Serializable

@Serializable
internal data class ExportFile(val version: Int, val date: String, val task: Task)
