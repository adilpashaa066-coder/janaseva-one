package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.janasevaDataStore by preferencesDataStore(name = "janaseva_prefs")

class LocalPrefsStore(private val context: Context) {
    private object Keys {
        val SELECTED_CATEGORY = stringPreferencesKey("selected_category")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
    }

    val selectedCategory: Flow<String> = context.janasevaDataStore.data.map { prefs ->
        prefs[Keys.SELECTED_CATEGORY] ?: ""
    }

    val preferredLanguage: Flow<AppLanguage> = context.janasevaDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.PREFERRED_LANGUAGE])
    }

    suspend fun saveSelectedCategory(categoryKey: String) {
        context.janasevaDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CATEGORY] = categoryKey
        }
    }

    suspend fun savePreferredLanguage(language: AppLanguage) {
        context.janasevaDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LANGUAGE] = language.code
        }
    }

    suspend fun clearCategory() {
        context.janasevaDataStore.edit { prefs ->
            prefs[Keys.SELECTED_CATEGORY] = ""
        }
    }
}
