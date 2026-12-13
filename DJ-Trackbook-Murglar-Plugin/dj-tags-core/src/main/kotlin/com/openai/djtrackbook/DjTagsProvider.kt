package com.openai.djtrackbook

import com.badmanners.murglar.lib.core.model.tag.Tags
import com.badmanners.murglar.lib.core.model.track.BaseTrack
import com.badmanners.murglar.lib.core.provider.tags.TagsProvider
import com.badmanners.murglar.lib.core.provider.tags.TagsSearchResult
import com.badmanners.murglar.lib.core.utils.RateLimit

/**
 * Local metadata provider for DJ Trackbook.
 *
 * The provider deliberately returns metadata only for an exact artist/title match.
 * It does not estimate BPM or guess genres.
 */
class DjTagsProvider : TagsProvider {
    override val id: String = "dj-trackbook"
    override val name: String = "DJ Trackbook"
    override val rateLimits: List<RateLimit> = emptyList()

    private data class Entry(
        val artists: List<String>,
        val title: String,
        val genre: String?,
        val bpm: String?,
        val comment: String?
    )

    private val catalog: List<Entry> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        javaClass.getResourceAsStream("/dj-tags.tsv")
            ?.bufferedReader(Charsets.UTF_8)
            ?.useLines { lines ->
                lines.drop(1).mapNotNull { line ->
                    val columns = line.split('\t')
                    if (columns.size < 5) return@mapNotNull null
                    val artists = columns[0].split(';').map(String::trim).filter(String::isNotEmpty)
                    val title = columns[1].trim()
                    if (artists.isEmpty() || title.isEmpty()) return@mapNotNull null
                    Entry(
                        artists = artists,
                        title = title,
                        genre = columns[2].trim().ifEmpty { null },
                        bpm = columns[3].trim().ifEmpty { null },
                        comment = columns[4].trim().ifEmpty { null }
                    )
                }.toList()
            } ?: emptyList()
    }

    override suspend fun searchTags(track: BaseTrack): TagsSearchResult? {
        val matched = catalog.firstOrNull { entry ->
            normalize(entry.title) == normalize(track.title) &&
                entry.artists.any { catalogArtist ->
                    track.artistNames.any { trackArtist ->
                        normalize(catalogArtist) == normalize(trackArtist)
                    }
                }
        } ?: return null

        return TagsSearchResult(
            tag = track.tag,
            tags = Tags(
                title = track.title,
                artists = track.artistNames,
                comment = matched.comment,
                genre = matched.genre,
                bpm = matched.bpm,
                mediaId = track.mediaId
            )
        )
    }

    private fun normalize(value: String): String =
        value.trim().replace(Regex("\\s+"), " ").lowercase()
}
