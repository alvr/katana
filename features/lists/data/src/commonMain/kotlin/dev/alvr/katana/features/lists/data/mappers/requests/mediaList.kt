package dev.alvr.katana.features.lists.data.mappers.requests

import dev.alvr.katana.core.remote.optional
import dev.alvr.katana.features.lists.data.MediaListEntriesMutation
import dev.alvr.katana.features.lists.domain.models.lists.MediaList

internal fun MediaList.toMutation() =
    MediaListEntriesMutation(
        id = id.value,
        score = score.optional,
        progress = progress.optional,
        progressVolumes = progressVolumes.optional,
        repeat = repeat.optional,
        private = isPrivate.optional,
        notes = notes.optional,
        hiddenFromStatusLists = isHiddenFromStatusLists.optional,
        startedAt = startedAt?.toFuzzyDate().optional,
        completedAt = completedAt?.toFuzzyDate().optional,
    )
