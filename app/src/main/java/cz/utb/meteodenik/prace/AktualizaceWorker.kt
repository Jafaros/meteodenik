package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class AktualizaceWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val repository: MeteoRepository
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val duvod = repository.obnovPocasi()
        return when {
            duvod == null -> {
                Log.i("AktualizaceWorker", "Počasí obnoveno (pokus ${runAttemptCount + 1})")
                Result.success(workDataOf("obnovenoV" to System.currentTimeMillis()))
            }
            duvod == DuvodSelhani.CHYBA_POZADAVKU || duvod == DuvodSelhani.NEPLATNA_ODPOVED ->
                Result.failure(workDataOf("duvod" to duvod.name))
            runAttemptCount < 3 -> Result.retry()
            else -> Result.failure(workDataOf("duvod" to duvod.name))
        }
    }
}
