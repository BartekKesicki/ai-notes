package com.sek.bar.ai_notes

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sek.bar.ai_notes.core.result.SyncResult
import com.sek.bar.ai_notes.data.repository.NotesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlin.coroutines.cancellation.CancellationException

@HiltWorker
class SyncWorker @AssistedInject constructor(
    val repository: NotesRepository,
    @Assisted private val appContext: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            when (val result = repository.syncPendingNotes()) {
                SyncResult.AuthError -> Result.failure()
                is SyncResult.Completed -> Result.success()
                is SyncResult.CompletedWithErrors -> {
                    if (result.transientErrorCount > 0) {
                        Result.retry()
                    } else {
                        Result.success()
                    }
                }
                SyncResult.UnexpectedError -> Result.retry()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }

}