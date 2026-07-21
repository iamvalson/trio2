package com.trio.accesslauncher.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.trio.accesslauncher.data.AppInfo
import com.trio.accesslauncher.data.AppRepository
import com.trio.accesslauncher.data.FavoritesRepository
import com.trio.accesslauncher.service.TtsSpeaker
import com.trio.accesslauncher.service.VoiceCommandRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val isLoading: Boolean = true,
    val favoriteApps: List<AppInfo> = emptyList(),
    val drawerApps: List<AppInfo> = emptyList(),
    val searchQuery: String = "",
    val isDrawerOpen: Boolean = false,
    val contextMenuTarget: AppInfo? = null,
    /** Set by speak-on-tap (Module A) after the first tap speaks a name; a matching second tap opens it. */
    val armedForSpeakId: String? = null
)

/**
 * Single ViewModel backing both the home screen and the app drawer: both read from the
 * same installed-app list, so splitting them would just duplicate the LauncherApps
 * query and the favorites merge logic.
 */
class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application)
    private val favoritesRepository = FavoritesRepository(application)
    private val ttsSpeaker = TtsSpeaker(application)
    private val voiceCommandRecognizer = VoiceCommandRecognizer(application)

    private val allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val searchQuery = MutableStateFlow("")
    private val isDrawerOpen = MutableStateFlow(false)
    private val contextMenuTarget = MutableStateFlow<AppInfo?>(null)
    private val armedForSpeakId = MutableStateFlow<String?>(null)

    private val baseState = combine(
        allApps, favoritesRepository.favoriteIds, searchQuery, isDrawerOpen, contextMenuTarget
    ) { apps, favoriteIds, query, drawerOpen, menuTarget ->
        LauncherUiState(
            isLoading = apps.isEmpty(),
            favoriteApps = apps.filter { it.id in favoriteIds },
            drawerApps = if (query.isBlank()) {
                apps
            } else {
                apps.filter { it.label.contains(query, ignoreCase = true) }
            },
            searchQuery = query,
            isDrawerOpen = drawerOpen,
            contextMenuTarget = menuTarget
        )
    }

    val uiState: StateFlow<LauncherUiState> = combine(baseState, armedForSpeakId) { base, armedId ->
        base.copy(armedForSpeakId = armedId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LauncherUiState())

    init {
        refreshApps()
        viewModelScope.launch {
            appRepository.packageChanges().collect { refreshApps() }
        }
    }

    override fun onCleared() {
        ttsSpeaker.shutdown()
        super.onCleared()
    }

    private fun refreshApps() {
        viewModelScope.launch {
            allApps.value = appRepository.loadAllApps()
        }
    }

    fun openDrawer() {
        isDrawerOpen.value = true
    }

    /** Called on Home-button re-entry (onNewIntent) and on drawer back-press: always land on favorites. */
    fun goHome() {
        isDrawerOpen.value = false
        contextMenuTarget.value = null
        armedForSpeakId.value = null
        searchQuery.value = ""
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    /**
     * When speak-on-tap is off, a tap opens the app immediately, same as always. When
     * it's on, the first tap on a tile speaks its name and "arms" it; only a second tap
     * on that same still-armed tile opens it, so users get a spoken confirmation before
     * anything launches — tapping a different tile re-arms to that one instead.
     */
    fun onAppTap(app: AppInfo, speakOnTapEnabled: Boolean) {
        if (!speakOnTapEnabled) {
            appRepository.launchApp(app.component)
            return
        }
        if (armedForSpeakId.value == app.id) {
            armedForSpeakId.value = null
            appRepository.launchApp(app.component)
        } else {
            armedForSpeakId.value = app.id
            ttsSpeaker.speak(app.label)
        }
    }

    /** Bypasses speak-on-tap arming — used by the long-press menu's explicit "Open" action. */
    fun openApp(app: AppInfo) {
        appRepository.launchApp(app.component)
    }

    fun onAppLongPress(app: AppInfo) {
        armedForSpeakId.value = null
        contextMenuTarget.value = app
    }

    fun dismissContextMenu() {
        contextMenuTarget.value = null
    }

    fun toggleFavorite(app: AppInfo) {
        viewModelScope.launch { favoritesRepository.toggleFavorite(app.id) }
    }

    fun appInfoIntent(app: AppInfo) = appRepository.appInfoIntent(app.packageName)

    fun uninstallIntent(app: AppInfo) = appRepository.uninstallIntent(app.packageName)

    /** Starts one voice-recognition pass; caller must already hold RECORD_AUDIO. */
    fun startVoiceCommand() {
        voiceCommandRecognizer.listenOnce(
            onResult = { spokenText -> handleVoiceCommand(spokenText) },
            onFailure = { ttsSpeaker.speak("Sorry, I didn't catch that.") }
        )
    }

    private fun handleVoiceCommand(spokenText: String) {
        val match = AppRepository.matchVoiceCommand(spokenText, allApps.value)
        if (match != null) {
            appRepository.launchApp(match.component)
        } else {
            ttsSpeaker.speak("No app found matching \"$spokenText\"")
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                LauncherViewModel(application)
            }
        }
    }
}
