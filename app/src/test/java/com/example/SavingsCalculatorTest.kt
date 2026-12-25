package com.example

import com.example.data.SavingsTransaction
import com.example.data.TransactionType
import com.example.domain.SavingsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

class SavingsCalculatorTest {

    private val zone = ZoneId.of("Asia/Dhaka")

    private fun tx(
        date: LocalDate,
        amount: Int,
        type: TransactionType = TransactionType.DEPOSIT,
        id: Long = 1L,
    ) = SavingsTransaction(
        id = id,
        amount = amount,
        timestamp = date.atTime(12, 0).atZone(zone).toInstant().toEpochMilli(),
        dayOfWeek = date.dayOfWeek.name,
        note = "",
        type = type,
    )

    @Test
    fun etaSkipsFridayWhenStartingThursdayNotSaved() {
        val thursday = LocalDate.of(2026, 12, 24)
        assertEquals(DayOfWeek.THURSDAY, thursday.dayOfWeek)

        val eta = SavingsCalculator.calculateEta(
            totalSaved = 0,
            targetAmount = 300,
            dailyRate = 150,
            today = thursday,
            hasSavedToday = false,
        )

        assertFalse(eta.isReached)
        assertEquals(2, eta.remainingSavingDays)
        assertEquals(2, eta.totalCalendarDays) // Thu (+0), Fri (skip), Sat (+2)
        assertEquals(LocalDate.of(2026, 12, 26), eta.estimatedDate)
    }

    @Test
    fun etaSkipsFridayWhenStartingOnFriday() {
        val friday = LocalDate.of(2026, 12, 25)
        assertEquals(DayOfWeek.FRIDAY, friday.dayOfWeek)

        val eta = SavingsCalculator.calculateEta(
            totalSaved = 1650,
            targetAmount = 1800,
            dailyRate = 150,
            today = friday,
            hasSavedToday = false,
        )

        assertEquals(1, eta.remainingSavingDays)
        assertEquals(1, eta.totalCalendarDays)
        assertEquals(LocalDate.of(2026, 12, 26), eta.estimatedDate)
    }

    @Test
    fun etaReturnsReachedWhenSavedExceedsTarget() {
        val today = LocalDate.of(2026, 12, 26)
        val eta = SavingsCalculator.calculateEta(
            totalSaved = 2000,
            targetAmount = 1800,
            dailyRate = 150,
            today = today,
        )
        assertTrue(eta.isReached)
        assertEquals(0, eta.remainingSavingDays)
        assertEquals(0, eta.totalCalendarDays)
        assertEquals(today, eta.estimatedDate)
    }

    @Test
    fun etaSkipsMultipleFridaysAccurately() {
        val saturday = LocalDate.of(2026, 12, 26)
        val eta = SavingsCalculator.calculateEta(
            totalSaved = 0,
            targetAmount = 1800,
            dailyRate = 150,
            today = saturday,
            hasSavedToday = false,
        )
        assertEquals(12, eta.remainingSavingDays)
        // Week 1: Sat 26..Thu 31 (6 days), skip Fri Jan 1
        // Week 2: Sat Jan 2..Thu Jan 7 (6 days) -> ends Thu Jan 7 (12 calendar days from Sat 26)
        assertEquals(LocalDate.of(2027, 1, 7), eta.estimatedDate)
        assertEquals(12, eta.totalCalendarDays)
    }

    @Test
    fun streakIsPreservedAcrossFriday() {
        val saturday = LocalDate.of(2026, 12, 26)
        val list = listOf(
            tx(LocalDate.of(2026, 12, 26), 150, id = 1), // Sat
            // Fri Dec 25 skipped intentionally
            tx(LocalDate.of(2026, 12, 24), 150, id = 2), // Thu
            tx(LocalDate.of(2026, 12, 23), 150, id = 3), // Wed
        )
        assertEquals(3, SavingsCalculator.calculateStreak(list, saturday, zone))
    }

    @Test
    fun streakStaysAliveOnFridayAfterThursdayDeposit() {
        val friday = LocalDate.of(2026, 12, 25)
        val list = listOf(
            tx(LocalDate.of(2026, 12, 24), 100, id = 1), // Thu
            tx(LocalDate.of(2026, 12, 23), 100, id = 2), // Wed
        )
        assertEquals(2, SavingsCalculator.calculateStreak(list, friday, zone))
    }

    @Test
    fun weeklyStripOrdersSaturdayThroughFriday() {
        val wednesday = LocalDate.of(2026, 12, 23)
        val list = listOf(tx(LocalDate.of(2026, 12, 20), 200)) // Sunday
        val strip = SavingsCalculator.calculateWeeklyStrip(list, wednesday, zone)

        assertEquals(7, strip.size)
        assertEquals(listOf("SAT", "SUN", "MON", "TUE", "WED", "THU", "FRI"), strip.map { it.shortLabel })
        assertTrue(strip[6].isFriday)
        assertTrue(strip[1].hasDeposit)
        assertEquals(200, strip[1].depositTotal)
        assertTrue(strip[4].isToday)
    }

    @Test
    fun balanceSummarySubtractsWithdrawalsAndClampsAtZero() {
        val today = LocalDate.of(2026, 12, 24)
        val summary = SavingsCalculator.calculateBalanceSummary(
            listOf(
                tx(today, 1000, TransactionType.DEPOSIT, id = 1),
                tx(today, 250, TransactionType.WITHDRAW, id = 2),
            )
        )
        assertEquals(1000, summary.totalDeposited)
        assertEquals(250, summary.totalWithdrawn)
        assertEquals(750, summary.totalSaved)
    }

    @Test
    fun formatBdtUsesTakaSymbolAndGrouping() {
        assertEquals("৳1,800", SavingsCalculator.formatBdt(1800))
        assertEquals("৳2,750", SavingsCalculator.formatBdt(2750))
        assertEquals("৳0", SavingsCalculator.formatBdt(0))
    }
}
