package com.northfield.stullglaze.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "stull_glaze_prefs",
)

data class StudioPrefState(
    val dynamicColorEnabled: Boolean = false,
    val useFahrenheit: Boolean = false,
    val batchGrams: Double = 100.0,
    val debugProPreview: Boolean = false,
    val activeRecipeId: String = "leach_4321",
    val pinnedWidgetRecipeId: String = "leach_4321",
)

class StudioPreferences(
    private val context: Context,
) {
    private object Keys {
        val dynamicColor = booleanPreferencesKey("dynamic_color_enabled")
        val useFahrenheit = booleanPreferencesKey("use_fahrenheit")
        val batchGrams = doublePreferencesKey("batch_grams")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val activeRecipeId = stringPreferencesKey("active_recipe_id")
        val pinnedWidgetRecipeId = stringPreferencesKey("pinned_widget_recipe_id")
    }

    val prefsFlow: Flow<StudioPrefState> =
        context.studioDataStore.data.map { prefs ->
            StudioPrefState(
                dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
                useFahrenheit = prefs[Keys.useFahrenheit] ?: false,
                batchGrams = prefs[Keys.batchGrams] ?: 100.0,
                debugProPreview = prefs[Keys.debugProPreview] ?: false,
                activeRecipeId = prefs[Keys.activeRecipeId] ?: "leach_4321",
                pinnedWidgetRecipeId = prefs[Keys.pinnedWidgetRecipeId] ?: "leach_4321",
            )
        }

    suspend fun getSnapshot(): StudioPrefState =
        withContext(Dispatchers.IO) {
            prefsFlow.first()
        }

    suspend fun setDynamicColor(enabled: Boolean) =
        withContext(Dispatchers.IO) {
            context.studioDataStore.edit { it[Keys.dynamicColor] = enabled }
        }

    suspend fun setUseFahrenheit(enabled: Boolean) =
        withContext(Dispatchers.IO) {
            context.studioDataStore.edit { it[Keys.useFahrenheit] = enabled }
        }

    suspend fun setBatchGrams(grams: Double) =
        withContext(Dispatchers.IO) {
            context.studioDataStore.edit { it[Keys.batchGrams] = grams.coerceIn(10.0, 100_000.0) }
        }

    suspend fun setDebugProPreview(enabled: Boolean) =
        withContext(Dispatchers.IO) {
            context.studioDataStore.edit { it[Keys.debugProPreview] = enabled }
        }

    suspend fun setActiveRecipeId(id: String) =
        withContext(Dispatchers.IO) {
            context.studioDataStore.edit { it[Keys.activeRecipeId] = id }
        }

    suspend fun setPinnedWidgetRecipeId(id: String) =
        withContext(Dispatchers.IO) {
            context.studioDataStore.edit { it[Keys.pinnedWidgetRecipeId] = id }
        }
}
