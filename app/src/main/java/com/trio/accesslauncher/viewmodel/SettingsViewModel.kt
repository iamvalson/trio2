package com.trio.accesslauncher.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.trio.accesslauncher.data.AccessibilityProfile
import com.trio.accesslauncher.data.OnboardingCategory
import com.trio.accesslauncher.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Backs both the onboarding wizard and the central settings screen, since they read
 * and write the same [AccessibilityProfile]. [onboardingCompleted] starts at null
 * (not yet loaded from disk) so [com.trio.accesslauncher.ui.AppRoot] can wait rather
 * than flashing the onboarding screen before the persisted value arrives.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    val profile: StateFlow<AccessibilityProfile> = settingsRepository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccessibilityProfile())

    val onboardingCompleted: StateFlow<Boolean?> = settingsRepository.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun updateProfile(transform: (AccessibilityProfile) -> AccessibilityProfile) {
        viewModelScope.launch { settingsRepository.updateProfile(transform) }
    }

    fun completeOnboarding(selections: Set<OnboardingCategory>) {
        viewModelScope.launch { settingsRepository.completeOnboarding(selections) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                SettingsViewModel(application)
            }
        }
    }
}
