package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.util.AccessStatus
import com.example.util.toPersian

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    goldBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val borderColor = if (goldBorder) GoldBorderStrong else GoldBorderSubtle
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .background(ObsidianCardGradient)
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "gold_primary_button",
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val brush = if (enabled) GoldGradientBrush else Brush.linearGradient(listOf(ElevatedCharcoal, GraphiteSurface))
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(brush)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) ObsidianVoid else WarmMutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "gold_outlined_button",
    leadingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = ChampagneGold,
            containerColor = BronzeContainer.copy(alpha = 0.4f)
        )
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TrialStatusBadge(
    accessStatus: AccessStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = when {
        accessStatus.isProActivated -> "نسخه پرو"
        accessStatus.isTrialActive -> "${accessStatus.remainingHours.toPersian()} ساعت رایگان"
        else -> "ارتقا به پرو"
    }
    val bgColor = when {
        accessStatus.isProActivated -> BronzeContainer
        accessStatus.isTrialActive -> BronzeContainer.copy(alpha = 0.85f)
        else -> CrimsonContainer
    }
    val borderColor = when {
        accessStatus.isProActivated -> ChampagneGold
        accessStatus.isTrialActive -> ChampionshipGold.copy(alpha = 0.8f)
        else -> CrimsonError.copy(alpha = 0.7f)
    }
    val contentColor = when {
        accessStatus.isProActivated -> ChampagneGold
        accessStatus.isTrialActive -> ChampagneGold
        else -> CrimsonError
    }

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(50.dp))
            .clickable(onClick = onClick)
            .testTag("trial_status_badge")
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = if (accessStatus.hasProAccess) Icons.Default.WorkspacePremium else Icons.Default.Lock,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun GoldProgressRing(
    progress: Float,
    size: Dp = 76.dp,
    strokeWidth: Dp = 7.dp,
    trackColor: Color = ElevatedCharcoal,
    accentColor: Color = ChampionshipGold,
    centerContent: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            val sweep = (progress.coerceIn(0f, 1f)) * 360f
            if (sweep > 0.5f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(AntiqueGold, accentColor, ChampagneGold, accentColor)),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@Composable
fun ProLockOverlayCard(
    title: String,
    description: String,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LuxuryCard(
        modifier = modifier.fillMaxWidth(),
        goldBorder = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(BronzeContainer)
                    .border(1.dp, ChampionshipGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "قفل نسخه پرو",
                    tint = ChampagneGold,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ChampagneGold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMutedText
            )
            Spacer(modifier = Modifier.height(4.dp))
            GoldPrimaryButton(
                text = "فعال‌سازی نسخه پرو • ۶۰,۰۰۰ تومان",
                onClick = onUnlockClick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "unlock_pro_inline_button"
            )
        }
    }
}

/**
 * Minimal anatomical silhouette highlighting the exact target muscle zone in metallic gold.
 */
@Composable
fun MuscleZoneMiniDiagram(
    highlightZone: String,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianDeep)
            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(14.dp))
            .padding(6.dp)
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val base = Color(0xFF34343F)
        val gold = ChampionshipGold
        val glow = ChampagneGold.copy(alpha = 0.35f)

        fun colorFor(vararg zones: String): Color =
            if (zones.contains(highlightZone)) gold else base

        // Head
        drawCircle(color = base, radius = w * 0.11f, center = Offset(cx, h * 0.13f))

        // Shoulders
        val shColor = colorFor("shoulders")
        if (highlightZone == "shoulders") {
            drawCircle(glow, radius = w * 0.14f, center = Offset(cx - w * 0.22f, h * 0.29f))
            drawCircle(glow, radius = w * 0.14f, center = Offset(cx + w * 0.22f, h * 0.29f))
        }
        drawCircle(shColor, radius = w * 0.085f, center = Offset(cx - w * 0.22f, h * 0.29f))
        drawCircle(shColor, radius = w * 0.085f, center = Offset(cx + w * 0.22f, h * 0.29f))

        // Torso (Chest/Back)
        val torsoColor = colorFor("chest", "back")
        if (highlightZone == "chest" || highlightZone == "back") {
            drawRoundRect(
                color = glow,
                topLeft = Offset(cx - w * 0.19f, h * 0.23f),
                size = Size(w * 0.38f, h * 0.19f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
        drawRoundRect(
            color = torsoColor,
            topLeft = Offset(cx - w * 0.16f, h * 0.25f),
            size = Size(w * 0.32f, h * 0.15f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Core / Abs
        val coreColor = colorFor("core")
        drawRoundRect(
            color = coreColor,
            topLeft = Offset(cx - w * 0.13f, h * 0.41f),
            size = Size(w * 0.26f, h * 0.16f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Arms (Biceps / Triceps)
        val armColor = colorFor("biceps", "triceps")
        drawRoundRect(
            color = armColor,
            topLeft = Offset(cx - w * 0.29f, h * 0.35f),
            size = Size(w * 0.09f, h * 0.23f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = armColor,
            topLeft = Offset(cx + w * 0.20f, h * 0.35f),
            size = Size(w * 0.09f, h * 0.23f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Glutes / Hips
        val gluteColor = colorFor("glutes")
        drawRoundRect(
            color = gluteColor,
            topLeft = Offset(cx - w * 0.17f, h * 0.58f),
            size = Size(w * 0.34f, h * 0.09f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Thighs (Quads / Hamstrings)
        val thighColor = colorFor("quads", "hamstrings")
        drawRoundRect(
            color = thighColor,
            topLeft = Offset(cx - w * 0.16f, h * 0.68f),
            size = Size(w * 0.12f, h * 0.16f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = thighColor,
            topLeft = Offset(cx + w * 0.04f, h * 0.68f),
            size = Size(w * 0.12f, h * 0.16f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Calves
        val calfColor = colorFor("calves")
        drawRoundRect(
            color = calfColor,
            topLeft = Offset(cx - w * 0.14f, h * 0.85f),
            size = Size(w * 0.09f, h * 0.12f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = calfColor,
            topLeft = Offset(cx + w * 0.05f, h * 0.85f),
            size = Size(w * 0.09f, h * 0.12f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
}
