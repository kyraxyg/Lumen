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

    @Test
    fun aSearchPrefersTheExactNameThenIidbsOrder() {
        val json = """{"query": "yakuza 0", "normalized_query": "yakuza 0", "results": [
            {"parent_id": 7, "name": "Yakuza 0 Soundtrack", "is_exact_match": false},
            {"parent_id": 42, "name": "Yakuza 0", "is_exact_match": true}]}"""
        assertEquals(42L, Iidb.parseSearch(json))
        assertEquals(7L, Iidb.parseSearch("""{"results": [{"parent_id": 7, "name": "A"}, {"parent_id": 8, "name": "B"}]}"""))
        assertNull(Iidb.parseSearch("""{"results": [], "empty_reason": "no_match"}"""))
        assertTrue(Iidb.searchUrl("Yakuza 0").endsWith("search/parents?q=Yakuza+0&limit=5&assets_only=true"))
    }

    @Test
    fun aGalleryKeepsOnlyIisusPicturesWithTheirPreviews() {
        val json = """{"parent_id": 42, "name": "Yakuza 0", "type": "boxart", "page": {"limit": 30}, "items": [
            {"id": 1, "type": "boxart", "url": "https://assets.iisu.network/a.png", "thumbnail_url": "https://cdn.iisu.network/a_t.png"},
            {"id": 2, "type": "boxart", "url": "https://assets.iisu.network/b.png"},
            {"id": 3, "type": "boxart", "url": "https://evil.example/c.png"}]}"""
        assertEquals(
            listOf("https://assets.iisu.network/a.png" to "https://cdn.iisu.network/a_t.png", "https://assets.iisu.network/b.png" to "https://assets.iisu.network/b.png"),
            Iidb.parseGallery(json),
        )
        assertTrue(Iidb.galleryUrl(42, "hero").endsWith("assets/parents/42/gallery?asset_type=hero&limit=30"))
        assertEquals(listOf("hero", "banner"), Iidb.assetTypesFor(ArtKind.BACKGROUND))
        assertEquals(listOf("icon"), Iidb.assetTypesFor(ArtKind.TILE))
    }
}
