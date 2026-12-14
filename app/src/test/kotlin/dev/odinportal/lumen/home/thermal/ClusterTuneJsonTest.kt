package dev.odinportal.lumen.home.thermal

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** User, 2026-12-14: a game's CPU/GPU profile set in ClusterTune from Game options; replies as ClusterTune's API documents them. */
@RunWith(RobolectricTestRunner::class)
class ClusterTuneJsonTest {
    @Test
    fun profilesAreReadByIdAndName() {
        val data = JSONObject(
            """{"available": true, "profiles": [
                {"id": "bundled_cq8725s_medium", "name": "Medium Underclock", "source": "bundled"},
                {"id": "virtual_stock", "name": "Stock", "source": "virtual"},
                {"name": "no id"}
            ]}""",
        )
        assertEquals(
            listOf(ClusterTuneProfile("bundled_cq8725s_medium", "Medium Underclock"), ClusterTuneProfile("virtual_stock", "Stock")),
            ClusterTuneJson.profiles(data),
        )
    }

    @Test
    fun aGamesAssignmentIsFoundByItsPackage() {
        val data = JSONObject(
            """{"assignments": [
                {"package": "dev.kitcatkode.totk", "type": "profile", "profile": {"id": "bundled_cq8725s_medium", "name": "Medium Underclock"}},
                {"package": "com.example.custom", "type": "custom", "profile": null}
            ]}""",
        )
        val totk = ClusterTuneJson.assignment(data, "dev.kitcatkode.totk")!!
        assertTrue(totk.isProfile)
        assertEquals("bundled_cq8725s_medium", totk.profile!!.id)
        val custom = ClusterTuneJson.assignment(data, "com.example.custom")!!
        assertEquals("custom", custom.type)
        assertEquals(false, custom.isProfile)
        assertNull(ClusterTuneJson.assignment(data, "com.example.other"))
    }

    @Test
    fun aFailedReplyKeepsItsCodeAndAccessGetsAdvice() {
        val reply = ClusterTuneJson.reply(false, "access_pending", "waiting", "{}")
        assertEquals(ClusterTuneReply.Failed("access_pending", "waiting"), reply)
        assertEquals("Allow Lumen in ClusterTune's notification, then try again.", ClusterTuneJson.advice("access_pending"))
        assertNull(ClusterTuneJson.advice("operation_failed"))
    }
}
