package com.example.honbap.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")
private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")

fun Context.onboardingDone(): Flow<Boolean> =
    dataStore.data.map { it[ONBOARDING_DONE] ?: false }

suspend fun Context.setOnboardingDone() {
    dataStore.edit { it[ONBOARDING_DONE] = true }
}
