package dev.odinportal.lumen.home.thermal

import android.content.Context
import android.net.Uri
import android.os.Bundle
import dev.odinportal.lumen.core.library.Integrations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Settings > System > Thermal management tool: the app that sets the CPU and GPU limits and governors per game (user,
 * 2026-12-14). PULSE keeps its per-game profiles in its own app, so Lumen opens it; ClusterTune has an API
 * (github.com/AurelioB/ClusterTune, docs/wiki/API.md), so Lumen sets a game's profile from its Game options.
 */
enum class ThermalTool(val label: String, val packageName: String) {
    PULSE("PULSE", Integrations.PULSE_PACKAGE),
    CLUSTERTUNE("ClusterTune", Integrations.CLUSTERTUNE_PACKAGE),
    ;

    companion object {
        fun fromStorage(name: String?): ThermalTool? = entries.firstOrNull { it.name == name }
    }
}

/** A ClusterTune profile, as `profile.list` names it: Lumen stores its ID, since the player can rename it. */
data class ClusterTuneProfile(val id: String, val name: String)

/**
 * What ClusterTune applies while an app is on screen: a profile, or values set in ClusterTune itself (custom, Auto Tune).
 * [restore]: the `app.set` argument that puts it back as it was, after Lumen gave the app a game's profile for a while.
 */
data class ClusterTuneAssignment(val type: String, val profile: ClusterTuneProfile?, val restore: String? = null) {
    val isProfile: Boolean get() = type == "profile" && profile != null
}

/** A ClusterTune reply: its value, or why it failed (`code` from the API, `message` for people). */
sealed interface ClusterTuneReply<out T> {
    data class Ok<T>(val value: T) : ClusterTuneReply<T>
    data class Failed(val code: String, val message: String) : ClusterTuneReply<Nothing>
}

/** Lumen's side of ClusterTune's API: its profiles, and the one a game is given. */
interface ClusterTunePort {
    suspend fun profiles(): ClusterTuneReply<List<ClusterTuneProfile>> = ClusterTuneReply.Failed("unavailable", "")

    /** [packageName]'s assignment; null when it has none (ClusterTune's own tuning applies). */
    suspend fun assignment(packageName: String): ClusterTuneReply<ClusterTuneAssignment?> = ClusterTuneReply.Failed("unavailable", "")

    /** Gives [packageName] the profile [profileId] while it is on screen; null takes its assignment away. */
    suspend fun assign(packageName: String, profileId: String?): ClusterTuneReply<Unit> = ClusterTuneReply.Failed("unavailable", "")

    /** Puts an assignment back from its [ClusterTuneAssignment.restore] argument. */
    suspend fun restore(argument: String): ClusterTuneReply<Unit> = ClusterTuneReply.Failed("unavailable", "")

    /** Lumen's own package: its assignment is the profile ClusterTune applies while Lumen is on screen. */
    val lumenPackage: String get() = ""
}

object NoClusterTune : ClusterTunePort

/**
 * ClusterTune's provider (`content://com.aure.clustertune.api`, `ContentResolver.call`). The first call asks the player,
 * in a ClusterTune notification or dialog, to allow Lumen, and waits up to a minute for the answer: always off the main
 * thread.
 */
class AndroidClusterTune(private val context: Context) : ClusterTunePort {
    override suspend fun profiles(): ClusterTuneReply<List<ClusterTuneProfile>> =
        call("profile.list", null).map(ClusterTuneJson::profiles)

    override suspend fun assignment(packageName: String): ClusterTuneReply<ClusterTuneAssignment?> =
        call("app.list", null).map { ClusterTuneJson.assignment(it, packageName) }

    override suspend fun assign(packageName: String, profileId: String?): ClusterTuneReply<Unit> {
        // app.clear takes the package; app.set's JSON form a profile ID, whatever the profile is called
        val args = if (profileId == null) packageName else JSONObject().put("package", packageName).put("profile_id", profileId).toString()
        return call(if (profileId == null) "app.clear" else "app.set", args).map { }
    }

    override suspend fun restore(argument: String): ClusterTuneReply<Unit> = call("app.set", argument).map { }

    override val lumenPackage: String get() = context.packageName

    private suspend fun call(method: String, arg: String?): ClusterTuneReply<JSONObject> = withContext(Dispatchers.IO) {
        val reply = runCatching {
            context.contentResolver.call(API, method, arg, Bundle().apply { putInt("api_version", 1) })
        }.getOrElse { error ->
            return@withContext ClusterTuneReply.Failed("unavailable", error.message.orEmpty())
        } ?: return@withContext ClusterTuneReply.Failed("unavailable", "")
        ClusterTuneJson.reply(reply.getBoolean("ok"), reply.getString("code"), reply.getString("message"), reply.getString("data"))
    }

    companion object {
        val API: Uri = Uri.parse("content://com.aure.clustertune.api")
    }
}

internal inline fun <T, R> ClusterTuneReply<T>.map(transform: (T) -> R): ClusterTuneReply<R> = when (this) {
    is ClusterTuneReply.Ok -> runCatching { ClusterTuneReply.Ok(transform(value)) }
        .getOrElse { ClusterTuneReply.Failed("operation_failed", it.message.orEmpty()) }
    is ClusterTuneReply.Failed -> this
}

/** ClusterTune's replies (API version 1), read apart from Android so tests can feed them. */
internal object ClusterTuneJson {
    fun reply(ok: Boolean, code: String?, message: String?, data: String?): ClusterTuneReply<JSONObject> =
        if (ok) {
            ClusterTuneReply.Ok(runCatching { JSONObject(data ?: "{}") }.getOrDefault(JSONObject()))
        } else {
            ClusterTuneReply.Failed(code ?: "operation_failed", message.orEmpty())
        }

