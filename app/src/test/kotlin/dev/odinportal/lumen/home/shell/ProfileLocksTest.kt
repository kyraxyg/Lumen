package dev.odinportal.lumen.home.shell

import dev.odinportal.lumen.home.fakes.FakeShell
import dev.odinportal.lumen.home.fakes.fakeGame
import dev.odinportal.lumen.home.screens.homeTabs
import dev.odinportal.lumen.core.library.GameSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Profile PINs, the admin (the first profile) and games approved for kids. */
@RunWith(RobolectricTestRunner::class)
class ProfileLocksTest {
    @Test
    fun aProfilesPinAndTheApprovedGamesReadBack() {
        val book = ProfileBook(
            listOf(
                Profile("a", "Mum", "selene", emptySet(), HomeMode.SPOTLIGHT),
                Profile("b", "Ana", "selene", emptySet(), HomeMode.SPOTLIGHT, pinHash = ParentalPin.hash("1234")),
            ),
            activeId = "a",
            kidsApproved = setOf("g1"),
        )
        val read = ProfileBook.fromJson(book.toJson())
        assertEquals(book, read)
        assertTrue(ParentalPin.verify("1234", read.profiles[1].pinHash))
        assertTrue(read.isAdmin("a"))
        assertFalse(read.isAdmin("b"))
        assertNull("an old book has no approved games", ProfileBook.fromJson("""{"profiles":[]}""").kidsApproved.firstOrNull())
    }

    @Test
    fun aKidsProfileSeesTheApprovedGamesAndTheAdminStaysAnAdult() = runTest {
        val shell = FakeShell((1..3).map { fakeGame(it) }, backgroundScope)
        val profiles = ShellController(shell.deps, startWithOnboarding = false).profiles
        profiles.add("Kid", "selene")
        val admin = profiles.book.admin!!
        val kid = profiles.book.profiles.first { it.name == "Kid" }

        profiles.setKids(admin.id, KidsSettings())
        assertNull("the admin is never a kids' profile", profiles.book.admin?.kids)

        profiles.setKids(kid.id, KidsSettings(allowedGames = setOf("g3")))
        profiles.setKidsApproved("g1", true)
        assertEquals(listOf("g1", "g3"), profiles.visibleGames(shell.library.games.value).map { it.id })
        profiles.setKidsApproved("g1", false)
        assertEquals(listOf("g3"), profiles.visibleGames(shell.library.games.value).map { it.id })
        assertTrue("approving never touched the profile's own list", profiles.book.profiles.first { it.id == kid.id }.kids?.allowedGames == setOf("g3"))

        profiles.remove(admin.id)
        assertEquals("the admin can't be removed", admin.id, profiles.book.admin?.id)
    }

    @Test
    fun aKidsProfileHasNoTabForASourceWithoutItsGames() {
        val rom = fakeGame(1, GameSource.EMULATION)
        // the Android tab shows for an installed source; with nothing installed counted only sources with games remain
        val adult = homeTabs(listOf(rom), setOf(GameSource.ANDROID_NATIVE), emptyList(), autoPlatforms = true, pinnedApps = emptyList()).map { it.label }
        val kids = homeTabs(listOf(rom), emptySet(), emptyList(), autoPlatforms = true, pinnedApps = emptyList()).map { it.label }
        assertTrue("Android" in adult)
        assertFalse("Android" in kids)
        assertTrue("Emulators" in kids)
    }
}
