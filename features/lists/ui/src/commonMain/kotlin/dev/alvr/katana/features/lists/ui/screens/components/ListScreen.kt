package dev.alvr.katana.features.lists.ui.screens.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import dev.alvr.katana.core.common.zero
import dev.alvr.katana.core.ui.components.KatanaEmptyState
import dev.alvr.katana.core.ui.components.KatanaErrorState
import dev.alvr.katana.core.ui.components.home.KatanaHomeScaffold
import dev.alvr.katana.core.ui.components.home.rememberKatanaHomeScaffoldState
import dev.alvr.katana.core.ui.resources.value
import dev.alvr.katana.core.ui.viewmodel.CollectEffect
import dev.alvr.katana.core.ui.viewmodel.collectUiStateWithLifecycle
import dev.alvr.katana.features.lists.domain.models.ItemEntryId
import dev.alvr.katana.features.lists.ui.resources.Res
import dev.alvr.katana.features.lists.ui.resources.error_message
import dev.alvr.katana.features.lists.ui.screens.ChangeListButton
import dev.alvr.katana.features.lists.ui.screens.ChangeListSheet
import dev.alvr.katana.features.lists.ui.viewmodel.ListsEffect
import dev.alvr.katana.features.lists.ui.viewmodel.ListsIntent
import dev.alvr.katana.features.lists.ui.viewmodel.ListsViewModel

@Composable
internal fun ListScreen(
    viewModel: ListsViewModel,
    title: String,
    searchPlaceholder: String,
    emptyState: String,
    onEditEntry: (ItemEntryId) -> Unit,
    onEntryDetails: (ItemEntryId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val katanaScaffoldState = rememberKatanaHomeScaffoldState()
    val lazyGridState = rememberLazyGridState()
    val haptics = LocalHapticFeedback.current

    val state by viewModel.collectUiStateWithLifecycle()
    val onIntent by rememberUpdatedState(viewModel::intent)
    viewModel.CollectEffect { effect ->
        when (effect) {
            ListsEffect.AddPlusOneFailure -> TODO()
            ListsEffect.AddPlusOneSuccess -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            ListsEffect.LoadingListsFailure -> TODO()
        }
    }

    var isListSelectorVisible by rememberSaveable { mutableStateOf(false) }

    ChangeListSheet(
        visible = isListSelectorVisible,
        lists = state.lists,
        selectedList = state.selectedList,
        onDismissRequest = { isListSelectorVisible = false },
        onClick = { name ->
            isListSelectorVisible = false
            onIntent(ListsIntent.SelectList(name))
            lazyGridState.requestScrollToItem(Int.zero)
            katanaScaffoldState.resetToolbar()
        },
    )

    val areButtonsVisible = !state.isError

    KatanaHomeScaffold(
        katanaScaffoldState = katanaScaffoldState,
        title = title,
        subtitle = state.selectedList,
        searchPlaceholder = searchPlaceholder,
        onSearch = { search -> onIntent(ListsIntent.Search(search)) },
        fab = {
            ChangeListButton(visible = areButtonsVisible && state.lists.isNotEmpty()) { isListSelectorVisible = true }
        },
    ) { paddingValues ->
        when {
            state.isError ->
                KatanaErrorState(
                    modifier = modifier.padding(paddingValues),
                    text = Res.string.error_message.value,
                    onRetry = {
                        onIntent(ListsIntent.Refresh)
                        katanaScaffoldState.resetToolbar()
                    },
                    loading = state.isLoading,
                )
            state.isListEmpty && !state.isLoading ->
                KatanaEmptyState(modifier = modifier.padding(paddingValues), text = emptyState)
            else ->
                MediaList(
                    lazyGridState = lazyGridState,
                    modifier = modifier.padding(paddingValues),
                    items = state.items,
                    loading = state.isLoading,
                    onRefresh = { onIntent(ListsIntent.Refresh) },
                    onAddPlusOne = { entryId -> onIntent(ListsIntent.AddPlusOne(entryId)) },
                    onEditEntry = onEditEntry,
                    onEntryDetails = onEntryDetails,
                )
        }
    }
}
