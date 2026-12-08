package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Souradnice
import cz.utb.meteodenik.ui.StavNacitaniPocasi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni
) : ViewModel() {
    private val obnova = MutableStateFlow<StavNacitaniPocasi>(StavNacitaniPocasi.Nacitam)
    private val duplikat = MutableStateFlow(false)
    private var nacitani: Job? = null
    private var pridavani: Job? = null

    val uiState = combine(repository.sledujMesta(), nastaveni.jednotka, obnova, duplikat) {
            radky, jednotka, stav, jeDuplikat ->
        MestaUiState(radky, jeDuplikat, stav, jednotka)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MestaUiState())

    init {
        obnovPocasi()
    }

    fun obnovPocasi() {
        if (nacitani?.isActive == true) return
        nacitani = viewModelScope.launch {
            obnova.value = StavNacitaniPocasi.Nacitam
            Log.d("Vlakna", "obnov() před: ${Thread.currentThread().name}")
            obnova.value = repository.obnovPocasi()?.let(StavNacitaniPocasi::Chyba)
                ?: StavNacitaniPocasi.Hotovo
            Log.d("Vlakna", "obnov() po: ${Thread.currentThread().name}")
        }
    }

    fun pridejMesto(nazev: String, souradnice: Souradnice?, poPridani: () -> Unit) {
        if (nazev.isBlank() || pridavani?.isActive == true) return
        pridavani = viewModelScope.launch {
            val pridano = repository.pridejMesto(nazev, souradnice)
            duplikat.value = !pridano
            if (pridano) poPridani()
        }
    }

    fun zrusChybu() {
        duplikat.value = false
    }

    fun smazMesto(id: Int) {
        viewModelScope.launch { repository.smazMesto(id) }
    }

    fun prepniJednotku() {
        viewModelScope.launch { nastaveni.prepniJednotku() }
    }
}
