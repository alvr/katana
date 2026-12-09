package dev.alvr.katana.features.lists.domain.models.lists

import dev.alvr.katana.features.lists.domain.models.ItemEntryId
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

data class MediaList(
    val id: ItemEntryId,
    val score: Double,
    val progress: Int,
    val progressVolumes: Int?,
    val repeat: Int,
    val isPrivate: Boolean,
    val notes: String,
    val isHiddenFromStatusLists: Boolean,
    val startedAt: LocalDate?,
    val completedAt: LocalDate?,
    val updatedAt: LocalDateTime?,
)
