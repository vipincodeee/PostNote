package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.postNotePrefs by preferencesDataStore(name = "postnote_preferences")

class ThemePreferences(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val activeWorkspaceKey = stringPreferencesKey("active_workspace_id")

    val themeModeFlow: Flow<String> = context.postNotePrefs.data.map { prefs ->
        prefs[themeModeKey] ?: "system"
    }

    val activeWorkspaceIdFlow: Flow<String?> = context.postNotePrefs.data.map { prefs ->
        prefs[activeWorkspaceKey]
    }

    suspend fun setThemeMode(mode: String) {
        context.postNotePrefs.edit { prefs ->
            prefs[themeModeKey] = mode
        }
    }

    suspend fun setActiveWorkspaceId(workspaceId: String) {
        context.postNotePrefs.edit { prefs ->
            prefs[activeWorkspaceKey] = workspaceId
        }
    }
}
