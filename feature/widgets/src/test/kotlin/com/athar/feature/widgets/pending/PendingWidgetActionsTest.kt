package com.athar.feature.widgets.pending

import com.athar.core.domain.model.TxStatus
import com.athar.core.domain.repo.PendingTransactionResolver
import com.athar.core.domain.repo.WidgetRefresher
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class PendingWidgetActionsTest {
    @Test
    fun `failed immediate refresh does not retry a committed action`() = runTest {
        var writes = 0
        var refreshes = 0
        val resolver = PendingTransactionResolver { _, _ -> writes++; true }
        val widgets = object : WidgetRefresher {
            override fun requestRefresh() = Unit
            override suspend fun refreshNow() {
                refreshes++
                error("render failed")
            }
        }
        resolveWidgetAction("tx", TxStatus.DISMISSED, resolver, widgets)
        assertThat(writes).isEqualTo(1)
        assertThat(refreshes).isEqualTo(1)
    }
}
