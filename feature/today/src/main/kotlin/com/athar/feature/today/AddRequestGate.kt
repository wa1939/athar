package com.athar.feature.today

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.Saver

/**
 * One-shot gate behind the dock “+”. The request counter lives in AtharApp and outlives
 * TodayScreen, which is re-created on every tab switch and on Today → History → back; a plain
 * `LaunchedEffect(addRequest)` would re-open the Add sheet each time for a request that was
 * already handled. The handled counter is saved with the screen ([Saver]) so a re-created
 * screen — and the process after death — both see it.
 */
@Stable
internal class AddRequestGate(handled: Int = 0) {
    var handled: Int by mutableIntStateOf(handled)
        private set

    /** True exactly once per new request value — the one moment the Add sheet should open. */
    fun accept(request: Int): Boolean {
        if (request <= handled) return false
        handled = request
        return true
    }

    companion object {
        val Saver = Saver<AddRequestGate, Int>(save = { it.handled }, restore = { AddRequestGate(it) })
    }
}
