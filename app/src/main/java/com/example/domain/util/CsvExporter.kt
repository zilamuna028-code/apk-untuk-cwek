package com.example.domain.util

import com.example.domain.model.PeriodEntry

object CsvExporter {

    fun buildCsv(entries: List<PeriodEntry>, today: SimpleDate = SimpleDate.today()): String {
        val enriched = PeriodAnalyticsCalculator.enrichEntries(entries, today)
        val sb = StringBuilder()
        sb.appendLine("Tanggal Mulai,Tanggal Selesai,Durasi (Hari),Jarak Siklus (Hari),Status,Catatan")

        for (item in enriched) {
            val e = item.entry
            val start = e.startDate.toIsoString()
            val end = e.endDate?.toIsoString() ?: ""
            val duration = item.durationDays.toString()
            val cycleGap = item.cycleGapFromPreviousDays?.toString() ?: ""
            val status = if (e.isOngoing) "Sedang berlangsung" else "Selesai"
            val notes = escapeCsv(e.notes)
            sb.appendLine("$start,$end,$duration,$cycleGap,${escapeCsv(status)},$notes")
        }
        return sb.toString()
    }

    /**
     * RFC-4180 CSV escaping with formula-injection protection for spreadsheet apps (Excel/Sheets).
     */
    private fun escapeCsv(raw: String): String {
        val trimmed = raw.replace("\r\n", " ").replace("\n", " ").replace("\r", " ")
        val neutralized = if (trimmed.isNotEmpty() && trimmed[0] in charArrayOf('=', '+', '-', '@', '\t')) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
