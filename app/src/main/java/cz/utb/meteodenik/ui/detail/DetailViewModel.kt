package cz.utb.meteodenik.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.MeteoDenikApplication
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import cz.utb.meteodenik.ui.StavNacitaniPocasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val stavPocasi: StavNacitaniPocasi = StavNacitaniPocasi.Hotovo
)

class DetailViewModel(application: Application, savedStateHandle: SavedStateHandle) :
    AndroidViewModel(application) {
    private val meteo = (application as MeteoDenikApplication).repozitare.meteo
    private val argumenty = savedStateHandle.toRoute<Detail>()
    private val _uiState = MutableStateFlow(
        DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        nactiPocasi()
    }

    fun nactiPocasi() {
        val souradnice = _uiState.value.mesto?.souradnice ?: return
        if (_uiState.value.stavPocasi == StavNacitaniPocasi.Nacitam) return
        _uiState.update { it.copy(stavPocasi = StavNacitaniPocasi.Nacitam) }
        viewModelScope.launch {
            when (val vysledek = meteo.pocasi(souradnice)) {
                is VysledekSite.Uspech -> _uiState.update {
                    it.copy(pocasi = vysledek.data, stavPocasi = StavNacitaniPocasi.Hotovo)
                }
                is VysledekSite.Selhani -> _uiState.update {
                    it.copy(stavPocasi = StavNacitaniPocasi.Chyba(vysledek.duvod))
                }
            }
        }
    }
}
