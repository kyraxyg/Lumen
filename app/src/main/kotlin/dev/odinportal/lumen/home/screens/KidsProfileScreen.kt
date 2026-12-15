package dev.odinportal.lumen.home.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.rememberLazyListState
import dev.odinportal.lumen.home.ui.rememberSettingsRowSteps
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.odinportal.lumen.home.input.InputAction
import dev.odinportal.lumen.home.shell.BackStackEntry
import dev.odinportal.lumen.home.shell.Destination
import dev.odinportal.lumen.home.shell.Hint
import dev.odinportal.lumen.home.shell.HintSet
import dev.odinportal.lumen.home.shell.KidsSettings
import dev.odinportal.lumen.home.shell.PlayLimit
import dev.odinportal.lumen.home.shell.ShellController
import dev.odinportal.lumen.home.shell.rememberScreenFocus
import dev.odinportal.lumen.home.sound.UiSound
import dev.odinportal.lumen.home.ui.SettingsItem
import dev.odinportal.lumen.home.ui.SettingsScreenFrame
import dev.odinportal.lumen.home.ui.label

object KidsProfileKeys {
    const val KIDS = "kids:on"
    const val LIMIT = "kids:limit"
    const val CHANGE_PIN = "kids:pin"
    const val REMOVE_PIN = "kids:removePin"
    const val NO_GAMES = "kids:none"
    const val SWITCH = "kids:switch"
    fun game(id: String) = "kids:game:$id"
}

/** The games a kids' profile can be allowed, by title: a Steam game once (the copy All shows). */
internal fun kidsGameChoices(games: List<dev.odinportal.lumen.core.library.GameEntry>): List<dev.odinportal.lumen.core.library.GameEntry> =
    oneCopyPerGame(games.map { dev.odinportal.lumen.home.ui.GameView(it, null) }).map { it.entry }.sortedBy { it.title.lowercase() }

/**
 * A profile's settings (Who's playing? > Menu, the admin's: behind their PIN once there is one): its PIN, Kids' profile on
 * or off (turning it on the first time sets the admin's PIN), the daily play time, and games it may see besides those
 * approved for kids. The admin (the first profile) is never a kids' profile; their PIN goes only with no kids' profile left.
 */
@Composable
fun KidsProfileScreen(controller: ShellController, entry: BackStackEntry, profileId: String) {
    val manager = controller.profiles
    val profile = manager.book.profiles.firstOrNull { it.id == profileId }
    LaunchedEffect(profile == null) { if (profile == null) controller.navigator.back() }
    if (profile == null) return
    val allGames by controller.deps.library.games.collectAsStateWithLifecycle()
    // a Steam game once, as in All (allowing it allows both its copies)
    val games = remember(allGames) { kidsGameChoices(allGames) }
    val kids = profile.kids

    fun setKids(next: KidsSettings?) = manager.setKids(profileId, next)

    val admin = manager.book.isAdmin(profileId)
    val items = buildList {
        // their own PIN, asked when someone signs them in (the admin's is the one that guards the kids' profiles)
        val hasPin = controller.hasProfilePin(profile)
        add(SettingsItem.Action(KidsProfileKeys.CHANGE_PIN, if (hasPin) "Change PIN" else "Set PIN", onActivate = { controller.chooseProfilePin(profile) }))
        // the admin's PIN goes only once no profile needs it (turning kids' mode off everywhere first is the admin's choice)
        if (hasPin && (!admin || manager.book.profiles.none { it.kids != null })) {
            add(SettingsItem.Action(KidsProfileKeys.REMOVE_PIN, "Remove PIN", onActivate = { controller.removeProfilePin(profile) }))
        }
        // the admin stays an ordinary profile (one made a kids' profile before keeps the switch to turn it off)
        if (!admin || kids != null) {
            add(
                SettingsItem.Toggle(
                    key = KidsProfileKeys.KIDS,
                    label = "Kids' profile",
                    about = "Only games approved for kids, a daily play time, and the admin's PIN to leave.",
                    checked = kids != null,
                    onToggle = { on ->
                        when {
                            !on -> setKids(null)
                            controller.hasParentalPin -> setKids(KidsSettings())
                            else -> controller.chooseParentalPin { setKids(KidsSettings()) }
                        }
                    },
                ),
            )
        }
        if (kids != null) {
            add(
                SettingsItem.Choice(
                    key = KidsProfileKeys.LIMIT,
                    label = "Daily play time",
                    options = PlayLimit.entries.map { it.label },
                    selected = kids.limit.ordinal,
                    onSelect = { i -> setKids(kids.copy(limit = PlayLimit.entries[i])) },
                    slider = true,
                ),
            )
            add(SettingsItem.Header("Also allowed"))
            if (games.isEmpty()) add(SettingsItem.Action(KidsProfileKeys.NO_GAMES, "No games yet", onActivate = null))
            // the games approved for kids are theirs already
            games.filterNot { manager.book.approvesForKids(it.id) }.forEach { game ->
                add(
                    SettingsItem.Toggle(
                        key = KidsProfileKeys.game(game.id),
                        label = game.title,
                        about = game.source.label(),
                        checked = kids.allows(game.id),
                        onToggle = { on -> setKids(kids.allowing(game.id, on)) },
                    ),
                )
            }
        }
    }
    SettingsListScreen(controller, entry, title = profile.name, items = items)
}

/** Settings in a kids' profile: only the way out (Who's playing?, where signing someone else in needs the PIN). */
@Composable
fun KidsLockedSettings(controller: ShellController, entry: BackStackEntry) {
    val items = listOf(
        SettingsItem.Action(KidsProfileKeys.SWITCH, "Switch profile", onActivate = { controller.navigate(Destination.Who()) }),
    )
    SettingsListScreen(controller, entry, title = "Settings", items = items)
}

/** A plain list of settings rows: Up / Down move, A acts, Left / Right step a slider. */
@Composable
private fun SettingsListScreen(controller: ShellController, entry: BackStackEntry, title: String, items: List<SettingsItem>) {
    val focus = rememberScreenFocus(entry)
    var lastFocusedIndex by remember { mutableIntStateOf(0) }
    val keys = items.filter { it !is SettingsItem.Header }.map { it.key }

    LaunchedEffect(focus.focusedKey) {
        val index = keys.indexOf(focus.focusedKey)
        if (index >= 0) lastFocusedIndex = index
    }
    InitialFocus(focus, keys.size) {
        listOfNotNull(keys.getOrNull(lastFocusedIndex), keys.getOrNull(lastFocusedIndex - 1)) + keys.take(1)
    }

    val listState = rememberLazyListState()
    val rowSteps = rememberSettingsRowSteps(items, focus, listState)
    ScreenInput(controller, entry) { action, _ ->
        when (action) {
            InputAction.UP, InputAction.DOWN -> rowSteps.move(action, keys.take(1))
            InputAction.CONFIRM -> focus.activateFocused()
            InputAction.LEFT, InputAction.RIGHT -> {
                val slider = items.firstOrNull { it.key == focus.focusedKey } as? SettingsItem.Choice
                slider?.stepped(if (action == InputAction.RIGHT) 1 else -1)?.let { next ->
                    slider.onSelect(next)
                    controller.sounds.play(UiSound.MOVE)
                }
                true
            }
            else -> false
        }
    }
    ScreenHints(controller, entry, HintSet(left = listOf(Hint(InputAction.BACK, "Back")), right = listOf(Hint(InputAction.CONFIRM, "Select"))))

    SettingsScreenFrame(title = title, items = items, focus = focus, listState = listState)
}
