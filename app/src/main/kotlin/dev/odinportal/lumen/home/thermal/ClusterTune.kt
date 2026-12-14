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

/** What ClusterTune applies while a game is on screen: a profile, or values set in ClusterTune itself (custom, Auto Tune). */
data class ClusterTuneAssignment(val type: String, val profile: ClusterTuneProfile?) {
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
            return ClusterTuneAssignment(item.optString("type"), profile)
        }
        return null
    }

    /** What to tell the player when a call failed; null when there is nothing to add to "Couldn't …". */
    fun advice(code: String): String? = when (code) {
        "access_pending" -> "Allow Lumen in ClusterTune's notification, then try again."
        "access_denied" -> "Allow Lumen in ClusterTune > Settings > App access."
        "unavailable" -> "Open ClusterTune and finish its setup."
        "profile_not_found" -> "That profile is gone from ClusterTune."
        else -> null
    }
}
