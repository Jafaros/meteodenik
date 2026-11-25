package cz.utb.meteodenik.model

import java.time.LocalDateTime

data class MeteoZaznam(
    val souradnice: Souradnice,
    val teplotaC: Double,
    val stav: StavPocasi,
    val vlhkost: Int,
    val vitrKmh: Double,
    val casMereni: LocalDateTime
)

enum class StavPocasi {
    JASNO, POLOJASNO, OBLACNO, ZATAZENO, MLHA, DEST, SNEH, BOURKA, NEZNAME;

    companion object {
        fun zWmo(kod: Int): StavPocasi = when (kod) {
            0 -> JASNO
            1 -> POLOJASNO
            2 -> OBLACNO
            3 -> ZATAZENO
            45, 48 -> MLHA
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> DEST
            71, 73, 75, 77, 85, 86 -> SNEH
            95, 96, 99 -> BOURKA
            else -> NEZNAME
        }
    }
}
