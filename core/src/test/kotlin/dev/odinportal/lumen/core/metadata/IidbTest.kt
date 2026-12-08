package dev.odinportal.lumen.core.metadata

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** iiDB (user, 2026-12-08): box art, backgrounds and logos for ROMs with the player's own key. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IidbTest {
    // the shape of iiDB's own example (iisu.network/wiki/iidb-developers/getting-artwork)
    private val matched = """
        {
          "match": {"status": "matched", "parent": {"id": 46185, "name": "Ape Escape 3", "year": 2005}},
          "artwork_status": "partial",
          "artwork": {
            "boxart": [
              {"id": 456, "type": "boxart", "url": "https://assets.iisu.network/a.png", "revision": "r1"},
              {"id": 457, "type": "boxart", "url": "https://elsewhere.example/b.png", "revision": "r1"},
              {"id": 458, "type": "boxart", "url": "https://cdn.iisu.network/c.webp", "revision": "r1"}
            ],
            "background": [],
            "logo": [{"id": 789, "type": "logo", "url": "https://assets.iisu.network/logo.png", "revision": "r2"}]
          },
          "missing_artwork": {"background": "missing"}
        }
    """.trimIndent()

    @Test
    fun aMatchedGameGivesItsArtBestFirstFromIisusHostsOnly() {
        val art = Iidb.parseResolve(matched)!!
        assertEquals(46185L, art.parentId)
        assertEquals("Ape Escape 3", art.name)
        assertEquals(listOf("https://assets.iisu.network/a.png", "https://cdn.iisu.network/c.webp"), art.boxart)
        assertEquals(emptyList<String>(), art.background)
        assertEquals(listOf("https://assets.iisu.network/logo.png"), art.logo)
        assertFalse(art.isEmpty)
    }

    @Test
    fun aChoiceOrAMissIsNeverGuessed() {
        assertNull(Iidb.parseResolve("""{"match": {"status": "needs_choice", "parent": null}, "candidates": [{"id": 1, "name": "A"}]}"""))
        assertNull(Iidb.parseResolve("""{"match": {"status": "not_found", "parent": null}}"""))
        assertNull(Iidb.parseResolve("""{"artwork": {}}"""))
    }

    @Test
    fun theRequestAsksForArtAndPrefersTheRomsConsole() {
        val body = JSONObject(Iidb.resolveBody(" Super Monkey Ball Jr. ", "gba"))
        assertEquals("Super Monkey Ball Jr.", body.getString("title"))
        assertEquals("gba", body.getString("preferred_console"))
        assertEquals("recommended", body.getString("artwork"))
        assertEquals(listOf("boxart", "background", "logo"), (0 until body.getJSONArray("slots").length()).map { body.getJSONArray("slots").getString(it) })
        assertFalse("not a ROM: no console", JSONObject(Iidb.resolveBody("Celeste", null)).has("preferred_console"))
    }

    @Test
    fun theKeyGoesInItsHeaderAndTheHostsAreAllowed() {
        assertEquals("abcdef0123456789", Iidb.authHeaders(" abcdef0123456789 ")["X-API-Key"])
        assertTrue(Iidb.isValidKey("iidb_live_0123456789abcdef"))
        assertFalse(Iidb.isValidKey("short"))
        assertFalse(Iidb.isValidKey("has spaces inside of it"))
        assertFalse(Iidb.isValidKey(null))
        assertTrue(UrlConnectionHttp.isAllowedHost(Iidb.API_HOST))
        assertTrue(UrlConnectionHttp.isAllowedHost(Iidb.ASSET_HOST))
        assertFalse(Iidb.isAssetUrl("http://assets.iisu.network/a.png"))
        assertFalse(Iidb.isAssetUrl("https://assets.iisu.network.evil.example/a.png"))
    }
}
