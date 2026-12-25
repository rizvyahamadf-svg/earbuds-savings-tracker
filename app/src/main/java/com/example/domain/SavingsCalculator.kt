package com.example.domain

import com.example.data.SavingsTransaction
import com.example.data.TransactionType
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.ceil

data class EarbudProgress(
    val savedAmount: Int,
    val targetAmount: Int,
    val progressFraction: Float,
    val percentage: Int,
    val remainingAmount: Int,
    val surplusAmount: Int,
    val isReadyToBuy: Boolean,
)

data class PurchaseEta(
    val remainingSavingDays: Int,
    val totalCalendarDays: Int,
    val estimatedDate: LocalDate,
    val isReached: Boolean,
)

data class WeekDayStatus(
    val date: LocalDate,
    val shortLabel: String,
    val isFriday: Boolean,
    val isToday: Boolean,
    val isFuture: Boolean,
    val hasDeposit: Boolean,
    val depositTotal: Int,
)

data class BalanceSummary(
    val totalSaved: Int,
    val totalDeposited: Int,
    val totalWithdrawn: Int,
)

object SavingsCalculator {
    private val dateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    private val currencyFormat: NumberFormat =
        NumberFormat.getIntegerInstance(Locale.US)

    fun formatBdt(amount: Int): String {
        val sign = if (amount < 0) "-" else ""
        return "${sign}৳${currencyFormat.format(kotlin.math.abs(amount))}"
    }

    fun formatPurchaseDate(date: LocalDate): String = date.format(dateFormatter)

    fun formatTransactionDate(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val date = Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
        return date.format(shortDateFormatter)
    }

