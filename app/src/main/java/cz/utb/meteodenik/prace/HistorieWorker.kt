package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val mesto = inputData.getString(KLIC_MESTO)?.takeIf { it.isNotBlank() }
            ?: return Result.failure()
        return try {
            Log.i("HistorieWorker", "RUNNING město=$mesto pokus=${runAttemptCount + 1}")
            val historie = zdroj.tydenniHistorie(mesto)
            Log.i("HistorieWorker", "SUCCESS počet dnů=${historie.size}")
            Result.success(workDataOf(KLIC_POCET_DNU to historie.size))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("HistorieWorker", "Chyba historie, pokus=${runAttemptCount + 1}", e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNU = "pocetDnu"
    }
}
