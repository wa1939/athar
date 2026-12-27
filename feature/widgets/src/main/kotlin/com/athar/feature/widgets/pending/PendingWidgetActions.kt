package com.athar.feature.widgets.pending

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.athar.core.domain.model.TxStatus
import com.athar.core.domain.repo.PendingTransactionResolver
import com.athar.core.domain.repo.WidgetRefresher
import com.athar.feature.widgets.widgetsHidden
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

internal object PendingWidgetActionParams {
    val TransactionId = ActionParameters.Key<String>("transaction_id")
}

class ConfirmPendingAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        PendingTransactionActionWorker.enqueue(context, parameters, TxStatus.CONFIRMED)
    }
}

class DismissPendingAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        PendingTransactionActionWorker.enqueue(context, parameters, TxStatus.DISMISSED)
    }
}

@HiltWorker
class PendingTransactionActionWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val transactions: PendingTransactionResolver,
    private val widgetRefresher: WidgetRefresher,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val txId = inputData.getString(KEY_TRANSACTION_ID) ?: return Result.failure()
        val status = inputData.getString(KEY_STATUS)
            ?.let { runCatching { TxStatus.valueOf(it) }.getOrNull() }
            ?: return Result.failure()
        if (status != TxStatus.CONFIRMED && status != TxStatus.DISMISSED) return Result.failure()
        return try {
            resolveWidgetAction(txId, status, transactions, widgetRefresher)
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val KEY_TRANSACTION_ID = "transaction_id"
        private const val KEY_STATUS = "status"

        fun enqueue(context: Context, parameters: ActionParameters, status: TxStatus) {
            if (context.widgetsHidden()) return
            val txId = parameters[PendingWidgetActionParams.TransactionId] ?: return
            val request = OneTimeWorkRequestBuilder<PendingTransactionActionWorker>()
                .setInputData(
                    workDataOf(
                        KEY_TRANSACTION_ID to txId,
                        KEY_STATUS to status.name,
                    ),
                )
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                "pending-widget-action-$txId",
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }
    }
}

internal suspend fun resolveWidgetAction(
    txId: String,
    status: TxStatus,
    transactions: PendingTransactionResolver,
    widgetRefresher: WidgetRefresher,
) {
    transactions.resolvePending(txId, status)
    // Refresh stale frames too. A render failure must not replay the financial action.
    try {
        widgetRefresher.refreshNow()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        // Successful writes already queued a coalesced refresh in the repository.
    }
}