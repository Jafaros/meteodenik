package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Souradnice
import cz.utb.meteodenik.ui.StavNacitaniPocasi

data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val jeDuplikat: Boolean = false,
    val pocasi: Map<Souradnice, MeteoZaznam> = emptyMap(),
    val stavPocasi: StavNacitaniPocasi = StavNacitaniPocasi.Hotovo
)
