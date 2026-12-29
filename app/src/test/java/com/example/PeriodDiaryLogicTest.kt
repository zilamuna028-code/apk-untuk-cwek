package com.example

import com.example.domain.model.PeriodEntry
import com.example.domain.util.CsvExporter
import com.example.domain.util.PeriodAnalyticsCalculator
import com.example.domain.util.SimpleDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PeriodDiaryLogicTest {

    @Test
    fun simpleDate_roundTripAndLeapYear() {
        val date = SimpleDate(2024, 2, 29)
        assertEquals("2024-02-29", date.toIsoString())
        assertEquals(date, SimpleDate.parseIso("2024-02-29"))
        assertEquals(date, SimpleDate.fromEpochDay(date.toEpochDay()))
        assertEquals(SimpleDate(2024, 3, 1), date.plusDays(1))
        assertEquals(29, SimpleDate.daysInMonth(2024, 2))
        assertEquals(28, SimpleDate.daysInMonth(2026, 2))
    }

    @Test
    fun analytics_emptyEntriesReportsUnavailable() {
        val analytics = PeriodAnalyticsCalculator.calculateAnalytics(emptyList(), SimpleDate(2026, 4, 15))
        assertEquals(0, analytics.totalEntries)
        assertEquals(false, analytics.hasEnoughDataForCycle)
        assertNull(analytics.averageCycleDays)
        assertNull(analytics.shortestCycleDays)
        assertNull(analytics.longestCycleDays)
    }

    @Test
    fun analytics_calculatesActualCyclesAndPrediction() {
        val entries = listOf(
            PeriodEntry("1", "u1", SimpleDate(2026, 1, 5), SimpleDate(2026, 1, 10)),
            PeriodEntry("2", "u1", SimpleDate(2026, 2, 3), SimpleDate(2026, 2, 8)),
            PeriodEntry("3", "u1", SimpleDate(2026, 3, 4), SimpleDate(2026, 3, 9))
        )
        val analytics = PeriodAnalyticsCalculator.calculateAnalytics(entries, SimpleDate(2026, 3, 20))
        assertTrue(analytics.hasEnoughDataForCycle)
        assertEquals(2, analytics.cycleCount)
        // Jan 5 -> Feb 3 = 29 days, Feb 3 -> Mar 4 = 29 days (2026 non-leap)
        assertEquals(29, analytics.shortestCycleDays)
        assertEquals(29, analytics.longestCycleDays)
        assertEquals(29.0, analytics.averageCycleDays ?: 0.0, 0.01)
        assertEquals(6.0, analytics.averageDurationDays ?: 0.0, 0.01)

        val dashboard = PeriodAnalyticsCalculator.calculateDashboard(entries, SimpleDate(2026, 3, 20))
        assertEquals(SimpleDate(2026, 4, 2), dashboard.predictedNextStart)
        assertEquals(SimpleDate(2026, 4, 7), dashboard.predictedNextEnd)
        assertEquals(13, dashboard.daysUntilNextPeriod)
    }

    @Test
    fun yearHistory_containsAllTwelveMonthsWithoutInventedData() {
        val entries = listOf(
            PeriodEntry("1", "u1", SimpleDate(2026, 1, 5), SimpleDate(2026, 1, 10)),
            PeriodEntry("2", "u1", SimpleDate(2026, 4, 1), SimpleDate(2026, 4, 6))
        )
        val year2026 = PeriodAnalyticsCalculator.buildYearHistory(2026, entries, SimpleDate(2026, 4, 10))
        assertEquals(12, year2026.size)
        assertEquals(1, year2026[0].entries.size) // Januari
        assertEquals(0, year2026[1].entries.size) // Februari
        assertEquals(0, year2026[2].entries.size) // Maret
        assertEquals(1, year2026[3].entries.size) // April
    }

    @Test
    fun validation_preventsInvalidDatesAndDuplicates() {
        val existing = listOf(
            PeriodEntry("1", "u1", SimpleDate(2026, 1, 5), SimpleDate(2026, 1, 10))
        )
        assertNotNull(
            PeriodAnalyticsCalculator.validateEntry(
                startDate = SimpleDate(2026, 1, 10),
                endDate = SimpleDate(2026, 1, 8),
                notes = "",
                existingEntries = existing
            )
        )
        assertNotNull(
            PeriodAnalyticsCalculator.validateEntry(
                startDate = SimpleDate(2026, 1, 5),
                endDate = SimpleDate(2026, 1, 9),
                notes = "",
                existingEntries = existing
            )
        )
        assertNull(
            PeriodAnalyticsCalculator.validateEntry(
                startDate = SimpleDate(2026, 1, 5),
                endDate = SimpleDate(2026, 1, 11),
                notes = "Edited",
                existingEntries = existing,
                editingId = "1"
            )
        )
    }

    @Test
    fun csvExporter_neutralizesSpreadsheetFormulas() {
        val entries = listOf(
            PeriodEntry("1", "u1", SimpleDate(2026, 1, 5), SimpleDate(2026, 1, 10), notes = "=SUM(A1:A2)")
        )
        val csv = CsvExporter.buildCsv(entries, SimpleDate(2026, 1, 12))
        assertTrue(csv.contains("\"'=SUM(A1:A2)\""))
    }
}
