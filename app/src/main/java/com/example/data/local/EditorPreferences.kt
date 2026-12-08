package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.editorDataStore: DataStore<Preferences> by preferencesDataStore(name = "nevta_editor_prefs")

class EditorPreferences(private val context: Context) {

    private object Keys {
        val EDITOR_NAME = stringPreferencesKey("editor_name")
        val FAMILY_TITLE = stringPreferencesKey("family_title")
        val APPS_SCRIPT_URL = stringPreferencesKey("apps_script_url")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val editorNameFlow: Flow<String?> = context.editorDataStore.data.map { prefs ->
        val stored = prefs[Keys.EDITOR_NAME]?.trim()
        if (stored.isNullOrEmpty()) null else stored
    }

    val familyTitleFlow: Flow<String> = context.editorDataStore.data.map { prefs ->
        prefs[Keys.FAMILY_TITLE]?.trim().orEmpty()
    }

    val appsScriptUrlFlow: Flow<String> = context.editorDataStore.data.map { prefs ->
        prefs[Keys.APPS_SCRIPT_URL]?.trim().orEmpty()
    }

    val adminPinFlow: Flow<String> = context.editorDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_PIN]?.trim().orEmpty()
    }

    val languageFlow: Flow<AppLanguage> = context.editorDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
    }

    suspend fun saveEditorName(name: String) {
        val cleaned = name.trim()
        if (cleaned.isNotEmpty()) {
            context.editorDataStore.edit { prefs ->
                prefs[Keys.EDITOR_NAME] = cleaned
            }
        }
    }

    suspend fun saveFamilyTitle(title: String) {
        val cleaned = title.trim()
        context.editorDataStore.edit { prefs ->
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.FAMILY_TITLE)
            } else {
                prefs[Keys.FAMILY_TITLE] = cleaned
            }
        }
    }

    suspend fun saveAppsScriptUrl(url: String) {
        val cleaned = url.trim()
        context.editorDataStore.edit { prefs ->
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.APPS_SCRIPT_URL)
            } else {
                prefs[Keys.APPS_SCRIPT_URL] = cleaned
            }
        }
    }

    suspend fun clearAppsScriptUrl() {
        context.editorDataStore.edit { prefs ->
            prefs.remove(Keys.APPS_SCRIPT_URL)
        }
    }

    suspend fun saveAdminPin(pin: String) {
        val cleaned = pin.filter { it.isDigit() }
        if (cleaned.length == 4) {
            context.editorDataStore.edit { prefs ->
                prefs[Keys.ADMIN_PIN] = cleaned
            }
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.editorDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }
}
