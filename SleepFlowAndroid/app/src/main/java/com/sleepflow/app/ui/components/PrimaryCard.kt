package com.sleepflow.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.sleepflow.app.ui.theme.SleepFlowTheme

@Composable
fun PrimaryCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = SleepFlowTheme.colors
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (elevated) 10.dp else 4.dp,
                shape = shape,
                ambientColor = colors.primaryPurple.copy(alpha = 0.25f),
                spotColor = colors.primaryPurple.copy(alpha = 0.25f)
            ),
        shape = shape,
        color = if (elevated) colors.elevatedCard else colors.cardBackground,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}
