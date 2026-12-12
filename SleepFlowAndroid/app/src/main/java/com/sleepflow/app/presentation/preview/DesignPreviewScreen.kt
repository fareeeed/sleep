package com.sleepflow.app.presentation.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sleepflow.app.ui.components.BottomNavItem
import com.sleepflow.app.ui.components.CircularSleepProgress
import com.sleepflow.app.ui.components.CustomBottomNavigation
import com.sleepflow.app.ui.components.CustomTimeDisplay
import com.sleepflow.app.ui.components.CustomToggle
import com.sleepflow.app.ui.components.EmptyState
import com.sleepflow.app.ui.components.GradientButton
import com.sleepflow.app.ui.components.PrimaryCard
import com.sleepflow.app.ui.components.SectionHeader
import com.sleepflow.app.ui.components.SleepCycleCard
import com.sleepflow.app.ui.components.SleepFlowBackground
import com.sleepflow.app.ui.theme.SleepFlowTheme

@Composable
fun DesignPreviewScreen(
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    val colors = SleepFlowTheme.colors
    var toggleChecked by remember { mutableStateOf(true) }
    var selectedCycle by remember { mutableStateOf(5) }
    var selectedNav by remember { mutableStateOf("home") }

    val navItems = remember {
        listOf(
            BottomNavItem("home", "Home", "🌙"),
            BottomNavItem("calc", "Plan", "🧮"),
            BottomNavItem("alarms", "Alarms", "⏰"),
            BottomNavItem("insights", "Insights", "📊")
        )
    }

    SleepFlowBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                CustomBottomNavigation(
                    items = navItems,
                    selectedId = selectedNav,
                    onSelect = { selectedNav = it }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                SectionHeader(
                    title = "SleepFlow Design System",
                    actionText = if (isDarkTheme) "Light Mode" else "Dark Mode",
                    onActionClick = { onToggleTheme(!isDarkTheme) }
                )

                PrimaryCard(elevated = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CustomTimeDisplay(
                            timeText = "06:45",
                            periodText = "AM",
                            caption = "NEXT ALARM"
                        )
                        CustomToggle(
                            checked = toggleChecked,
                            onCheckedChange = { toggleChecked = it }
                        )
                    }
                }

                PrimaryCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularSleepProgress(
                            progress = 0.83f,
                            centerTitle = "7h 30m",
                            centerSubtitle = "5 est. cycles"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Estimated sleep cycle progress",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }
                }

                SectionHeader(
                    title = "Sleep Cycle Cards",
                    actionText = "Reset",
                    onActionClick = { selectedCycle = 5 }
                )

                SleepCycleCard(
                    timeText = "06:45 AM",
                    cyclesText = "5 cycles",
                    durationText = "7h 30m",
                    description = "Balanced estimate for many adults. Individual sleep needs vary.",
                    isRecommended = true,
                    isSelected = selectedCycle == 5,
                    onClick = { selectedCycle = 5 }
                )

                SleepCycleCard(
                    timeText = "08:15 AM",
                    cyclesText = "6 cycles",
                    durationText = "9h 00m",
                    description = "Extended rest estimate for recovery nights.",
                    isRecommended = false,
                    isSelected = selectedCycle == 6,
                    onClick = { selectedCycle = 6 }
                )

                GradientButton(
                    text = "Plan My Sleep",
                    onClick = {}
                )

                EmptyState(
                    emoji = "⏰",
                    title = "No Active Alarms",
                    subtitle = "Create an alarm or pick a wake-up window in the Sleep Calculator.",
                    actionText = "Create Alarm",
                    onActionClick = {}
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
