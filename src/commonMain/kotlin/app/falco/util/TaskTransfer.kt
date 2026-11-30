package app.falco.util

import app.falco.domain.model.Task

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement

val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    coerceInputValues = true
}

const val EXPORT_VERSION = 3

/** Same file format as the original app ("Save As..."), so files are interchangeable. */
fun exportTask(task: Task, dateIso: String): String =
    AppJson.encodeToString(ExportFile(EXPORT_VERSION, dateIso, task))

/** Reads files exported by any version (1, 2, 3) of the original app. */
fun importTask(json: String): Task? = runCatching {
    val root = AppJson.parseToJsonElement(json) as? JsonObject ?: return null

    val version = root["version"]?.jsonPrimitive?.intOrNull
    val store = root["store"]?.jsonObject

    val element = when (version) {
        1 -> store?.get("task")
        2 -> store?.get("task")?.jsonObject?.get("present")
        3 -> root["task"]
        else -> null
    } ?: return null

    val task = AppJson.decodeFromJsonElement<Task>(element)
    task.copy(
        id = if (version == 1 || version == 2 || task.id.isEmpty()) generateUuidV7() else task.id,
        todos = task.todos.map { if (it.id.isEmpty()) it.copy(id = generateUuidV7()) else it },
        bookmarks = task.bookmarks.map { if (it.id.isEmpty()) it.copy(id = generateUuidV7()) else it },
    )
}.getOrNull()
