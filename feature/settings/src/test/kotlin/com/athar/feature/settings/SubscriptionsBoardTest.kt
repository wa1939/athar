package com.athar.feature.settings

import com.athar.core.common.money.Money
import com.athar.core.designsystem.theme.AtharTint
import com.athar.core.domain.model.Cadence
import com.athar.core.domain.model.RecurringRule
import com.athar.core.domain.model.TxType
import com.google.common.truth.Truth.assertThat
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.YearMonth

/** Date logic behind the subscriptions ring calendar (Aurum wave 2). */
class SubscriptionsBoardTest {

    private val today = java.time.LocalDate.of(2026, 12, 25)
    private val december = YearMonth.of(2026, 12)

    private fun rule(
        id: String = "r1",
        name: String = "Rent",
        cadence: Cadence = Cadence.MONTHLY,
        dayOfMonth: Int? = 10,
        dayOfWeek: Int? = null,
        monthOfYear: Int? = null,
        lastRun: LocalDate? = null,
        nextRun: LocalDate = LocalDate(2026, 12, 10),
        active: Boolean = true,
        type: TxType = TxType.EXPENSE,
        currency: String = "SAR",
    ) = RecurringRule(
        id = id,
        displayName = name,
        merchant = name,
        amount = Money.ofMinor(5_500, currency),
        type = type,
        accountId = "acc",
        categoryId = null,
        cadence = cadence,
        dayOfMonth = dayOfMonth,
        dayOfWeek = dayOfWeek,
        monthOfYear = monthOfYear,
        nextRunDate = nextRun,
        lastRunDate = lastRun,
        isActive = active,
        notes = null,
        createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
    )

    @Test
    fun `monthly rule lands on its day and is clamped to the month length`() {
        val november = subscriptionOccurrences(listOf(rule(dayOfMonth = 31)), YearMonth.of(2026, 11), today)
        assertThat(november.single().date).isEqualTo(java.time.LocalDate.of(2026, 11, 30))
    }

    @Test
    fun `paid only when the run happened in this month on or after the due day and not in the future`() {
        val onTime = subscriptionOccurrences(listOf(rule(lastRun = LocalDate(2026, 12, 10))), december, today)
        val late = subscriptionOccurrences(listOf(rule(lastRun = LocalDate(2026, 12, 20))), december, today)
        val earlierMonth = subscriptionOccurrences(listOf(rule(lastRun = LocalDate(2026, 11, 10))), december, today)
        val future = subscriptionOccurrences(listOf(rule(dayOfMonth = 28, lastRun = LocalDate(2026, 12, 28))), december, today)
        assertThat(onTime.single().paid).isTrue()
        assertThat(late.single().paid).isTrue()
        assertThat(earlierMonth.single().paid).isFalse()
        assertThat(future.single().paid).isFalse()
    }

    @Test
    fun `weekly rule lands on every matching weekday of the month`() {
        // ISO dayOfWeek 5 = Friday. December 2026 has Fridays on 4, 11, 18, 25.
        val weekly = subscriptionOccurrences(listOf(rule(cadence = Cadence.WEEKLY, dayOfMonth = null, dayOfWeek = 5)), december, today)
        assertThat(weekly.map { it.date.dayOfMonth }).containsExactly(4, 11, 18, 25).inOrder()
    }

    @Test
    fun `yearly rule appears only in its month`() {
        val yearly = listOf(rule(cadence = Cadence.YEARLY, monthOfYear = 12, dayOfMonth = 1))
        assertThat(subscriptionOccurrences(yearly, december, today)).hasSize(1)
        assertThat(subscriptionOccurrences(yearly, YearMonth.of(2027, 1), today)).isEmpty()
    }

    @Test
    fun `inactive and income rules are not subscriptions`() {
        val rules = listOf(rule(id = "off", active = false), rule(id = "pay", type = TxType.INCOME))
        assertThat(subscriptionOccurrences(rules, december, today)).isEmpty()
    }

    @Test
    fun `two rules on one day become two occurrences for one calendar tile`() {
        val rules = listOf(rule(id = "a", dayOfMonth = 10), rule(id = "b", dayOfMonth = 10))
        assertThat(subscriptionOccurrences(rules, december, today)).hasSize(2)
    }

