package dev.odinportal.lumen.core.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which files of a ROMs folder are games, and whose (Reddit, 2.0.0: Switch games not showing with Peanuts Native). */
class RomScanTest {
    private fun dir(id: String) = SafTree.Document(id, id.substringAfterLast('/').substringAfterLast(':'), isDirectory = true)
    private fun file(id: String) = SafTree.Document(id, id.substringAfterLast('/'), isDirectory = false)

    private fun scan(rootId: String, tree: Map<String, List<SafTree.Document>>): List<Pair<String, String>> =
        EmulationSource.scan(rootId) { tree[it].orEmpty() }.map { (system, doc) -> system.id to doc.name }.sortedBy { it.second }

    @Test
    fun archivedCartridgeGamesAreFoundInTheirSystemFolders() {
        val systems = listOf("nes", "snes", "n64", "gb", "gbc", "gba", "nds", "megadrive", "mastersystem", "gamegear", "atari2600", "ngp", "wonderswan")
        for (system in systems) {
            val root = "primary:ROMs"
            val folder = "$root/$system"
            val tree = mapOf(
                root to listOf(dir(folder), file("$root/Unknown.zip")),
                folder to listOf(file("$folder/Game.ZIP"), file("$folder/Other.7Z"), file("$folder/.hidden.zip"), file("$folder/readme.txt")),
            )
            val expected = listOf(system to "Game.ZIP", system to "Other.7Z")
            assertEquals(system, expected, scan(root, tree))
            assertEquals(system, expected, scan(folder, tree))
        }
    }

    @Test
    fun zipArchivesDoNotBecomeLooseGamesOrUnsupportedDiscGames() {
        assertNull(Emulation.systemForFile("Game.zip"))
        assertNull(Emulation.systemForFile("Game.7z"))
        for (system in listOf("psx", "ps2", "psp", "gc", "wii", "switch", "n3ds", "segacd", "dreamcast")) {
            assertFalse(system, Emulation.isGameFile(Emulation.system(system)!!, "Game.zip"))
        }
    }

    @Test
    fun mixedLibraryIncludesDsZipN64SevenZipAndCompressed3dsGames() {
        val root = "ABCD-1234:ROMs"
        val tree = mapOf(
            root to listOf(dir("$root/nds"), dir("$root/n64"), dir("$root/3ds")),
            "$root/nds" to listOf(file("$root/nds/DS.zip")),
            "$root/n64" to listOf(file("$root/n64/N64.7z"), file("$root/n64/Original.z64")),
            "$root/3ds" to listOf(file("$root/3ds/3DS.zcci"), file("$root/3ds/Homebrew.z3dsx"), file("$root/3ds/Other.ZCXI")),
        )
        assertEquals(
            listOf("n3ds" to "3DS.zcci", "nds" to "DS.zip", "n3ds" to "Homebrew.z3dsx", "n64" to "N64.7z", "n64" to "Original.z64", "n3ds" to "Other.ZCXI"),
            scan(root, tree),
        )
        assertEquals("n3ds", Emulation.systemForFile("Game.ZCCI")?.id)
    }

    @Test
    fun switchFolderNamesInAnyCommonSpellingAreFound() {
        for (name in listOf("switch", "Switch", "nsw", "Nintendo Switch", "nintendo-switch", "Peanuts Native", "peanuts_native")) {
            assertEquals(name, "switch", Emulation.systemForFolder(name)?.id)
        }
        assertEquals("gba", Emulation.systemForFolder("GBA")?.id)
        assertNull(Emulation.systemForFolder("Downloads"))
    }

    @Test
    fun everySwitchDumpAndNativePortTypeIsAGame() {
        val switch = Emulation.system("switch")!!
        for (type in listOf("nsp", "xci", "nsz", "xcz", "nup", "nutshell", "NSP")) {
            assertTrue(type, Emulation.isGameFile(switch, "Game.$type"))
        }
    }

    @Test
    fun aSwitchFolderPickedOnItsOwnIsScannedAsSwitch() {
        val tree = mapOf(
            "primary:Games/Switch" to listOf(file("primary:Games/Switch/Zelda.nsp"), file("primary:Games/Switch/Mario.nup"), dir("primary:Games/Switch/DLC")),
            "primary:Games/Switch/DLC" to listOf(file("primary:Games/Switch/DLC/Pack.nsz")),
        )
        assertEquals(listOf("switch" to "Mario.nup", "switch" to "Pack.nsz", "switch" to "Zelda.nsp"), scan("primary:Games/Switch", tree))
    }

    @Test
    fun looseFilesOfATypeOnlyOneSystemHasAreFoundBesideTheSystemFolders() {
        val tree = mapOf(
            "primary:ROMs" to listOf(
                file("primary:ROMs/Zelda.xcz"),
                file("primary:ROMs/Metroid.gba"),
                file("primary:ROMs/backup.zip"),
                file("primary:ROMs/disc.iso"),
                file("primary:ROMs/readme.txt"),
                dir("primary:ROMs/Nintendo Switch"),
                dir("primary:ROMs/psx"),
                dir("primary:ROMs/Other"),
            ),
            "primary:ROMs/Nintendo Switch" to listOf(file("primary:ROMs/Nintendo Switch/Kirby.xci")),
            "primary:ROMs/psx" to listOf(file("primary:ROMs/psx/Crash.chd")),
            "primary:ROMs/Other" to listOf(file("primary:ROMs/Other/Hidden.nsp")),
        )
        assertEquals(
            listOf("psx" to "Crash.chd", "switch" to "Kirby.xci", "gba" to "Metroid.gba", "switch" to "Zelda.xcz"),
            scan("primary:ROMs", tree),
        )
    }
}