    fun toLocalDate(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()

    fun calculateBalanceSummary(transactions: List<SavingsTransaction>): BalanceSummary {
        var deposited = 0
        var withdrawn = 0
        for (tx in transactions) {
            when (tx.type) {
                TransactionType.DEPOSIT -> deposited += tx.amount
                TransactionType.WITHDRAW -> withdrawn += tx.amount
            }
        }
        return BalanceSummary(
            totalSaved = (deposited - withdrawn).coerceAtLeast(0),
            totalDeposited = deposited,
            totalWithdrawn = withdrawn,
        )
    }

    fun calculateProgress(totalSaved: Int, targetAmount: Int): EarbudProgress {
        val safeTarget = targetAmount.coerceAtLeast(1)
        val safeSaved = totalSaved.coerceAtLeast(0)
        val fraction = (safeSaved.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
        val percentage = ((safeSaved.toDouble() / safeTarget.toDouble()) * 100.0)
            .toInt()
            .coerceIn(0, 100)
        val remaining = (safeTarget - safeSaved).coerceAtLeast(0)
        val surplus = (safeSaved - safeTarget).coerceAtLeast(0)
        return EarbudProgress(
            savedAmount = safeSaved,
            targetAmount = safeTarget,
            progressFraction = fraction,
            percentage = percentage,
            remainingAmount = remaining,
            surplusAmount = surplus,
            isReadyToBuy = safeSaved >= safeTarget,
        )
    }

    /**
     * Calculates the purchase ETA strictly excluding Fridays from saving days.
     *
     * - If today is Friday, saving starts on the next non-Friday (Saturday).
     * - If today is Sat–Thu and [hasSavedToday] is true, saving continues tomorrow (skipping Friday).
     * - If today is Sat–Thu and [hasSavedToday] is false, today counts as the first saving day.
     */
    fun calculateEta(
        totalSaved: Int,
        targetAmount: Int,
        dailyRate: Int,
        today: LocalDate,
        hasSavedToday: Boolean = false,
    ): PurchaseEta {
        val remaining = (targetAmount - totalSaved).coerceAtLeast(0)
        if (remaining == 0) {
            return PurchaseEta(
                remainingSavingDays = 0,
                totalCalendarDays = 0,
                estimatedDate = today,
                isReached = true,
            )
        }
        val safeRate = dailyRate.coerceAtLeast(1)
        val savingDaysNeeded = ceil(remaining.toDouble() / safeRate.toDouble()).toInt()

        var cursor = if (today.dayOfWeek == DayOfWeek.FRIDAY || hasSavedToday) {
            today.plusDays(1)
        } else {
            today
        }

        // Advance cursor until we find the exact day of the final saving deposit, skipping Fridays.
        var counted = 0
        var finalDate = cursor
        while (counted < savingDaysNeeded) {
            if (cursor.dayOfWeek != DayOfWeek.FRIDAY) {
                counted++
                finalDate = cursor
            }
            if (counted < savingDaysNeeded) {
                cursor = cursor.plusDays(1)
            }
        }

        val calendarDays = ChronoUnit.DAYS.between(today, finalDate).toInt().coerceAtLeast(0)
        return PurchaseEta(
            remainingSavingDays = savingDaysNeeded,
            totalCalendarDays = calendarDays,
            estimatedDate = finalDate,
            isReached = false,
        )
    }

    fun depositsByDate(
        transactions: List<SavingsTransaction>,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Map<LocalDate, Int> {
        val map = mutableMapOf<LocalDate, Int>()
        for (tx in transactions) {
            if (tx.type == TransactionType.DEPOSIT && tx.amount > 0) {
                val date = toLocalDate(tx.timestamp, zoneId)
                map[date] = (map[date] ?: 0) + tx.amount
            }
        }
        return map
    }

    /**
     * Builds the 7-day Bangladeshi week strip ordered SAT -> SUN -> MON -> TUE -> WED -> THU -> FRI.
     */
    fun calculateWeeklyStrip(
        transactions: List<SavingsTransaction>,
        today: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<WeekDayStatus> {
        val daysSinceSaturday = (today.dayOfWeek.value + 1) % 7
        val saturdayStart = today.minusDays(daysSinceSaturday.toLong())
        val depositsMap = depositsByDate(transactions, zoneId)
        val labels = listOf("SAT", "SUN", "MON", "TUE", "WED", "THU", "FRI")

        return (0..6).map { offset ->
            val date = saturdayStart.plusDays(offset.toLong())
            val isFriday = date.dayOfWeek == DayOfWeek.FRIDAY
            val total = depositsMap[date] ?: 0
            WeekDayStatus(
                date = date,
                shortLabel = labels[offset],
                isFriday = isFriday,
                isToday = date == today,
                isFuture = date.isAfter(today),
                hasDeposit = total > 0,
                depositTotal = total,
            )
        }
    }

    /**
     * Counts consecutive saving days (Sat–Thu) ending today (or the most recent saving day
     * if today hasn't had a deposit yet, or Thursday if today is Friday).
     * Skipping Friday NEVER breaks the streak.
     */
    fun calculateStreak(
        transactions: List<SavingsTransaction>,
        today: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Int {
        val depositDates = depositsByDate(transactions, zoneId).keys
        if (depositDates.isEmpty()) return 0

        var cursor = today
        // If today is Friday or user hasn't saved yet today, step back to the most recent Sat–Thu day.
        if (cursor.dayOfWeek == DayOfWeek.FRIDAY) {
            cursor = cursor.minusDays(1) // Thursday
        } else if (cursor !in depositDates) {
            cursor = cursor.minusDays(1)
            if (cursor.dayOfWeek == DayOfWeek.FRIDAY) {
                cursor = cursor.minusDays(1) // Skip Friday to Thursday
            }
        }

        var streak = 0
        while (true) {
            if (cursor.dayOfWeek == DayOfWeek.FRIDAY) {
                cursor = cursor.minusDays(1)
                continue
            }
            if (cursor in depositDates) {
                streak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }

    fun hasSavedOnDate(
        transactions: List<SavingsTransaction>,
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Boolean = transactions.any {
        it.type == TransactionType.DEPOSIT && it.amount > 0 && toLocalDate(it.timestamp, zoneId) == date
    }
}
