package app.falco

import app.falco.util.LINK_ARROW
import app.falco.util.bookmarkTitle
import app.falco.util.bookmarkUri
import app.falco.util.isUri
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UrisTest {
    @Test fun webUrls() {
        assertTrue(isUri("https://rstankov.com"))
        assertTrue(isUri("https://blog.rstankov.com/about"))
        assertTrue(isUri("https://localhost"))
        assertTrue(isUri("bear://x-callback-url/open-note?id=12345"))
    }

    @Test fun files() {
        assertTrue(isUri("/Users/rstankov/Desktop/test with space.png"))
        assertTrue(isUri("C:\\Users\\me\\Desktop\\test.png"))
        assertTrue(isUri("C:/Users/me/test.png"))
        assertTrue(isUri("\\\\server\\share\\a.png"))
    }

    @Test fun invalid() {
        assertFalse(isUri(""))
        assertFalse(isUri("invalid"))
        assertFalse(isUri("https://a"))
        assertFalse(isUri("https://a.com bsdadasdas"))
    }

    @Test fun bookmarkUriCases() {
        assertNull(bookmarkUri(""))
        assertNull(bookmarkUri("invalid"))
        assertEquals("https://site.com", bookmarkUri("https://site.com"))
        assertEquals("/Users/test.png", bookmarkUri("/Users/test.png"))
        assertEquals("https://site.com", bookmarkUri("Personal Site https://site.com"))
        assertEquals("/Users/test.png", bookmarkUri("Test File /Users/test.png"))
        assertEquals("/file/path with spaces.png", bookmarkUri("/file/path with spaces.png"))
        assertEquals("/file/path with spaces.png", bookmarkUri("spaces before /file/path with spaces.png"))
        assertEquals("C:\\a b\\c.png", bookmarkUri("Title C:\\a b\\c.png"))
    }

    @Test fun bookmarkTitleCases() {
        assertEquals("text", bookmarkTitle("text"))
        assertEquals("https://site.com", bookmarkTitle("https://site.com"))
        assertEquals("/Users/test.png", bookmarkTitle("/Users/test.png"))
        assertEquals("Some Title $LINK_ARROW", bookmarkTitle("Some Title https://site.com"))
        assertEquals("Some Title $LINK_ARROW", bookmarkTitle("Some Title https://localhost"))
        assertEquals("Some Title $LINK_ARROW", bookmarkTitle("Some Title /Users/test.png"))
        assertEquals("spaces before $LINK_ARROW", bookmarkTitle("spaces before /file/path with spaces.png"))
    }
}
