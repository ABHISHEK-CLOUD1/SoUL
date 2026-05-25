package com.soul.app.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soul.app.data.model.ShiftType
import com.soul.app.data.model.UserProfile
import com.soul.app.data.prefs.PreferencesManager
import com.soul.app.data.schedule.ShiftUtils
import com.soul.app.ai.GeminiService
import com.soul.app.ui.components.SoulCard
import com.soul.app.ui.theme.AccentGreen
import com.soul.app.ui.theme.BackgroundNavy
import com.soul.app.ui.theme.CarbsGreen
import com.soul.app.ui.theme.FreeBg
import com.soul.app.ui.theme.GlassBorder
import com.soul.app.ui.theme.OnBackground
import com.soul.app.ui.theme.OnSurface
import com.soul.app.ui.theme.OutlineColor
import com.soul.app.ui.theme.PrepBg
import com.soul.app.ui.theme.PrimaryDark
import com.soul.app.ui.theme.SubtleGray
import com.soul.app.ui.theme.SurfaceDark
import com.soul.app.ui.theme.SurfaceVariant
import com.soul.app.ui.theme.WaterBlue
import com.soul.app.ui.theme.White
import com.soul.app.ui.theme.WorkBg
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val gemini = GeminiService()

    val userProfile: StateFlow<UserProfile> = prefs.userProfile
        .stateIn(viewModelScope, SharingStarted.Lazily, UserProfile())

    private val _geminiValidation = MutableStateFlow<String?>(null)
    val geminiValidation: StateFlow<String?> = _geminiValidation.asStateFlow()

    private val _isValidatingGemini = MutableStateFlow(false)
    val isValidatingGemini: StateFlow<Boolean> = _isValidatingGemini.asStateFlow()

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch { prefs.saveUserProfile(profile) }
    }

    fun validateGeminiKey(apiKey: String) {
        viewModelScope.launch {
            _isValidatingGemini.value = true
            _geminiValidation.value = null
            val result = gemini.validateApiKey(apiKey.trim())
            _geminiValidation.value = result.fold(
                onSuccess = { it },
                onFailure = { "Validation failed: ${it.message}" }
            )
            _isValidatingGemini.value = false
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(vm: ProfileViewModel = viewModel()) {
    val profile by vm.userProfile.collectAsState()
    val geminiValidation by vm.geminiValidation.collectAsState()
    val isValidatingGemini by vm.isValidatingGemini.collectAsState()

    var weightKg by remember(profile.weightKg) { mutableFloatStateOf(profile.weightKg) }
    var targetWeightKg by remember(profile.targetWeightKg) { mutableFloatStateOf(profile.targetWeightKg) }
    var heightCm by remember(profile.heightCm) { mutableFloatStateOf(profile.heightCm) }
    var age by remember(profile.age) { mutableIntStateOf(profile.age) }
    var apiKey by remember(profile.geminiApiKey) { mutableStateOf(profile.geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundNavy)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 108.dp)
    ) {
        item {
            ProfileHero(
                name = "Abhishek",
                age = age,
                height = heightCm,
                weight = weightKg
            )
        }

        item {
            SoulCard {
                SectionHeading("Body Goals", "Tune the numbers with quick taps or sliders")
                Spacer(Modifier.height(14.dp))

                val startWeight = 100f
                val totalToLose = (startWeight - targetWeightKg).coerceAtLeast(1f)
                val progress = ((startWeight - weightKg) / totalToLose).coerceIn(0f, 1f)
                val remaining = (weightKg - targetWeightKg).coerceAtLeast(0f)

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = AccentGreen,
                    trackColor = SurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${remaining.toInt()} kg left", color = AccentGreen, style = MaterialTheme.typography.labelMedium)
                    Text("${(progress * 100).toInt()}% complete", color = SubtleGray, style = MaterialTheme.typography.labelMedium)
                }

                Spacer(Modifier.height(16.dp))
                StepperRow(
                    label = "Current",
                    value = "${weightKg.toInt()} kg",
                    accent = AccentGreen,
                    onMinus = { weightKg = (weightKg - 1f).coerceAtLeast(60f) },
                    onPlus = { weightKg = (weightKg + 1f).coerceAtMost(120f) }
                )
                CompactSlider(
                    value = weightKg,
                    valueRange = 60f..120f,
                    onValueChange = { weightKg = it },
                    color = AccentGreen
                )

                Spacer(Modifier.height(8.dp))
                StepperRow(
                    label = "Target",
                    value = "${targetWeightKg.toInt()} kg",
                    accent = CarbsGreen,
                    onMinus = { targetWeightKg = (targetWeightKg - 1f).coerceAtLeast(50f) },
                    onPlus = { targetWeightKg = (targetWeightKg + 1f).coerceAtMost(100f) }
                )
                CompactSlider(
                    value = targetWeightKg,
                    valueRange = 50f..100f,
                    onValueChange = { targetWeightKg = it },
                    color = CarbsGreen
                )
            }
        }

        item {
            SoulCard {
                SectionHeading("Profile Details", "Small changes, saved locally")
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MiniStepper(
                        label = "Age",
                        value = "$age",
                        modifier = Modifier.weight(1f),
                        onDown = { age = (age - 1).coerceAtLeast(16) },
                        onUp = { age = (age + 1).coerceAtMost(80) }
                    )
                    MiniStepper(
                        label = "Height",
                        value = "${heightCm.toInt()} cm",
                        modifier = Modifier.weight(1f),
                        onDown = { heightCm = (heightCm - 1f).coerceAtLeast(140f) },
                        onUp = { heightCm = (heightCm + 1f).coerceAtMost(210f) }
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        vm.saveProfile(
                            profile.copy(
                                name = "Abhishek",
                                weightKg = weightKg,
                                targetWeightKg = targetWeightKg,
                                heightCm = heightCm,
                                age = age,
                                geminiApiKey = apiKey
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = White)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Profile", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            SoulCard {
                SectionHeading("Weekly Rhythm", "Fixed shift pattern for reminders")
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEachIndexed { index, day ->
                        ShiftDayChip(day, ShiftUtils.getShiftTypeForDay(index + 1))
                    }
                }
            }
        }

        item {
            SoulCard {
                SectionHeading("Nutrition Rules", "Used by macros and reminders")
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PreferenceChip("Vegetarian + eggs", AccentGreen)
                    PreferenceChip("8-9 boiled eggs", WorkBg)
                    PreferenceChip("Whey after gym", WaterBlue)
                    PreferenceChip("Multivitamin", PrepBg)
                    PreferenceChip("Meal water buffer", CarbsGreen)
                }
            }
        }

        item {
            SoulCard {
                SectionHeading("Gemini", "Optional AI macro engine")
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API key") },
                    singleLine = true,
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showApiKey) "Hide key" else "Show key"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentGreen,
                        focusedLabelColor = AccentGreen,
                        cursorColor = AccentGreen,
                        unfocusedBorderColor = OutlineColor,
                        unfocusedLabelColor = SubtleGray,
                        focusedTextColor = OnBackground,
                        unfocusedTextColor = OnBackground
                    )
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { vm.validateGeminiKey(apiKey) },
                    enabled = apiKey.isNotBlank() && !isValidatingGemini,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WaterBlue.copy(alpha = 0.18f),
                        contentColor = WaterBlue,
                        disabledContainerColor = SurfaceVariant,
                        disabledContentColor = SubtleGray
                    )
                ) {
                    if (isValidatingGemini) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = WaterBlue
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Validating...")
                    } else {
                        Text("Validate Gemini Key", fontWeight = FontWeight.SemiBold)
                    }
                }
                geminiValidation?.let { message ->
                    Spacer(Modifier.height(10.dp))
                    val ok = !message.startsWith("Validation failed", ignoreCase = true)
                    Surface(
                        color = if (ok) AccentGreen.copy(alpha = 0.12f) else Color(0xFFCF6679).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (ok) AccentGreen.copy(alpha = 0.35f) else Color(0xFFCF6679).copy(alpha = 0.35f)
                        )
                    ) {
                        Text(
                            text = message,
                            color = if (ok) AccentGreen else Color(0xFFCF6679),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHero(name: String, age: Int, height: Float, weight: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        listOf(SurfaceDark.copy(alpha = 0.94f), PrimaryDark.copy(alpha = 0.72f))
                    )
                )
                .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(AccentGreen, PrimaryDark))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = White, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hi $name,",
                    color = OnBackground,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Age $age - ${height.toInt()} cm - ${weight.toInt()} kg",
                    color = OnSurface,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column {
        Text(title, color = OnBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, color = SubtleGray, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: String,
    accent: Color,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = SubtleGray, style = MaterialTheme.typography.labelMedium)
            Text(value, color = OnBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onMinus) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrease $label", tint = accent)
        }
        IconButton(onClick = onPlus) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Increase $label", tint = accent)
        }
    }
}

