package cz.utb.meteodenik.data.local

import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.Souradnice
import cz.utb.meteodenik.model.StavPocasi

internal fun MestoEntity.souradnice(): Souradnice? =
    if (sirka != null && delka != null) Souradnice(sirka, delka) else null

internal fun MestoSMerenimi.doDomeny(): MestoSPocasim {
    val souradnice = mesto.souradnice()
    val posledni = mereni.maxWithOrNull(compareBy(ZaznamEntity::zmerenoV, ZaznamEntity::id))
    return MestoSPocasim(
        Mesto(mesto.id, mesto.nazev, souradnice = souradnice),
        if (posledni != null && souradnice != null) MeteoZaznam(
            souradnice, posledni.teplotaC,
            StavPocasi.entries.firstOrNull { it.name == posledni.kodStavu } ?: StavPocasi.NEZNAME,
            posledni.vlhkostProcent, posledni.rychlostVetruKmH, posledni.zmerenoV
        ) else null
    )
}
