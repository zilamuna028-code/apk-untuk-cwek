package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.PeriodEntry
import com.example.domain.util.SimpleDate
import com.example.ui.components.DiaryCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BackgroundIce
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireTintMedium
import com.example.ui.theme.SapphireTintSoft
import com.example.ui.theme.SilverBlue
import com.example.ui.theme.SilverDivider
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelTintSoft

@Composable
fun CalendarScreen(
    year: Int,
    month: Int,
    today: SimpleDate,
    entries: List<PeriodEntry>,
    predictedDates: Set<SimpleDate>,
    selectedDate: SimpleDate?,
    availableYears: List<Int>,
    onNavigateMonth: (Int) -> Unit,
    onSelectYearMonth: (Int, Int) -> Unit,
    onSelectDate: (SimpleDate) -> Unit,
    onAddOnDate: (SimpleDate) -> Unit,
    onEditEntry: (PeriodEntry) -> Unit,
    onDeleteEntry: (PeriodEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var showYearMenu by remember { mutableStateOf(false) }

    val daysInMonth = SimpleDate.daysInMonth(year, month)
    val firstDayOfMonth = SimpleDate(year, month, 1)
    val leadingBlanks = firstDayOfMonth.dayOfWeekMondayBased() - 1
    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7

    val activeDate = selectedDate ?: if (today.year == year && today.month == month) today else firstDayOfMonth
    val selectedEntry = remember(activeDate, entries, today) {
        entries.firstOrNull { it.containsDate(activeDate, today) }
    }
    val isSelectedPredicted = activeDate in predictedDates && selectedEntry == null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeader(
                    title = "Kalender Siklus",
                    subtitle = "Pantau riwayat menstruasi dan perkiraan siklus berikutnya."
                )
            }

            item {
                DiaryCard(cornerRadius = 20.dp, elevation = 2.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onNavigateMonth(-1) },
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "Bulan sebelumnya",
                                    tint = MidnightNavy
                                )
                            }

                            Box {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SapphireTintSoft,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable { showYearMenu = true }
                                        .testTag("calendar_year_picker")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${SimpleDate.monthName(month)} $year",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MidnightNavy
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDropDown,
                                            contentDescription = "Pilih tahun",
                                            tint = SapphireBlue
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showYearMenu,
                                    onDismissRequest = { showYearMenu = false }
                                ) {
                                    availableYears.forEach { yr ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "Tahun $yr",
                                                    color = if (yr == year) SapphireBlue else MidnightNavy,
                                                    fontWeight = if (yr == year) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                showYearMenu = false
                                                onSelectYearMonth(yr, month)
                                            }
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onNavigateMonth(1) },
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Bulan berikutnya",
                                    tint = MidnightNavy
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            SimpleDate.WEEKDAY_SHORT.forEach { dayName ->
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = SteelBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (row in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (col in 0 until 7) {
                                        val cellIndex = row * 7 + col
                                        val dayNum = cellIndex - leadingBlanks + 1
                                        if (dayNum in 1..daysInMonth) {
                                            val cellDate = SimpleDate(year, month, dayNum)
                                            val matchingEntry = entries.firstOrNull { it.containsDate(cellDate, today) }
                                            val isPeriod = matchingEntry != null
                                            val isPredicted = !isPeriod && cellDate in predictedDates
                                            val isToday = cellDate == today
                                            val isSelected = cellDate == activeDate

                                            CalendarDayCell(
                                                day = dayNum,
                                                isPeriod = isPeriod,
                                                isOngoingPeriod = matchingEntry?.isOngoing == true && isPeriod,
                                                isPredicted = isPredicted,
                                                isToday = isToday,
                                                isSelected = isSelected,
                                                onClick = { onSelectDate(cellDate) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = SilverDivider)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = SapphireBlue, borderColor = SapphireBlue, label = "Haid")
                            LegendDot(color = SapphireTintMedium, borderColor = SteelBlue, label = "Prediksi")
                            LegendDot(color = PureWhite, borderColor = MidnightNavy, label = "Hari Ini")
                        }
                    }
                }
            }

            // Selected date detail card
            item {
                DiaryCard(
                    containerColor = PureWhite,
                    borderColor = when {
                        selectedEntry != null -> SapphireBlue.copy(alpha = 0.4f)
                        isSelectedPredicted -> SteelBlue.copy(alpha = 0.35f)
                        else -> SilverDivider
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeDate.formatFullIndonesian(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MidnightNavy
                            )
                            when {
                                selectedEntry?.isOngoing == true ->
                                    StatusPill("Berlangsung", MidnightNavy, PureWhite)
                                selectedEntry != null ->
                                    StatusPill("Tercatat Haid", SapphireTintSoft, SapphireBlue)
                                isSelectedPredicted ->
                                    StatusPill("Prediksi", SteelTintSoft, SteelBlue)
                                else ->
                                    StatusPill("Kosong", BackgroundIce, SteelBlue)
                            }
                        }

                        if (selectedEntry != null) {
                            Text(
                                text = SimpleDate.formatRangeIndonesian(selectedEntry.startDate, selectedEntry.endDate),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MidnightNavy
                            )
                            Text(
                                text = "Durasi: ${selectedEntry.durationDays(today)} hari" +
                                    if (selectedEntry.isOngoing) " (masih berlangsung)" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlue
                            )
                            if (selectedEntry.notes.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = BackgroundIce,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = selectedEntry.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MidnightNavy,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Button(
                                    onClick = { onEditEntry(selectedEntry) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("calendar_edit_entry_button")
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Edit Catatan")
                                }
                                IconButton(
                                    onClick = { onDeleteEntry(selectedEntry) },
                                    modifier = Modifier.testTag("calendar_delete_entry_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Hapus catatan",
                                        tint = MidnightNavy
                                    )
                                }
                            }
                        } else if (isSelectedPredicted) {
                            Text(
                                text = "Tanggal ini berada dalam perkiraan siklus berikutnya berdasarkan rata-rata data aktual Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlue
                            )
                            Button(
                                onClick = { onAddOnDate(activeDate) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("calendar_add_predicted_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Catat Haid")
                            }
                        } else {
                            Text(
                                text = "Belum ada catatan menstruasi pada tanggal ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlue
                            )
                            Button(
                                onClick = { onAddOnDate(activeDate) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("calendar_add_date_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Catat Haid")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    isPeriod: Boolean,
    isOngoingPeriod: Boolean,
    isPredicted: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isOngoingPeriod -> MidnightNavy
        isPeriod -> SapphireBlue
        isPredicted -> SapphireTintMedium
        else -> Color.Transparent
    }
    val borderColor = when {
        isSelected && (isPeriod || isOngoingPeriod) -> SilverBlue
        isSelected -> SapphireBlue
        isToday -> MidnightNavy
        isPredicted -> SteelBlue.copy(alpha = 0.45f)
        else -> Color.Transparent
    }
    val textColor = when {
        isOngoingPeriod || isPeriod -> PureWhite
        isPredicted -> SapphireBlue
        isToday -> MidnightNavy
        else -> MidnightNavy
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(
                        width = if (isSelected) 2.2.dp else 1.5.dp,
                        color = borderColor,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isPeriod || isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = textColor
            )
            if (isToday) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (isPeriod || isOngoingPeriod) PureWhite else MidnightNavy)
                )
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    borderColor: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.2.dp, borderColor, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SteelBlue
        )
    }
}