    @Test
    fun `quarterly rule anchored in november lands in february may august and november, never december`() {
        val quarterly = rule(cadence = Cadence.QUARTERLY, dayOfMonth = 15, nextRun = LocalDate(2026, 11, 15))
        val hits = (1..12).flatMap { m -> subscriptionOccurrences(listOf(quarterly), YearMonth.of(2027, m), today).map { it.date } }
        assertThat(hits).containsExactly(
            java.time.LocalDate.of(2027, 2, 15),
            java.time.LocalDate.of(2027, 5, 15),
            java.time.LocalDate.of(2027, 8, 15),
            java.time.LocalDate.of(2027, 11, 15),
        ).inOrder()
        assertThat(subscriptionOccurrences(listOf(quarterly), YearMonth.of(2026, 12), today)).isEmpty()
        assertThat(subscriptionOccurrences(listOf(quarterly), YearMonth.of(2026, 11), today).single().date)
            .isEqualTo(java.time.LocalDate.of(2026, 11, 15))
    }

    @Test
    fun `monthly day 31 lands on february 29 in the 2028 leap year`() {
        val february = subscriptionOccurrences(listOf(rule(dayOfMonth = 31)), YearMonth.of(2028, 2), today)
        assertThat(february.single().date).isEqualTo(java.time.LocalDate.of(2028, 2, 29))
    }

    @Test
    fun `tint index stays in range for an Int MIN_VALUE hash code`() {
        // "polygenelubricants" is the classic String whose hashCode is exactly Int.MIN_VALUE.
        val size = AtharTint.entries.size
        assertThat("polygenelubricants".hashCode()).isEqualTo(Int.MIN_VALUE)
        val index = tintIndexFor("polygenelubricants", size)
        assertThat(index).isEqualTo(Math.floorMod(Int.MIN_VALUE, size))
        assertThat(index).isAtLeast(0)
        assertThat(index).isLessThan(size)
    }

    @Test
    fun `hero keeps the current month remainder and withholds it for a past month`() {
        val rules = listOf(rule(dayOfMonth = 10), rule(id = "b", dayOfMonth = 20))
        val current = subscriptionOccurrences(rules, december, today)
        val hero = subscriptionsHero(current, isCurrentMonth = true, displayCurrency = "SAR")
        assertThat(hero).isNotNull()
        assertThat(hero!!.remaining).isEqualTo(BigDecimal("110.00"))
        assertThat(hero.paidCount).isEqualTo(0)
        assertThat(hero.total).isEqualTo(2)
        assertThat(hero.otherCount).isEqualTo(0)
    }

    @Test
    fun `past month hero is withheld because the single lastRunDate cannot vouch for history`() {
        val november = YearMonth.of(2026, 11)
        // The rule ran in December; viewed from December, November's tile cannot be proven paid.
        val occurrences = subscriptionOccurrences(listOf(rule(lastRun = LocalDate(2026, 12, 10))), november, today)
        assertThat(occurrences.single().paid).isFalse()
        assertThat(subscriptionsHero(occurrences, isCurrentMonth = false, displayCurrency = "SAR")).isNull()
    }

    @Test
    fun `hero separates other-currency subscriptions from the display-currency remainder`() {
        val rules = listOf(rule(dayOfMonth = 10), rule(id = "usd", dayOfMonth = 20, currency = "USD"))
        val hero = subscriptionsHero(subscriptionOccurrences(rules, december, today), isCurrentMonth = true, displayCurrency = "SAR")
        assertThat(hero!!.remaining).isEqualTo(BigDecimal("55.00"))
        assertThat(hero.otherCount).isEqualTo(1)
        assertThat(hero.total).isEqualTo(2)
    }

    @Test
    fun `initials take the first letter of the first two words or the first two letters`() {
        assertThat(initials("Netflix")).isEqualTo("NE")
        assertThat(initials("Saudi Electric Company")).isEqualTo("SE")
        assertThat(initials("  ")).isEqualTo("•")
    }
}
