package dev.odinportal.lumen.home.shell

import androidx.compose.ui.focus.FocusRequester
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Device test, 2026-12-15: a game hidden while focused left the home's keys going to a tile no longer there. */
class ScreenFocusGoneTest {
    @Test
    fun aFocusedElementThatGoesAwayTakesTheFocusWithIt() {
        val focus = ScreenFocus(ShellNavigator().current)
        val requester = FocusRequester()
        focus.register("game:1", requester) {}
        focus.onFocusChanged("game:1", true)
        assertEquals("game:1", focus.focusedKey)

        focus.unregister("game:1", requester)
        assertFalse(focus.hasFocus)
    }
}
