package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.ui.VizitkaKarta
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Souradnice
import cz.utb.meteodenik.ui.textProUzivatele
import cz.utb.meteodenik.ui.StavNacitaniPocasi
import cz.utb.meteodenik.ui.StavPocasiRadek
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    // Rozepsaný text patří jen poli; rememberSaveable jej obnoví i po smrti procesu.
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var souradniceText by rememberSaveable { mutableStateOf("") }
    var zobrazitVizitku by rememberSaveable { mutableStateOf(false) }

    SeznamMestObsah(
        stav = stav,
        novyNazev = novyNazev,
        onNovyNazevChange = {
            novyNazev = it
            viewModel.zrusChybu()
        },
        onPridatMesto = {
            viewModel.pridejMesto(novyNazev, zpracujSouradnice(souradniceText)) {
                novyNazev = ""
                souradniceText = ""
            }
        },
        onSmazatMesto = viewModel::smazMesto,
        onMestoKliknuto = onMestoKliknuto,
        modifier = modifier,
        onZobrazitVizitku = { zobrazitVizitku = true },
        historie = { HistorieSekce(stav.mesta.firstOrNull()?.mesto?.nazev) },
        onObnovit = viewModel::obnovPocasi,
        onPrepnoutJednotku = viewModel::prepniJednotku,
        souradniceText = souradniceText,
        onSouradniceChange = { souradniceText = it }
    )
    if (zobrazitVizitku) {
        Dialog(
            onDismissRequest = { zobrazitVizitku = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            VizitkaKarta(
                jmeno = stringResource(R.string.vizitka_jmeno),
                obor = stringResource(R.string.vizitka_obor),
                email = stringResource(R.string.vizitka_email),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    novyNazev: String,
    onNovyNazevChange: (String) -> Unit,
    onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onMestoKliknuto: (Int) -> Unit = {},
    onZobrazitVizitku: () -> Unit = {},
    historie: @Composable () -> Unit = {},
    onObnovit: () -> Unit = {},
    onPrepnoutJednotku: () -> Unit = {},
    souradniceText: String = "",
    onSouradniceChange: ((String) -> Unit)? = null
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mesta_titulek)) },
                actions = {
                    TextButton(onClick = onObnovit, enabled = stav.stavPocasi != StavNacitaniPocasi.Nacitam) {
                        Text(stringResource(R.string.pocasi_obnovit))
                    }
                    TextButton(onClick = onPrepnoutJednotku) {
                        Text(stav.jednotka.symbol)
                    }
                    TextButton(onClick = onZobrazitVizitku) {
                        Text(stringResource(R.string.vizitka_otevrit))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            Modifier.fillMaxSize().padding(innerPadding)
                .consumeWindowInsets(innerPadding).imePadding().padding(horizontal = 16.dp)
        ) {
            PraceSekce()
            historie()
            Spacer(Modifier.height(8.dp))
            val neplatneSouradnice = souradniceText.isNotBlank() && zpracujSouradnice(souradniceText) == null
            PridatMestoRadek(
                novyNazev, onNovyNazevChange, onPridatMesto,
                jeChyba = stav.jeDuplikat, povoleno = !neplatneSouradnice
            )
            onSouradniceChange?.let { zmenit ->
                OutlinedTextField(
                    value = souradniceText,
                    onValueChange = zmenit,
                    label = { Text(stringResource(R.string.mesto_souradnice)) },
                    supportingText = {
                        if (neplatneSouradnice) Text(stringResource(R.string.mesto_souradnice_chyba))
                    },
                    isError = neplatneSouradnice,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            StavPocasiRadek(stav.stavPocasi, onObnovit)
            Text(
                text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            MestaSeznam(stav.mesta, onSmazatMesto, modifier = Modifier.weight(1f),
                onMestoKliknuto = onMestoKliknuto, jednotka = stav.jednotka)
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    modifier: Modifier = Modifier,
    jeChyba: Boolean = false,
    povoleno: Boolean = true
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else null,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Button(onClick = onPridat, enabled = povoleno && nazev.isNotBlank()) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<MestoSPocasim>,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onMestoKliknuto: (Int) -> Unit = {},
    jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS
) {
    if (mesta.isEmpty()) {
        Text(
            text = stringResource(R.string.mesta_prazdno),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 32.dp)
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize().testTag("mesta_seznam"),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mesta, key = { it.mesto.id }) { (mesto, pocasi) ->
                MestoKarta(mesto, onSmazat = { onSmazatMesto(mesto.id) },
                    onKlik = { onMestoKliknuto(mesto.id) }, pocasi = pocasi, jednotka = jednotka)
            }
        }
    }
}

@Composable
fun MestoKarta(
    mesto: Mesto,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    onKlik: () -> Unit = {},
    pocasi: MeteoZaznam? = null,
    jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS
) {
    val avatarPopis = stringResource(R.string.mesto_avatar_popis, mesto.nazev)
    val smazatPopis = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
    Card(
        onClick = onKlik,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .clearAndSetSemantics { contentDescription = avatarPopis },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        pocasi != null -> stringResource(
                            R.string.mesto_pocasi_s_jednotkou,
                            jednotka.preved(pocasi.teplotaC),
                            jednotka.symbol,
                            stringResource(pocasi.stav.textProUzivatele())
                        )
                        mesto.teplotaC != null -> stringResource(R.string.teplota_s_jednotkou, jednotka.preved(mesto.teplotaC), jednotka.symbol)
                        else -> stringResource(R.string.mesto_teplota_neznama)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onSmazat,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = smazatPopis }
            ) {
                Text(stringResource(R.string.mesto_smazat))
            }
        }
    }
}

@Preview(showBackground = true, locale = "cs")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "cs")
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme { MestoKarta(Mesto(1, "Brno", 21.0), {}, Modifier.padding(16.dp)) }
}

@Preview(showBackground = true, locale = "cs")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "en")
@Composable
private fun MestaObsahPreview() {
    MeteoDenikTheme { SeznamMestObsah(MestaUiState(mesta = listOf(MestoSPocasim(Mesto(1, "Brno", 21.0), null))), "Otrokovice", {}, {}, {}) }
}

@Preview(showBackground = true, locale = "cs")
@Composable
private fun MestaObsahPrazdnaPreview() {
    MeteoDenikTheme { SeznamMestObsah(MestaUiState(), "", {}, {}, {}) }
}

@Preview(showBackground = true, locale = "cs")
@Composable
private fun PridatMestoRadekPreview() {
    MeteoDenikTheme { PridatMestoRadek("Otrokovice", {}, {}) }
}

@Preview(showBackground = true, locale = "cs")
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "en")
@Composable
private fun MestaObsahChybaPreview() {
    MeteoDenikTheme { SeznamMestObsah(MestaUiState(mesta = listOf(MestoSPocasim(Mesto(1, "Brno", 21.0), null)), jeDuplikat = true), " brno ", {}, {}, {}) }
}


private fun zpracujSouradnice(text: String): Souradnice? {
    val casti = text.split(',')
    if (casti.size != 2) return null
    val sirka = casti[0].trim().toDoubleOrNull() ?: return null
    val delka = casti[1].trim().toDoubleOrNull() ?: return null
    if (sirka !in -90.0..90.0 || delka !in -180.0..180.0) return null
    return Souradnice(sirka, delka)
}
