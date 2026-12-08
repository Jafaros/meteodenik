package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.ui.StavNacitaniPocasi

data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val jeDuplikat: Boolean = false,
    val stavPocasi: StavNacitaniPocasi = StavNacitaniPocasi.Nacitam,
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS
)
