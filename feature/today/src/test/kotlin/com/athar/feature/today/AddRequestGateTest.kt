package com.athar.feature.today

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

/**
 * One-shot gate behind the dock “+”: the request counter lives in AtharApp and survives Today's
 * re-creation (tab switches, Today → History → back), so a re-created TodayScreen must not
 * re-open the Add sheet for a request it already handled.
 */
class AddRequestGateTest {

    @Test
    fun `first request opens the sheet exactly once`() {
        val gate = AddRequestGate()
        assertThat(gate.accept(1)).isTrue()
        assertThat(gate.accept(1)).isFalse()
    }

    @Test
    fun `a re-created screen with the restored handled counter stays closed`() {
        val first = AddRequestGate()
        assertThat(first.accept(1)).isTrue()
        val recreated = AddRequestGate(handled = first.handled)
        assertThat(recreated.accept(1)).isFalse()
    }

    @Test
    fun `the next dock tap opens again`() {
        val gate = AddRequestGate()
        assertThat(gate.accept(1)).isTrue()
        assertThat(gate.accept(2)).isTrue()
        assertThat(gate.accept(2)).isFalse()
    }

    @Test
    fun `zero and stale counters never open`() {
        assertThat(AddRequestGate().accept(0)).isFalse()
        assertThat(AddRequestGate(handled = 3).accept(2)).isFalse()
    }
}
