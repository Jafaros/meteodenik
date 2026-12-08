package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R

@Composable
fun HistorieSekce(viewModel: HistorieViewModel = hiltViewModel()) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    Column {
        TextButton(onClick = viewModel::nactiHistorii, enabled = !stav.nacitaSe) {
            Text(stringResource(R.string.historie_nacist))
        }
        if (stav.nacitaSe) CircularProgressIndicator()
        stav.chyba?.let { Text(stringResource(R.string.historie_chyba)) }
        FlowRow {
            stav.hodnoty.forEach { Text(stringResource(R.string.historie_hodnota, it)) }
        }
    }
}
