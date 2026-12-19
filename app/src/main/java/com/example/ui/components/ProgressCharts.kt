package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.util.toPersian
import com.example.util.toPersianDecimal

data class ChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun GoldLineChart(
    points: List<ChartPoint>,
    unitLabel: String,
    modifier: Modifier = Modifier,
    emptyMessage: String = "هنوز داده‌ای ثبت نشده است"
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianDeep)
                .border(1.dp, SubtleDivider, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMutedText
            )
        }
        return
    }

    val minVal = points.minOf { it.value }
    val maxVal = points.maxOf { it.value }
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: 4f
    val paddedMin = minVal - (range * 0.25f)
    val paddedMax = maxVal + (range * 0.25f)
    val totalSpan = (paddedMax - paddedMin).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "بیشینه: ${maxVal.toPersianDecimal(1)} $unitLabel",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold
            )
            Text(
                text = "کمینه: ${minVal.toPersianDecimal(1)} $unitLabel",
                style = MaterialTheme.typography.labelSmall,
                color = WarmMutedText
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianDeep)
                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            val w = size.width
            val h = size.height

            // Subtle horizontal grid lines
            for (i in 0..3) {
                val y = h * (i / 3f)
                drawLine(
                    color = SubtleDivider.copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = if (points.size == 1) {
                listOf(Offset(w / 2f, h / 2f))
            } else {
                points.mapIndexed { idx, pt ->
                    val x = w * (idx.toFloat() / (points.size - 1).toFloat())
                    val normY = (pt.value - paddedMin) / totalSpan
                    val y = h - (normY * h)
                    Offset(x, y)
                }
            }

            if (coords.size > 1) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val ctrlX = (prev.x + curr.x) / 2f
                        cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(ChampionshipGold.copy(alpha = 0.34f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    brush = GoldGradientBrush,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            coords.forEachIndexed { idx, c ->
                val isLast = idx == coords.lastIndex
                drawCircle(
                    color = ChampagneGold.copy(alpha = if (isLast) 0.35f else 0.18f),
                    radius = if (isLast) 10.dp.toPx() else 6.dp.toPx(),
                    center = c
                )
                drawCircle(
                    color = if (isLast) ChampagneGold else ChampionshipGold,
                    radius = if (isLast) 5.dp.toPx() else 3.5.dp.toPx(),
                    center = c
                )
                drawCircle(
                    color = ObsidianVoid,
                    radius = if (isLast) 2.2.dp.toPx() else 1.5.dp.toPx(),
                    center = c
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().label,
                style = MaterialTheme.typography.labelSmall,
                color = WarmMutedText
            )
            if (points.size > 2) {
                Text(
                    text = points[points.size / 2].label,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmMutedText
                )
            }
            if (points.size > 1) {
                Text(
                    text = points.last().label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneGold
                )
            }
        }
    }
}

@Composable
fun GoldBarChart(
    points: List<ChartPoint>,
    unitLabel: String,
    modifier: Modifier = Modifier,
    emptyMessage: String = "پس از ثبت اولین جلسه تمرین، نمودار نمایش داده می‌شود"
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianDeep)
                .border(1.dp, SubtleDivider, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmMutedText
            )
        }
        return
    }

    val maxVal = points.maxOf { it.value }.coerceAtLeast(10f)
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianDeep)
                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            val count = points.size
            val gap = 10.dp.toPx()
            val barWidth = ((size.width - gap * (count - 1)) / count.coerceAtLeast(1))
                .coerceIn(10.dp.toPx(), 38.dp.toPx())
            val totalUsed = count * barWidth + (count - 1) * gap
            val startX = (size.width - totalUsed) / 2f

            points.forEachIndexed { idx, pt ->
                val ratio = (pt.value / maxVal).coerceIn(0.06f, 1f)
                val barH = size.height * ratio
                val left = startX + idx * (barWidth + gap)
                val top = size.height - barH
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(ChampagneGold, ChampionshipGold, AntiqueGold.copy(alpha = 0.7f)),
                        startY = top,
                        endY = size.height
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${points.size.toPersian()} جلسه اخیر",
                style = MaterialTheme.typography.labelSmall,
                color = WarmMutedText
            )
            Text(
                text = "اوج: ${maxVal.toInt().toPersian()} $unitLabel",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold
            )
        }
    }
}
