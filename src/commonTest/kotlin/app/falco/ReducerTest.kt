package app.falco

import app.falco.model.*
import app.falco.util.exportTask
import app.falco.util.importTask
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ReducerTest {
    private fun store() = AppStore(AppState())
    private val AppStore.task get() = state.value.tasks.selectedTask

    @Test fun newTodoInsertsAfterAndKeepsIdent() {
        val s = store()
        s.dispatch(NewTodo())
        val first = s.task.todos.single()
        s.dispatch(UpdateTodoIdent(first.id, 1))
        s.dispatch(NewTodo(after = s.task.todos.first()))
        assertEquals(listOf(1, 1), s.task.todos.map { it.ident })
    }

    @Test fun completingParentCompletesChildren() {
        val s = store()
        s.dispatch(NewTodo()); s.dispatch(NewTodo()); s.dispatch(NewTodo())
        val (a, b, c) = s.task.todos
        s.dispatch(UpdateTodoIdent(b.id, 1))
        s.dispatch(UpdateTodoIdent(c.id, 1))
        s.dispatch(ToggleTodo(a.id))
        assertEquals(listOf(true, true, true), s.task.todos.map { it.isCompleted }.let { listOf(it[0], it[1], it[2]) })
        s.dispatch(ToggleTodo(a.id))
        assertTrue(s.task.todos.none { it.isCompleted })
        assertNotNull(c)
    }

    @Test fun emptyTextRemovesTodo() {
        val s = store()
        s.dispatch(NewTodo())
        s.dispatch(UpdateTodoText(s.task.todos.single().id, ""))
        assertTrue(s.task.todos.isEmpty())
    }

    @Test fun moveTodo() {
        val s = store()
        repeat(3) { s.dispatch(NewTodo()) }
        val ids = s.task.todos.map { it.id }
        s.dispatch(MoveTodo(ids[0], 1))
        assertEquals(listOf(ids[1], ids[0], ids[2]), s.task.todos.map { it.id })
        s.dispatch(MoveTodo(ids[2], 1)) // out of range -> ignored
        assertEquals(listOf(ids[1], ids[0], ids[2]), s.task.todos.map { it.id })
    }

    @Test fun pasteSplitsLinesAndStripsBullets() {
        val s = store()
        s.dispatch(NewTodo())
        val id = s.task.todos.single().id
        s.dispatch(PasteTodos(id, "- one\n* two\n- [ ] three\n\n"))
        assertEquals(listOf("one", "two", "three"), s.task.todos.map { it.text })
    }

    @Test fun undoRedoAndTypingMerge() {
        val s = store()
        s.dispatch(NewTodo())
        s.dispatch(UpdateTodoText(s.task.todos.single().id, "hello")) // merged with NewTodo
        s.dispatch(Undo)
        assertTrue(s.task.todos.isEmpty())
        s.dispatch(Redo)
        assertEquals("hello", s.task.todos.single().text)
    }

    @Test fun deleteLastTaskCreatesFocusTask() {
        val s = store()
        s.dispatch(DeleteTask(s.task.id))
        assertEquals("Focus", s.task.title)
        assertEquals(1, s.state.value.tasks.tasks.size)
    }

    @Test fun nextTaskCycles() {
        val s = store()
        val first = s.task.id
        s.dispatch(NewTask)
        val second = s.task.id
        s.dispatch(NextTask)
        assertEquals(first, s.task.id)
        s.dispatch(NextTask)
        assertEquals(second, s.task.id)
    }

    @Test fun exportImportRoundTrip() {
        val s = store()
        s.dispatch(UpdateTaskTitle("Hello"))
        s.dispatch(NewTodo())
        val json = exportTask(s.task, "2026-01-01T00:00:00Z")
        assertEquals(s.task, importTask(json))
    }

    @Test fun importsLegacyV2() {
        val json = """{"version":2,"store":{"task":{"present":{"id":"x","title":"Old","todos":[],"bookmarks":[],"note":"n"}}}}"""
        val task = importTask(json)
        assertEquals("Old", task?.title)
        assertEquals("n", task?.note)
    }
}