    fun profiles(data: JSONObject): List<ClusterTuneProfile> {
        val list = data.optJSONArray("profiles") ?: return emptyList()
        return (0 until list.length()).mapNotNull { i ->
            val item = list.optJSONObject(i) ?: return@mapNotNull null
            val id = item.optString("id").takeIf { it.isNotEmpty() } ?: return@mapNotNull null
            ClusterTuneProfile(id, item.optString("name").ifEmpty { id })
        }
    }

    fun assignment(data: JSONObject, packageName: String): ClusterTuneAssignment? {
        val list = data.optJSONArray("assignments") ?: return null
        for (i in 0 until list.length()) {
            val item = list.optJSONObject(i) ?: continue
            if (item.optString("package") != packageName) continue
            val profile = item.optJSONObject("profile")?.let { p ->
                p.optString("id").takeIf { it.isNotEmpty() }?.let { ClusterTuneProfile(it, p.optString("name").ifEmpty { it }) }
            }
            val type = item.optString("type")
            return ClusterTuneAssignment(type, profile, restoreArgument(packageName, type, profile, item))
        }
        return null
    }

    /** The `app.set` argument that gives [packageName] this assignment again; null when it can't be written back. */
    private fun restoreArgument(packageName: String, type: String, profile: ClusterTuneProfile?, item: JSONObject): String? = when (type) {
        "profile" -> profile?.let { JSONObject().put("package", packageName).put("profile_id", it.id).toString() }
        "auto_tune" -> item.optJSONObject("auto_tune")?.optInt("target_fps", 0)?.takeIf { it > 0 }?.let { "$packageName autotune=$it" }
        // app.set takes no nulls: a setting left out keeps the saved tuning, as a null does in app.list
        "custom" -> item.optJSONObject("custom")?.let { custom -> JSONObject().put("package", packageName).put("custom", withoutNulls(custom)).toString() }
        else -> null
    }

    private fun withoutNulls(value: Any?): Any? = when (value) {
        is JSONObject -> JSONObject().also { out ->
            value.keys().forEach { key -> withoutNulls(value.opt(key))?.let { out.put(key, it) } }
        }
        is org.json.JSONArray -> org.json.JSONArray().also { out ->
            for (i in 0 until value.length()) withoutNulls(value.opt(i))?.let { out.put(it) }
        }
        JSONObject.NULL, null -> null
        else -> value
    }

    /** What to tell the player when a call failed; null when there is nothing to add to "Couldn't …". */
    fun advice(code: String): String? = when (code) {
        "access_pending" -> "Allow Yasmin in ClusterTune's notification, then try again."
        "access_denied" -> "Allow Yasmin in ClusterTune > Settings > App access."
        "unavailable" -> "Open ClusterTune and finish its setup."
        "profile_not_found" -> "That profile is gone from ClusterTune."
        else -> null
    }
}

/**
 * The ClusterTune profile the player gave each game in Lumen (Game options > Performance in ClusterTune), and the
 * assignments Lumen took over for a while: when a game starts, the app it runs in (its emulator, PC runner, or itself)
 * gets the game's profile, and when Lumen is back the app's own assignment is put back (user, 2026-12-14: different
 * profiles for games in the same emulator).
 */
interface ClusterTuneGames {
    fun profileOf(gameId: String): ClusterTuneProfile?
    fun setProfile(gameId: String, profile: ClusterTuneProfile?)

    /** The packages Lumen gave a game's profile, each with its [ClusterTuneAssignment.restore] or [CLEAR]. */
    fun taken(): Map<String, String>
    fun take(packageName: String, restore: String)
    fun giveBack(packageName: String)

    companion object {
        /** The app had no assignment: giving it back clears it. */
        const val CLEAR = "clear"
    }
}

class InMemoryClusterTuneGames : ClusterTuneGames {
    private val profiles = HashMap<String, ClusterTuneProfile>()
    private val takenOver = LinkedHashMap<String, String>()
    override fun profileOf(gameId: String) = profiles[gameId]
    override fun setProfile(gameId: String, profile: ClusterTuneProfile?) {
        if (profile == null) profiles.remove(gameId) else profiles[gameId] = profile
    }
    override fun taken(): Map<String, String> = LinkedHashMap(takenOver)
    override fun take(packageName: String, restore: String) {
        takenOver[packageName] = restore
    }
    override fun giveBack(packageName: String) {
        takenOver.remove(packageName)
    }
}

/** [ClusterTuneGames] kept in Lumen's own preferences (`clustertune.xml`), so it outlives Lumen's process. */
class SharedPrefsClusterTuneGames(context: Context) : ClusterTuneGames {
    private val prefs = context.getSharedPreferences("clustertune", Context.MODE_PRIVATE)

    override fun profileOf(gameId: String): ClusterTuneProfile? = runCatching {
        prefs.getString(GAME + gameId, null)?.let { JSONObject(it) }?.let { ClusterTuneProfile(it.getString("id"), it.optString("name")) }
    }.getOrNull()

    override fun setProfile(gameId: String, profile: ClusterTuneProfile?) {
        prefs.edit().apply {
            if (profile == null) remove(GAME + gameId) else putString(GAME + gameId, JSONObject().put("id", profile.id).put("name", profile.name).toString())
        }.apply()
    }

    override fun taken(): Map<String, String> =
        prefs.all.entries.filter { it.key.startsWith(TAKEN) }.associate { it.key.removePrefix(TAKEN) to it.value.toString() }

    override fun take(packageName: String, restore: String) {
        prefs.edit().putString(TAKEN + packageName, restore).apply()
    }

    override fun giveBack(packageName: String) {
        prefs.edit().remove(TAKEN + packageName).apply()
    }

    private companion object {
        const val GAME = "game:"
        const val TAKEN = "taken:"
    }
}
