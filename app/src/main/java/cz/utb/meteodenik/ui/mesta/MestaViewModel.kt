package cz.utb.meteodenik.ui.mesta

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.MeteoDenikApplication
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.ui.StavNacitaniPocasi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val meteo = (application as MeteoDenikApplication).repozitare.meteo
    private var nacitani: Job? = null
    private val _uiState = MutableStateFlow(
        MestaUiState(MestaZdroj.mesta.value, savedStateHandle[KLIC_VYBRANE_MESTO])
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                MestaZdroj.mesta,
                savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)
            ) { mesta, vybraneId -> mesta to vybraneId }.collect { (mesta, vybraneId) ->
                _uiState.update { it.copy(mesta = mesta, vybraneMestoId = vybraneId) }
            }
        }
        nactiPocasi()
    }

    fun obnovPocasi() = nactiPocasi(vynutitObnovu = true)

    private fun nactiPocasi(vynutitObnovu: Boolean = false) {
        if (nacitani?.isActive == true) return
        nacitani = viewModelScope.launch {
            _uiState.update { it.copy(stavPocasi = StavNacitaniPocasi.Nacitam) }
            var chyba: StavNacitaniPocasi.Chyba? = null
            for (souradnice in MestaZdroj.mesta.value.mapNotNull { it.souradnice }) {
                when (val vysledek = meteo.pocasi(souradnice, vynutitObnovu)) {
                    is VysledekSite.Uspech -> _uiState.update {
                        it.copy(pocasi = it.pocasi + (souradnice to vysledek.data))
                    }
                    is VysledekSite.Selhani -> {
                        chyba = StavNacitaniPocasi.Chyba(vysledek.duvod)
                        break
                    }
                }
            }
            _uiState.update { it.copy(stavPocasi = chyba ?: StavNacitaniPocasi.Hotovo) }
        }
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    fun pridejMesto(nazev: String): Boolean {
        if (nazev.isBlank()) return false
        val pridano = MestaZdroj.pridej(nazev)
        _uiState.update { it.copy(jeDuplikat = !pridano) }
        return pridano
    }

    fun zrusChybu() {
        _uiState.update { it.copy(jeDuplikat = false) }
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (savedStateHandle.get<Int?>(KLIC_VYBRANE_MESTO) == id) {
            savedStateHandle[KLIC_VYBRANE_MESTO] = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "onCleared") // Měřák cvičení 8.1: při rotaci se nesmí vypsat.
    }
}
