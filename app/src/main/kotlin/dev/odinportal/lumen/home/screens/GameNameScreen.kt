package dev.odinportal.lumen.home.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import dev.odinportal.lumen.home.input.InputAction
import dev.odinportal.lumen.home.shell.BackStackEntry
import dev.odinportal.lumen.home.shell.Destination
import dev.odinportal.lumen.home.shell.Hint
import dev.odinportal.lumen.home.shell.HintSet
import dev.odinportal.lumen.home.shell.ShellController
import dev.odinportal.lumen.home.theme.Lumen
import dev.odinportal.lumen.home.theme.su
import dev.odinportal.lumen.home.ui.LText
import dev.odinportal.lumen.home.ui.TextEntryField
import dev.odinportal.lumen.home.ui.rememberTextEntry

/**
 * A game's own name, typed on the system keyboard as a collection's is: the keyboard comes up with the screen, its Done
 * key or Start saves, A brings the keyboard back, B hides it and then leaves without saving. Saved empty, the game takes
 * the name its source found again.
 */
@Composable
fun GameNameScreen(controller: ShellController, entry: BackStackEntry, gameId: String) {
    val game = controller.deps.library.game(gameId)
    var name by rememberSaveable { mutableStateOf(game?.title.orEmpty()) }
    val field = rememberTextEntry(controller.onKeyboardToggled)

    LaunchedEffect(field) {
        withFrameNanos { }
        field.open()
    }

    fun save() {
        field.hideKeyboard()
        if (game != null && name.trim() != game.title) controller.renameGame(game, name)
        controller.back()
    }

    ScreenInput(controller, entry) { action, _ ->
        when (action) {
            InputAction.MENU -> save()
            InputAction.CONFIRM -> field.open()
            InputAction.BACK -> {
                if (field.putKeyboardAway()) return@ScreenInput true
                return@ScreenInput false
            }
            else -> Unit
        }
        true
    }
    ScreenHints(
        controller,
        entry,
        if (field.keyboardUp) {
            HintSet(left = listOf(Hint(InputAction.BACK, "Hide keyboard")), right = listOf(Hint(InputAction.MENU, "Save")))
        } else {
            HintSet(left = listOf(Hint(InputAction.BACK, "Back")), right = listOf(Hint(InputAction.MENU, "Save"), Hint(InputAction.CONFIRM, "Keyboard")))
        },
    )

    val type = Lumen.typography
    val scale = Lumen.scale
    val k = minOf(1f, (scale.viewHeightSu - 104f) / (1080f - 140f))
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.align(Alignment.TopCenter).padding(top = (60f * k).su), horizontalAlignment = Alignment.CenterHorizontally) {
            LText("Rename", type.screenTitle.copy(fontSize = scale.sp(40f * k)), Modifier.padding(bottom = (20f * k).su))
            TextEntryField(
                value = name,
                onValueChange = { typed ->
                    name = typed.take(MAX_GAME_NAME)
                    // typing on the system keyboard reaches Lumen only here: it counts as input
                    controller.deps.idle.onInput()
                },
                entry = field,
                k = k,
                placeholder = "Leave empty for the original name",
                keyboardOptions = GAME_NAME_KEYBOARD,
                keyboardActions = KeyboardActions(onDone = { save() }),
                searchIcon = false,
                tag = GAME_NAME_FIELD,
            )
        }
    }
}

internal const val GAME_NAME_FIELD = "game:name"

private const val MAX_GAME_NAME = 80

private val GAME_NAME_KEYBOARD = KeyboardOptions(
    capitalization = KeyboardCapitalization.Words,
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Text,
    imeAction = ImeAction.Done,
)

/**
 * Another name to find a game's pictures by (the art picker's Search), typed as a game's own name is: the keyboard comes up
 * with the screen, its Done key or Start searches, B hides it and then leaves. The picker opens again with what it found.
 */
@Composable
fun ArtSearchScreen(controller: ShellController, entry: BackStackEntry, search: Destination.ArtSearch) {
    val game = controller.deps.library.game(search.gameId)
    var name by rememberSaveable { mutableStateOf(search.query ?: game?.title.orEmpty()) }
    val field = rememberTextEntry(controller.onKeyboardToggled)

    LaunchedEffect(field) {
        withFrameNanos { }
        field.open()
    }

    fun find() {
        field.hideKeyboard()
        val query = name.trim()
        if (query.isEmpty()) return
        // back past this screen and the picker it came from: B from the new picker goes to Artwork again
        controller.back()
        controller.back()
        controller.navigate(Destination.ArtworkPicker(search.gameId, search.kind, search.source, query))
    }

    ScreenInput(controller, entry) { action, _ ->
        when (action) {
            InputAction.MENU -> find()
            InputAction.CONFIRM -> field.open()
            InputAction.BACK -> {
                if (field.putKeyboardAway()) return@ScreenInput true
                return@ScreenInput false
            }
            else -> Unit
        }
        true
    }
    ScreenHints(
        controller,
        entry,
        if (field.keyboardUp) {
            HintSet(left = listOf(Hint(InputAction.BACK, "Hide keyboard")), right = listOf(Hint(InputAction.MENU, "Search")))
        } else {
            HintSet(left = listOf(Hint(InputAction.BACK, "Back")), right = listOf(Hint(InputAction.MENU, "Search"), Hint(InputAction.CONFIRM, "Keyboard")))
        },
    )

    val type = Lumen.typography
    val scale = Lumen.scale
    val k = minOf(1f, (scale.viewHeightSu - 104f) / (1080f - 140f))
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.align(Alignment.TopCenter).padding(top = (60f * k).su), horizontalAlignment = Alignment.CenterHorizontally) {
            LText("Search ${search.source.label}", type.screenTitle.copy(fontSize = scale.sp(40f * k)), Modifier.padding(bottom = (20f * k).su))
            TextEntryField(
                value = name,
                onValueChange = { typed ->
                    name = typed.take(MAX_GAME_NAME)
                    controller.deps.idle.onInput()
                },
                entry = field,
                k = k,
                placeholder = "The game's name",
                keyboardOptions = GAME_NAME_KEYBOARD.copy(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { find() }, onDone = { find() }),
                searchIcon = true,
                tag = ART_SEARCH_FIELD,
            )
        }
    }
}

internal const val ART_SEARCH_FIELD = "art:search"
