package com.example.domain.util

import com.example.domain.model.CycleAnalytics
import com.example.domain.model.CycleDataPoint
import com.example.domain.model.DashboardSummary
import com.example.domain.model.EnrichedPeriodEntry
import com.example.domain.model.MonthHistorySummary
import com.example.domain.model.PeriodEntry
import kotlin.math.roundToInt

object PeriodAnalyticsCalculator {

    fun enrichEntries(entries: List<PeriodEntry>, today: SimpleDate = SimpleDate.today()): List<EnrichedPeriodEntry> {
        val sortedAsc = entries.sortedBy { it.startDate }
        return sortedAsc.mapIndexed { index, entry ->
            val gap = if (index > 0) {
                val prev = sortedAsc[index - 1]
                prev.startDate.daysUntil(entry.startDate).takeIf { it > 0 }
            } else {
                null
            }
            EnrichedPeriodEntry(
                entry = entry,
                durationDays = entry.durationDays(today),
                cycleGapFromPreviousDays = gap
            )
        }
    }

    fun calculateAnalytics(
        entries: List<PeriodEntry>,
        today: SimpleDate = SimpleDate.today()
    ): CycleAnalytics {
        val sortedAsc = entries.sortedBy { it.startDate }
        val completed = sortedAsc.filter { !it.isOngoing }
        val avgDuration = if (completed.isNotEmpty()) {
            completed.map { it.durationDays(today) }.average()
        } else {
            null
        }

        val rawCycles = mutableListOf<Pair<PeriodEntry, Int>>()
        for (i in 1 until sortedAsc.size) {
            val prev = sortedAsc[i - 1]
            val current = sortedAsc[i]
            val gapDays = prev.startDate.daysUntil(current.startDate)
            if (gapDays > 0) {
                rawCycles.add(current to gapDays)
            }
        }

        val lengths = rawCycles.map { it.second }
        val avgCycle = if (lengths.isNotEmpty()) lengths.average() else null
        val shortest = lengths.minOrNull()
        val longest = lengths.maxOrNull()

        val cyclePoints = rawCycles.map { (entry, gapDays) ->
            CycleDataPoint(
                startDate = entry.startDate,
                endDate = entry.endDate,
                monthLabel = SimpleDate.shortMonthName(entry.startDate.month),
                year = entry.startDate.year,
                month = entry.startDate.month,
                cycleLengthDays = gapDays,
                durationDays = entry.durationDays(today),
                deltaFromAverage = avgCycle?.let { gapDays - it }
            )
        }

        return CycleAnalytics(
            totalEntries = sortedAsc.size,
            completedEntriesCount = completed.size,
            cycleCount = lengths.size,
            averageCycleDays = avgCycle,
            averageDurationDays = avgDuration,
            shortestCycleDays = shortest,
            longestCycleDays = longest,
            hasEnoughDataForCycle = lengths.isNotEmpty(),
            cycleHistory = cyclePoints
        )
    }

    fun calculateDashboard(
        entries: List<PeriodEntry>,
        today: SimpleDate = SimpleDate.today()
    ): DashboardSummary {
        val sortedDesc = entries.sortedByDescending { it.startDate }
        val lastEntry = sortedDesc.firstOrNull()
        val analytics = calculateAnalytics(entries, today)

        val isOngoing = lastEntry?.isOngoing == true
        val predictedStart = if (lastEntry != null && analytics.averageCycleDays != null) {
            lastEntry.startDate.plusDays(analytics.averageCycleDays.roundToInt())
        } else {
            null
        }
        val predictedSpan = (analytics.averageDurationDays?.roundToInt() ?: 5).coerceIn(1, 14)
        val predictedEnd = predictedStart?.plusDays(predictedSpan - 1)
        val daysUntilNext = predictedStart?.let { today.daysUntil(it) }

        val (statusTitle, statusSubtitle) = when {
            lastEntry == null -> "Belum Ada Catatan" to "Mulai catat hari pertama haid Anda untuk memantau siklus."
            isOngoing -> {
                val dayNum = lastEntry.durationDays(today)
                "Sedang Menstruasi" to "Hari ke-$dayNum sejak ${lastEntry.startDate.formatShortIndonesian()}"
            }
            daysUntilNext != null && daysUntilNext == 0 ->
                "Perkiraan Mulai Hari Ini" to "Berdasarkan rata-rata siklus ${analytics.averageCycleDays?.roundToInt()} hari"
            daysUntilNext != null && daysUntilNext > 0 ->
                "Fase Non-Menstruasi" to "Perkiraan haid berikutnya dalam $daysUntilNext hari"
            daysUntilNext != null && daysUntilNext < 0 ->
                "Melewati Perkiraan" to "Terlambat ${-daysUntilNext} hari dari rata-rata siklus Anda"
            else -> {
                val daysSince = lastEntry.startDate.daysUntil(today)
                if (daysSince >= 0) {
                    "Riwayat Tersimpan" to "$daysSince hari sejak haid terakhir dimulai"
                } else {
                    "Riwayat Tersimpan" to "Catatan terakhir pada ${lastEntry.startDate.formatShortIndonesian()}"
                }
            }
        }

        return DashboardSummary(
            statusTitle = statusTitle,
            statusSubtitle = statusSubtitle,
            isPeriodOngoing = isOngoing,
            lastEntry = lastEntry,
            lastDurationDays = lastEntry?.durationDays(today),
            averageCycleDays = analytics.averageCycleDays,
            averageDurationDays = analytics.averageDurationDays,
            predictedNextStart = predictedStart,
            predictedNextEnd = predictedEnd,
            daysUntilNextPeriod = daysUntilNext,
            totalEntries = entries.size
        )
    }

