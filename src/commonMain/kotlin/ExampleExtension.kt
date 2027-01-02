package dev.brahmkshatriya.echo.extension

import dev.brahmkshatriya.echo.Extension
import dev.brahmkshatriya.echo.dsl.extension
import dev.brahmkshatriya.echo.models.ChoiceOption
import dev.brahmkshatriya.echo.models.EchoError
import dev.brahmkshatriya.echo.models.FeedItem
import dev.brahmkshatriya.echo.models.QuickSearchItem
import dev.brahmkshatriya.echo.models.SectionLayout
import dev.brahmkshatriya.echo.models.Tab
import dev.brahmkshatriya.echo.models.album
import dev.brahmkshatriya.echo.models.artist
import dev.brahmkshatriya.echo.models.asException
import dev.brahmkshatriya.echo.models.playlist
import dev.brahmkshatriya.echo.models.toFeedPage
import dev.brahmkshatriya.echo.models.toSection
import dev.brahmkshatriya.echo.models.toStreamMedia
import dev.brahmkshatriya.echo.models.track

/**
 * The `@Extension` identifier must match the `extension("<id>")` entry in `build.gradle.kts`
 * (or omit the argument to match the Kotlin property name).
 */
@Extension("example")
val example = extension {
    val highQuality by settings.switch(
        key = "high_quality",
        title = "Prefer High Quality",
        default = true,
        summary = "Request the highest bitrate stream available.",
    )
    val region by settings.choice(
        key = "region",
        title = "Region",
        options = listOf(
            ChoiceOption("global", "Global"),
            ChoiceOption("us", "United States"),
        ),
        default = "global",
        summary = "Catalog storefront region.",
    )
    settings.action(
        key = "clear_cache",
        title = "Clear Cache",
        summary = "Remove cached extension data.",
    ) {
        storage.cache.delete("home.json")
        messages.show("Cache cleared")
    }

    onStart {
        log.info("Started ${info.name} v${info.version} (region=${region.value}, hq=${highQuality.value})")
    }

    home {
        feed {
            tabs("discover" to "Discover", "playlists" to "Playlists")
            page { tab, _ -> homeFeedItems(tab).toFeedPage() }
        }
    }

    search {
        suggestions {
            load { query ->
                val trimmed = query.trim()
                if (trimmed.isEmpty()) emptyList()
                else listOf(
                    QuickSearchItem.Query(trimmed),
                    QuickSearchItem.Media(SampleTrack),
                )
            }
            delete { }
        }
        feed { query ->
            tabs("all" to "All", "tracks" to "Tracks", "albums" to "Albums", "artists" to "Artists")
            page { tab, _ ->
                searchResult(query, tab).toFeedPage()
            }
        }
    }

    tracks {
        load { requested ->
            if (requested.id != SampleTrack.id) {
                throw EchoError.Custom("not_found", "Unknown track: ${requested.id}").asException()
            }
            SampleTrack
        }
        stream { track, streamable ->
            val bitrate = if (highQuality.value) 320 else 128
            "https://example.com/audio/${track.id}/${streamable.id}-$bitrate.mp3".toStreamMedia(
                mimeType = "audio/mpeg",
            )
        }
    }

    albums {
        load { requested ->
            if (requested.id != SampleAlbum.id) {
                throw EchoError.Custom("not_found", "Unknown album: ${requested.id}").asException()
            }
            SampleAlbum
        }
        tracks { _, _ -> listOf(SampleTrack).toFeedPage() }
    }

    artists {
        load { requested ->
            if (requested.id != SampleArtist.id) {
                throw EchoError.Custom("not_found", "Unknown artist: ${requested.id}").asException()
            }
            SampleArtist
        }
        feed { _ ->
            page { _, _ -> artistFeedItems().toFeedPage() }
        }
    }

    playlists {
        load { requested ->
            if (requested.id != SamplePlaylist.id) {
                throw EchoError
                    .Custom("not_found", "Unknown playlist: ${requested.id}")
                    .asException()
            }
            SamplePlaylist
        }
        tracks { _, _ -> listOf(SampleTrack).toFeedPage() }
    }
}

private fun homeFeedItems(tab: Tab?): List<FeedItem> = when (tab?.id) {
    "playlists" -> listOf(
        listOf(SamplePlaylist).toSection(
            id = "featured-playlists",
            title = "Featured Playlists",
        ),
    )

    else -> listOf(
        listOf(SampleTrack).toSection(
            id = "trending",
            title = "Trending",
            layout = SectionLayout.Vertical,
        ),
        listOf(SampleAlbum).toSection(
            id = "albums",
            title = "Albums",
        ),
    )
}

private fun artistFeedItems(): List<FeedItem> = listOf(
    listOf(SampleTrack).toSection(
        id = "top",
        title = "Top Tracks",
        layout = SectionLayout.Vertical,
        numbered = true,
    ),
    listOf(SampleAlbum).toSection(
        id = "albums",
        title = "Albums",
    ),
)

fun searchResult(query: String, tab: Tab?): List<FeedItem.Media> {
    val matchesTrack = query.isEmpty() || SampleTrack.title.contains(query, ignoreCase = true)
    val matchesAlbum = query.isEmpty() || SampleAlbum.title.contains(query, ignoreCase = true)
    val matchesArtist = query.isEmpty() || SampleArtist.name.contains(query, ignoreCase = true)
    return when (tab?.id) {
        "tracks" -> if (matchesTrack) listOf(FeedItem.Media(SampleTrack)) else emptyList()
        "albums" -> if (matchesAlbum) listOf(FeedItem.Media(SampleAlbum)) else emptyList()
        "artists" -> if (matchesArtist) listOf(FeedItem.Media(SampleArtist)) else emptyList()
        else -> buildList {
            if (matchesTrack) add(FeedItem.Media(SampleTrack))
            if (matchesAlbum) add(FeedItem.Media(SampleAlbum))
            if (matchesArtist) add(FeedItem.Media(SampleArtist))
        }
    }
}

private val SampleArtist = artist("artist-1", "Example Artist") {
    subtitle = "Template Creator"
    bio = "Replace these sample models with live API calls via `http`."
}

private val SampleAlbum = album("album-1", "Example Album") {
    artists = listOf(SampleArtist)
    trackCount = 1L
    durationMs = 180_000L
}

private val SampleTrack = track("track-1", "Example Song") {
    artists = listOf(SampleArtist)
    album = SampleAlbum
    durationMs = 180_000L
    streamable(id = "default", quality = 320, label = "MP3 320k", bitrate = 320)
}

private val SamplePlaylist = playlist("playlist-1", "Example Mix") {
    authors = listOf(SampleArtist)
    description = "Starter playlist served by the Echo Wasm extension template."
    trackCount = 1L
    durationMs = 180_000L
}