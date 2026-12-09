package dev.alvr.katana.features.lists.data.mappers.responses

import dev.alvr.katana.core.common.empty
import dev.alvr.katana.core.common.zero
import dev.alvr.katana.core.remote.type.MediaFormat
import dev.alvr.katana.features.lists.data.fragment.MediaEntry as MediaEntryFragment
import dev.alvr.katana.features.lists.domain.models.ItemMediaId
import dev.alvr.katana.features.lists.domain.models.entries.CommonMediaEntry
import dev.alvr.katana.features.lists.domain.models.entries.MediaEntry
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.equals.shouldBeEqual
import kotlinx.datetime.LocalDateTime

internal class AnimeEntryMapperTest :
    FreeSpec(
        {
            "an entry with null values" {
                val entry =
                    MediaEntryFragment(
                        __typename = "MediaEntry",
                        id = Int.zero,
                        title = MediaEntryFragment.Title(__typename = "MediaEntryTitle", userPreferred = String.empty),
                        episodes = null,
                        chapters = null,
                        volumes = null,
                        format = null,
                        coverImage =
                            MediaEntryFragment.CoverImage(__typename = "MediaEntryCoverImage", large = String.empty),
                        nextAiringEpisode = null,
                    )
                entry.animeEntry().also { result ->
                    result shouldBeEqual
                        MediaEntry.Anime(
                            entry =
                                CommonMediaEntry(
                                    id = ItemMediaId(Int.zero),
                                    title = String.empty,
                                    coverImage = String.empty,
                                    format = CommonMediaEntry.Format.UNKNOWN,
                                ),
                            episodes = null,
                            nextEpisode = null,
                        )
                    result shouldBeEqual
                        MediaEntry.Anime(entry = entry.mediaEntry(), episodes = null, nextEpisode = null)
                }
            }

            "an entry with null values but data classes with null" {
                val entry =
                    MediaEntryFragment(
                        __typename = "MediaEntry",
                        id = Int.zero,
                        title = MediaEntryFragment.Title(__typename = "MediaEntryTitle", userPreferred = String.empty),
                        episodes = null,
                        chapters = null,
                        volumes = null,
                        format = null,
                        coverImage =
                            MediaEntryFragment.CoverImage(__typename = "MediaEntryCoverImage", large = String.empty),
                        nextAiringEpisode = null,
                    )

                entry.animeEntry().also { result ->
                    result shouldBeEqual
                        MediaEntry.Anime(
                            entry =
                                CommonMediaEntry(
                                    id = ItemMediaId(Int.zero),
                                    title = String.empty,
                                    coverImage = String.empty,
                                    format = CommonMediaEntry.Format.UNKNOWN,
                                ),
                            episodes = null,
                            nextEpisode = null,
                        )
                    result shouldBeEqual
                        MediaEntry.Anime(entry = entry.mediaEntry(), episodes = null, nextEpisode = null)
                }
            }

            "an entry with all properties" {
                val entry =
                    MediaEntryFragment(
                        __typename = "MediaEntry",
                        id = Int.zero,
                        title = MediaEntryFragment.Title(__typename = "MediaEntryTitle", userPreferred = "One Piece"),
                        episodes = 1000,
                        chapters = null,
                        volumes = null,
                        format = MediaFormat.ONA,
                        coverImage =
                            MediaEntryFragment.CoverImage(
                                __typename = "MediaEntryCoverImage",
                                large = "https://placehold.co/128x256",
                            ),
                        nextAiringEpisode =
                            MediaEntryFragment.NextAiringEpisode(
                                __typename = "MediaEntryNextAiringEpisode",
                                id = Int.zero,
                                mediaId = Int.zero,
                                airingAt = 1_241_517_600,
                                episode = 1001,
                            ),
                    )

                entry.animeEntry().also { result ->
                    result shouldBeEqual
                        MediaEntry.Anime(
                            entry =
                                CommonMediaEntry(
                                    id = ItemMediaId(Int.zero),
                                    title = "One Piece",
                                    coverImage = "https://placehold.co/128x256",
                                    format = CommonMediaEntry.Format.ONA,
                                ),
                            episodes = 1000,
                            nextEpisode =
                                MediaEntry.Anime.NextEpisode(
                                    1001,
                                    LocalDateTime(year = 2009, month = 5, day = 5, hour = 10, minute = 0, second = 0),
                                ),
                        )
                    result shouldBeEqual
                        MediaEntry.Anime(
                            entry = entry.mediaEntry(),
                            episodes = 1000,
                            nextEpisode =
                                MediaEntry.Anime.NextEpisode(
                                    1001,
                                    LocalDateTime(year = 2009, month = 5, day = 5, hour = 10, minute = 0, second = 0),
                                ),
                        )
                }
            }
        },
    )
