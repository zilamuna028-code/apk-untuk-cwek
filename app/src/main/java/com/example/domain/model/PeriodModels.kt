package com.example.domain.model

import com.example.domain.util.SimpleDate

enum class AppTab(val route: String, val label: String) {
    HOME("beranda", "Beranda"),
    CALENDAR("kalender", "Kalender"),
    LOG("catat", "Catat Haid"),
    HISTORY("riwayat", "Riwayat"),
    ANALYSIS("analisis", "Analisis")
}

data class AuthSession(
    val userId: String,
    val email: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochSeconds: Long
)

data class PeriodEntry(
    val id: String,
    val userId: String,
    val startDate: SimpleDate,
    val endDate: SimpleDate?,
    val notes: String = "",
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val isOngoing: Boolean get() = endDate == null

    fun durationDays(today: SimpleDate = SimpleDate.today()): Int {
        val targetEnd = endDate ?: today
        return (startDate.daysUntil(targetEnd) + 1).coerceAtLeast(1)
    }

    fun containsDate(date: SimpleDate, today: SimpleDate = SimpleDate.today()): Boolean {
        val effectiveEnd = endDate ?: if (today >= startDate) today else startDate
        return date >= startDate && date <= effectiveEnd
    }
}

data class EnrichedPeriodEntry(
    val entry: PeriodEntry,
    val durationDays: Int,
    val cycleGapFromPreviousDays: Int?
)

data class CycleDataPoint(
    val startDate: SimpleDate,
    val endDate: SimpleDate?,
    val monthLabel: String,
    val year: Int,
    val month: Int,
    val cycleLengthDays: Int,
    val durationDays: Int,
    val deltaFromAverage: Double?
)

data class DashboardSummary(
    val statusTitle: String,
    val statusSubtitle: String,
    val isPeriodOngoing: Boolean,
    val lastEntry: PeriodEntry?,
    val lastDurationDays: Int?,
    val averageCycleDays: Double?,
    val averageDurationDays: Double?,
    val predictedNextStart: SimpleDate?,
    val predictedNextEnd: SimpleDate?,
    val daysUntilNextPeriod: Int?,
    val totalEntries: Int
)

data class CycleAnalytics(
    val totalEntries: Int,
    val completedEntriesCount: Int,
    val cycleCount: Int,
    val averageCycleDays: Double?,
    val averageDurationDays: Double?,
    val shortestCycleDays: Int?,
    val longestCycleDays: Int?,
    val hasEnoughDataForCycle: Boolean,
    val cycleHistory: List<CycleDataPoint>
)

data class MonthHistorySummary(
    val year: Int,
    val month: Int,
    val monthName: String,
    val entries: List<EnrichedPeriodEntry>
)

sealed interface PeriodFormMode {
    data class Create(val prefillDate: SimpleDate? = null) : PeriodFormMode
    data class Edit(val entry: PeriodEntry) : PeriodFormMode
}
