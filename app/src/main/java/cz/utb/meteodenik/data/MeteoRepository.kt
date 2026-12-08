package cz.utb.meteodenik.data

import android.net.ConnectivityManager
import android.util.Log
import androidx.room.withTransaction
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.MeteoDatabaze
import cz.utb.meteodenik.data.local.ZaznamEntity
import cz.utb.meteodenik.data.local.doDomeny
import cz.utb.meteodenik.data.local.souradnice
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.Souradnice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

interface MeteoRepository {
    fun sledujMesta(): Flow<List<MestoSPocasim>>
    suspend fun obnovPocasi(): DuvodSelhani?
    suspend fun pridejMesto(nazev: String, souradnice: Souradnice?): Boolean
    suspend fun smazMesto(id: Int)
}

@Singleton
internal class MeteoRepositoryImpl @Inject constructor(
    private val databaze: MeteoDatabaze,
    private val dao: MestoDao,
    private val api: MeteoApi,
    private val pripojeni: ConnectivityManager
) : MeteoRepository {
    private val zamekObnovy = Mutex()

    override fun sledujMesta(): Flow<List<MestoSPocasim>> =
        dao.sledujMestaSMerenimi().map { seznam -> seznam.map { it.doDomeny() } }

    override suspend fun pridejMesto(nazev: String, souradnice: Souradnice?): Boolean =
        databaze.withTransaction {
            val jmeno = nazev.trim()
            if (jmeno.isEmpty() || dao.nactiMesta().any { it.nazev.equals(jmeno, ignoreCase = true) }) {
                false
            } else {
                dao.vlozMesto(MestoEntity(nazev = jmeno, sirka = souradnice?.sirka, delka = souradnice?.delka)) != -1L
            }
        }

    override suspend fun smazMesto(id: Int) = dao.smazMesto(id)

    override suspend fun obnovPocasi(): DuvodSelhani? = zamekObnovy.withLock {
        Log.d("Vlakna", "obnovPocasi(): ${Thread.currentThread().name}")
        val mesta = dao.nactiMesta().filter { it.souradnice() != null }
        if (mesta.isNotEmpty() && pripojeni.activeNetwork == null) {
            return@withLock DuvodSelhani.BEZ_PRIPOJENI
        }
        var prvniChyba: DuvodSelhani? = null
        for (mesto in mesta) {
            val souradnice = mesto.souradnice() ?: continue
            when (val vysledek = bezpecneVolani({ pripojeni.activeNetwork == null }) {
                api.aktualniPocasi(souradnice.sirka, souradnice.delka).current.toDomain(souradnice)
            }) {
                is VysledekSite.Uspech -> {
                    val pocasi = vysledek.data
                    databaze.withTransaction {
                        if (dao.existujeMesto(mesto.id)) {
                            dao.ulozZaznam(ZaznamEntity(
                                mestoId = mesto.id,
                                zmerenoV = pocasi.casMereni,
                                teplotaC = pocasi.teplotaC,
                                vlhkostProcent = pocasi.vlhkost,
                                rychlostVetruKmH = pocasi.vitrKmh,
                                kodStavu = pocasi.stav.name
                            ))
                        }
                    }
                }
                is VysledekSite.Selhani -> if (prvniChyba == null) prvniChyba = vysledek.duvod
            }
        }
        prvniChyba
    }
}
