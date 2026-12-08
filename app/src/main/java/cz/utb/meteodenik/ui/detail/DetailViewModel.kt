package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: MeteoRepository,
    nastaveni: Nastaveni
) : ViewModel() {
    private val mestoId = savedStateHandle.toRoute<Detail>().mestoId

    val uiState = combine(repository.sledujMesta(), nastaveni.jednotka) { seznam, jednotka ->
        val radek = seznam.firstOrNull { it.mesto.id == mestoId }
        DetailUiState(radek?.mesto, radek?.pocasi, jednotka)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())
}