@Composable
private fun CompactSlider(value: Float, valueRange: ClosedFloatingPointRange<Float>, color: Color, onValueChange: (Float) -> Unit) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        colors = SliderDefaults.colors(
            thumbColor = color,
            activeTrackColor = color,
            inactiveTrackColor = SurfaceVariant
        )
    )
}

@Composable
private fun MiniStepper(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onDown: () -> Unit,
    onUp: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceVariant.copy(alpha = 0.7f))
            .padding(12.dp)
    ) {
        Text(label, color = SubtleGray, style = MaterialTheme.typography.labelMedium)
        Text(value, color = OnBackground, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onDown, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrease $label", tint = OnSurface)
            }
            IconButton(onClick = onUp, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Increase $label", tint = AccentGreen)
            }
        }
    }
}

@Composable
private fun ShiftDayChip(day: String, shift: ShiftType) {
    val (label, color) = when (shift) {
        ShiftType.AM_SHIFT -> "AM" to WorkBg
        ShiftType.PM_SHIFT -> "PM" to PrepBg
        ShiftType.OFF -> "OFF" to FreeBg
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(day, color = SubtleGray, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.14f))
                .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(label, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PreferenceChip(label: String, color: Color) {
    AssistChip(
        onClick = {},
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.12f),
            labelColor = OnBackground,
            leadingIconContentColor = color
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = color.copy(alpha = 0.42f)
        ),
        shape = RoundedCornerShape(8.dp)
    )
}
