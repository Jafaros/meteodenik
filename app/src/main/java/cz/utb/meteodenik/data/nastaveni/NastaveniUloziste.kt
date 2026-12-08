package cz.utb.meteodenik.data.nastaveni

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

enum class JednotkaTeploty {
    CELSIUS, FAHRENHEIT;

    fun preved(celsius: Double): Double = when (this) {
        CELSIUS -> celsius
        FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
    }

    val symbol: String get() = if (this == CELSIUS) "°C" else "°F"
}

interface Nastaveni {
    val jednotka: Flow<JednotkaTeploty>
    suspend fun prepniJednotku()
}

private val Context.nastaveniDataStore by preferencesDataStore(name = "nastaveni")
private val klicJednotky = stringPreferencesKey("jednotka_teploty")

@Singleton
class NastaveniUloziste @Inject constructor(
    @ApplicationContext private val context: Context
) : Nastaveni {
    override val jednotka = context.nastaveniDataStore.data
        .catch { chyba -> if (chyba is IOException) emit(emptyPreferences()) else throw chyba }
        .map { preferences ->
            JednotkaTeploty.entries.firstOrNull { it.name == preferences[klicJednotky] }
                ?: JednotkaTeploty.CELSIUS
        }
        .distinctUntilChanged()

    override suspend fun prepniJednotku() {
        context.nastaveniDataStore.edit { preferences ->
            preferences[klicJednotky] =
                if (preferences[klicJednotky] == JednotkaTeploty.FAHRENHEIT.name) {
                    JednotkaTeploty.CELSIUS.name
                } else JednotkaTeploty.FAHRENHEIT.name
        }
    }
}
