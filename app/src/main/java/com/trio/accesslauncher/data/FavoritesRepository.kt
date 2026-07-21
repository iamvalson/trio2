package com.trio.accesslauncher.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoritesDataStore by preferencesDataStore(name = "favorites")

/**
 * Persists the favorite-app set across restarts, keyed by flattened ComponentName
 * ([AppInfo.id]) rather than package name, since an app can expose multiple
 * launchable activities.
 */
class FavoritesRepository(private val context: Context) {

    private val favoritesKey = stringSetPreferencesKey("favorite_component_ids")

    val favoriteIds: Flow<Set<String>> =
        context.favoritesDataStore.data.map { prefs -> prefs[favoritesKey] ?: emptySet() }

    suspend fun toggleFavorite(componentId: String) {
        context.favoritesDataStore.edit { prefs ->
            val current = prefs[favoritesKey] ?: emptySet()
            prefs[favoritesKey] = if (componentId in current) {
                current - componentId
            } else {
                current + componentId
            }
        }
    }
}
