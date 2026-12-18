package dev.odinportal.lumen.core.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** PS3, Wii U, both Xboxes, Windows (Winlator) and ARMSX2, backported from the quinoesteban555/Lumen fork. */
class MoreSystemsTest {
    @Test
    fun theNewSystemsHaveTheirFoldersAndEmulators() {
        mapOf(
            "ps3" to "aenu.aps3e",
            "wiiu" to "info.cemu.cemu",
            "xbox360" to "xendroid.compose.fork",
            "xbox" to "com.rfandango.haku_x",
            "windows" to "com.winlator.cmod",
        ).forEach { (folder, first) ->
            val system = Emulation.systemForFolder(folder)
            assertNotNull(folder, system)
            system!!
            assertEquals(folder, system.id)
            assertTrue(folder, system.emulators.isNotEmpty())
            assertTrue("$folder plays in $first", system.emulators.any { it.packageName == first })
        }
        assertTrue(Emulation.system("ps2")!!.emulators.any { it.packageName == "com.armsx2" })
    }

    @Test
    fun theNewEmulatorsHaveTheirNames() {
        assertEquals("ARMSX2", Emulation.emulatorName("com.armsx2"))
        assertEquals("XenDroid+", Emulation.emulatorName("xendroid.compose.fork"))
        assertEquals("Cemu", Emulation.emulatorName("info.cemu.cemu"))
        assertEquals("aPS3e", Emulation.emulatorName("aenu.aps3e.premium"))
        assertEquals("Winlator Cmod", Emulation.emulatorName("com.winlator.cmod"))
    }
}
