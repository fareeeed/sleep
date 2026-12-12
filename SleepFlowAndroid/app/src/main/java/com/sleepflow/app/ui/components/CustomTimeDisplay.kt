package com.sleepflow.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepflow.app.ui.theme.SleepFlowTheme

@Composable
fun CustomTimeDisplay(
    timeText: String,
    periodText: String? = null,
    caption: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = SleepFlowTheme.colors
    Column(modifier = modifier) {
        if (caption != null) {
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = colors.secondaryText
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.primaryText
            )
            if (periodText != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = periodText,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryPurple
                )
            }
        }
    }
}
