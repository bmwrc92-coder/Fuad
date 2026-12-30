package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.WeeklyCalorieBarChart
import com.example.ui.components.WeightTrendLineChart
import com.example.ui.viewmodels.FitPulseViewModel

@Composable
fun AnalyticsScreen(
    viewModel: FitPulseViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val weeklyStats by viewModel.weeklyStats.collectAsStateWithLifecycle()
    val weightTrendData by viewModel.weightTrendData.collectAsStateWithLifecycle()
    val weeklyWorkoutsCount by viewModel.weeklyWorkoutsCount.collectAsStateWithLifecycle()
    val summary by viewModel.dailySummary.collectAsStateWithLifecycle()
    val streakDays by viewModel.streakDays.collectAsStateWithLifecycle()

    var isEditGoalsDialogOpen by remember { mutableStateOf(false) }
    var isLogWeightDialogOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Analytics & Goals",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Trends, weight progress & habit achievements",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8))
                    )
                }

                // Edit Goals Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .clickable { isEditGoalsDialogOpen = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("edit_goals_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Goals",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }

        // 1. Weekly Calorie Intake vs Burn Chart
        item {
            WeeklyCalorieBarChart(
                stats = weeklyStats,
                calorieGoal = profile.calorieGoal
            )
        }

        // 2. Weight Progress Curve & Quick Log Button
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Body Weight Progress",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )

                    Button(
                        onClick = { isLogWeightDialogOpen = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1E293B),
                            contentColor = Color(0xFF00E5FF)
                        ),
                        modifier = Modifier.testTag("log_weight_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log Weight", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }

                WeightTrendLineChart(
                    dataPoints = weightTrendData,
                    targetWeightKg = profile.weightTargetKg
                )
            }
        }

        // 3. Current Goals Overview Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Active Target Parameters",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GoalMetricItem("Daily Calories", "${profile.calorieGoal} kcal", Color(0xFF00E676))
                        GoalMetricItem("Weekly Training", "${profile.workoutDaysGoal} days", Color(0xFF00E5FF))
                        GoalMetricItem("Hydration", "${profile.waterGoalMl} ml", Color(0xFF38BDF8))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GoalMetricItem("Target Weight", "${profile.weightTargetKg} kg", Color(0xFFFF9100))
                        GoalMetricItem("Protein Split", "${profile.proteinGoalGrams}g", Color(0xFF00E5FF))
                        GoalMetricItem("Carb / Fat", "${profile.carbsGoalGrams}g / ${profile.fatGoalGrams}g", Color(0xFF94A3B8))
                    }
                }
            }
        }

        // 4. Milestone & Achievement Badges
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131C2E))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFD600),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Achievements & Badges",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    AchievementBadgeRow(
                        icon = Icons.Default.FitnessCenter,
                        title = "Iron Dedication",
                        description = "Logged weekly workouts: $weeklyWorkoutsCount/${profile.workoutDaysGoal}",
                        isUnlocked = weeklyWorkoutsCount >= profile.workoutDaysGoal
                    )

                    AchievementBadgeRow(
                        icon = Icons.Default.LocalFireDepartment,
                        title = "Momentum Master",
                        description = "$streakDays day consistency streak",
                        isUnlocked = streakDays >= 3
                    )

                    AchievementBadgeRow(
                        icon = Icons.Default.WaterDrop,
                        title = "Hydration Hero",
                        description = "${summary.waterIntakeMl}/${profile.waterGoalMl} ml logged today",
                        isUnlocked = summary.waterIntakeMl >= profile.waterGoalMl
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // Dialog: Edit Goals
    if (isEditGoalsDialogOpen) {
        EditGoalsDialog(
            currentCalorie = profile.calorieGoal,
            currentWorkoutDays = profile.workoutDaysGoal,
            currentWater = profile.waterGoalMl,
            currentProtein = profile.proteinGoalGrams,
            currentCarbs = profile.carbsGoalGrams,
            currentFat = profile.fatGoalGrams,
            currentTargetWeight = profile.weightTargetKg,
            onDismiss = { isEditGoalsDialogOpen = false },
            onSave = { cal, days, water, p, c, f, weight ->
                viewModel.updateGoals(cal, days, water, p, c, f, weight)
                isEditGoalsDialogOpen = false
            }
        )
    }

    // Dialog: Log Weight
    if (isLogWeightDialogOpen) {
        LogWeightDialog(
            currentWeight = profile.currentWeightKg,
            onDismiss = { isLogWeightDialogOpen = false },
            onSave = { weight ->
                viewModel.logWeight(weight)
                isLogWeightDialogOpen = false
            }
        )
    }
}

