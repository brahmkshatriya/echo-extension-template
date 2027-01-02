package dev.brahmkshatriya.echo.extension

import dev.brahmkshatriya.echo.models.Capability
import dev.brahmkshatriya.echo.models.FeedItem
import dev.brahmkshatriya.echo.models.StreamMedia
import dev.brahmkshatriya.echo.models.Tab
import dev.brahmkshatriya.echo.models.mediaItems
import dev.brahmkshatriya.echo.models.track
import dev.brahmkshatriya.echo.testing.EchoTestConfig
import dev.brahmkshatriya.echo.testing.test
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class ExampleExtensionTest {
    private fun EchoTestConfig.configureExample() {
        id = "example"
        packageId = "dev.brahmkshatriya.echo.extension.example"
        name = "Example"
        version = "1.0.0"
        permissions {}
    }

    @Test
    fun homeSearchTrackAndStreamWork() = runTest(timeout = 30.seconds) {
        example.test(start = true, configure = { configureExample() }) {
            assertTrue(Capability.HomeFeed in extension.capabilities)
            assertTrue(Capability.SearchFeed in extension.capabilities)
            assertTrue(Capability.TrackStream in extension.capabilities)

            val tabs = extension.homeTabs()
            assertEquals(listOf("discover", "playlists"), tabs.map { it.id })

            val homePage = extension.homePage(tab = Tab("discover", "Discover"))
            val firstSection = assertIs<FeedItem.Section>(homePage.items.first())
            assertEquals("track-1", firstSection.mediaItems().single().id)

            val searchPage = extension.searchResults("Example", tab = Tab("tracks", "Tracks"))
            assertEquals(1, searchPage.items.size)

            val loaded = extension.loadTrack(track("track-1", "Example Song"))
            val stream = extension.resolveStream(loaded, loaded.streamables.single())
            val httpStream = assertIs<StreamMedia.Http>(stream)
            assertTrue(httpStream.url.endsWith("-320.mp3"))
        }
    }

    @Test
    fun clearCacheActionShowsMessage() = runTest(timeout = 30.seconds) {
        example.test(start = true, configure = { configureExample() }) {
            extension.invokeSettingAction("clear_cache")
            assertTrue(messages.any { it.text == "Cache cleared" })
        }
    }
}
