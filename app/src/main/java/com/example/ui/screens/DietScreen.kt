package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.MainUiState
import com.example.ui.components.GoldProgressRing
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.*
import com.example.util.toPersian
import com.example.util.toPersianDecimal
import com.example.util.toPersianGrouped

@Composable
fun DietScreen(
    uiState: MainUiState,
    onSelectVariant: (Int) -> Unit,
    onToggleMeal: (Int, Boolean) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile ?: return
    val mealsForVariant = remember(uiState.dietMeals, uiState.selectedDietVariant) {
        uiState.dietMeals
            .filter { it.dayVariant == uiState.selectedDietVariant }
            .sortedBy { it.slotOrder }
    }
    val completedCalories = mealsForVariant
        .filter { uiState.completedMealIds.contains(it.id) }
        .sumOf { it.calories }
    val targetWaterGlasses = (profile.waterLiters * 4f).toInt().coerceIn(6, 16)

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
                        text = "رژیم غذایی اختصاصی",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = "تنظیم‌شده برای ${profile.goal}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                }
            }
        }

        // Daily Calorie & Macro Summary Card
        item {
            LuxuryCard(goldBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GoldProgressRing(
                        progress = if (profile.dailyCalories > 0) {
                            completedCalories.toFloat() / profile.dailyCalories.toFloat()
                        } else 0f,
                        size = 98.dp,
                        strokeWidth = 9.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = profile.dailyCalories.toPersianGrouped(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = ChampagneGold
                            )
                            Text(
                                text = "کالری روزانه",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmMutedText
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MacroBarRow("پروتئین", "${profile.proteinGrams.toPersian()} گرم", EmeraldSuccess, 0.85f)
                        MacroBarRow("کربوهیدرات", "${profile.carbsGrams.toPersian()} گرم", ChampagneGold, 0.72f)
                        MacroBarRow("چربی مفید", "${profile.fatGrams.toPersian()} گرم", InfoBlueGold, 0.45f)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = SubtleDivider)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "دریافتی ثبت‌شده امروز:",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmMutedText
                    )
                    Text(
                        text = "${completedCalories.toPersianGrouped()} از ${profile.dailyCalories.toPersianGrouped()} کالری",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                }
            }
        }

        // Water Intake Card
        item {
            LuxuryCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ObsidianDeep)
                                .border(1.dp, InfoBlueGold.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = InfoBlueGold
                            )
                        }
                        Column {
                            Text(
                                text = "آب مصرفی امروز",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText
                            )
                            Text(
                                text = "${uiState.waterGlasses.toPersian()} از ${targetWaterGlasses.toPersian()} لیوان (هدف ${profile.waterLiters.toPersianDecimal(1)} لیتر)",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmMutedText
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { onAdjustWater(-1) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GraphiteSurface)
                                .testTag("water_minus_button")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "کاهش آب", tint = IvoryText)
                        }
                        IconButton(
                            onClick = { onAdjustWater(1) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ChampionshipGold)
                                .testTag("water_plus_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "افزودن آب", tint = ObsidianVoid)
                        }
                    }
                }
            }
        }

        // Day Variant Selector (Variant 1 & 2 locked after trial)
        item {
            Text(
                text = "منوی غذایی پیشنهادی",
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("برنامه ۱", "برنامه ۲", "برنامه ۳").forEachIndexed { idx, label ->
                    val selected = uiState.selectedDietVariant == idx
                    val locked = !uiState.accessStatus.hasProAccess && idx > 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) BronzeContainer else CarbonSlate)
                            .border(
                                1.dp,
                                if (selected) ChampagneGold else SubtleDivider,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectVariant(idx) }
                            .testTag("diet_variant_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) ChampagneGold else if (locked) WarmMutedText else IvoryText
                            )
                        }
                    }
                }
            }
        }

        // Meals List
        items(mealsForVariant, key = { it.id }) { meal ->
            val checked = uiState.completedMealIds.contains(meal.id)
            LuxuryCard(
                goldBorder = checked,
                onClick = { onToggleMeal(meal.id, !checked) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (checked) ChampionshipGold else ObsidianDeep)
                            .border(1.5.dp, if (checked) ChampagneGold else SubtleDivider, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (checked) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "مصرف شد",
                                tint = ObsidianVoid,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = meal.slotName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ChampagneGold
                            )
                            Text(
                                text = "${meal.calories.toPersianGrouped()} کالری",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText
                            )
                        }
                        Text(
                            text = meal.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Text(
                            text = meal.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmMutedText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MacroPill("پروتئین ${meal.proteinG.toPersian()}گ", EmeraldSuccess)
                            MacroPill("کربو ${meal.carbsG.toPersian()}گ", ChampagneGold)
                            MacroPill("چربی ${meal.fatG.toPersian()}گ", InfoBlueGold)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        if (uiState.accessStatus.hasProAccess) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "جایگزین: ${meal.swapTip}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold.copy(alpha = 0.85f)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.clickable(onClick = onOpenPaywall),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = WarmMutedText, modifier = Modifier.size(13.dp))
                                Text(
                                    text = "مشاهده پیشنهاد جایگزینی (نسخه پرو)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmMutedText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroBarRow(
    label: String,
    valueText: String,
    accent: Color,
    fraction: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = WarmMutedText)
            Text(valueText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ElevatedCharcoal)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
        }
    }
}

@Composable
private fun MacroPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
