package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistorieUiState(
    val nacitaSe: Boolean = false,
    val hodnoty: List<Double> = emptyList(),
    val chyba: String? = null
)

@HiltViewModel
class HistorieViewModel @Inject constructor(private val zdroj: HistorieZdroj) : ViewModel() {
    private val _stav = MutableStateFlow(HistorieUiState())
    val stav = _stav.asStateFlow()

    fun nactiHistorii() {
        if (_stav.value.nacitaSe) return
        _stav.value = HistorieUiState(nacitaSe = true)
        viewModelScope.launch {
            Log.d("HistorieVlakna", "ViewModel: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie("sledované město")
                _stav.value = HistorieUiState(hodnoty = hodnoty)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _stav.value = HistorieUiState(chyba = e.message)
            }
        }
    }
}
