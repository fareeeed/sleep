package com.sleepflow.app.presentation.onboarding

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SleepFlowBackground
import com.sleepflow.app.ui.theme.SleepFlowTheme

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val colors = SleepFlowTheme.colors

    SleepFlowBackground {
        Scaffold(containerColor = Color.Transparent) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SleepFlow",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryPurple
                    )
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.secondaryText,
                        modifier = Modifier.clickable(onClick = onComplete)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                NighttimeIllustration(
                    primaryPurple = colors.primaryPurple,
                    secondaryPurple = colors.secondaryPurple,
                    accentBlue = colors.accentBlue,
                    background = colors.primaryBackground
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Rest Smarter Tonight",
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.primaryText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Plan your sleep around estimated 90-minute cycles and wake up feeling more refreshed.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondaryText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FeatureRow(
                        emoji = "🌙",
                        title = "Plan your sleep",
                        description = "Choose when you want to sleep or wake up with customizable latency."
                    )
                    FeatureRow(
                        emoji = "✨",
                        title = "Estimated sleep cycles",
                        description = "View 3 to 6 cycle windows as helpful estimates, not rigid rules."
                    )
                    FeatureRow(
                        emoji = "⏰",
                        title = "Smart native alarms",
                        description = "Set reliable alarms directly from your planned schedule."
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                GradientButton(
                    text = "Get Started",
                    onClick = onComplete
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun NighttimeIllustration(
    primaryPurple: Color,
    secondaryPurple: Color,
    accentBlue: Color,
    background: Color
) {
    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft purple clouds
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryPurple.copy(alpha = 0.28f), Color.Transparent)
                ),
                radius = w * 0.48f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
            drawCircle(
                color = secondaryPurple.copy(alpha = 0.16f),
                radius = w * 0.22f,
                center = Offset(w * 0.28f, h * 0.68f)
            )
            drawCircle(
                color = primaryPurple.copy(alpha = 0.18f),
                radius = w * 0.26f,
                center = Offset(w * 0.72f, h * 0.66f)
            )

            // Crescent moon
            val moonCenter = Offset(w * 0.5f, h * 0.44f)
            val moonRadius = w * 0.22f
            drawCircle(
                brush = Brush.linearGradient(listOf(secondaryPurple, accentBlue)),
                radius = moonRadius,
                center = moonCenter
            )
            drawCircle(
                color = background,
                radius = moonRadius * 0.85f,
                center = Offset(moonCenter.x + moonRadius * 0.38f, moonCenter.y - moonRadius * 0.22f)
            )

            // Twinkling stars
            val stars = listOf(
                Offset(w * 0.20f, h * 0.24f) to 4.5f,
                Offset(w * 0.80f, h * 0.22f) to 5.5f,
                Offset(w * 0.16f, h * 0.48f) to 3.5f,
                Offset(w * 0.84f, h * 0.46f) to 4.0f,
                Offset(w * 0.36f, h * 0.16f) to 3.0f,
                Offset(w * 0.66f, h * 0.14f) to 3.5f
            )
            stars.forEach { (pos, r) ->
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r, center = pos)
            }
        }
    }
}

@Composable
private fun FeatureRow(
    emoji: String,
    title: String,
    description: String
) {
    val colors = SleepFlowTheme.colors
    PrimaryCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            }
        }
    }
}
