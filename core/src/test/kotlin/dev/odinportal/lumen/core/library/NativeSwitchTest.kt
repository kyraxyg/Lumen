package dev.odinportal.lumen.core.library

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Switch games as native ports (user, 2026-12-07): Peanuts Native and Banana Native play the `switch` folder's games. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NativeSwitchTest {
    private val switch = Emulation.systemForFolder("switch")!!

    @Test
    fun theSwitchFolderHoldsNativePortsPlayedByPeanutsThenBanana() {
        assertTrue(Emulation.isGameFile(switch, "Pokémon Legends Z-A [0100F43008C44000].nutshell"))
        assertTrue(Emulation.isGameFile(switch, "Metroid Dread.nup"))
        assertEquals("Pokémon Legends Z-A", Emulation.titleOf("Pokémon Legends Z-A [0100F43008C44000].nutshell"))
        assertEquals("dev.nxnative.android.peanuts", Emulation.resolveEmulator(switch, { true }, fileName = "Game.nup")?.packageName)
        assertEquals("dev.bananative.android", Emulation.resolveEmulator(switch, { it == "dev.bananative.android" }, fileName = "Game.nup")?.packageName)
        assertEquals("Banana Native", Emulation.emulatorName("dev.bananative.android"))
        assertTrue("kept out of the Android tab", "dev.nxnative.android.peanuts" in Emulation.emulatorPackages)
    }

    /** Eden plays dumps (.nsp, .xci) first; a native port's .nup only Peanuts or Banana, which can't open an .xci. */
    @Test
    fun eachSwitchFileGoesToAnEmulatorThatOpensIt() {
        val all = { _: String -> true }
        assertEquals("dev.eden.eden_emulator", Emulation.resolveEmulator(switch, all, fileName = "Game.xci")?.packageName)
        assertEquals("dev.eden.eden_emulator", Emulation.resolveEmulator(switch, all, fileName = "Game.nsp")?.packageName)
        assertEquals("dev.nxnative.android.peanuts", Emulation.resolveEmulator(switch, all, fileName = "Game.nup")?.packageName)
        assertEquals("dev.nxnative.android.peanuts", Emulation.resolveEmulator(switch, all, gameChoice = "dev.eden.eden_emulator", fileName = "Game.nup")?.packageName)
        assertEquals(null, Emulation.resolveEmulator(switch, { it == "dev.nxnative.android.peanuts" }, fileName = "Game.xci"))
        assertEquals("Eden", Emulation.emulatorName("dev.eden.eden_emulator"))
    }

    /** Eden Nightly and Lemon (user, 2026-12-08): each its own choice with its own name, playing dumps like Eden. */
    @Test
    fun edenNightlyAndLemonAreSwitchEmulatorsOfTheirOwn() {
        val packages = switch.emulators.map { it.packageName }
        for (pkg in listOf("dev.eden.eden_emulator.nightly", "dev.lemon.lemon_emulator", "dev.lemon.lemon_emulator.nightly")) {
            assertTrue(pkg, pkg in packages)
            assertEquals(pkg, Emulation.resolveEmulator(switch, { it == pkg }, fileName = "Game.xci")?.packageName)
            assertEquals(null, Emulation.resolveEmulator(switch, { it == pkg }, fileName = "Game.nup"))
        }
        assertEquals("dev.eden.eden_emulator", Emulation.resolveEmulator(switch, { true }, fileName = "Game.nsp")?.packageName)
        assertEquals("Eden Nightly", Emulation.emulatorName("dev.eden.eden_emulator.nightly"))
        assertEquals("Lemon", Emulation.emulatorName("dev.lemon.lemon_emulator"))
        assertEquals("Lemon Nightly", Emulation.emulatorName("dev.lemon.lemon_emulator.nightly"))
        val lemon = Emulation.resolveEmulator(switch, { it == "dev.lemon.lemon_emulator" }, fileName = "Game.nsp")!!
        val intent = Emulation.intent(lemon, Uri.parse("content://x/document/primary%3AROMs%2Fswitch%2Fgame.nsp"), "primary:ROMs/switch/game.nsp", "Game")
        assertEquals("dev.lemon.lemon_emulator/dev.lemon.lemon_emu.activities.EmulationActivity", intent.component!!.flattenToString())
    }

    @Test
    fun aPeanutsEntryAlsoCarriesItsTitleId() {
        assertEquals("01007EF00011E000", Emulation.nutshellTitleId("/storage/emulated/0/ROMs/switch/Zelda [01007ef00011e000].nutshell"))
        assertEquals(null, Emulation.nutshellTitleId("/storage/emulated/0/ROMs/switch/Zelda [01007EF00011E000].nup"))
    }

    @Test
    fun aGameStartsThroughTheAppsLaunchAliasWithItsPath() {
        val banana = Emulation.resolveEmulator(switch, { it == "dev.bananative.android" })!!
        val intent = Emulation.intent(banana, Uri.parse("content://x/document/primary%3AROMs%2Fswitch%2Fgame.nup"), "primary:ROMs/switch/game.nup", "Game")

        assertEquals("dev.bananative.android/dev.bananative.android.Launch", intent.component!!.flattenToString())
        assertEquals("/storage/emulated/0/ROMs/switch/game.nup", intent.getStringExtra("game"))
    }
}
