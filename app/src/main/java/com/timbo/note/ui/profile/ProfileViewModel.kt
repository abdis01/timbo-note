package com.timbo.note.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.timbo.note.domain.LocalUser
import com.timbo.note.domain.util.LocalProfile
import com.timbo.note.domain.util.LocalProfileRepository
import com.timbo.note.domain.util.SettingsRepository
import com.timbo.note.domain.util.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepository: LocalProfileRepository,
    private val settingsRepository: SettingsRepository,
    private val database: com.timbo.note.data.local.TimboDatabase
) : ViewModel() {

    private val _profile = MutableStateFlow<LocalProfile?>(null)
    val profile: StateFlow<LocalProfile?> = _profile.asStateFlow()

    init {
        viewModelScope.launch {
            _profile.value = profileRepository.getOrCreate()
        }
    }

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val shakeEnabled: StateFlow<Boolean> = settingsRepository.shakeToCaptureEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val notificationsEnabled: StateFlow<Boolean> = settingsRepository.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val defaultFont: StateFlow<String> = settingsRepository.defaultFont
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Inter")

    fun updateName(name: String) {
        viewModelScope.launch {
            profileRepository.updateName(name)
            _profile.value = profileRepository.getOrCreate()
        }
    }

    fun updateAvatar(avatar: String?) {
        viewModelScope.launch {
            profileRepository.updateAvatar(avatar)
            _profile.value = profileRepository.getOrCreate()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setShakeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShakeEnabled(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setNotificationsEnabled(enabled) }
    }

    fun setDefaultFont(font: String) {
        viewModelScope.launch { settingsRepository.setDefaultFont(font) }
    }

    suspend fun clearAllData() {
        database.clearAllTables()
        profileRepository.updateName(LocalUser.DEFAULT_NAME)
        profileRepository.updateAvatar(null)
        _profile.value = profileRepository.getOrCreate()
    }

    class Factory(
        private val profileRepository: LocalProfileRepository,
        private val settingsRepository: SettingsRepository,
        private val database: com.timbo.note.data.local.TimboDatabase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(profileRepository, settingsRepository, database) as T
        }
    }
}
