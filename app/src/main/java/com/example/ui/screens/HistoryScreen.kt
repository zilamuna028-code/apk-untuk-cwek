package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.EnrichedPeriodEntry
import com.example.domain.model.MonthHistorySummary
import com.example.domain.model.PeriodEntry
import com.example.domain.util.SimpleDate
import com.example.ui.components.HealthEmptyState
import com.example.ui.components.StatusPill
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireTintMedium
import com.example.ui.theme.SapphireTintSoft
import com.example.ui.theme.SilverBlue
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverDivider
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelTintSoft
import java.util.Locale

@Composable
fun HistoryScreen(
    selectedYear: Int,
    availableYears: List<Int>,
    months: List<MonthHistorySummary>,
    expandedMonth: Int?,
    totalAllEntries: Int,
    onSelectYear: (Int) -> Unit,
    onToggleMonth: (Int) -> Unit,
    onAddInMonth: (SimpleDate) -> Unit,
    onEditEntry: (PeriodEntry) -> Unit,
    onDeleteEntry: (PeriodEntry) -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showYearDropdown by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val recordedMonthsCount = months.count { it.entries.isNotEmpty() }
    val filteredMonths = remember(months, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) {
            months
        } else {
            months.filter { m ->
                m.monthName.lowercase(Locale.ROOT).contains(q) ||
                    "${m.monthName} ${m.year}".lowercase(Locale.ROOT).contains(q) ||
                    m.entries.any { enriched ->
                        val e = enriched.entry
                        e.notes.lowercase(Locale.ROOT).contains(q) ||
                            SimpleDate.formatRangeIndonesian(e.startDate, e.endDate).lowercase(Locale.ROOT).contains(q) ||
                            e.startDate.toIsoString().contains(q)
                    }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Vibrant Midnight Navy -> Sapphire Blue Hero Summary Header
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MidnightNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MidnightNavy, SapphireBlue)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Riwayat Haid",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite
                            )
                            Text(
                                text = "$recordedMonthsCount dari 12 bulan tercatat pada $selectedYear",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (totalAllEntries > 0) PureWhite else PureWhite.copy(alpha = 0.16f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(enabled = totalAllEntries > 0, onClick = onExportCsv)
                                .testTag("export_csv_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = "Ekspor CSV",
                                    tint = if (totalAllEntries > 0) SapphireBlue else PureWhite.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "CSV",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (totalAllEntries > 0) SapphireBlue else PureWhite.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            // Year Dropdown (Sapphire Blue) + Search Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SapphireBlue,
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .clickable { showYearDropdown = true }
                                .testTag("history_year_dropdown")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = selectedYear.toString(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Pilih tahun",
                                    tint = PureWhite
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showYearDropdown,
                            onDismissRequest = { showYearDropdown = false }
                        ) {
                            availableYears.forEach { year ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Tahun $year",
                                            fontWeight = if (year == selectedYear) FontWeight.Bold else FontWeight.Normal,
                                            color = if (year == selectedYear) SapphireBlue else MidnightNavy
                                        )
                                    },
                                    onClick = {
                                        showYearDropdown = false
                                        onSelectYear(year)
                                    },
                                    modifier = Modifier.testTag("history_year_option_$year")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari bulan / catatan", color = SteelBlue) },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = SapphireBlue)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian", tint = SteelBlue)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SapphireBlue,
                            unfocusedBorderColor = SteelBlue.copy(alpha = 0.35f),
                            focusedContainerColor = PureWhite,
                            unfocusedContainerColor = SapphireTintSoft,
                            focusedTextColor = MidnightNavy,
                            unfocusedTextColor = MidnightNavy
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("history_search_input")
                    )
                }
            }

            if (filteredMonths.isEmpty()) {
                item {
                    HealthEmptyState(
                        title = "Hasil Tidak Ditemukan",
                        message = "Tidak ada bulan atau catatan yang cocok dengan kata kunci \"$searchQuery\".",
                        icon = Icons.Outlined.Search
                    )
                }
            } else {
                items(filteredMonths, key = { "${it.year}-${it.month}" }) { summary ->
                    MonthHistoryCard(
                        summary = summary,
                        isExpanded = expandedMonth == summary.month,
                        onToggle = { onToggleMonth(summary.month) },
                        onAddInMonth = {
                            onAddInMonth(SimpleDate(summary.year, summary.month, 1))
                        },
                        onEditEntry = onEditEntry,
                        onDeleteEntry = onDeleteEntry
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MonthHistoryCard(
    summary: MonthHistorySummary,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onAddInMonth: () -> Unit,
    onEditEntry: (PeriodEntry) -> Unit,
    onDeleteEntry: (PeriodEntry) -> Unit
) {
    val hasEntries = summary.entries.isNotEmpty()
    val hasOngoing = summary.entries.any { it.entry.isOngoing }

    val primaryLine = if (!hasEntries) {
        "Belum ada catatan."
    } else if (summary.entries.size == 1) {
        val e = summary.entries.first().entry
        SimpleDate.formatRangeIndonesian(e.startDate, e.endDate)
    } else {
        "${summary.entries.size} catatan haid tercatat"
    }

    val durationLine = if (hasEntries && summary.entries.size == 1) {
        val enriched = summary.entries.first()
        if (enriched.entry.isOngoing) {
            "Berlangsung • Hari ke-${enriched.durationDays}"
        } else {
            "Durasi: ${enriched.durationDays} hari"
        }
    } else {
        null
    }

    // Layered monochromatic blue contrast so every card stands out clearly (never washed-out white!)
    val cardBg = when {
        hasOngoing -> MidnightNavy
        hasEntries -> SapphireBlue
        isExpanded -> SapphireTintMedium
        else -> SteelTintSoft
    }
    val cardBorder = when {
        hasOngoing -> MidnightNavy
        hasEntries -> SapphireBlue
        isExpanded -> SapphireBlue.copy(alpha = 0.5f)
        else -> SteelBlue.copy(alpha = 0.22f)
    }
    val badgeBg = when {
        hasOngoing || hasEntries -> PureWhite.copy(alpha = 0.2f)
        isExpanded -> SapphireBlue
        else -> SteelBlue
    }
    val titleColor = if (hasOngoing || hasEntries) PureWhite else MidnightNavy
    val subtitleColor = when {
        hasOngoing || hasEntries -> PureWhite.copy(alpha = 0.9f)
        else -> SteelBlue
    }
    val chevronColor = if (hasOngoing || hasEntries) PureWhite else SteelBlue

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("history_month_row_${summary.month}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Distinct Month Initial Badge Pill
                    Box(
                        modifier = Modifier
                            .size(width = 50.dp, height = 46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = SimpleDate.shortMonthName(summary.month).uppercase(Locale.ROOT),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${summary.monthName.uppercase(Locale.ROOT)} ${summary.year}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = titleColor
                        )
                        Text(
                            text = primaryLine,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (hasEntries) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = subtitleColor
                        )
                        if (durationLine != null) {
                            Text(
                                text = durationLine,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Tutup detail bulan" else "Buka detail bulan",
                    tint = chevronColor
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!hasEntries) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, SilverBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Belum ada catatan menstruasi pada ${summary.monthName} ${summary.year}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelBlue
                                )
                                Button(
                                    onClick = onAddInMonth,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("add_in_month_${summary.month}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Catat Haid ${summary.monthName}", color = PureWhite)
                                }
                            }
                        }
                    } else {
                        summary.entries.forEach { enriched ->
                            HistoryEntryDetailBlock(
                                item = enriched,
                                onEdit = { onEditEntry(enriched.entry) },
                                onDelete = { onDeleteEntry(enriched.entry) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryDetailBlock(
    item: EnrichedPeriodEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val entry = item.entry
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, SilverBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = if (entry.isOngoing) "Berlangsung" else "Selesai",
                    containerColor = if (entry.isOngoing) MidnightNavy else SapphireTintSoft,
                    contentColor = if (entry.isOngoing) PureWhite else SapphireBlue
                )
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("history_edit_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit catatan",
                            tint = SapphireBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("history_delete_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus catatan",
                            tint = MidnightNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            DetailKeyValueRow("Tanggal Mulai", entry.startDate.formatFullIndonesian())
            DetailKeyValueRow(
                "Tanggal Selesai",
                entry.endDate?.formatFullIndonesian() ?: "Belum selesai"
            )
            DetailKeyValueRow("Durasi Haid", "${item.durationDays} hari")
            DetailKeyValueRow(
                "Jarak Siklus",
                item.cycleGapFromPreviousDays?.let { "$it hari dari haid sebelumnya" }
                    ?: "Belum tersedia"
            )
            if (entry.notes.isNotBlank()) {
                HorizontalDivider(color = SilverDivider)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Catatan Tambahan",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelBlue
                    )
                    Text(
                        text = entry.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MidnightNavy
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SteelBlue,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MidnightNavy,
            modifier = Modifier.weight(0.55f)
        )
    }
}
