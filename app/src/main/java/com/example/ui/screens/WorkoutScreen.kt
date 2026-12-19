package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.R
import com.example.data.catalog.ExerciseCatalog
import com.example.data.local.WorkoutDayEntity
import com.example.data.local.WorkoutExerciseEntity
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.formatTimerPersian
import com.example.util.normalizeDigitsToLatin
import com.example.util.toPersian
import com.example.util.toPersianDecimal
import com.example.util.toPersianDigits

@Composable
fun WorkoutScreen(
    uiState: MainUiState,
    onSelectDay: (Int) -> Unit,
    onOpenTimer: (Int, String) -> Unit,
    onReopenTimer: () -> Unit,
    onLogSet: (Int, WorkoutExerciseEntity, Int, Float, Int, String) -> Unit,
    onRemoveSet: (String, Int) -> Unit,
    onFinishSession: (WorkoutDayEntity, String) -> Unit,
    onOpenPaywall: () -> Unit,
    onRegeneratePlan: () -> Unit,
    onNavigateToExercises: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val currentDay = uiState.workoutDays.firstOrNull { it.dayNumber == uiState.selectedDayNumber }
        ?: uiState.workoutDays.firstOrNull()
    val dayExercises = remember(uiState.workoutExercises, currentDay?.id) {
        if (currentDay == null) emptyList()
        else uiState.workoutExercises.filter { it.dayId == currentDay.id }.sortedBy { it.orderIndex }
    }

    var expandedExerciseId by remember { mutableStateOf<Int?>(null) }
    var showFinishDialog by remember { mutableStateOf(false) }

    val totalTargetSets = dayExercises.sumOf { it.targetSets }.coerceAtLeast(1)
    val completedSetsForDay = dayExercises.sumOf { ex ->
        (1..ex.targetSets).count { s -> uiState.activeSetDrafts.containsKey("${ex.exerciseId}:$s") }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "سلام، ${profile.fullName}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText
                    )
                    Text(
                        text = profile.splitName,
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold
                    )
                }
                TrialStatusBadge(
                    accessStatus = uiState.accessStatus,
                    onClick = onOpenPaywall
                )
            }
        }

        // Running timer floating resume strip
        if (uiState.restTimer.isRunning && !uiState.restTimer.isVisible) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BronzeContainer)
                        .border(1.dp, ChampagneGold, RoundedCornerShape(16.dp))
                        .clickable(onClick = onReopenTimer)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = ChampagneGold)
                        Text(
                            text = "تایمر استراحت در حال اجرا",
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                    }
                    Text(
                        text = formatTimerPersian(uiState.restTimer.remainingSeconds),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ChampagneGold
                    )
                }
            }
        }

        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_hero_workout),
                    contentDescription = "برنامه تمرینی اختصاصی",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianHeroScrim)
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = profile.goal,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGold
                    )
                    Text(
                        text = currentDay?.title ?: "برنامه تمرینی شما",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IvoryText
                    )
                    Text(
                        text = "${currentDay?.focusArea ?: ""} • حدود ${(currentDay?.estimatedMinutes ?: 50).toPersian()} دقیقه",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                }
                IconButton(
                    onClick = { onOpenTimer(uiState.audioSettings.defaultRestSeconds, "") },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianVoid.copy(alpha = 0.78f))
                        .border(1.dp, ChampagneGold, CircleShape)
                        .testTag("hero_open_timer_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "باز کردن تایمر استراحت",
                        tint = ChampagneGold
                    )
                }
            }
        }

        // Coach Summary Quick Bar
        item {
            LuxuryCard(goldBorder = false) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GoldProgressRing(
                        progress = completedSetsForDay.toFloat() / totalTargetSets.toFloat(),
                        size = 58.dp,
                        strokeWidth = 5.dp
                    ) {
                        Text(
                            text = "${completedSetsForDay.toPersian()}/${totalTargetSets.toPersian()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ChampagneGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "یادداشت مربی اختصاصی",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold
                        )
                        Text(
                            text = currentDay?.warmupTip ?: profile.coachSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Day selector chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "روزهای تمرین هفته",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
                TextButton(
                    onClick = onRegeneratePlan,
                    modifier = Modifier.testTag("regenerate_workout_button")
                ) {
                    Icon(
                        imageVector = if (uiState.accessStatus.hasProAccess) Icons.Default.AutoAwesome else Icons.Default.Lock,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "نسخه جدید",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(uiState.workoutDays, key = { it.dayNumber }) { day ->
                    val selected = day.dayNumber == currentDay?.dayNumber
                    val locked = !uiState.accessStatus.hasProAccess && day.dayNumber > 2
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) BronzeContainer else CarbonSlate)
                            .border(
                                1.dp,
                                when {
                                    selected -> ChampagneGold
                                    locked -> SubtleDivider
                                    else -> GoldBorderSubtle
                                },
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectDay(day.dayNumber) }
                            .testTag("day_chip_${day.dayNumber}")
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (locked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "قفل نسخه پرو",
                                    tint = WarmMutedText,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "روز ${day.dayNumber.toPersian()}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) ChampagneGold else if (locked) WarmMutedText else IvoryText
                            )
                        }
                    }
                }
            }
        }

        // Exercise cards
        items(dayExercises, key = { it.id }) { exercise ->
            val info = remember(exercise.exerciseId) { ExerciseCatalog.findById(exercise.exerciseId) }
            val isExpanded = expandedExerciseId == exercise.id
            val doneCount = (1..exercise.targetSets).count {
                uiState.activeSetDrafts.containsKey("${exercise.exerciseId}:$it")
            }

            WorkoutExerciseCard(
                exercise = exercise,
                imageRes = info?.imageRes ?: R.drawable.img_hero_workout,
                doneCount = doneCount,
                isExpanded = isExpanded,
                activeDrafts = uiState.activeSetDrafts,
                onToggleExpand = {
                    expandedExerciseId = if (isExpanded) null else exercise.id
                },
                onOpenTimer = { onOpenTimer(exercise.targetRestSeconds, exercise.exerciseName) },
                onLogSet = { setNum, kg, reps, note ->
                    if (currentDay != null) {
                        onLogSet(currentDay.dayNumber, exercise, setNum, kg, reps, note)
                    }
                },
                onRemoveSet = { setNum -> onRemoveSet(exercise.exerciseId, setNum) }
            )
        }

        // Finish Session CTA
        if (currentDay != null) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                GoldPrimaryButton(
                    text = if (completedSetsForDay > 0) {
                        "پایان و ذخیره جلسه (${completedSetsForDay.toPersian()} ست)"
                    } else {
                        "ثبت اتمام جلسه امروز در تاریخچه"
                    },
                    onClick = { showFinishDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "finish_workout_button",
                    leadingIcon = {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ObsidianVoid)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                GoldOutlinedButton(
                    text = "مشاهده راهنمای تصویری حرکات",
                    onClick = onNavigateToExercises,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "goto_exercises_button"
                )
            }
        }
    }

    if (showFinishDialog && currentDay != null) {
        var sessionNote by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showFinishDialog = false }) {
            LuxuryCard(goldBorder = true) {
                Text(
                    text = "ذخیره جلسه تمرینی",
                    style = MaterialTheme.typography.titleLarge,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تمام ست‌ها و وزنه‌های ثبت‌شده در تاریخچه و نمودار پیشرفت ذخیره می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMutedText
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = sessionNote,
                    onValueChange = { sessionNote = it },
                    label = { Text("یادداشت جلسه (اختیاری)") },
                    placeholder = { Text("مثلاً انرژی عالی، رکورد جدید...") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = goldTextFieldColors(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldOutlinedButton(
                        text = "انصراف",
                        onClick = { showFinishDialog = false },
                        modifier = Modifier.weight(0.45f)
                    )
                    GoldPrimaryButton(
                        text = "ذخیره",
                        onClick = {
                            showFinishDialog = false
                            onFinishSession(currentDay, sessionNote)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "confirm_finish_session_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutExerciseCard(
    exercise: WorkoutExerciseEntity,
    imageRes: Int,
    doneCount: Int,
    isExpanded: Boolean,
    activeDrafts: Map<String, com.example.ui.LoggedSetDraft>,
    onToggleExpand: () -> Unit,
    onOpenTimer: () -> Unit,
    onLogSet: (Int, Float, Int, String) -> Unit,
    onRemoveSet: (Int) -> Unit
) {
    LuxuryCard(
        goldBorder = isExpanded || doneCount == exercise.targetSets,
        onClick = onToggleExpand
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = exercise.exerciseName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
                Text(
                    text = "${exercise.targetSets.toPersian()} ست × ${exercise.targetReps.toPersianDigits()} • استراحت ${exercise.targetRestSeconds.toPersian()} ث",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneGold
                )
                if (exercise.suggestedWeightKg > 0f) {
                    Text(
                        text = "پیشنهاد شروع: ${exercise.suggestedWeightKg.toPersianDecimal(1)} ک.گ • ریتم ${exercise.tempo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmMutedText
                    )
                } else {
                    Text(
                        text = "وزن بدن • ریتم ${exercise.tempo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmMutedText
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (doneCount == exercise.targetSets) EmeraldContainer else ObsidianDeep)
                        .border(
                            1.dp,
                            if (doneCount == exercise.targetSets) EmeraldSuccess else SubtleDivider,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${doneCount.toPersian()}/${exercise.targetSets.toPersian()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (doneCount == exercise.targetSets) EmeraldSuccess else WarmMutedText
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = WarmMutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = SubtleDivider)
                Text(
                    text = exercise.coachNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMutedText
                )

                for (setNum in 1..exercise.targetSets) {
                    val key = "${exercise.exerciseId}:$setNum"
                    val logged = activeDrafts[key]
                    SetRowEditor(
                        setNumber = setNum,
                        defaultWeight = logged?.weightKg ?: exercise.suggestedWeightKg,
                        defaultReps = logged?.reps ?: 10,
                        isDone = logged != null,
                        initialNote = logged?.note ?: "",
                        onSave = { kg, reps, note -> onLogSet(setNum, kg, reps, note) },
                        onUndo = { onRemoveSet(setNum) }
                    )
                }

                GoldOutlinedButton(
                    text = "تایمر استراحت (${exercise.targetRestSeconds.toPersian()} ثانیه)",
                    onClick = onOpenTimer,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }
    }
}

@Composable
private fun SetRowEditor(
    setNumber: Int,
    defaultWeight: Float,
    defaultReps: Int,
    isDone: Boolean,
    initialNote: String,
    onSave: (Float, Int, String) -> Unit,
    onUndo: () -> Unit
) {
    var weightText by remember(defaultWeight, isDone) {
        mutableStateOf(
            if (defaultWeight <= 0f) "0"
            else if (defaultWeight % 1f == 0f) defaultWeight.toInt().toString()
            else defaultWeight.toString()
        )
    }
    var repsText by remember(defaultReps, isDone) { mutableStateOf(defaultReps.toString()) }
    var noteText by remember(initialNote, isDone) { mutableStateOf(initialNote) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDone) EmeraldContainer.copy(alpha = 0.45f) else ObsidianDeep)
            .border(
                1.dp,
                if (isDone) EmeraldSuccess.copy(alpha = 0.6f) else SubtleDivider,
                RoundedCornerShape(12.dp)
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ست ${setNumber.toPersian()}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isDone) EmeraldSuccess else ChampagneGold,
                modifier = Modifier.width(44.dp)
            )
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("ک.گ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                colors = goldTextFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )
            OutlinedTextField(
                value = repsText,
                onValueChange = { repsText = it },
                label = { Text("تکرار") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.85f),
                colors = goldTextFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )
            IconButton(
                onClick = {
                    if (isDone) {
                        onUndo()
                    } else {
                        val kg = weightText.normalizeDigitsToLatin().toFloatOrNull() ?: 0f
                        val reps = repsText.normalizeDigitsToLatin().toIntOrNull()?.coerceAtLeast(1) ?: 10
                        onSave(kg, reps, noteText)
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDone) EmeraldSuccess else ChampionshipGold)
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Default.DoneAll else Icons.Default.Check,
                    contentDescription = if (isDone) "لغو ثبت ست" else "ثبت ست",
                    tint = ObsidianVoid
                )
            }
        }
        if (!isDone) {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text("یادداشت وزنه (اختیاری)...", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = goldTextFieldColors(),
                shape = RoundedCornerShape(10.dp)
            )
        } else if (noteText.isNotBlank()) {
            Text(
                text = "یادداشت: $noteText",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldSuccess
            )
        }
    }
}
