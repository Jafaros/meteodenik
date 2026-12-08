package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.work.WorkManager
import cz.utb.meteodenik.prace.Planovac
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun HistorieSekce(mesto: String?, viewModel: HistorieViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context) }
    val prace by remember(workManager) {
        workManager.getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    Column {
        TextButton(onClick = viewModel::nactiHistorii, enabled = !stav.nacitaSe) {
            Text(stringResource(R.string.historie_nacist))
        }
        TextButton(
            onClick = { mesto?.let { Planovac.naplanujHistorii(context, it) } },
            enabled = mesto != null
        ) { Text(stringResource(R.string.historie_naplanovat)) }
        prace.firstOrNull()?.let { info ->
            Text(stringResource(R.string.historie_stav_ulohy, info.state.name))
            val pocetDnu = info.outputData.getInt("pocetDnu", 0)
            if (pocetDnu > 0) Text(stringResource(R.string.historie_pocet_dnu, pocetDnu))
        }
        if (stav.nacitaSe) CircularProgressIndicator()
        stav.chyba?.let { Text(stringResource(R.string.historie_chyba)) }
        FlowRow {
            stav.hodnoty.forEach { Text(stringResource(R.string.historie_hodnota, it)) }
        }
    }
}
