package cz.utb.meteodenik.prace

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object Planovac {
    const val JMENO_HISTORIE = "historie-aktualizace"
    const val JMENO_DENNI_AKTUALIZACE = "denni-aktualizace"

    fun naplanujDenniAktualizaci(context: Context) {
        val pozadavek = PeriodicWorkRequestBuilder<AktualizaceWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo").build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_DENNI_AKTUALIZACE, ExistingPeriodicWorkPolicy.UPDATE, pozadavek
        )
    }

    fun naplanujHistorii(context: Context, mesto: String) {
        val pozadavek = PeriodicWorkRequestBuilder<HistorieWorker>(15, TimeUnit.MINUTES)
            .setInputData(workDataOf(HistorieWorker.KLIC_MESTO to mesto))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag("meteo").build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_HISTORIE, ExistingPeriodicWorkPolicy.UPDATE, pozadavek
        )
    }

    fun aktualizujHned(context: Context) {
        WorkManager.getInstance(context).enqueue(
            OneTimeWorkRequestBuilder<AktualizaceWorker>()
                .setConstraints(Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .addTag("meteo").build()
        )
    }
}
