package app.falco

import app.falco.platform.currentTimeMillis
import app.falco.util.generateUuidV7
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UuidV7Test {
    @Test
    fun generatedIdsFollowUuidV7Layout() {
        val uuid = generateUuidV7()
        val compact = uuid.replace("-", "")
        val timestamp = compact.take(12).toLong(16)

        assertEquals(36, uuid.length)
        assertEquals('-', uuid[8])
        assertEquals('-', uuid[13])
        assertEquals('-', uuid[18])
        assertEquals('-', uuid[23])
        assertEquals('7', uuid[14])
        assertTrue(uuid[19] in "89ab")
        assertTrue(currentTimeMillis() - timestamp in 0..5_000)
    }
}
