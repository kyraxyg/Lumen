package dev.odinportal.lumen.core.metadata

import org.json.JSONArray
import org.json.JSONObject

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

    val resolveUrl: String get() = API + "resolve"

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
