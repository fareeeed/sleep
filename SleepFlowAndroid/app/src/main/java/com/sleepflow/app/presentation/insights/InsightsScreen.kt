package com.sleepflow.app.presentation.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepflow.app.ui.components.EmptyState
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SectionHeader
import com.sleepflow.app.ui.theme.SleepFlowTheme

@Composable
fun InsightsScreen(
    uiState: InsightsUiState,
    onPeriodChange: (InsightsPeriod) -> Unit,
    onOpenCalculator: () -> Unit
) {
    val colors = SleepFlowTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SectionHeader(title = "Sleep Insights")

        Text(
            text = "Planned sleep statistics based on your saved schedules — not measured sleep tracking.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText
        )

        // Period Selector: This Week / This Month / This Year
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.cardBackground)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            InsightsPeriod.entries.forEach { period ->
                val selected = uiState.period == period
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.primaryPurple else Color.Transparent)
                        .clickable { onPeriodChange(period) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = period.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) Color.White else colors.secondaryText
                    )
                }
            }
        }

        if (!uiState.hasData) {
            EmptyState(
                emoji = "📊",
                title = "No Planned Sleep Data Yet",
                subtitle = "Set an alarm from the Sleep Calculator to start building your planned sleep statistics.",
                actionText = "Open Sleep Calculator",
                onActionClick = onOpenCalculator
            )
        } else {
            // Custom Purple Bar Chart
            PrimaryCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Planned Sleep Duration (hours)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText
                    )
                    PurpleBarChart(bars = uiState.bars)
                }
            }

            // 2x2 Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "AVG PLANNED SLEEP",
                    value = uiState.avgDurationText,
                    accent = colors.primaryPurple,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "CONSISTENCY",
                    value = "${uiState.consistencyPercent}%",
                    accent = colors.success,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "AVG BEDTIME",
                    value = uiState.avgBedtimeText,
                    accent = colors.accentBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "AVG WAKE-UP",
                    value = uiState.avgWakeUpText,
                    accent = colors.secondaryPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PurpleBarChart(bars: List<ChartBarEntry>) {
    val colors = SleepFlowTheme.colors
    if (bars.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = bars.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.45f).coerceAtMost(36.dp.toPx())
            val maxHours = 10f

            bars.forEachIndexed { idx, entry ->
                val ratio = (entry.hours / maxHours).coerceIn(0.08f, 1f)
                val barHeight = size.height * ratio
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(colors.secondaryPurple, colors.primaryPurple)
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { entry ->
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryText
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = SleepFlowTheme.colors
    PrimaryCard(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.secondaryText
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
    }
}
