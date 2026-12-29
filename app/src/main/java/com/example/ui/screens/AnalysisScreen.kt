package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.CycleAnalytics
import com.example.domain.model.CycleDataPoint
import com.example.ui.components.DiaryCard
import com.example.ui.components.HealthEmptyState
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BloodRedBorder
import com.example.ui.theme.BloodRedCardTint
import com.example.ui.theme.BloodRedDark
import com.example.ui.theme.CardNavyTint
import com.example.ui.theme.CardSapphireTint
import com.example.ui.theme.CardSteelTint
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyTintSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SapphireTintSoft
import com.example.ui.theme.SilverBlue
import com.example.ui.theme.SilverDivider
import com.example.ui.theme.SteelBlue
import com.example.ui.theme.SteelTintSoft
import java.util.Locale
import kotlin.math.abs

@Composable
fun AnalysisScreen(
    analytics: CycleAnalytics,
    onLogPeriodClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    title = "Analisis Siklus",
                    subtitle = "Statistik dihitung otomatis dari data aktual yang Anda catat."
                )
            }

            if (!analytics.hasEnoughDataForCycle) {
                item {
                    HealthEmptyState(
                        title = "Analisis Belum Tersedia",
                        message = if (analytics.totalEntries == 0) {
                            "Catat minimal 2 periode haid untuk melihat grafik panjang siklus, grafik durasi, siklus terpendek, dan terpanjang."
                        } else {
                            "Baru ada ${analytics.totalEntries} catatan haid. Tambahkan minimal 1 catatan lagi agar panjang siklus dapat dihitung."
                        },
                        icon = Icons.Outlined.Analytics,
                        actionLabel = "+ Catat Haid",
                        onAction = onLogPeriodClick
                    )
                }

                if (analytics.averageDurationDays != null) {
                    item {
                        MetricCard(
                            title = "Rata-rata Durasi Haid",
                            value = String.format(Locale.US, "%.1f hari", analytics.averageDurationDays),
                            subtitle = "Dari ${analytics.completedEntriesCount} catatan selesai",
                            icon = Icons.Rounded.WaterDrop,
                            iconTint = PureWhite,
                            iconContainerColor = BloodRed,
                            containerColor = BloodRedCardTint,
                            borderColor = BloodRedBorder,
                            titleColor = BloodRed,
                            valueColor = BloodRedDark,
                            subtitleColor = BloodRed.copy(alpha = 0.78f)
                        )
                    }
                }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricCard(
                                title = "Rata-rata Siklus",
                                value = analytics.averageCycleDays?.let {
                                    String.format(Locale.US, "%.1f hari", it)
                                } ?: "—",
                                subtitle = "${analytics.cycleCount} jarak siklus",
                                icon = Icons.Outlined.Timeline,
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
                                title = "Rata-rata Durasi",
                                value = analytics.averageDurationDays?.let {
                                    String.format(Locale.US, "%.1f hari", it)
                                } ?: "—",
                                subtitle = "${analytics.completedEntriesCount} catatan selesai",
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
                                title = "Siklus Terpendek",
                                value = analytics.shortestCycleDays?.let { "$it hari" } ?: "—",
                                subtitle = "Jarak tercepat",
                                icon = Icons.Outlined.ArrowDownward,
                                iconTint = PureWhite,
                                iconContainerColor = MidnightNavy,
                                containerColor = CardNavyTint,
                                borderColor = MidnightNavy.copy(alpha = 0.24f),
                                titleColor = MidnightNavy.copy(alpha = 0.85f),
                                valueColor = MidnightNavy,
                                subtitleColor = SteelBlue,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "Siklus Terpanjang",
                                value = analytics.longestCycleDays?.let { "$it hari" } ?: "—",
                                subtitle = "Jarak terlama",
                                icon = Icons.Outlined.ArrowUpward,
                                iconTint = PureWhite,
                                iconContainerColor = SteelBlue,
                                containerColor = CardSteelTint,
                                borderColor = SteelBlue.copy(alpha = 0.28f),
                                titleColor = SteelBlue,
                                valueColor = MidnightNavy,
                                subtitleColor = SteelBlue.copy(alpha = 0.85f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                val recentPoints = analytics.cycleHistory.takeLast(8)
                item {
                    DiaryCard(cornerRadius = 20.dp) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Grafik Panjang Siklus",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MidnightNavy
                                    )
                                    Text(
                                        text = "Hari pertama ke hari pertama berikutnya",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SteelBlue
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MidnightNavy)
                                    )
                                    Text(
                                        text = "Rata-rata",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteelBlue
                                    )
                                }
                            }

                            CycleLengthChart(
                                points = recentPoints,
                                averageCycle = analytics.averageCycleDays ?: 28.0,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(185.dp)
                            )

                            ChartAxisLabels(
                                points = recentPoints,
                                valueFormatter = { "${it.cycleLengthDays}h" },
                                labelColor = SapphireBlue
                            )
                        }
                    }
                }

                item {
                    DiaryCard(cornerRadius = 20.dp) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Grafik Durasi Menstruasi",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MidnightNavy
                                )
                                Text(
                                    text = "Lama haid dalam hari per bulan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteelBlue
                                )
                            }

                            DurationBarChart(
                                points = recentPoints,
                                averageDuration = analytics.averageDurationDays ?: 5.0,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            )

                            ChartAxisLabels(
                                points = recentPoints,
                                valueFormatter = { "${it.durationDays}h" },
                                labelColor = MidnightNavy
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Riwayat Perubahan Siklus",
                            style = MaterialTheme.typography.titleMedium,
                            color = MidnightNavy
                        )
                        Text(
                            text = "${analytics.cycleHistory.size} siklus",
                            style = MaterialTheme.typography.labelSmall,
                            color = SapphireBlue
                        )
                    }
                }

                items(analytics.cycleHistory.reversed()) { point ->
                    CycleChangeRowCard(point)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ChartAxisLabels(
    points: List<CycleDataPoint>,
    valueFormatter: (CycleDataPoint) -> String,
    labelColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        points.forEach { point ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = valueFormatter(point),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = labelColor,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = point.monthLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelBlue,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = point.year.toString().takeLast(2),
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverBlue,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CycleLengthChart(
    points: List<CycleDataPoint>,
    averageCycle: Double,
    modifier: Modifier = Modifier
) {
    val activeBarBrush = Brush.verticalGradient(listOf(SapphireBlue, SteelBlue))
    val mutedBarBrush = Brush.verticalGradient(listOf(SteelBlue.copy(alpha = 0.65f), SilverBlue.copy(alpha = 0.4f)))

    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas
        val minValue = (points.minOf { it.cycleLengthDays }.toDouble().coerceAtMost(averageCycle) - 4.0).coerceAtLeast(10.0)
        val maxValue = (points.maxOf { it.cycleLengthDays }.toDouble().coerceAtLeast(averageCycle) + 4.0)
        val span = (maxValue - minValue).coerceAtLeast(1.0)

        val topPad = 14.dp.toPx()
        val bottomPad = 8.dp.toPx()
        val chartHeight = size.height - topPad - bottomPad
        val slotWidth = size.width / points.size
        val barWidth = (slotWidth * 0.42f).coerceAtMost(32.dp.toPx())

        listOf(0f, 0.5f, 1f).forEach { fraction ->
            val y = topPad + chartHeight * fraction
            drawLine(
                color = SilverDivider,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val linePoints = mutableListOf<Offset>()
        points.forEachIndexed { index, point ->
            val normalized = ((point.cycleLengthDays - minValue) / span).toFloat().coerceIn(0.06f, 1f)
            val barHeight = normalized * chartHeight
            val centerX = slotWidth * index + slotWidth / 2f
            val topY = topPad + chartHeight - barHeight

            drawRoundRect(
                brush = if (index == points.lastIndex) activeBarBrush else mutedBarBrush,
                topLeft = Offset(centerX - barWidth / 2f, topY),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
            linePoints.add(Offset(centerX, topY))
        }

        val avgNorm = ((averageCycle - minValue) / span).toFloat().coerceIn(0f, 1f)
        val avgY = topPad + chartHeight - avgNorm * chartHeight
        drawLine(
            color = MidnightNavy.copy(alpha = 0.72f),
            start = Offset(0f, avgY),
            end = Offset(size.width, avgY),
            strokeWidth = 1.6.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )

        if (linePoints.size >= 2) {
            val path = Path().apply {
                moveTo(linePoints.first().x, linePoints.first().y)
                for (i in 1 until linePoints.size) {
                    lineTo(linePoints[i].x, linePoints[i].y)
                }
            }
            drawPath(
                path = path,
                color = SapphireBlue,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        linePoints.forEach { pt ->
            drawCircle(color = PureWhite, radius = 5.dp.toPx(), center = pt)
            drawCircle(color = SapphireBlue, radius = 3.2.dp.toPx(), center = pt)
        }
    }
}

@Composable
private fun DurationBarChart(
    points: List<CycleDataPoint>,
    averageDuration: Double,
    modifier: Modifier = Modifier
) {
    val activeBrush = Brush.verticalGradient(listOf(MidnightNavy, SapphireBlue))
    val normalBrush = Brush.verticalGradient(listOf(SteelBlue, SilverBlue.copy(alpha = 0.65f)))

    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas
        val maxValue = (points.maxOf { it.durationDays }.toDouble().coerceAtLeast(averageDuration) + 2.0)
        val span = maxValue.coerceAtLeast(1.0)

        val topPad = 12.dp.toPx()
        val bottomPad = 8.dp.toPx()
        val chartHeight = size.height - topPad - bottomPad
        val slotWidth = size.width / points.size
        val barWidth = (slotWidth * 0.44f).coerceAtMost(32.dp.toPx())

        listOf(0f, 0.5f, 1f).forEach { fraction ->
            val y = topPad + chartHeight * fraction
            drawLine(
                color = SilverDivider,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        points.forEachIndexed { index, point ->
            val normalized = (point.durationDays / span).toFloat().coerceIn(0.08f, 1f)
            val barHeight = normalized * chartHeight
            val centerX = slotWidth * index + slotWidth / 2f
            val topY = topPad + chartHeight - barHeight

            drawRoundRect(
                brush = if (index == points.lastIndex) activeBrush else normalBrush,
                topLeft = Offset(centerX - barWidth / 2f, topY),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
        }

        val avgNorm = (averageDuration / span).toFloat().coerceIn(0f, 1f)
        val avgY = topPad + chartHeight - avgNorm * chartHeight
        drawLine(
            color = SapphireBlue.copy(alpha = 0.7f),
            start = Offset(0f, avgY),
            end = Offset(size.width, avgY),
            strokeWidth = 1.4.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

@Composable
private fun CycleChangeRowCard(point: CycleDataPoint) {
    val delta = point.deltaFromAverage
    val deltaText = when {
        delta == null -> "—"
        abs(delta) < 0.2 -> "Sesuai rata-rata"
        delta > 0 -> String.format(Locale.US, "+%.1f hari dari rata-rata", delta)
        else -> String.format(Locale.US, "%.1f hari dari rata-rata", delta)
    }

    DiaryCard(cornerRadius = 16.dp, elevation = 1.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = point.startDate.formatFullIndonesian(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MidnightNavy
                    )
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (delta != null && abs(delta) >= 0.2) SteelBlue else SapphireBlue
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${point.cycleLengthDays} hari",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = SapphireBlue
                    )
                    Text(
                        text = "Durasi ${point.durationDays} hari",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelBlue
                    )
                }
            }
            HorizontalDivider(
                color = SilverDivider,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                text = "Periode: ${point.monthLabel} ${point.year}",
                style = MaterialTheme.typography.labelSmall,
                color = SilverBlue,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
