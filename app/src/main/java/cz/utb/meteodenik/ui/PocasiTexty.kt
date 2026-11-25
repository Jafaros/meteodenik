package cz.utb.meteodenik.ui

import androidx.annotation.StringRes
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.StavPocasi

@StringRes
internal fun StavPocasi.textProUzivatele(): Int = when (this) {
    StavPocasi.JASNO -> R.string.pocasi_jasno
    StavPocasi.POLOJASNO -> R.string.pocasi_polojasno
    StavPocasi.OBLACNO -> R.string.pocasi_oblacno
    StavPocasi.ZATAZENO -> R.string.pocasi_zatazeno
    StavPocasi.MLHA -> R.string.pocasi_mlha
    StavPocasi.DEST -> R.string.pocasi_dest
    StavPocasi.SNEH -> R.string.pocasi_sneh
    StavPocasi.BOURKA -> R.string.pocasi_bourka
    StavPocasi.NEZNAME -> R.string.pocasi_nezname
}
