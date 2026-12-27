package com.northfield.board2code.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.board2code.domain.MermaidTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.boardPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "board2code_settings",
)

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class WorkspacePreferences(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val activeBoardId: String = "sample_auth_gateway",
    val debugProPreview: Boolean = false,
    val defaultMermaidTheme: MermaidTheme = MermaidTheme.BLUEPRINT,
    val autoCloudSync: Boolean = false,
)

class PreferencesStore(
    private val context: Context,
) {
    private object Keys {
        val THEME_PREF = stringPreferencesKey("theme_preference")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val ACTIVE_BOARD_ID = stringPreferencesKey("active_board_id")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val MERMAID_THEME = stringPreferencesKey("mermaid_theme")
        val AUTO_CLOUD_SYNC = booleanPreferencesKey("auto_cloud_sync")
    }

    val preferencesFlow: Flow<WorkspacePreferences> =
        context.boardPrefsDataStore.data.map { prefs ->
            WorkspacePreferences(
                themePreference =
                    prefs[Keys.THEME_PREF]?.let {
                        runCatching { ThemePreference.valueOf(it) }.getOrNull()
                    } ?: ThemePreference.SYSTEM,
                dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
                activeBoardId = prefs[Keys.ACTIVE_BOARD_ID] ?: "sample_auth_gateway",
                debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
                defaultMermaidTheme =
                    prefs[Keys.MERMAID_THEME]?.let {
                        runCatching { MermaidTheme.valueOf(it) }.getOrNull()
                    } ?: MermaidTheme.BLUEPRINT,
                autoCloudSync = prefs[Keys.AUTO_CLOUD_SYNC] ?: false,
            )
        }

    suspend fun readSnapshot(): WorkspacePreferences =
        withContext(Dispatchers.IO) {
            preferencesFlow.first()
        }

    suspend fun setThemePreference(theme: ThemePreference) {
        withContext(Dispatchers.IO) {
            context.boardPrefsDataStore.edit { it[Keys.THEME_PREF] = theme.name }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.boardPrefsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setActiveBoardId(boardId: String) {
        withContext(Dispatchers.IO) {
            context.boardPrefsDataStore.edit { it[Keys.ACTIVE_BOARD_ID] = boardId }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.boardPrefsDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setDefaultMermaidTheme(theme: MermaidTheme) {
        withContext(Dispatchers.IO) {
            context.boardPrefsDataStore.edit { it[Keys.MERMAID_THEME] = theme.name }
        }
    }

    suspend fun setAutoCloudSync(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.boardPrefsDataStore.edit { it[Keys.AUTO_CLOUD_SYNC] = enabled }
        }
    }
}
