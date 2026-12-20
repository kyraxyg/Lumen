package dev.odinportal.lumen.home.screens

import android.app.Application
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import dev.odinportal.lumen.home.fakes.FakeShell
import dev.odinportal.lumen.home.fakes.fakeGame
import dev.odinportal.lumen.home.input.InputRouter
import dev.odinportal.lumen.home.shell.Destination
import dev.odinportal.lumen.home.shell.HomeMode
import dev.odinportal.lumen.home.shell.LumenShell
import dev.odinportal.lumen.home.shell.ShellController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Device test, 2026-12-20: Hidden switched on in Game options closed the menu by itself (the game is in neither list for a
 * moment), and the home came back on its first game, far from where the player was; in the Library grid Up then had
 * nowhere to go. The menu stays open now, and the home comes back on the game that took the hidden one's place.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(application = Application::class, qualifiers = "w832dp-h468dp-land-xhdpi")
class HideKeepsThePlaceTest(private val mode: HomeMode) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases() = listOf(arrayOf<Any>(HomeMode.SPOTLIGHT), arrayOf<Any>(HomeMode.SHELF), arrayOf<Any>(HomeMode.LIBRARY))
    }

    @get:Rule
    val compose = createComposeRule()

    private lateinit var scope: CoroutineScope
    private lateinit var shell: FakeShell
    private lateinit var controller: ShellController
    private lateinit var router: InputRouter

    @Before
    fun setUp() {
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        shell = FakeShell(games = (1..20).map { fakeGame(it).copy(title = "Game %02d".format(it)) }, scope = scope)
        shell.preferences.setHomeMode(mode)
        shell.library.hiddenLagMillis = 300 // the hidden list arrives after the visible one, as from Room
        controller = ShellController(shell.deps, startWithOnboarding = false)
        router = InputRouter(scope, swapConfirmBack = { false })
        router.sink = controller
        compose.setContent { LumenShell(controller, systemReducedMotion = true) }
        compose.waitForIdle()
    }

    @After
    fun tearDown() {
        router.reset()
        scope.cancel()
    }

    private fun press(keyCode: Int) {
        compose.runOnUiThread {
            router.onKeyDown(keyCode)
            router.onKeyUp(keyCode)
        }
        compose.waitForIdle()
    }

    private fun settle() {
        repeat(4) {
            compose.runOnUiThread { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(200)) }
            compose.mainClock.advanceTimeBy(200)
            compose.waitForIdle()
        }
    }

    private fun focused(): String? = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes()
        .firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.TestTag) }

    private fun key(id: Int) = when (mode) {
        HomeMode.SPOTLIGHT -> HomeKeys.tile("g$id")
        HomeMode.LIBRARY -> HomeKeys.grid("g$id")
        else -> HomeKeys.cover("g$id")
    }

    private fun hide() {
        repeat(5) { press(KeyEvent.KEYCODE_DPAD_DOWN) } // Play, Favourite, Add to collection, Move, Rename, Hidden
        press(KeyEvent.KEYCODE_BUTTON_A)
        settle()
    }

    @Test
    fun hidingFromGameOptionsKeepsTheMenuAndThePlace() {
        // the Library grid is 5 wide: g10 ends its second row
        val start = if (mode == HomeMode.LIBRARY) 10 else 7
        repeat(start - 1) { press(KeyEvent.KEYCODE_DPAD_RIGHT) }
        if (mode == HomeMode.LIBRARY) {
            repeat(4) { press(KeyEvent.KEYCODE_DPAD_LEFT) }
            press(KeyEvent.KEYCODE_DPAD_DOWN)
            repeat(4) { press(KeyEvent.KEYCODE_DPAD_RIGHT) }
        }
        assertEquals(key(start), focused())
        press(KeyEvent.KEYCODE_BUTTON_Y)
        hide()
        assertTrue("g$start is hidden", shell.library.hiddenGames.value.any { it.id == "g$start" })
        assertEquals("the menu stays open", Destination.GameOptions("g$start"), controller.navigator.current.destination)

        press(KeyEvent.KEYCODE_BUTTON_B)
        settle()
        assertEquals(Destination.Home, controller.navigator.current.destination)
        assertEquals("the game after it, not the row's first", key(start + 1), focused())
        if (mode == HomeMode.LIBRARY) {
            press(KeyEvent.KEYCODE_DPAD_UP)
            assertEquals("Up goes to the row above", key(5), focused())
        } else {
            press(KeyEvent.KEYCODE_DPAD_LEFT)
            assertEquals(key(start - 1), focused())
        }
    }
}
