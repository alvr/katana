package dev.alvr.katana.features.account.ui.viewmodel

import androidx.compose.runtime.Immutable
import dev.alvr.katana.core.ui.viewmodel.UiState
import dev.alvr.katana.features.account.ui.entities.UserInfoUi

@Immutable
internal data class AccountState(
    val isError: Boolean = false,
    val isLoading: Boolean = true,
    val userInfo: UserInfoUi? = null,
) : UiState
