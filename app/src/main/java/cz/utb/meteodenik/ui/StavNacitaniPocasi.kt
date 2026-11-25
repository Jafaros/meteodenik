package cz.utb.meteodenik.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani

sealed interface StavNacitaniPocasi {
    data object Nacitam : StavNacitaniPocasi
    data object Hotovo : StavNacitaniPocasi
    data class Chyba(val duvod: DuvodSelhani) : StavNacitaniPocasi
}

@Composable
internal fun StavPocasiRadek(stav: StavNacitaniPocasi, onZnovu: () -> Unit) {
    when (stav) {
        StavNacitaniPocasi.Nacitam -> LinearProgressIndicator(Modifier.fillMaxWidth())
        StavNacitaniPocasi.Hotovo -> Unit
        is StavNacitaniPocasi.Chyba -> Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(stav.duvod.textProUzivatele()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onZnovu) { Text(stringResource(R.string.pocasi_znovu)) }
        }
    }
}

@StringRes
internal fun DuvodSelhani.textProUzivatele(): Int = when (this) {
    DuvodSelhani.BEZ_PRIPOJENI -> R.string.pocasi_chyba_pripojeni
    DuvodSelhani.SERVER_NEODPOVIDA -> R.string.pocasi_chyba_timeout
    DuvodSelhani.PRILIS_MNOHO_DOTAZU -> R.string.pocasi_chyba_limit
    DuvodSelhani.CHYBA_POZADAVKU -> R.string.pocasi_chyba_pozadavek
    DuvodSelhani.CHYBA_SERVERU -> R.string.pocasi_chyba_server
    DuvodSelhani.NEPLATNA_ODPOVED -> R.string.pocasi_chyba_odpoved
    DuvodSelhani.JINA_CHYBA_SITE -> R.string.pocasi_chyba_sit
}
