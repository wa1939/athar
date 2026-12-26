package com.athar.core.designsystem.component

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

/** Weekday header order of the ring calendar for a given week start (labels are Sunday-first). */
class AtharSubscriptionCalendarTest {

    private val sundayFirst = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    @Test
    fun `saturday week start puts saturday first and friday last`() {
        assertThat(calendarWeekdayLabels(sundayFirst, DayOfWeek.SATURDAY))
            .containsExactly("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri").inOrder()
    }

    @Test
    fun `monday week start keeps the iso order`() {
        assertThat(calendarWeekdayLabels(sundayFirst, DayOfWeek.MONDAY))
            .containsExactly("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").inOrder()
    }

    @Test
    fun `sunday week start leaves the labels untouched`() {
        assertThat(calendarWeekdayLabels(sundayFirst, DayOfWeek.SUNDAY)).containsExactlyElementsIn(sundayFirst).inOrder()
    }
}
