package dev.odinportal.lumen.home.media

import android.app.Application
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt

/** A trailer keeps the whole video frame inside its card, including a console game's 4:3 preview. */
@OptIn(UnstableApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, qualifiers = "w832dp-h468dp-land-xhdpi")
class TrailerSurfaceTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun fourByThreeVideoFitsInsideAWidescreenCard() = checkSurface(VideoSize(640, 480), 240, 180)

    @Test
    fun widescreenVideoStillFillsAWidescreenCard() = checkSurface(VideoSize(1280, 720), 320, 180)

    @Test
    fun portraitVideoFitsWithoutLosingItsTopOrBottom() = checkSurface(VideoSize(480, 640), 135, 180)

    @Test
    fun youtubeEmbedFitsInsideAFourByThreeSlotAndResizesWithIt() {
        lateinit var player: YouTubeTrailerPlayer
        compose.runOnUiThread { player = YouTubeTrailerPlayer(compose.activity) }
        var width by androidx.compose.runtime.mutableStateOf(240)
        try {
            compose.setContent {
                Box(Modifier.size(width.dp, 180.dp)) { player.Surface(Modifier.fillMaxSize()) }
            }
            compose.waitForIdle()
            compose.onNodeWithTag(YOUTUBE_SURFACE_TAG).assertWidthIsEqualTo(240.dp).assertHeightIsEqualTo(180.dp)
            compose.runOnUiThread { width = 320 }
            compose.waitForIdle()
            compose.onNodeWithTag(YOUTUBE_SURFACE_TAG).assertWidthIsEqualTo(320.dp).assertHeightIsEqualTo(180.dp)
        } finally {
            compose.runOnUiThread { player.release() }
        }
    }

    private fun checkSurface(size: VideoSize, widthDp: Int, heightDp: Int) {
        val cache = TrailerCache(compose.activity, 0L)
        lateinit var player: ExoTrailerPlayer
        compose.runOnUiThread {
            player = ExoTrailerPlayer(compose.activity, cache) { real ->
                object : ExoPlayer by real {
                    override fun getVideoSize() = size
                }
            }
        }
        try {
            compose.setContent {
                Box(Modifier.size(320.dp, 180.dp)) { player.Surface(Modifier.fillMaxSize()) }
            }
            compose.waitForIdle()
            compose.runOnUiThread {
                val view = descendants(compose.activity.window.decorView).filterIsInstance<TextureView>().single()
                val density = compose.activity.resources.displayMetrics.density
                assertEquals((widthDp * density).roundToInt(), view.width)
                assertEquals((heightDp * density).roundToInt(), view.height)
            }
        } finally {
            compose.runOnUiThread {
                player.release()
                cache.cache.release()
            }
        }
    }

    private fun descendants(view: View): List<View> = listOf(view) +
        if (view is ViewGroup) (0 until view.childCount).flatMap { descendants(view.getChildAt(it)) } else emptyList()
}