    fun buildYearHistory(
        year: Int,
        entries: List<PeriodEntry>,
        today: SimpleDate = SimpleDate.today()
    ): List<MonthHistorySummary> {
        val enriched = enrichEntries(entries, today)
        return (1..12).map { month ->
            val monthEntries = enriched
                .filter { it.entry.startDate.year == year && it.entry.startDate.month == month }
                .sortedBy { it.entry.startDate }
            MonthHistorySummary(
                year = year,
                month = month,
                monthName = SimpleDate.monthName(month),
                entries = monthEntries
            )
        }
    }

    fun availableYears(entries: List<PeriodEntry>, today: SimpleDate = SimpleDate.today()): List<Int> {
        val set = sortedSetOf<Int>()
        // Include standard recent & upcoming years plus every year actually recorded by user
        for (y in 2024..(today.year + 1)) {
            set.add(y)
        }
        entries.forEach { entry ->
            set.add(entry.startDate.year)
            entry.endDate?.let { set.add(it.year) }
        }
        return set.toList()
    }

    fun predictedDatesSet(
        dashboard: DashboardSummary
    ): Set<SimpleDate> {
        val start = dashboard.predictedNextStart ?: return emptySet()
        val end = dashboard.predictedNextEnd ?: start.plusDays(4)
        val result = mutableSetOf<SimpleDate>()
        var cursor = start
        var safety = 0
        while (cursor <= end && safety < 14) {
            result.add(cursor)
            cursor = cursor.plusDays(1)
            safety++
        }
        return result
    }

    /**
     * Validates a candidate period entry against existing user entries to prevent invalid ranges
     * and duplicate/overlapping records.
     */
    fun validateEntry(
        startDate: SimpleDate,
        endDate: SimpleDate?,
        notes: String,
        existingEntries: List<PeriodEntry>,
        editingId: String? = null
    ): String? {
        if (endDate != null && endDate < startDate) {
            return "Tanggal selesai tidak boleh lebih awal dari tanggal mulai."
        }
        if (endDate != null && startDate.daysUntil(endDate) + 1 > 30) {
            return "Durasi menstruasi tampak terlalu panjang (maksimal 30 hari per catatan)."
        }
        if (notes.length > 1000) {
            return "Catatan tambahan maksimal 1.000 karakter."
        }

        val others = existingEntries.filter { it.id != editingId }
        val exactDuplicate = others.any { it.startDate == startDate }
        if (exactDuplicate) {
            return "Sudah ada catatan haid dengan tanggal mulai ${startDate.formatShortIndonesian()}."
        }

        // Check overlap between ranges (ongoing entry occupies only its start day for overlap check unless another starts inside it)
        val today = SimpleDate.today()
        val candidateEnd = endDate ?: if (today >= startDate) today else startDate
        val overlap = others.firstOrNull { existing ->
            val existingEnd = existing.endDate ?: if (today >= existing.startDate) today else existing.startDate
            // Only flag overlap strictly if completed dates overlap or start falls inside completed range
            if (!existing.isOngoing && endDate != null) {
                startDate <= existingEnd && existing.startDate <= candidateEnd
            } else if (!existing.isOngoing && endDate == null) {
                startDate >= existing.startDate && startDate <= existingEnd
            } else if (existing.isOngoing && endDate != null) {
                existing.startDate >= startDate && existing.startDate <= endDate
            } else {
                false
            }
        }
        if (overlap != null) {
            return "Rentang tanggal bertumpuk dengan catatan ${SimpleDate.formatRangeIndonesian(overlap.startDate, overlap.endDate)}."
        }
        return null
    }
}
