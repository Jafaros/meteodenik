package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.Souradnice
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeMeteoRepository : MeteoRepository {
    val mesta = MutableStateFlow<List<MestoSPocasim>>(emptyList())
    var chyba: DuvodSelhani? = null
    var pocetObnov = 0

    override fun sledujMesta() = mesta
    override suspend fun obnovPocasi(): DuvodSelhani? {
        pocetObnov++
        return chyba
    }

    override suspend fun pridejMesto(nazev: String, souradnice: Souradnice?): Boolean =
        error("Tento fake testuje čtení a obnovu.")

    override suspend fun smazMesto(id: Int) {
        error("Tento fake testuje čtení a obnovu.")
    }
}

internal class FakeNastaveni : Nastaveni {
    override val jednotka = MutableStateFlow(JednotkaTeploty.CELSIUS)

    override suspend fun prepniJednotku() {
        jednotka.value = if (jednotka.value == JednotkaTeploty.CELSIUS) {
            JednotkaTeploty.FAHRENHEIT
        } else JednotkaTeploty.CELSIUS
    }
}
