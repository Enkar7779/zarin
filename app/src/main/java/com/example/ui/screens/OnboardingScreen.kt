package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.domain.FitnessPlanGenerator
import com.example.domain.UserOnboardingInput
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.*
import com.example.util.normalizeDigitsToLatin
import com.example.util.toPersian
import com.example.util.toPersianDecimal

@Composable
fun OnboardingScreen(
    existingProfile: UserProfileEntity? = null,
    isGenerating: Boolean = false,
    onCancelEdit: (() -> Unit)? = null,
    onSubmit: (UserOnboardingInput) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var fullName by remember { mutableStateOf(existingProfile?.fullName ?: "") }
    var gender by remember { mutableStateOf(existingProfile?.gender ?: "مرد") }
    var ageText by remember { mutableStateOf((existingProfile?.age ?: 26).toString()) }
    var heightText by remember { mutableStateOf((existingProfile?.heightCm ?: 176).toString()) }
    var weightText by remember { mutableStateOf((existingProfile?.weightKg ?: 74f).toInt().toString()) }
    var targetWeightText by remember { mutableStateOf((existingProfile?.targetWeightKg ?: 70f).toInt().toString()) }
    var experienceMonths by remember { mutableIntStateOf(existingProfile?.experienceMonths ?: 6) }
    var trainingDays by remember { mutableIntStateOf(existingProfile?.trainingDaysPerWeek ?: 4) }
    var selectedGoal by remember { mutableStateOf(existingProfile?.goal ?: FitnessPlanGenerator.goals.first()) }
    var selectedEquipment by remember { mutableStateOf(existingProfile?.equipment ?: FitnessPlanGenerator.equipmentOptions.first()) }
    var selectedActivity by remember { mutableStateOf(existingProfile?.activityLevel ?: FitnessPlanGenerator.activityLevels[1]) }

    BackHandler(enabled = step > 0 || onCancelEdit != null) {
        if (step > 0) step -= 1 else onCancelEdit?.invoke()
    }

    val age = ageText.normalizeDigitsToLatin().toIntOrNull()?.coerceIn(14, 80) ?: 26
    val height = heightText.normalizeDigitsToLatin().toIntOrNull()?.coerceIn(130, 220) ?: 175
    val weight = weightText.normalizeDigitsToLatin().toFloatOrNull()?.coerceIn(35f, 200f) ?: 74f
    val targetWeight = targetWeightText.normalizeDigitsToLatin().toFloatOrNull()?.coerceIn(35f, 200f) ?: weight
    val bmi = FitnessPlanGenerator.calculateBmi(weight, height)

    Scaffold(
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero branding header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, GoldBorderSubtle, RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_hero_workout),
                        contentDescription = "بنر باشگاه زرین‌فیت",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianHeroScrim)
                    )
                    if (onCancelEdit != null) {
                        IconButton(
                            onClick = onCancelEdit,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "انصراف", tint = IvoryText)
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (existingProfile == null) "به زرین‌فیت خوش آمدید" else "ویرایش مشخصات اندام",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = "طراحی برنامه تمرین و رژیم غذایی منحصر به شما",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.85f)
                        )
                    }
                }

                // Step progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("مشخصات فردی", "ابعاد بدن", "سابقه و هدف").forEachIndexed { idx, label ->
                        val active = idx == step
                        val done = idx < step
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        when {
                                            active -> ChampionshipGold
                                            done -> AntiqueGold
                                            else -> ElevatedCharcoal
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (active) ChampagneGold else WarmMutedText
                            )
                        }
                    }
                }

                // Animated step cards
                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    when (currentStep) {
                        0 -> LuxuryCard(goldBorder = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = "اطلاعات پایه شما",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGold
                                )
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("نام یا نام مستعار") },
                                    placeholder = { Text("مثلاً علی") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_user_name"),
                                    colors = goldTextFieldColors(),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                Text(
                                    text = "جنسیت",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    listOf("مرد", "زن").forEach { option ->
                                        val selected = gender == option
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 52.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (selected) BronzeContainer else ObsidianDeep)
                                                .border(
                                                    1.dp,
                                                    if (selected) ChampagneGold else SubtleDivider,
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .clickable { gender = option }
                                                .testTag("gender_$option"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (option == "مرد") Icons.Default.Male else Icons.Default.Female,
                                                    contentDescription = null,
                                                    tint = if (selected) ChampagneGold else WarmMutedText
                                                )
                                                Text(
                                                    text = option,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (selected) ChampagneGold else IvoryText
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = { if (it.length <= 2) ageText = it },
                                    label = { Text("سن (سال)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_age"),
                                    colors = goldTextFieldColors(),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                Text(
                                    text = "میزان فعالیت روزمره خارج از باشگاه",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText
                                )
                                FitnessPlanGenerator.activityLevels.forEach { lvl ->
                                    val selected = selectedActivity == lvl
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) BronzeContainer else ObsidianDeep)
                                            .border(
                                                1.dp,
                                                if (selected) ChampagneGold else SubtleDivider,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedActivity = lvl }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = lvl,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (selected) ChampagneGold else IvoryText
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> LuxuryCard(goldBorder = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = "مشخصات قد و وزن",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = heightText,
                                        onValueChange = { if (it.length <= 3) heightText = it },
                                        label = { Text("قد (سانتی‌متر)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("input_height"),
                                        colors = goldTextFieldColors(),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = weightText,
                                        onValueChange = { if (it.length <= 5) weightText = it },
                                        label = { Text("وزن فعلی (ک.گ)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("input_weight"),
                                        colors = goldTextFieldColors(),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                                OutlinedTextField(
                                    value = targetWeightText,
                                    onValueChange = { if (it.length <= 5) targetWeightText = it },
                                    label = { Text("وزن هدف (کیلوگرم)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_target_weight"),
                                    colors = goldTextFieldColors(),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                // Live BMI Card
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(GoldSoftGradientBrush)
                                        .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "شاخص توده بدنی (BMI)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WarmMutedText
                                        )
                                        Text(
                                            text = FitnessPlanGenerator.bmiLabel(bmi),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampagneGold
                                        )
                                    }
                                    Text(
                                        text = bmi.toPersianDecimal(1),
                                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }

                        else -> LuxuryCard(goldBorder = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = "سابقه تمرین و هدف اصلی",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGold
                                )

                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "مدت سابقه بدنسازی",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = IvoryText
                                        )
                                        Text(
                                            text = "${experienceMonths.toPersian()} ماه (${FitnessPlanGenerator.experienceTier(experienceMonths)})",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = ChampagneGold
                                        )
                                    }
                                    Slider(
                                        value = experienceMonths.toFloat(),
                                        onValueChange = { experienceMonths = it.toInt() },
                                        valueRange = 0f..60f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = ChampagneGold,
                                            activeTrackColor = ChampionshipGold,
                                            inactiveTrackColor = ElevatedCharcoal
                                        )
                                    )
                                }

                                Text(
                                    text = "تعداد روزهای تمرین در هفته",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(3, 4, 5, 6).forEach { days ->
                                        val selected = trainingDays == days
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) BronzeContainer else ObsidianDeep)
                                                .border(
                                                    1.dp,
                                                    if (selected) ChampagneGold else SubtleDivider,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { trainingDays = days }
                                                .testTag("days_$days"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${days.toPersian()} روز",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = if (selected) ChampagneGold else IvoryText
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "هدف اصلی شما",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText
                                )
                                FitnessPlanGenerator.goals.forEach { goal ->
                                    val selected = selectedGoal == goal
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) BronzeContainer else ObsidianDeep)
                                            .border(
                                                1.dp,
                                                if (selected) ChampagneGold else SubtleDivider,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedGoal = goal }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = goal,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (selected) ChampagneGold else IvoryText
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "تجهیزات در دسترس",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FitnessPlanGenerator.equipmentOptions.forEach { eq ->
                                        val selected = selectedEquipment == eq
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) BronzeContainer else ObsidianDeep)
                                                .border(
                                                    1.dp,
                                                    if (selected) ChampagneGold else SubtleDivider,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { selectedEquipment = eq }
                                                .padding(horizontal = 6.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = eq,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) ChampagneGold else IvoryText,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        GoldOutlinedButton(
                            text = "قبلی",
                            onClick = { step -= 1 },
                            modifier = Modifier.weight(0.4f),
                            testTag = "onboarding_back_button",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                    GoldPrimaryButton(
                        text = if (step < 2) "مرحله بعد" else "ساخت برنامه اختصاصی",
                        onClick = {
                            if (step < 2) {
                                step += 1
                            } else {
                                onSubmit(
                                    UserOnboardingInput(
                                        fullName = fullName.trim().ifBlank { "ورزشکار" },
                                        age = age,
                                        gender = gender,
                                        heightCm = height,
                                        weightKg = weight,
                                        targetWeightKg = targetWeight,
                                        experienceMonths = experienceMonths,
                                        trainingDaysPerWeek = trainingDays,
                                        goal = selectedGoal,
                                        equipment = selectedEquipment,
                                        activityLevel = selectedActivity
                                    )
                                )
                            }
                        },
                        enabled = !isGenerating,
                        modifier = Modifier.weight(1f),
                        testTag = if (step < 2) "onboarding_next_button" else "onboarding_submit_button",
                        leadingIcon = if (step == 2) {
                            {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = ObsidianVoid,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else null
                    )
                }

                if (existingProfile == null) {
                    Text(
                        text = "۲ روز اول استفاده، تمام امکانات حرفه‌ای به‌صورت رایگان در دسترس شماست.",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmMutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                }
            }

            if (isGenerating) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianVoid.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = ChampionshipGold, strokeWidth = 3.dp)
                        Text(
                            text = "در حال محاسبه برنامه و رژیم اختصاصی شما...",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun goldTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ChampionshipGold,
    unfocusedBorderColor = SubtleDivider,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedLabelColor = ChampagneGold,
    unfocusedLabelColor = WarmMutedText,
    cursorColor = ChampagneGold,
    focusedContainerColor = ObsidianDeep,
    unfocusedContainerColor = ObsidianDeep
)