@Composable
private fun GoalMetricItem(label: String, value: String, accentColor: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        )
    }
}

@Composable
private fun AchievementBadgeRow(
    icon: ImageVector,
    title: String,
    description: String,
    isUnlocked: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0D1424))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    if (isUnlocked) Color(0xFFFFD600).copy(alpha = 0.2f) else Color(0xFF1E293B)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isUnlocked) Color(0xFFFFD600) else Color(0xFF64748B),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) Color.White else Color(0xFF64748B)
                )
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isUnlocked) Color(0xFF94A3B8) else Color(0xFF475569)
                )
            )
        }
        if (isUnlocked) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF00E676).copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "UNLOCKED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF00E676),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun EditGoalsDialog(
    currentCalorie: Int,
    currentWorkoutDays: Int,
    currentWater: Int,
    currentProtein: Int,
    currentCarbs: Int,
    currentFat: Int,
    currentTargetWeight: Double,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int, Int, Int, Double) -> Unit
) {
    var calText by remember { mutableStateOf(currentCalorie.toString()) }
    var daysText by remember { mutableStateOf(currentWorkoutDays.toString()) }
    var waterText by remember { mutableStateOf(currentWater.toString()) }
    var proteinText by remember { mutableStateOf(currentProtein.toString()) }
    var carbsText by remember { mutableStateOf(currentCarbs.toString()) }
    var fatText by remember { mutableStateOf(currentFat.toString()) }
    var weightText by remember { mutableStateOf(currentTargetWeight.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Fitness Goals", style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = calText,
                    onValueChange = { calText = it },
                    label = { Text("Daily Calorie Target (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("edit_calorie_goal_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E676),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it },
                        label = { Text("Workout Days (1-7)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00E676),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = waterText,
                        onValueChange = { waterText = it },
                        label = { Text("Water (ml)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }

                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Target Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Text("Macro Targets (Grams)", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("Protein") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00E5FF), unfocusedBorderColor = Color(0xFF334155), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("Carbs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00E676), unfocusedBorderColor = Color(0xFF334155), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it },
                        label = { Text("Fat") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFFF9100), unfocusedBorderColor = Color(0xFF334155), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cal = calText.toIntOrNull() ?: 2200
                    val days = (daysText.toIntOrNull() ?: 5).coerceIn(1, 7)
                    val water = waterText.toIntOrNull() ?: 2500
                    val p = proteinText.toIntOrNull() ?: 150
                    val c = carbsText.toIntOrNull() ?: 200
                    val f = fatText.toIntOrNull() ?: 65
                    val weight = weightText.toDoubleOrNull() ?: 70.0
                    onSave(cal, days, water, p, c, f, weight)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676), contentColor = Color(0xFF0B1426)),
                modifier = Modifier.testTag("submit_goals_button")
            ) {
                Text("Save Goals", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF94A3B8)) }
        },
        containerColor = Color(0xFF131C2E)
    )
}

@Composable
private fun LogWeightDialog(
    currentWeight: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var weightText by remember { mutableStateOf(if (currentWeight > 0.0) currentWeight.toString() else "75.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Today's Weight", style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Weigh-ins help plot your progressive weight trend curve over time.", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8)))
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Body Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("weight_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightText.toDoubleOrNull() ?: 70.0
                    onSave(w)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color(0xFF0B1426)),
                modifier = Modifier.testTag("submit_weight_button")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFF94A3B8)) }
        },
        containerColor = Color(0xFF131C2E)
    )
}
