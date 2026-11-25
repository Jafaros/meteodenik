package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Souradnice

data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    val chyba: Int? = null,
    val jeDuplikat: Boolean = false,
    val pocasi: Map<Souradnice, MeteoZaznam> = emptyMap()
)
