package com.example.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.LiturgiaDatabase
import com.example.data.remote.NetworkModule
import com.example.data.repository.LiturgiaRepository
import java.util.concurrent.TimeUnit

class PrefetchLiturgiaWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return runCatching {
            val database = LiturgiaDatabase.getInstance(applicationContext)
            val repository = LiturgiaRepository(database.liturgiaDao(), NetworkModule.apiService)
            repository.preCarregarProximosDias(dias = 2)
            repository.limparCacheAntigo()
            Result.success()
        }.getOrElse {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "liturgia_daily_prefetch"

        fun agendar(context: Context, ativo: Boolean) {
            val wm = WorkManager.getInstance(context)
            if (!ativo) {
                wm.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<PrefetchLiturgiaWorker>(
                repeatInterval = 12,
                repeatIntervalTimeUnit = TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            wm.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
