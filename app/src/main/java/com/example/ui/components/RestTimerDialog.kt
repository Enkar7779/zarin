package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.RestTimerState
import com.example.ui.theme.*
import com.example.util.formatTimerPersian
import com.example.util.toPersian

private val timerPresets = listOf(30, 45, 60, 90, 120, 180)

@Composable
fun RestTimerDialog(
    state: RestTimerState,
    voiceEnabled: Boolean,
    onToggleVoice: () -> Unit,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    onAdjust: (Int) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    val rawProgress = if (state.totalSeconds > 0) {
        state.remainingSeconds.toFloat() / state.totalSeconds.toFloat()
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 350),
        label = "timer_ring"
    )

    Dialog(
        onDismissRequest = onMinimize,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            goldBorder = true
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = ChampagneGold
                    )
                    Text(
                        text = "تایمر استراحت",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleVoice,
                        modifier = Modifier.testTag("timer_voice_toggle")
                    ) {
                        Icon(
                            imageVector = if (voiceEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "تغییر وضعیت راهنمای صوتی",
                            tint = if (voiceEnabled) ChampagneGold else WarmMutedText
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("timer_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "بستن تایمر",
                            tint = WarmMutedText
                        )
                    }
                }
            }

            if (state.exerciseName.isNotBlank()) {
                Text(
                    text = state.exerciseName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChampagneGold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Ring
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                GoldProgressRing(
                    progress = animatedProgress,
                    size = 198.dp,
                    strokeWidth = 11.dp,
                    accentColor = if (state.finishedRecently) EmeraldSuccess else ChampionshipGold
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatTimerPersian(state.remainingSeconds),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 44.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = if (state.finishedRecently) EmeraldSuccess else ChampagneGold
                        )
                        Text(
                            text = when {
                                state.finishedRecently -> "آماده ست بعدی!"
                                state.isRunning -> "در حال استراحت..."
                                else -> "مکث شده"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.finishedRecently) EmeraldSuccess else WarmMutedText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick -15 / +15
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldOutlinedButton(
                    text = "۱۵- ثانیه",
                    onClick = { onAdjust(-15) },
                    testTag = "timer_minus_15"
                )
                GoldOutlinedButton(
                    text = "۱۵+ ثانیه",
                    onClick = { onAdjust(15) },
                    testTag = "timer_plus_15"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Presets
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(timerPresets) { sec ->
                    val selected = state.totalSeconds == sec
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) BronzeContainer else ObsidianDeep)
                            .border(
                                1.dp,
                                if (selected) ChampagneGold else SubtleDivider,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectPreset(sec) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${sec.toPersian()} ث",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) ChampagneGold else WarmMutedText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(GraphiteSurface)
                        .border(1.dp, SubtleDivider, CircleShape)
                        .testTag("timer_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "بازنشانی تایمر",
                        tint = IvoryText
                    )
                }
                GoldPrimaryButton(
                    text = if (state.isRunning) "توقف موقت" else if (state.finishedRecently) "شروع دوباره" else "شروع استراحت",
                    onClick = onStartPause,
                    modifier = Modifier.weight(1f),
                    testTag = "timer_start_pause_button",
                    leadingIcon = {
                        Icon(
                            imageVector = if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = ObsidianVoid
                        )
                    }
                )
            }

            if (state.isRunning) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onMinimize,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("timer_minimize_button")
                ) {
                    Text(
                        text = "ادامه در پس‌زمینه برنامه",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmMutedText
                    )
                }
            }
        }
    }
}
