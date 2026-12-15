package dev.odinportal.lumen.home.shell

import android.app.Application
import android.os.Looper
import dev.odinportal.lumen.home.fakes.FakeShell
import dev.odinportal.lumen.home.fakes.fakeGame
import dev.odinportal.lumen.home.ui.GameView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Device test, 2026-12-15: Close game said "Session ended" once in four while PPSSPP kept running. The closer's Force
 * stop is checked against Android's stopped state, tried again once, and a game still open stays Now playing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class CloseGameCheckTest {
    private lateinit var scope: CoroutineScope
    private val game = fakeGame(1).copy(packageName = "org.ppsspp.ppsspp")

    /** A closer whose Force stop reports done; [stops] says which presses really stop the game. */
    private class Closer(val stops: (Int) -> Boolean, val onStop: () -> Unit) : GameCloserPort {
        var tries = 0
        override fun canClose() = true
        override fun close(game: GameView, packageName: String, onDone: (Boolean) -> Unit) {
            tries++
            if (stops(tries)) onStop()
            onDone(true)
        }
    }

    @After
    fun tearDown() = scope.cancel()

    private fun idle(millis: Long = 0) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis))

    private fun setUp(stops: (Int) -> Boolean): Triple<FakeShell, ShellController, Closer> {
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        lateinit var shell: FakeShell
        val closer = Closer(stops) { shell.processes.forceStopped[game.packageName] = true }
        shell = FakeShell(games = listOf(game), scope = scope, closer = closer)
        shell.processes.forceStopped[game.packageName] = false
        shell.processes.running[game.packageName] = true
        val controller = ShellController(shell.deps, startWithOnboarding = false)
        controller.launch(game)
        idle()
        controller.onLumenPaused()
        controller.onLumenStopped()
        controller.onLumenIntent()
        controller.onLumenResumed()
        idle()
        assertEquals("g1", controller.runningGameId)
        return Triple(shell, controller, closer)
    }

    @Test
    fun aMissedForceStopIsTriedAgain() {
        val (_, controller, closer) = setUp { it == 2 }
        controller.closeRunningGame()
        idle(10_000)

        assertEquals(2, closer.tries)
        assertNull(controller.runningGameId)
    }

    @Test
    fun aGameStillOpenAfterBothTriesStaysNowPlaying() {
        val (_, controller, closer) = setUp { false }
        controller.closeRunningGame()
        idle(4_000)

        assertEquals(2, closer.tries)
        assertEquals("g1", controller.runningGameId)
        assertNull(controller.sessionCard)
        assertNotNull(controller.notice)
    }

    @Test
    fun aForceStopThatWorkedClosesAtOnce() {
        val (_, controller, closer) = setUp { true }
        controller.closeRunningGame()
        idle(10_000)

        assertEquals(1, closer.tries)
        assertNull(controller.runningGameId)
    }
}
