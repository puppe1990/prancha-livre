package br.com.pranchalivre.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.pranchalivre.app.domain.PinHash
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.pranchaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "prancha_settings"
)

data class AppSettings(
    val onboarded: Boolean = false,
    val pin: PinHash? = null,
    val activeBoardId: String? = null,
    val activeRoutineId: String? = null,
    val routineStepIndex: Int = 0,
    val routineEpochDay: Long = 0L,
    val gridColumns: Int = 0,
    val keepScreenOn: Boolean = true,
    val lockTaskEnabled: Boolean = false
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val onboarded = booleanPreferencesKey("onboarded")
        val pinHash = stringPreferencesKey("pinHash")
        val pinSalt = stringPreferencesKey("pinSalt")
        val activeBoardId = stringPreferencesKey("activeBoardId")
        val activeRoutineId = stringPreferencesKey("activeRoutineId")
        val routineStepIndex = intPreferencesKey("routineStepIndex")
        val routineEpochDay = longPreferencesKey("routineEpochDay")
        val gridColumns = intPreferencesKey("gridColumns")
        val keepScreenOn = booleanPreferencesKey("keepScreenOn")
        val lockTaskEnabled = booleanPreferencesKey("lockTaskEnabled")
    }

    val flow: Flow<AppSettings> = context.pranchaDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map(::toSettings)

    suspend fun current(): AppSettings = flow.first()

    suspend fun completeOnboarding(boardId: String, routineId: String) {
        update {
            it[Keys.onboarded] = true
            it[Keys.activeBoardId] = boardId
            it[Keys.activeRoutineId] = routineId
            it[Keys.routineStepIndex] = 0
            it[Keys.routineEpochDay] = 0L
        }
    }

    suspend fun setPin(pin: PinHash) {
        update {
            it[Keys.pinHash] = pin.hash
            it[Keys.pinSalt] = pin.salt
        }
    }

    suspend fun setActiveBoard(id: String?) = update { preferences ->
        if (id ==
            null
        ) {
            preferences.remove(Keys.activeBoardId)
        } else {
            preferences[Keys.activeBoardId] = id
        }
    }

    suspend fun setActiveRoutine(id: String?) = update { preferences ->
        if (id ==
            null
        ) {
            preferences.remove(Keys.activeRoutineId)
        } else {
            preferences[Keys.activeRoutineId] =
                id
        }
    }

    suspend fun setRoutineProgress(stepIndex: Int, epochDay: Long) {
        update {
            it[Keys.routineStepIndex] = stepIndex
            it[Keys.routineEpochDay] = epochDay
        }
    }

    suspend fun setGridColumns(columns: Int) = update { it[Keys.gridColumns] = columns }

    suspend fun setKeepScreenOn(enabled: Boolean) = update { it[Keys.keepScreenOn] = enabled }

    suspend fun setLockTaskEnabled(enabled: Boolean) = update { it[Keys.lockTaskEnabled] = enabled }

    private suspend fun update(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.pranchaDataStore.edit(block)
    }

    private fun toSettings(preferences: Preferences): AppSettings {
        val hash = preferences[Keys.pinHash]
        val salt = preferences[Keys.pinSalt]
        val pin = if (!hash.isNullOrBlank() && !salt.isNullOrBlank()) PinHash(hash, salt) else null
        return AppSettings(
            onboarded = preferences[Keys.onboarded] ?: false,
            pin = pin,
            activeBoardId = preferences[Keys.activeBoardId],
            activeRoutineId = preferences[Keys.activeRoutineId],
            routineStepIndex = preferences[Keys.routineStepIndex] ?: 0,
            routineEpochDay = preferences[Keys.routineEpochDay] ?: 0L,
            gridColumns = preferences[Keys.gridColumns] ?: 0,
            keepScreenOn = preferences[Keys.keepScreenOn] ?: true,
            lockTaskEnabled = preferences[Keys.lockTaskEnabled] ?: false
        )
    }
}
