package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ExperienceId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_launcher_prefs")

data class NovaSettingsState(
    val activeExperienceId: String = ExperienceId.NOTHING_OS.name,
    val onboardingCompleted: Boolean = false,
    val highRefreshRateHint: Boolean = true,
    val reduceMotionBlur: Boolean = false,
    val keepIconCacheWarm: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true
)

class NovaPreferences(private val context: Context) {

    private object Keys {
        val ACTIVE_EXPERIENCE = stringPreferencesKey("active_experience_id")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        val HIGH_REFRESH_HINT = booleanPreferencesKey("high_refresh_hint")
        val REDUCE_MOTION_BLUR = booleanPreferencesKey("reduce_motion_blur")
        val KEEP_ICON_CACHE = booleanPreferencesKey("keep_icon_cache_warm")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
    }

    val settingsFlow: Flow<NovaSettingsState> = context.novaDataStore.data.map { prefs ->
        NovaSettingsState(
            activeExperienceId = prefs[Keys.ACTIVE_EXPERIENCE] ?: ExperienceId.NOTHING_OS.name,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            highRefreshRateHint = prefs[Keys.HIGH_REFRESH_HINT] ?: true,
            reduceMotionBlur = prefs[Keys.REDUCE_MOTION_BLUR] ?: false,
            keepIconCacheWarm = prefs[Keys.KEEP_ICON_CACHE] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true
        )
    }

    suspend fun setActiveExperience(experienceId: String) {
        context.novaDataStore.edit { it[Keys.ACTIVE_EXPERIENCE] = experienceId }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.novaDataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setHighRefreshRateHint(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.HIGH_REFRESH_HINT] = enabled }
    }

    suspend fun setReduceMotionBlur(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.REDUCE_MOTION_BLUR] = enabled }
    }

    suspend fun setKeepIconCacheWarm(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.KEEP_ICON_CACHE] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }
}
