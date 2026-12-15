package dev.odinportal.lumen.core.metadata

import org.json.JSONArray
import org.json.JSONObject

/** iiDB answered that it doesn't take the player's key (401 or 403 from its connection check). */
class IidbKeyRefused : IllegalArgumentException("iiDB didn't accept the key")

/** The art iiDB recommends for one game, best first in each list. */
data class IidbArt(
    val parentId: Long,
    val name: String,
    val boxart: List<String> = emptyList(),
    val background: List<String> = emptyList(),
    val logo: List<String> = emptyList(),
) {
    val isEmpty: Boolean get() = boxart.isEmpty() && background.isEmpty() && logo.isEmpty()
}

/**
 * iiDB, iiSU's game database (iisu.network/wiki/iidb-developers), with the player's own API key sent in `X-API-Key`.
 * One `/resolve` call matches a game by its title and returns its recommended box art, background and logo. iiDB only
 * accepts an exact name, alias or single fuzzy hit; a `needs_choice` answer is not guessed. Artwork downloads go to the
 * asset host without the key.
 */
object Iidb {
    const val API_HOST = "iidb-api.iisu.network"
    const val API = "https://$API_HOST/api/v1/"
    const val ASSET_HOST = "assets.iisu.network"
    const val CDN_HOST = "cdn.iisu.network"
    const val KEY_HEADER = "X-API-Key"
    private val KEY_PATTERN = Regex("^[A-Za-z0-9_.\\-]{16,128}$")

    /** Box art, the background (iiDB's banner, then hero) and the logo, three of each at most. */
    private val SLOTS = listOf("boxart", "background", "logo")
    private const val CANDIDATES_PER_SLOT = 3
    private const val SEARCH_LIMIT = 5
    private const val GALLERY_LIMIT = 30

    val resolveUrl: String get() = API + "resolve"

    /** Answers 200 for a key iiDB accepts and 401 or 403 for one it doesn't (the developers' guide's connection check). */
    val accessUrl: String get() = API + "me/access"

    /** Up to [limit] of iiDB's games for [query], only those with pictures. */
    fun searchUrl(query: String, limit: Int = SEARCH_LIMIT): String =
        API + "search/parents?q=" + java.net.URLEncoder.encode(query.trim(), Charsets.UTF_8) + "&limit=$limit&assets_only=true"

    /** One game's pictures of an asset type (`boxart`, `icon`, `hero`, `banner`, `logo`), best first. */
    fun galleryUrl(parentId: Long, assetType: String, limit: Int = GALLERY_LIMIT): String =
        API + "assets/parents/$parentId/gallery?asset_type=$assetType&limit=$limit"

    /** iiDB's asset types for one of a game's pictures, the first tried first: a background is a hero, else a banner. */
    fun assetTypesFor(kind: ArtKind): List<String> = when (kind) {
        ArtKind.COVER -> listOf("boxart")
        ArtKind.TILE -> listOf("icon")
        ArtKind.BACKGROUND -> listOf("hero", "banner")
        ArtKind.LOGO -> listOf("logo")
    }

    /** The best of a search's games: an exact name first, then iiDB's own order; null when it found none. */
    fun parseSearch(json: String): Long? {
        val results = JSONObject(json).optJSONArray("results") ?: return null
        val games = (0 until results.length()).mapNotNull { results.optJSONObject(it) }
            .filter { it.optLong("parent_id", 0) > 0 }
        val best = games.firstOrNull { it.optBoolean("is_exact_match") } ?: games.firstOrNull() ?: return null
        return best.optLong("parent_id")
    }

    /** A gallery's pictures as (full picture, preview) pairs, both on iiSU's hosts; a missing preview is the picture. */
    fun parseGallery(json: String): List<Pair<String, String>> {
        val items = JSONObject(json).optJSONArray("items") ?: return emptyList()
        return (0 until items.length()).mapNotNull { i ->
            val item = items.optJSONObject(i) ?: return@mapNotNull null
            val url = item.optString("url").takeIf(::isAssetUrl) ?: return@mapNotNull null
            val thumb = item.optString("thumbnail_url").takeIf(::isAssetUrl) ?: url
            url to thumb
        }.distinctBy { it.first }
    }

    /** iiDB doesn't publish its keys' format: letters, digits, `_`, `-` or `.`, with no spaces. */
    fun isValidKey(key: String?): Boolean = key != null && KEY_PATTERN.matches(key.trim())

    fun authHeaders(key: String): Map<String, String> = mapOf(KEY_HEADER to key.trim(), "Accept" to "application/json")

    /**
     * The `/resolve` body for [title], with its artwork. [systemId] is Lumen's own system id (`snes`, `psx`...), which
     * iiDB normalizes itself: it only orders equally good candidates, never picks a game on another console.
     */
    fun resolveBody(title: String, systemId: String?): String = JSONObject().apply {
        put("title", title.trim())
        if (!systemId.isNullOrBlank()) put("preferred_console", systemId)
        put("artwork", "recommended")
        put("slots", JSONArray(SLOTS))
        put("candidates_per_slot", CANDIDATES_PER_SLOT)
        put("preferred_region", "USA")
    }.toString()

    /** The matched game's art; null unless `match.status` is `matched`. Assets off the iiSU hosts are dropped. */
    fun parseResolve(json: String): IidbArt? {
        val root = JSONObject(json)
        val match = root.optJSONObject("match") ?: return null
        if (match.optString("status") != "matched") return null
        val parent = match.optJSONObject("parent") ?: return null
        val id = parent.optLong("id", 0).takeIf { it > 0 } ?: return null
        val artwork = root.optJSONObject("artwork")
        fun urls(slot: String): List<String> {
            val list = artwork?.optJSONArray(slot) ?: return emptyList()
            return (0 until list.length()).mapNotNull { list.optJSONObject(it)?.optString("url")?.takeIf(::isAssetUrl) }.distinct()
        }
        return IidbArt(id, parent.optString("name"), urls("boxart"), urls("background"), urls("logo"))
    }

    /** An https image on iiSU's asset hosts: the only ones the downloader may fetch. */
    fun isAssetUrl(url: String): Boolean {
        if (!url.startsWith("https://")) return false
        val host = url.removePrefix("https://").substringBefore('/').substringBefore('?').lowercase()
        return host == ASSET_HOST || host == CDN_HOST
    }
}
