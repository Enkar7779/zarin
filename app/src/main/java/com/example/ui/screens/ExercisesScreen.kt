package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.ExerciseInfo
import com.example.data.catalog.MuscleGroup
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MuscleZoneMiniDiagram
import com.example.ui.theme.*
import com.example.util.normalizeDigitsToLatin
import com.example.util.toPersian

@Composable
fun ExercisesScreen(
    onQuickLogWeight: (exerciseId: String, exerciseName: String, weightKg: Float, reps: Int, note: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }
    var activeDetail by remember { mutableStateOf<ExerciseInfo?>(null) }

    val filtered = remember(searchQuery, selectedGroup) {
        ExerciseCatalog.all.filter { ex ->
            val matchGroup = selectedGroup == null || ex.muscleGroup == selectedGroup
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                ex.nameFa.contains(q, ignoreCase = true) ||
                ex.muscleGroup.labelFa.contains(q, ignoreCase = true) ||
                ex.equipment.contains(q, ignoreCase = true)
            matchGroup && matchQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "آموزش تصویری حرکات",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = "${ExerciseCatalog.all.size.toPersian()} حرکت استاندارد با راهنمای گام‌به‌گام و عضلات هدف",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMutedText
                )
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("جستجوی نام حرکت یا دستگاه...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "پاک کردن", tint = WarmMutedText)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exercise_search_input"),
                colors = goldTextFieldColors(),
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Muscle Group Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    MuscleFilterChip(
                        label = "همه",
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null }
                    )
                }
                items(MuscleGroup.entries) { group ->
                    MuscleFilterChip(
                        label = group.labelFa,
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group }
                    )
                }
            }
        }

        // Exercise Cards
        items(filtered, key = { it.id }) { ex ->
            LuxuryCard(onClick = { activeDetail = ex }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(ex.imageRes),
                        contentDescription = ex.nameFa,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = ex.nameFa,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Text(
                            text = ex.muscleGroup.labelFa + " • " + ex.equipment,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BronzeContainer)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = ex.difficulty,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                            Text(
                                text = "مشاهده آموزش",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmMutedText
                            )
                        }
                    }
                    MuscleZoneMiniDiagram(
                        highlightZone = ex.highlightZone,
                        modifier = Modifier.size(width = 44.dp, height = 64.dp)
                    )
                }
            }
        }
    }

    activeDetail?.let { ex ->
        ExerciseDetailDialog(
            exercise = ex,
            onDismiss = { activeDetail = null },
            onQuickLog = { kg, reps, note ->
                onQuickLogWeight(ex.id, ex.nameFa, kg, reps, note)
                activeDetail = null
            }
        )
    }
}

@Composable
private fun MuscleFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) BronzeContainer else CarbonSlate)
            .border(1.dp, if (selected) ChampagneGold else SubtleDivider, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) ChampagneGold else IvoryText
        )
    }
}

@Composable
private fun ExerciseDetailDialog(
    exercise: ExerciseInfo,
    onDismiss: () -> Unit,
    onQuickLog: (Float, Int, String) -> Unit
) {
    var showLogBox by remember { mutableStateOf(false) }
    var kgText by remember { mutableStateOf("") }
    var repsText by remember { mutableStateOf("10") }
    var noteText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            goldBorder = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise.nameFa,
                            style = MaterialTheme.typography.headlineSmall,
                            color = ChampagneGold
                        )
                        Text(
                            text = "${exercise.muscleGroup.labelFa} • ${exercise.equipment}",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "بستن", tint = WarmMutedText)
                    }
                }

                // Image + Muscle map row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(exercise.imageRes),
                        contentDescription = exercise.nameFa,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .weight(1f)
                            .height(175.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(16.dp))
                    )
                    MuscleZoneMiniDiagram(
                        highlightZone = exercise.highlightZone,
                        modifier = Modifier
                            .width(86.dp)
                            .height(175.dp)
                    )
                }

                // Target muscles chip bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianDeep)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AccessibilityNew, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "عضلات کمکی: ${exercise.secondaryMuscles}",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }

                // Steps
                Text(
                    text = "مراحل اجرای صحیح",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                exercise.steps.forEachIndexed { idx, step ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(BronzeContainer)
                                .border(1.dp, ChampionshipGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (idx + 1).toPersian(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                        }
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Breathing
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EmeraldContainer.copy(alpha = 0.45f))
                        .border(1.dp, EmeraldSuccess.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Air, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                    Column {
                        Text("الگوی تنفس", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                        Text(exercise.breathingCue, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    }
                }

                // Common mistake
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CrimsonContainer.copy(alpha = 0.45f))
                        .border(1.dp, CrimsonError.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(20.dp))
                    Column {
                        Text("اشتباه رایج", style = MaterialTheme.typography.labelMedium, color = CrimsonError)
                        Text(exercise.commonMistake, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    }
                }

                // Quick log weight
                if (!showLogBox) {
                    GoldPrimaryButton(
                        text = "ثبت وزنه برای این حرکت",
                        onClick = { showLogBox = true },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Default.EditNote, contentDescription = null, tint = ObsidianVoid)
                        }
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = kgText,
                            onValueChange = { kgText = it },
                            label = { Text("وزنه (ک.گ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = goldTextFieldColors(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = repsText,
                            onValueChange = { repsText = it },
                            label = { Text("تکرار") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f),
                            colors = goldTextFieldColors(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("یادداشت") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = goldTextFieldColors(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    GoldPrimaryButton(
                        text = "ذخیره در دفترچه وزنه‌ها",
                        onClick = {
                            val kg = kgText.normalizeDigitsToLatin().toFloatOrNull() ?: 0f
                            val reps = repsText.normalizeDigitsToLatin().toIntOrNull()?.coerceAtLeast(1) ?: 10
                            onQuickLog(kg, reps, noteText)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
