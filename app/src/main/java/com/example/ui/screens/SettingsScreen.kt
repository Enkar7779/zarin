package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.AudioSettings
import com.example.domain.FitnessPlanGenerator
import com.example.ui.MainUiState
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.*
import com.example.util.toPersian
import com.example.util.toPersianDecimal

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onEditProfile: () -> Unit,
    onRegeneratePlan: () -> Unit,
    onUpdateAudio: ((AudioSettings) -> AudioSettings) -> Unit,
    onTestVoice: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenMyket: () -> Unit,
    onCopiedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val audio = uiState.audioSettings
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "تنظیمات و حساب",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = "مدیریت مشخصات، راهنمای صوتی و وضعیت اشتراک",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmMutedText
                )
            }
        }

        // Pro Status Banner
        item {
            LuxuryCard(goldBorder = true, onClick = onOpenPaywall) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(BronzeContainer)
                                .border(1.dp, ChampagneGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = when {
                                    uiState.accessStatus.isProActivated -> "نسخه پرو فعال است"
                                    uiState.accessStatus.isTrialActive -> "دوره آزمایشی ۲ روزه فعال"
                                    else -> "دوره آزمایشی به پایان رسید"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                            Text(
                                text = when {
                                    uiState.accessStatus.isProActivated -> "دسترسی همیشگی به تمام امکانات"
                                    uiState.accessStatus.isTrialActive -> "باقی‌مانده: ${uiState.accessStatus.remainingHours.toPersian()} ساعت و ${uiState.accessStatus.remainingMinutes.toPersian()} دقیقه"
                                    else -> "ارتقا به نسخه پرو • ۶۰,۰۰۰ تومان"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.accessStatus.hasProAccess) EmeraldSuccess else CrimsonError
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = null,
                        tint = ChampagneGold
                    )
                }
                if (!uiState.accessStatus.isProActivated) {
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldPrimaryButton(
                        text = "فعال‌سازی نسخه پرو • ۶۰,۰۰۰ تومان",
                        onClick = onOpenPaywall,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_upgrade_pro_button"
                    )
                }
            }
        }

        // User Profile Card
        if (profile != null) {
            item {
                val bmi = FitnessPlanGenerator.calculateBmi(profile.weightKg, profile.heightCm)
                LuxuryCard {
                    Text(
                        text = "مشخصات اندام شما",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileInfoRow("نام", profile.fullName)
                    ProfileInfoRow("سن و جنسیت", "${profile.age.toPersian()} سال • ${profile.gender}")
                    ProfileInfoRow("قد و وزن", "${profile.heightCm.toPersian()} سانتی‌متر • ${profile.weightKg.toPersianDecimal(1)} کیلوگرم")
                    ProfileInfoRow("وزن هدف", "${profile.targetWeightKg.toPersianDecimal(1)} کیلوگرم")
                    ProfileInfoRow("شاخص BMI", "${bmi.toPersianDecimal(1)} (${FitnessPlanGenerator.bmiLabel(bmi)})")
                    ProfileInfoRow("سابقه تمرین", "${profile.experienceMonths.toPersian()} ماه (${FitnessPlanGenerator.experienceTier(profile.experienceMonths)})")
                    ProfileInfoRow("هدف و برنامه", "${profile.goal} • ${profile.trainingDaysPerWeek.toPersian()} روز")
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldOutlinedButton(
                            text = "ویرایش مشخصات",
                            onClick = onEditProfile,
                            modifier = Modifier.weight(1f),
                            testTag = "edit_profile_button"
                        )
                        GoldOutlinedButton(
                            text = "برنامه جدید",
                            onClick = onRegeneratePlan,
                            modifier = Modifier.weight(1f),
                            testTag = "settings_regenerate_button"
                        )
                    }
                }
            }
        }

        // Rest Timer & Voice Settings
        item {
            LuxuryCard {
                Text(
                    text = "تایمر استراحت و راهنمای صوتی",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsToggleRow(
                    title = "اعلام صوتی پایان استراحت",
                    subtitle = if (uiState.isPersianVoiceReady) "موتور صوتی آماده است" else "همراه با زنگ هشدار واضح",
                    checked = audio.voiceEnabled,
                    onCheckedChange = { onUpdateAudio { s -> s.copy(voiceEnabled = it) } }
                )
                SettingsToggleRow(
                    title = "هشدار ۱۰ ثانیه پایانی",
                    subtitle = "اعلام کوتاه پیش از شروع ست جدید",
                    checked = audio.warning10sEnabled,
                    onCheckedChange = { onUpdateAudio { s -> s.copy(warning10sEnabled = it) } }
                )
                SettingsToggleRow(
                    title = "لرزش هنگام پایان استراحت",
                    subtitle = "بازخورد لمسی دوگانه",
                    checked = audio.vibrationEnabled,
                    onCheckedChange = { onUpdateAudio { s -> s.copy(vibrationEnabled = it) } }
                )
                SettingsToggleRow(
                    title = "شروع خودکار تایمر پس از ثبت ست",
                    subtitle = "بلافاصله پس از تیک زدن هر ست",
                    checked = audio.autoStartTimer,
                    onCheckedChange = { onUpdateAudio { s -> s.copy(autoStartTimer = it) } }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "زمان پیش‌فرض استراحت",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(60, 90, 120).forEach { sec ->
                            val sel = audio.defaultRestSeconds == sec
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) BronzeContainer else ObsidianDeep)
                                    .border(1.dp, if (sel) ChampagneGold else SubtleDivider, RoundedCornerShape(10.dp))
                                    .clickable { onUpdateAudio { s -> s.copy(defaultRestSeconds = sec) } }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${sec.toPersian()}ث",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (sel) ChampagneGold else WarmMutedText
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                GoldOutlinedButton(
                    text = "آزمایش راهنمای صوتی و لرزش",
                    onClick = onTestVoice,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "test_voice_button",
                    leadingIcon = {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }

        // Device code & Myket
        item {
            LuxuryCard {
                Text(
                    text = "اطلاعات دستگاه و فروشگاه",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianDeep)
                        .border(1.dp, SubtleDivider, RoundedCornerShape(12.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(uiState.accessStatus.deviceCode))
                            onCopiedMessage("کد اختصاصی دستگاه کپی شد")
                        }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("کد اختصاصی دستگاه", style = MaterialTheme.typography.labelSmall, color = WarmMutedText)
                        Text(
                            text = uiState.accessStatus.deviceCode,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ChampagneGold
                        )
                    }
                    Icon(Icons.Default.ContentCopy, contentDescription = "کپی", tint = ChampagneGold, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                GoldOutlinedButton(
                    text = "ثبت امتیاز و پشتیبانی در مایکت",
                    onClick = onOpenMyket,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "open_myket_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "زرین‌فیت • نسخه ۱.۰",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmMutedText,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = WarmMutedText)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = IvoryText)
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = WarmMutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = ChampionshipGold,
                uncheckedThumbColor = WarmMutedText,
                uncheckedTrackColor = ElevatedCharcoal
            )
        )
    }
}
