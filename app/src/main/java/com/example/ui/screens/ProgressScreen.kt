package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.catalog.ExerciseCatalog
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.JalaliDate
import com.example.util.normalizeDigitsToLatin
import com.example.util.toPersian
import com.example.util.toPersianDecimal
import com.example.util.toPersianGrouped

private enum class ProgressSubTab(val labelFa: String) {
    CHARTS("نمودارها"),
    NOTEBOOK("دفترچه وزنه‌ها"),
    HISTORY("تاریخچه")
}

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    onAddBodyMeasurement: (Float, Float?, Float?, String) -> Unit,
    onDeleteMeasurement: (Int) -> Unit,
    onAddWeightNote: (String, String, Float, Int, String) -> Unit,
    onDeleteWeightNote: (Int) -> Unit,
    onDeleteWorkoutLog: (Int) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableStateOf(ProgressSubTab.CHARTS) }
    var showAddWeightDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var selectedChartExercise by remember { mutableStateOf<String?>(null) }

    val totalVolume = remember(uiState.workoutLogs) {
        uiState.workoutLogs.sumOf { it.totalVolumeKg.toDouble() }.toInt()
    }
    val personalBestNote = remember(uiState.weightNotes) {
        uiState.weightNotes.maxByOrNull { it.weightKg }
    }
    val loggedExerciseNames = remember(uiState.weightNotes) {
        uiState.weightNotes.map { it.exerciseName }.distinct()
    }
    val activeExerciseName = selectedChartExercise
        ?.takeIf { it in loggedExerciseNames }
        ?: loggedExerciseNames.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "پیشرفت و سوابق",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = "نمودارهای بصری، تاریخچه جلسات و دفترچه وزنه‌ها",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                }
            }
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMiniCard(
                    label = "جلسات ثبت‌شده",
                    value = uiState.workoutLogs.size.toPersian(),
                    unit = "جلسه",
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    label = "مجموع حجم",
                    value = totalVolume.toPersianGrouped(),
                    unit = "ک.گ",
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    label = "بیشترین وزنه",
                    value = (personalBestNote?.weightKg ?: 0f).toPersianDecimal(1),
                    unit = "ک.گ",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Segmented Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CarbonSlate)
                    .border(1.dp, SubtleDivider, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ProgressSubTab.entries.forEach { tab ->
                    val selected = subTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) BronzeContainer else ObsidianVoid.copy(alpha = 0f))
                            .border(
                                1.dp,
                                if (selected) ChampagneGold else ObsidianVoid.copy(alpha = 0f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { subTab = tab }
                            .testTag("progress_subtab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.labelFa,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) ChampagneGold else WarmMutedText
                        )
                    }
                }
            }
        }

        when (subTab) {
            ProgressSubTab.CHARTS -> {
                if (!uiState.accessStatus.hasProAccess) {
                    item {
                        ProLockOverlayCard(
                            title = "نمودارهای پیشرفته نسخه پرو",
                            description = "برای مشاهده نمودار روند وزن بدن، حجم تمرین و رشد قدرت در هر حرکت، نسخه پرو را با پرداخت یک‌باره ۶۰,۰۰۰ تومان فعال کنید.",
                            onUnlockClick = onOpenPaywall
                        )
                    }
                } else {
                    // Body Weight Chart
                    item {
                        LuxuryCard(goldBorder = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "نمودار تغییرات وزن بدن",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold
                                )
                                GoldOutlinedButton(
                                    text = "ثبت وزن",
                                    onClick = { showAddWeightDialog = true },
                                    testTag = "open_add_weight_button"
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            val weightPoints = uiState.bodyMeasurements.map {
                                ChartPoint(
                                    label = JalaliDate.fromMillis(it.recordedAt).formatShort(),
                                    value = it.weightKg
                                )
                            }
                            GoldLineChart(
                                points = weightPoints,
                                unitLabel = "ک.گ",
                                emptyMessage = "با دکمه ثبت وزن، اولین نقطه نمودار را ایجاد کنید"
                            )
                        }
                    }

                    // Volume Bar Chart
                    item {
                        LuxuryCard {
                            Text(
                                text = "حجم وزنه جابجا شده در جلسات اخیر",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val volumePoints = uiState.workoutLogs.take(8).reversed().map {
                                ChartPoint(
                                    label = JalaliDate.fromMillis(it.completedAt).formatShort(),
                                    value = it.totalVolumeKg
                                )
                            }
                            GoldBarChart(
                                points = volumePoints,
                                unitLabel = "ک.گ"
                            )
                        }
                    }

                    // Per-exercise strength curve
                    item {
                        LuxuryCard {
                            Text(
                                text = "روند قدرت بر اساس حرکت",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (loggedExerciseNames.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(loggedExerciseNames) { exName ->
                                        val isSel = exName == activeExerciseName
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSel) BronzeContainer else ObsidianDeep)
                                                .border(1.dp, if (isSel) ChampagneGold else SubtleDivider, RoundedCornerShape(10.dp))
                                                .clickable { selectedChartExercise = exName }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = exName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSel) ChampagneGold else WarmMutedText
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                val strengthPoints = uiState.weightNotes
                                    .filter { it.exerciseName == activeExerciseName }
                                    .sortedBy { it.recordedAt }
                                    .map {
                                        ChartPoint(
                                            label = JalaliDate.fromMillis(it.recordedAt).formatShort(),
                                            value = it.weightKg
                                        )
                                    }
                                GoldLineChart(
                                    points = strengthPoints,
                                    unitLabel = "ک.گ"
                                )
                            } else {
                                Text(
                                    text = "پس از ثبت اولین وزنه در بخش تمرین یا دفترچه وزنه‌ها، منحنی رشد قدرت اینجا ترسیم می‌شود.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText
                                )
                            }
                        }
                    }

                    // Recent body measurements list
                    if (uiState.bodyMeasurements.isNotEmpty()) {
                        item {
                            Text(
                                text = "ثبت‌های وزن بدن",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                        }
                        items(uiState.bodyMeasurements.reversed(), key = { "bm_${it.id}" }) { bm ->
                            LuxuryCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${bm.weightKg.toPersianDecimal(1)} کیلوگرم",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampagneGold
                                        )
                                        val extras = buildList {
                                            if (bm.waistCm != null) add("دور کمر: ${bm.waistCm.toPersianDecimal(1)} س.م")
                                            if (bm.armCm != null) add("دور بازو: ${bm.armCm.toPersianDecimal(1)} س.م")
                                        }.joinToString(" • ")
                                        Text(
                                            text = JalaliDate.fromMillis(bm.recordedAt).formatFull() +
                                                if (extras.isNotEmpty()) " • $extras" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmMutedText
                                        )
                                    }
                                    IconButton(onClick = { onDeleteMeasurement(bm.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = WarmMutedText)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ProgressSubTab.NOTEBOOK -> {
                item {
                    GoldPrimaryButton(
                        text = "یادداشت وزنه جدید",
                        onClick = { showAddNoteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "add_weight_note_button",
                        leadingIcon = {
                            Icon(Icons.Default.Add, contentDescription = null, tint = ObsidianVoid)
                        }
                    )
                }

                if (uiState.weightNotes.isEmpty()) {
                    item {
                        LuxuryCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.EditNote, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(40.dp))
                                Text(
                                    text = "دفترچه وزنه‌ها خالی است",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                                Text(
                                    text = "وزنه‌های جابجا شده، تعداد تکرار و نکات شخصی خود را اینجا یادداشت کنید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.weightNotes, key = { "wn_${it.id}" }) { note ->
                        val isPr = uiState.weightNotes
                            .filter { it.exerciseName == note.exerciseName }
                            .maxOfOrNull { it.weightKg } == note.weightKg && note.weightKg > 0f
                        LuxuryCard(goldBorder = isPr) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = note.exerciseName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = IvoryText
                                        )
                                        if (isPr) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(BronzeContainer)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "رکورد",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = ChampagneGold
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${note.weightKg.toPersianDecimal(1)} کیلوگرم × ${note.reps.toPersian()} تکرار",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ChampagneGold
                                    )
                                    if (note.note.isNotBlank()) {
                                        Text(
                                            text = note.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmMutedText
                                        )
                                    }
                                    Text(
                                        text = JalaliDate.fromMillis(note.recordedAt).formatFull(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmMutedText.copy(alpha = 0.75f)
                                    )
                                }
                                IconButton(onClick = { onDeleteWeightNote(note.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف یادداشت", tint = WarmMutedText)
                                }
                            }
                        }
                    }
                }
            }

            ProgressSubTab.HISTORY -> {
                if (uiState.workoutLogs.isEmpty()) {
                    item {
                        LuxuryCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(40.dp))
                                Text(
                                    text = "هنوز جلسه تمرینی ذخیره نشده است",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                                Text(
                                    text = "پس از پایان تمرین در بخش تمرین، دکمه ذخیره جلسه را بزنید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmMutedText
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.workoutLogs, key = { "wl_${it.id}" }) { log ->
                        LuxuryCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(BronzeContainer)
                                            .border(1.dp, ChampionshipGold, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "ر${log.dayNumber.toPersian()}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = ChampagneGold
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = log.dayTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = IvoryText
                                        )
                                        Text(
                                            text = "${JalaliDate.fromMillis(log.completedAt).formatFull()} • ${log.durationMinutes.toPersian()} دقیقه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmMutedText
                                        )
                                        Text(
                                            text = "${log.completedSetsCount.toPersian()} ست • حجم کل ${log.totalVolumeKg.toInt().toPersianGrouped()} ک.گ",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ChampagneGold
                                        )
                                        if (log.note.isNotBlank()) {
                                            Text(
                                                text = log.note,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WarmMutedText
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { onDeleteWorkoutLog(log.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف جلسه", tint = WarmMutedText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddWeightDialog) {
        AddBodyMeasurementDialog(
            initialWeight = uiState.profile?.weightKg ?: 70f,
            onDismiss = { showAddWeightDialog = false },
            onSave = { w, waist, arm, note ->
                onAddBodyMeasurement(w, waist, arm, note)
                showAddWeightDialog = false
            }
        )
    }

    if (showAddNoteDialog) {
        AddWeightNoteDialog(
            onDismiss = { showAddNoteDialog = false },
            onSave = { exId, exName, kg, reps, note ->
                onAddWeightNote(exId, exName, kg, reps, note)
                showAddNoteDialog = false
            }
        )
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    LuxuryCard(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = WarmMutedText, maxLines = 1)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = ChampagneGold,
            maxLines = 1
        )
        Text(text = unit, style = MaterialTheme.typography.labelSmall, color = WarmMutedText)
    }
}

@Composable
private fun AddBodyMeasurementDialog(
    initialWeight: Float,
    onDismiss: () -> Unit,
    onSave: (Float, Float?, Float?, String) -> Unit
) {
    var weightText by remember { mutableStateOf(initialWeight.toString()) }
    var waistText by remember { mutableStateOf("") }
    var armText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        LuxuryCard(goldBorder = true) {
            Text("ثبت وزن و سایز بدن", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("وزن فعلی (کیلوگرم)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = goldTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = waistText,
                    onValueChange = { waistText = it },
                    label = { Text("دور کمر (س.م)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = goldTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = armText,
                    onValueChange = { armText = it },
                    label = { Text("دور بازو (س.م)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = goldTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("یادداشت (اختیاری)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = goldTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldOutlinedButton("انصراف", onDismiss, modifier = Modifier.weight(0.45f))
                GoldPrimaryButton(
                    text = "ثبت",
                    onClick = {
                        val w = weightText.normalizeDigitsToLatin().toFloatOrNull() ?: initialWeight
                        val waist = waistText.normalizeDigitsToLatin().toFloatOrNull()
                        val arm = armText.normalizeDigitsToLatin().toFloatOrNull()
                        onSave(w, waist, arm, noteText)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "save_body_measurement_button"
                )
            }
        }
    }
}

@Composable
private fun AddWeightNoteDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Float, Int, String) -> Unit
) {
    var selectedEx by remember { mutableStateOf(ExerciseCatalog.all.first()) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var kgText by remember { mutableStateOf("") }
    var repsText by remember { mutableStateOf("10") }
    var noteText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        LuxuryCard(goldBorder = true) {
            Text("یادداشت وزنه جابجا شده", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
            Spacer(modifier = Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedEx.nameFa,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("انتخاب حرکت") },
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = ChampagneGold) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = GoldBorderSubtle,
                        disabledTextColor = IvoryText,
                        disabledLabelColor = ChampagneGold,
                        disabledContainerColor = ObsidianDeep
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { dropdownExpanded = true }
                        .testTag("select_exercise_dropdown")
                )
                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier
                        .background(CarbonSlate)
                        .heightIn(max = 260.dp)
                ) {
                    ExerciseCatalog.all.forEach { ex ->
                        DropdownMenuItem(
                            text = { Text(ex.nameFa, color = IvoryText) },
                            onClick = {
                                selectedEx = ex
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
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
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("یادداشت (فرم، احساس فشار، ...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = goldTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldOutlinedButton("انصراف", onDismiss, modifier = Modifier.weight(0.45f))
                GoldPrimaryButton(
                    text = "ذخیره",
                    onClick = {
                        val kg = kgText.normalizeDigitsToLatin().toFloatOrNull() ?: 0f
                        val reps = repsText.normalizeDigitsToLatin().toIntOrNull()?.coerceAtLeast(1) ?: 10
                        onSave(selectedEx.id, selectedEx.nameFa, kg, reps, noteText)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "save_weight_note_button"
                )
            }
        }
    }
}
