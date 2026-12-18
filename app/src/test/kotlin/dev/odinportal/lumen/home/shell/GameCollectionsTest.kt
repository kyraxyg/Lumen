package dev.odinportal.lumen.home.shell

import dev.odinportal.lumen.home.fakes.FakeShell
import dev.odinportal.lumen.home.fakes.fakeGame
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GameCollectionsTest {
    private var next = 0
    private fun collections(store: CollectionStore = MemoryCollectionStore()) = GameCollections(store) { "c${++next}" }

    @Test
    fun largePlatformMembershipDoesNotRescanEveryStoredRomForEachQuery() {
        var reads = 0
        val ids = object : AbstractList<String>() {
            override val size = 600
            override fun get(index: Int): String {
                reads++
                return "rom:n64:ABCD-1234:ROMs/n64/Game$index.7z"
            }
        }
        val platform = GameCollection("n64", "Nintendo 64", ids)
        assertTrue(platform.holds("rom:n64:ABCD-1234:ROMs/n64/Game599.7z"))
        val afterFirstQuery = reads
        for (i in 0 until 600) {
            assertTrue(platform.holds("rom:n64:ABCD-1234:ROMs/n64/Game$i.7z"))
            assertFalse(platform.holds("rom:snes:ABCD-1234:ROMs/snes/Game$i.zip"))
        }
        assertEquals("repeated membership checks must reuse the platform's index", afterFirstQuery, reads)
    }

    @Test
    fun membershipIndexIsRebuiltWhenACollectionChangesAndKeepsSteamCopiesEquivalent() {
        val original = GameCollection("pc", "PC", listOf("gamenative:STEAM:10", "rom:gba:Game.gba"))
        assertTrue(original.holds("droiddeck:STEAM:10"))
        assertFalse(original.holds("droiddeck:STEAM:11"))
        val changed = original.copy(gameIds = listOf("droiddeck:STEAM:11"))
        assertFalse(changed.holds("gamenative:STEAM:10"))
        assertTrue(changed.holds("gamenative:STEAM:11"))
        assertTrue(original.holds("rom:gba:Game.gba"))
    }

    @Test
    fun createRenameDeleteAndKeepTheOrderTheyWereMade() {
        val c = collections()
        val coop = c.create("Couch co-op")!!
        val next = c.create("Finish next")!!
        assertEquals(listOf("Couch co-op", "Finish next"), c.all.value.map { it.name })

        c.rename(coop.id, "Co-op")
        assertEquals("Co-op", c.get(coop.id)!!.name)
        c.rename(coop.id, "   ")
        assertEquals("a blank name keeps the old one", "Co-op", c.get(coop.id)!!.name)

        c.delete(coop.id)
        assertEquals(listOf(next.id), c.all.value.map { it.id })
        c.delete("unknown")
        assertEquals(1, c.all.value.size)
    }

    /** QA 2026-12-05: Settings and a game's options listed collections in different orders; both list them by name. */
    @Test
    fun listedByNameWhateverTheCaseOrTheOrderTheyWereMade() {
        val c = collections()
        c.create("zelda run")
        c.create("Couch co-op")
        c.create("backlog")
        assertEquals(listOf("backlog", "Couch co-op", "zelda run"), c.all.value.byName().map { it.name })
    }

    @Test
    fun namesAreTidiedAndABlankOneMakesNothing() {
        val c = collections()
        assertNull(c.create("   "))
        assertEquals("Couch co-op", c.create("  Couch   co-op ")!!.name)
        assertEquals(GameCollection.MAX_NAME, c.create("x".repeat(40))!!.name.length)
    }

    @Test
    fun aNameAlreadyUsedGivesThatCollectionBackWithTheGameAdded() {
        val c = collections()
        val coop = c.create("Couch co-op")!!
        val again = c.create("couch CO-OP", firstGame = "g1")!!
        assertEquals(coop.id, again.id)
        assertEquals(listOf("g1"), again.gameIds)
        assertEquals(1, c.all.value.size)
    }

    @Test
    fun gamesGoInAtTheEndOnceAndComeOut() {
        val c = collections()
        val id = c.create("Finish next", firstGame = "g2")!!.id
        c.setMember(id, "g1", true)
        c.setMember(id, "g1", true)
        assertEquals(listOf("g2", "g1"), c.get(id)!!.gameIds)
        c.toggle(id, "g2")
        assertEquals(listOf("g1"), c.get(id)!!.gameIds)
        c.toggle(id, "g2")
        assertEquals(listOf("g1", "g2"), c.get(id)!!.gameIds)
        c.setMember(id, "g9", false)
        assertEquals(listOf("g1", "g2"), c.get(id)!!.gameIds)
    }

    @Test
    fun eitherCopyOfASteamGameIsTheSameGame() {
        val c = collections()
        val id = c.create("Steam", firstGame = "gamenative:STEAM:1687950")!!.id
        assertTrue(c.get(id)!!.holds("droiddeck:STEAM:1687950"))
        assertFalse(c.get(id)!!.holds("droiddeck:STEAM:42"))
        c.setMember(id, "droiddeck:STEAM:1687950", true)
        assertEquals("not added twice", 1, c.get(id)!!.gameIds.size)
        c.setMember(id, "droiddeck:STEAM:1687950", false)
        assertTrue(c.get(id)!!.gameIds.isEmpty())
    }

    @Test
    fun theyAreKeptInTheStoreAndReadBack() {
        val store = MemoryCollectionStore()
        val c = collections(store)
        val id = c.create("Couch co-op", firstGame = "g1")!!.id
        c.setMember(id, "g2", true)
        val reopened = GameCollections(store)
        assertEquals(c.all.value, reopened.all.value)
    }

    @Test
    fun theJsonReadsBackAndSkipsBrokenEntries() {
        val list = listOf(GameCollection("a", "Couch co-op", listOf("g1", "g2")), GameCollection("b", "Empty"))
        assertEquals(list, GameCollection.fromJson(JSONArray(GameCollection.toJson(list).toString())))
        val broken = JSONArray("""[{"id":"","name":"x"},{"id":"a","name":"  "},{"id":"b","name":"Ok","games":["g1","g1",""]},{"id":"b","name":"Dup"},7]""")
        assertEquals(listOf(GameCollection("b", "Ok", listOf("g1"))), GameCollection.fromJson(broken))
        assertTrue(GameCollection.fromJson(null).isEmpty())
    }

    @Test
    fun eachPersonKeepsTheirOwnCollections() = runTest {
        val shell = FakeShell(listOf(fakeGame(1), fakeGame(2)), backgroundScope)
        val controller = ShellController(shell.deps, startWithOnboarding = false)
        val mine = controller.collections.create("Couch co-op", firstGame = "g1")!!

        controller.profiles.add("Ana", "gruvbox")
        assertTrue("a new person starts without collections", controller.collections.all.value.isEmpty())
        controller.collections.create("Finish next", firstGame = "g2")

        val first = controller.profiles.book.profiles.first { it.name == "Player 1" }
        controller.profiles.switchTo(first.id)
        assertEquals(listOf(mine), controller.collections.all.value)
        val ana = controller.profiles.book.profiles.first { it.name == "Ana" }
        assertEquals(listOf("Finish next"), ana.collections.map { it.name })
        // and the book keeps them across restarts
        assertEquals(controller.profiles.book, ProfileBook.fromJson(controller.profiles.book.toJson()))
    }

    @Test
    fun aRestoredBackupBringsItsCollections() = runTest {
        val shell = FakeShell(listOf(fakeGame(1)), backgroundScope)
        val controller = ShellController(shell.deps, startWithOnboarding = false)
        controller.collections.create("Old")
        val saved = controller.currentBackup().copy(collections = listOf(GameCollection("x", "Couch co-op", listOf("g1", "gone"))))
        controller.applyBackup(SettingsBackup.fromJson(saved.toJson(), controller.currentBackup()))
        assertEquals(listOf(GameCollection("x", "Couch co-op", listOf("g1", "gone"))), controller.collections.all.value)
        assertEquals(controller.collections.all.value, controller.currentBackup().collections)
    }
}
