package com.miestante.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "goals_prefs")

data class ReadingGoals(
    val weeklyGoalPages: Int = 150,
    val monthlyGoalPages: Int = 600
)

class GoalsPreferences(private val context: Context) {
    private val WEEKLY_KEY = intPreferencesKey("weekly_goal_pages")
    private val MONTHLY_KEY = intPreferencesKey("monthly_goal_pages")

    val goalsFlow: Flow<ReadingGoals> = context.dataStore.data.map { prefs ->
        ReadingGoals(
            weeklyGoalPages = prefs[WEEKLY_KEY] ?: 150,
            monthlyGoalPages = prefs[MONTHLY_KEY] ?: 600
        )
    }

    suspend fun updateGoals(weekly: Int, monthly: Int) {
        context.dataStore.edit { prefs ->
            prefs[WEEKLY_KEY] = weekly.coerceAtLeast(1)
            prefs[MONTHLY_KEY] = monthly.coerceAtLeast(1)
        }
    }
}
