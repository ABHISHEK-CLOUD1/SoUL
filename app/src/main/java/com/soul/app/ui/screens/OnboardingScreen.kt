package com.soul.app.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soul.app.ai.GeminiService
import com.soul.app.data.model.ActivityLevel
import com.soul.app.data.model.DietType
import com.soul.app.data.model.UserProfile
import com.soul.app.data.prefs.PreferencesManager
import com.soul.app.data.schedule.ShiftUtils
import com.soul.app.ui.theme.AccentGreen
import com.soul.app.ui.theme.BackgroundNavy
import com.soul.app.ui.theme.OnBackground
import com.soul.app.ui.theme.OnSurface
import com.soul.app.ui.theme.OutlineColor
import com.soul.app.ui.theme.SubtleGray
import com.soul.app.ui.theme.SurfaceDark
import com.soul.app.ui.theme.SurfaceVariant
import com.soul.app.ui.theme.White
import kotlinx.coroutines.launch

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val gemini = GeminiService()

    fun finish(profile: UserProfile, onDone: () -> Unit) {
        viewModelScope.launch {
            val finalProfile = profile.copy(onboardingComplete = true)
            prefs.saveUserProfile(finalProfile)
            prefs.saveMacroTarget(gemini.calculateMacros(finalProfile, ShiftUtils.getTodayShiftType()))
            onDone()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    vm: OnboardingViewModel = viewModel(),
    onComplete: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("Abhishek") }
    var age by remember { mutableStateOf("23") }
    var height by remember { mutableStateOf("172") }
    var weight by remember { mutableStateOf("96") }
    var targetWeight by remember { mutableStateOf("75") }
    var workStart by remember { mutableStateOf("17:30") }
    var workEnd by remember { mutableStateOf("03:00") }
    var sleepStart by remember { mutableStateOf("05:00") }
    var sleepEnd by remember { mutableStateOf("13:00") }
    var activity by remember { mutableStateOf(ActivityLevel.MODERATE) }
    var meals by remember { mutableIntStateOf(3) }
    var diet by remember { mutableStateOf(DietType.EGGITARIAN) }
    var smoking by remember { mutableStateOf("None") }
    var alcohol by remember { mutableStateOf("None") }
    var isSaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val heightValue = height.toFloatOrNull() ?: 0f
    val weightValue = weight.toFloatOrNull() ?: 0f
    val bmi = if (heightValue > 0f) weightValue / ((heightValue / 100f) * (heightValue / 100f)) else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundNavy)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("S.O.U.L. setup", color = OnBackground, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Systematized Optimization of User Lifestyle", color = SubtleGray, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { (step + 1) / 4f },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = AccentGreen,
            trackColor = SurfaceVariant
        )
        Spacer(Modifier.height(18.dp))

        Surface(
            color = SurfaceDark.copy(alpha = 0.9f),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineColor)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (step) {
                    0 -> {
                        StepTitle("Basic biometrics", "BMI is calculated locally on your phone.")
                        SoulTextField(name, { name = it }, "Username")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SoulTextField(age, { age = it }, "Age", Modifier.weight(1f), KeyboardType.Number)
                            SoulTextField(height, { height = it }, "Height cm", Modifier.weight(1f), KeyboardType.Number)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SoulTextField(weight, { weight = it }, "Weight kg", Modifier.weight(1f), KeyboardType.Number)
                            SoulTextField(targetWeight, { targetWeight = it }, "Target kg", Modifier.weight(1f), KeyboardType.Number)
                        }
                        Text("BMI ${"%.1f".format(bmi)} - ${bmiLabel(bmi)}", color = AccentGreen, style = MaterialTheme.typography.titleSmall)
                    }
                    1 -> {
                        StepTitle("Routine", "These anchors personalize schedule, hydration, and meals.")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SoulTextField(workStart, { workStart = it }, "Work start", Modifier.weight(1f))
                            SoulTextField(workEnd, { workEnd = it }, "Work end", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SoulTextField(sleepStart, { sleepStart = it }, "Sleep start", Modifier.weight(1f))
                            SoulTextField(sleepEnd, { sleepEnd = it }, "Sleep end", Modifier.weight(1f))
                        }
                        ChipGroup(ActivityLevel.entries, activity, { activity = it }) { it.label }
                    }
                    2 -> {
                        StepTitle("Food pattern", "S.O.U.L. uses this to build breakfast, lunch, and dinner.")
                        Text("Meals per day", color = OnSurface, style = MaterialTheme.typography.labelMedium)
                        ChipGroup(listOf(2, 3, 4, 5), meals, { meals = it }) { "$it meals" }
                        Text("Diet type", color = OnSurface, style = MaterialTheme.typography.labelMedium)
                        ChipGroup(DietType.entries, diet, { diet = it }) { it.label }
                    }
                    else -> {
                        StepTitle("Lifestyle audit", "Used for hydration and recovery guidance.")
                        Text("Smoking frequency", color = OnSurface, style = MaterialTheme.typography.labelMedium)
                        ChipGroup(listOf("None", "Socially", "Weekly", "Daily"), smoking, { smoking = it }) { it }
                        Text("Alcohol frequency", color = OnSurface, style = MaterialTheme.typography.labelMedium)
                        ChipGroup(listOf("None", "Socially", "Weekly", "Daily"), alcohol, { alcohol = it }) { it }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            if (step > 0) {
                IconButton(onClick = { step-- }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = OnSurface)
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    if (step < 3) {
                        step++
                    } else {
                        isSaving = true
                        val profile = UserProfile(
                            name = name.ifBlank { "Abhishek" },
                            age = age.toIntOrNull() ?: 23,
                            heightCm = height.toFloatOrNull() ?: 172f,
                            weightKg = weight.toFloatOrNull() ?: 96f,
                            targetWeightKg = targetWeight.toFloatOrNull() ?: 75f,
                            workStart = workStart,
                            workEnd = workEnd,
                            sleepStart = sleepStart,
                            sleepEnd = sleepEnd,
                            activityLevel = activity,
                            mealsPerDay = meals,
                            dietType = diet,
                            smokingFrequency = smoking,
                            alcoholFrequency = alcohol
                        )
                        vm.finish(profile) {
                            scope.launch {
                                isSaving = false
                                onComplete()
                            }
                        }
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = White),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(if (step == 3) if (isSaving) "Creating plan..." else "Create my plan" else "Next")
                Spacer(Modifier.width(8.dp))
                Icon(if (step == 3) Icons.Default.Check else Icons.Default.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    Column {
        Text(title, color = OnBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = SubtleGray, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SoulTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentGreen,
            unfocusedBorderColor = OutlineColor,
            focusedTextColor = OnBackground,
            unfocusedTextColor = OnBackground,
            focusedLabelColor = AccentGreen,
            unfocusedLabelColor = SubtleGray,
            cursorColor = AccentGreen
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipGroup(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { item ->
            val active = item == selected
            FilterChip(
                selected = active,
                onClick = { onSelect(item) },
                label = { Text(label(item)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AccentGreen.copy(alpha = 0.22f),
                    selectedLabelColor = OnBackground,
                    containerColor = SurfaceVariant.copy(alpha = 0.45f),
                    labelColor = OnSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = active,
                    borderColor = if (active) AccentGreen else OutlineColor,
                    selectedBorderColor = AccentGreen
                )
            )
        }
    }
}

private fun bmiLabel(bmi: Float): String = when {
    bmi < 18.5f -> "Underweight"
    bmi < 25f -> "Normal"
    bmi < 30f -> "Overweight"
    else -> "Obese"
}
