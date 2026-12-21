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

    /** User, 2026-12-14: an emulator lends its assignment to a game's profile and gets it back as it was. */
    @Test
    fun anAssignmentIsWrittenBackAsItWas() {
        val data = JSONObject(
            """{"assignments": [
                {"package": "a.profile", "type": "profile", "profile": {"id": "p1", "name": "Medium"}},
                {"package": "a.fps", "type": "auto_tune", "auto_tune": {"target_fps": 60}},
                {"package": "a.custom", "type": "custom", "custom": {"cpu": [{"id": 6, "min_khz": null, "max_khz": 2246400, "governor": null}], "gpu": null}}
            ]}""",
        )
        assertEquals("""{"package":"a.profile","profile_id":"p1"}""", ClusterTuneJson.assignment(data, "a.profile")!!.restore)
        assertEquals("a.fps autotune=60", ClusterTuneJson.assignment(data, "a.fps")!!.restore)
        assertEquals("""{"package":"a.custom","custom":{"cpu":[{"id":6,"max_khz":2246400}]}}""", ClusterTuneJson.assignment(data, "a.custom")!!.restore)
    }

    @Test
    fun aFailedReplyKeepsItsCodeAndAccessGetsAdvice() {
        val reply = ClusterTuneJson.reply(false, "access_pending", "waiting", "{}")
        assertEquals(ClusterTuneReply.Failed("access_pending", "waiting"), reply)
        assertEquals("Allow Yasmin in ClusterTune's notification, then try again.", ClusterTuneJson.advice("access_pending"))
        assertNull(ClusterTuneJson.advice("operation_failed"))
    }
}
