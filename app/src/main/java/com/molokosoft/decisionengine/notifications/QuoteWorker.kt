package com.molokosoft.decisionengine.notifications

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.Context
import androidx.work.*
import com.molokosoft.decisionengine.repositories.QuoteRepository
import java.util.concurrent.TimeUnit


class QuoteWorker (
    context: Context,
    workerParams: WorkerParameters,
    private val quoteRepository: QuoteRepository
): CoroutineWorker (context, workerParams) {

    companion object {
        fun enqueue(context: Context) {
            val request = OneTimeWorkRequestBuilder<QuoteWorker>()
                .setConstraints (
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria (
                    BackoffPolicy.LINEAR,
                    5,
                    TimeUnit.MINUTES
                )
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork (
                    "motivationalQuote",
                    ExistingWorkPolicy.KEEP,
                    request
                )
        }
    }

    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            try {
                //TODO("Einbauen, dass das hier nicht stattfindet, wenn der User kein Abo hat.")

                val quote = quoteRepository.getMotivationalQuote()
                    .getOrElse {
                        return@withContext if (runAttemptCount >= 10)
                            Result.failure()
                        else
                            Result.retry()
                    }

                val notifier = Notifier(applicationContext)
                notifier.sendMotivationalQuote(quote.quote, "-" + quote.person)

                quoteRepository.saveMotivationalQuote(quote.quote, quote.person)
                Result.success()

            } catch (e: Exception) {
                if (runAttemptCount >= 10)
                    Result.failure()
                else
                    Result.retry()
            }
    }
}
