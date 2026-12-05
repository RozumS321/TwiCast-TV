package app.twicast.tv.data.repository

import kotlinx.coroutines.flow.flowOf
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.twicast.tv.data.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface AppearanceSettingsRepository {
    /** Theme chosen in "Настройки · Оформление"; [ThemeMode.System] by default. */
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    /** "Эффекты интерфейса": living background, glass and richer motion. Always on: the switch is hidden in settings. */
    val effects: Flow<Boolean>

    suspend fun setEffects(enabled: Boolean)

    /** "Праздничное оформление": garland, snow and the hat in the New Year season; on unless turned off. */
    val festive: Flow<Boolean>

    suspend fun setFestive(enabled: Boolean)
}

private val Context.appearanceSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "appearance_settings")

@Singleton
class DataStoreAppearanceSettingsRepository @Inject constructor(
    @ApplicationContext context: Context,
) : AppearanceSettingsRepository {

    private val dataStore = context.appearanceSettingsDataStore
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val effectsKey = booleanPreferencesKey("effects")
    private val festiveKey = booleanPreferencesKey("festive")

    override val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        ThemeMode.entries.firstOrNull { it.name == preferences[themeModeKey] } ?: ThemeMode.System
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[themeModeKey] = mode.name }
    }

    // Effects are part of the look for everyone now (measured on a 2 GB TV: they cost nothing noticeable); the
    // switch is hidden in settings and an old stored "off" is ignored. setEffects stays for a quick way back.
    override val effects: Flow<Boolean> = flowOf(true)

    override suspend fun setEffects(enabled: Boolean) {
        dataStore.edit { it[effectsKey] = enabled }
    }

    override val festive: Flow<Boolean> = dataStore.data.map { it[festiveKey] ?: true }

    override suspend fun setFestive(enabled: Boolean) {
        dataStore.edit { it[festiveKey] = enabled }
    }
}
