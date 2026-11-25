package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(val mesto: Mesto? = null, val pocasi: MeteoZaznam? = null)

class DetailViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val argumenty = savedStateHandle.toRoute<Detail>()
    private val _uiState = MutableStateFlow(
        DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        _uiState.value.mesto?.souradnice?.let { souradnice ->
            viewModelScope.launch {
                val pocasi = Repozitare.meteo.pocasi(souradnice)
                _uiState.update { it.copy(pocasi = pocasi) }
            }
        }
    }
}
