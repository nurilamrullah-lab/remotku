package com.remotku.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.remotku.app.data.settings.SettingsStore
import com.remotku.app.data.update.UpdateChecker
import com.remotku.app.data.update.UpdateInfo
import com.remotku.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UpdateStatus {
    data object Idle : UpdateStatus
    data object Checking : UpdateStatus
    data object UpToDate : UpdateStatus
    data class Available(val info: UpdateInfo) : UpdateStatus
    data object Failed : UpdateStatus
}

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val versionName: String = "",
    val versionCode: Int = 0,
    val updateStatus: UpdateStatus = UpdateStatus.Idle,
    /** Drives the "Pembaruan tersedia" dialog; cleared by "Nanti saja" until the next launch. */
    val updatePrompt: UpdateInfo? = null,
)

sealed interface SettingsIntent {
    data class SetTheme(val mode: ThemeMode) : SettingsIntent
    data object CheckUpdate : SettingsIntent
    data object DismissUpdate : SettingsIntent
}

class SettingsViewModel(
    private val store: SettingsStore,
    private val checker: UpdateChecker,
    versionName: String,
    private val versionCode: Int,
) : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState(store.themeMode.value, versionName, versionCode))
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { store.themeMode.collect { mode -> _state.update { it.copy(themeMode = mode) } } }
        // Launch check: silent on failure or when already current.
        viewModelScope.launch {
            checker.check(versionCode).getOrNull()?.let { info ->
                _state.update { it.copy(updateStatus = UpdateStatus.Available(info), updatePrompt = info) }
            }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SetTheme -> store.setThemeMode(intent.mode)
            SettingsIntent.DismissUpdate -> _state.update { it.copy(updatePrompt = null) }
            SettingsIntent.CheckUpdate -> manualCheck()
        }
    }

    private fun manualCheck() {
        if (_state.value.updateStatus == UpdateStatus.Checking) return
        _state.update { it.copy(updateStatus = UpdateStatus.Checking) }
        viewModelScope.launch {
            val result = checker.check(versionCode)
            _state.update { s ->
                result.fold(
                    onSuccess = { info ->
                        if (info != null) s.copy(updateStatus = UpdateStatus.Available(info), updatePrompt = info) else s.copy(updateStatus = UpdateStatus.UpToDate)
                    },
                    onFailure = { s.copy(updateStatus = UpdateStatus.Failed) },
                )
            }
        }
    }
}
