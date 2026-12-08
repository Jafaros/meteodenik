package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac

@Composable
fun PraceSekce() {
    val context = LocalContext.current
    FlowRow {
        TextButton(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
            Text(stringResource(R.string.prace_naplanovat))
        }
        TextButton(onClick = { Planovac.aktualizujHned(context) }) {
            Text(stringResource(R.string.prace_hned))
        }
    }
}
