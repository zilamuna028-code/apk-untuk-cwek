package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.DashboardSummary
import com.example.domain.model.PeriodEntry
import com.example.domain.util.SimpleDate
import com.example.ui.components.AppBrandMark
import com.example.ui.components.CycleProgressRing
import com.example.ui.components.DiaryCard
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BloodRedBorder
import com.example.ui.theme.BloodRedCardTint
import com.example.ui.theme.BloodRedDark
import com.example.ui.theme.CardNavyTint
import com.example.ui.theme.CardPredictionTint
import com.example.ui.theme.CardSapphireTint
import com.example.ui.theme.CardSteelTint
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyTintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireTintMedium
import com.example.ui.theme.SapphireTintSoft
import com.example.ui.theme.SilverBlue
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelTintSoft
import java.util.Locale

@Composable
fun DashboardScreen(
    userEmail: String,
    dashboard: DashboardSummary,
    isLoading: Boolean,
    dataError: String?,
    onLogPeriodClick: () -> Unit,
    onEditEntry: (PeriodEntry) -> Unit,
    onOpenHistory: () -> Unit,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountMenu by remember { mutableStateOf(false) }

    val ringProgress = remember(dashboard) {
        when {
            dashboard.isPeriodOngoing -> {
                val elapsed = dashboard.lastDurationDays ?: 1
                val avgDur = (dashboard.averageDurationDays ?: 5.0).toFloat().coerceAtLeast(1f)
                (elapsed / avgDur).coerceIn(0.15f, 1f)
            }
            dashboard.predictedNextStart != null && dashboard.averageCycleDays != null -> {
                val cycleLen = dashboard.averageCycleDays.toFloat().coerceAtLeast(1f)
                val daysLeft = (dashboard.daysUntilNextPeriod ?: 0).coerceAtLeast(0).toFloat()
                ((cycleLen - daysLeft) / cycleLen).coerceIn(0.08f, 1f)
            }
            else -> 0.12f
        }
    }

    val ringValue = when {
        dashboard.isPeriodOngoing -> "H-${dashboard.lastDurationDays ?: 1}"
        dashboard.daysUntilNextPeriod != null && dashboard.daysUntilNextPeriod >= 0 -> "${dashboard.daysUntilNextPeriod}"
        dashboard.daysUntilNextPeriod != null && dashboard.daysUntilNextPeriod < 0 -> "+${-dashboard.daysUntilNextPeriod}"
        else -> "—"
    }

    val ringLabel = when {
        dashboard.isPeriodOngoing -> "hari haid"
        dashboard.daysUntilNextPeriod != null && dashboard.daysUntilNextPeriod >= 0 -> "hari lagi"
        dashboard.daysUntilNextPeriod != null && dashboard.daysUntilNextPeriod < 0 -> "terlambat"
        else -> "belum ada"
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AppBrandMark(size = 42.dp)
                        Column {
                            Text(
                                text = "My Period Diary",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MidnightNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = SimpleDate.today().formatFullIndonesian(),
                                style = MaterialTheme.typography.labelMedium,
                                color = SteelBlue
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("dashboard_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Muat ulang data",
                                tint = SteelBlue
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showAccountMenu = true },
                                modifier = Modifier.testTag("account_menu_button")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SapphireTintSoft,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Settings,
                                            contentDescription = "Profil dan pengaturan",
                                            tint = SapphireBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            DropdownMenu(
                                expanded = showAccountMenu,
                                onDismissRequest = { showAccountMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = "My Period Diary",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MidnightNavy
                                            )
                                            Text(
                                                text = userEmail,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SteelBlue
                                            )
                                        }
                                    },
                                    onClick = {},
                                    enabled = false
                                )
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = null,
                                            tint = MidnightNavy
                                        )
                                    },
                                    text = { Text("Keluar Akun", color = MidnightNavy) },
                                    onClick = {
                                        showAccountMenu = false
                                        onSignOut()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape),
                        color = SapphireBlue,
                        trackColor = SapphireTintMedium
                    )
                }
            }

            if (dataError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NavyTintSoft,
                        border = BorderStroke(1.dp, MidnightNavy.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = dataError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MidnightNavy,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Status Card — Layered Midnight Navy to Sapphire Blue gradient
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
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                text = when {
                                    dashboard.isPeriodOngoing -> "Sedang Berlangsung"
                                    dashboard.lastEntry == null -> "Belum Ada Data"
                                    else -> "Status Siklus"
                                },
                                containerColor = PureWhite.copy(alpha = 0.16f),
                                contentColor = PureWhite
                            )
                            Text(
                                text = dashboard.statusTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite
                            )
                            Text(
                                text = dashboard.statusSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.84f)
                            )
                            if (dashboard.lastEntry != null) {
                                Text(
                                    text = "Mulai: ${dashboard.lastEntry.startDate.formatShortIndonesian()} • Durasi: ${dashboard.lastDurationDays ?: 1} hari",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SilverBlue
                                )
                            }
                        }

                        CycleProgressRing(
                            progress = ringProgress,
                            isOngoing = dashboard.isPeriodOngoing,
                            centerValue = ringValue,
                            centerLabel = ringLabel,
                            size = 92.dp
                        )
                    }
                }
            }

            // Primary Action: Sapphire Blue "+ Catat Haid" Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onLogPeriodClick,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("dashboard_log_period_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Catat Haid",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite
                        )
                    }

                    if (dashboard.isPeriodOngoing && dashboard.lastEntry != null) {
                        OutlinedButton(
                            onClick = { onEditEntry(dashboard.lastEntry) },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SapphireBlue.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .heightIn(min = 54.dp)
                                .testTag("mark_period_finished_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = SapphireBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Selesai", color = SapphireBlue)
                        }
                    }
                }
            }

            // Prediction Card — Lively Sapphire-tinted card with solid badge
            item {
                DiaryCard(
                    containerColor = CardPredictionTint,
                    borderColor = SapphireBlue.copy(alpha = 0.34f),
                    elevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SapphireBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventRepeat,
                                contentDescription = "Prediksi menstruasi berikutnya",
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Prediksi Menstruasi Berikutnya",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = SapphireBlue
                            )
                            Text(
                                text = dashboard.predictedNextStart?.formatFullIndonesian() ?: "Data belum tersedia",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MidnightNavy
                            )
                            Text(
                                text = if (dashboard.predictedNextStart != null) {
                                    val days = dashboard.daysUntilNextPeriod ?: 0
                                    when {
                                        days > 0 -> "$days hari menuju menstruasi berikutnya"
                                        days == 0 -> "Diperkirakan mulai hari ini"
                                        else -> "Melewati perkiraan ${-days} hari"
                                    }
                                } else {
                                    "Catat minimal 2 periode haid untuk mengaktifkan prediksi otomatis."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SteelBlue
                            )
                        }
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ringkasan Kesehatan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MidnightNavy
                    )
                    Text(
                        text = "Data Aktual",
                        style = MaterialTheme.typography.labelSmall,
                        color = SapphireBlue
                    )
                }
            }

            // 4 Statistics Cards in 2-Column Grid
            item {
                val last = dashboard.lastEntry
                val avgCycleText = dashboard.averageCycleDays?.let {
                    String.format(Locale.US, "%.1f hari", it)
                } ?: "—"

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "Haid Terakhir",
                            value = last?.startDate?.formatShortIndonesian() ?: "—",
                            subtitle = last?.let {
                                if (it.isOngoing) "Sedang berlangsung" else "Selesai ${it.endDate?.formatDayMonth()}"
                            } ?: "Belum ada catatan",
                            icon = Icons.Outlined.Event,
                            iconTint = PureWhite,
                            iconContainerColor = SapphireBlue,
                            containerColor = CardSapphireTint,
                            borderColor = SapphireBlue.copy(alpha = 0.28f),
                            titleColor = SapphireBlue,
                            valueColor = MidnightNavy,
                            subtitleColor = SteelBlue,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Durasi Haid",
                            value = dashboard.lastDurationDays?.let { "$it hari" } ?: "—",
                            subtitle = if (dashboard.isPeriodOngoing) "Hari berjalan" else "Periode terbaru",
                            icon = Icons.Rounded.WaterDrop,
                            iconTint = PureWhite,
                            iconContainerColor = BloodRed,
                            containerColor = BloodRedCardTint,
                            borderColor = BloodRedBorder,
                            titleColor = BloodRed,
                            valueColor = BloodRedDark,
                            subtitleColor = BloodRed.copy(alpha = 0.78f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "Rata-rata Siklus",
                            value = avgCycleText,
                            subtitle = if (dashboard.averageCycleDays != null) "Siklus aktual Anda" else "Min. 2 catatan",
                            icon = Icons.Outlined.Schedule,
                            iconTint = PureWhite,
                            iconContainerColor = SteelBlue,
                            containerColor = CardSteelTint,
                            borderColor = SteelBlue.copy(alpha = 0.28f),
                            titleColor = SteelBlue,
                            valueColor = MidnightNavy,
                            subtitleColor = SteelBlue.copy(alpha = 0.85f),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Total Riwayat",
                            value = "${dashboard.totalEntries}",
                            subtitle = "Catatan tersimpan",
                            icon = Icons.Outlined.History,
                            iconTint = PureWhite,
                            iconContainerColor = MidnightNavy,
                            containerColor = CardNavyTint,
                            borderColor = MidnightNavy.copy(alpha = 0.24f),
                            titleColor = MidnightNavy.copy(alpha = 0.85f),
                            valueColor = MidnightNavy,
                            subtitleColor = SteelBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Recent Record Shortcut
            if (dashboard.lastEntry != null) {
                val entry = dashboard.lastEntry
                item {
                    DiaryCard(
                        containerColor = CardSapphireTint,
                        borderColor = SapphireBlue.copy(alpha = 0.28f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SapphireBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Catatan Terbaru",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SapphireBlue
                                    )
                                    Text(
                                        text = SimpleDate.formatRangeIndonesian(entry.startDate, entry.endDate),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MidnightNavy
                                    )
                                    if (entry.notes.isNotBlank()) {
                                        Text(
                                            text = entry.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SteelBlue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onEditEntry(entry) },
                                modifier = Modifier.testTag("dashboard_edit_latest_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit catatan terbaru",
                                    tint = SapphireBlue
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    DiaryCard(
                        containerColor = CardSapphireTint,
                        borderColor = SapphireBlue.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lihat Riwayat Tahunan",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MidnightNavy
                                )
                                Text(
                                    text = "Pantau catatan Januari sampai Desember.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelBlue
                                )
                            }
                            Button(
                                onClick = onOpenHistory,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_open_history_button")
                            ) {
                                Text("Buka", color = PureWhite)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
