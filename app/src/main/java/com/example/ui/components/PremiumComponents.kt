package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// Premium custom Glassmorphism card container with Frosted Glass attributes
@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    borderBrush: Brush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.25f),
            Color.White.copy(alpha = 0.05f)
        )
    ),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .border(
                BorderStroke(1.dp, borderBrush),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.03f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            content()
        }
    }
}

// Gold gradient neon glow card for VIP titles
@Composable
fun GoldVipCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val goldBrush = Brush.linearGradient(colors = GoldGradientColors)
    Card(
        modifier = modifier
            .border(
                BorderStroke(2.dp, goldBrush),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SurfaceMidnight.copy(alpha = 0.85f),
                            CosmicDark.copy(alpha = 0.95f)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            content()
        }
    }
}

// Beautiful Custom Native Canvas Chart to show Live Fintech Gains / Balance trend
@Composable
fun FintechGraph(
    modifier: Modifier = Modifier,
    data: List<Double> = listOf(5000.0, 12000.0, 18000.0, 25000.0, 31000.0, 48000.0, 62000.0),
    lineColor: Color = HighContrastAlt,
    glowColor: Color = HighContrastAlt.copy(alpha = 0.15f)
) {
    Box(
        modifier = modifier
            .background(SurfaceMidnight.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (data.size < 2) return@Canvas

            val width = size.width
            val height = size.height

            val maxVal = data.maxOrNull()?.coerceAtLeast(100.0) ?: 100.0
            val minVal = data.minOrNull() ?: 0.0
            val valDelta = (maxVal - minVal).coerceAtLeast(1.0)

            val stepX = width / (data.size - 1)
            val points = data.mapIndexed { idx, value ->
                val x = idx * stepX
                val ratio = (value - minVal) / valDelta
                val y = height - (ratio * height * 0.7f).toFloat() - (height * 0.15f).toFloat()
                Offset(x, y)
            }

            // Draw clean background horizontal mesh lines
            val gridLines = 4
            for (i in 0..gridLines) {
                val gridY = height * (i.toFloat() / gridLines)
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(0f, gridY),
                    end = Offset(width, gridY),
                    strokeWidth = 1f
                )
            }

            // Draw glowing area under the curve
            val fillPath = Path().apply {
                moveTo(0f, height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(width, height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(glowColor, Color.Transparent)
                )
            )

            // Draw elegant line
            val curvePath = Path().apply {
                points.forEachIndexed { index, point ->
                    if (index == 0) {
                        moveTo(point.x, point.y)
                    } else {
                        // Optional bezier smoothing, let's keep straight line for precision look
                        lineTo(point.x, point.y)
                    }
                }
            }
            drawPath(
                path = curvePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw point rings
            points.forEachIndexed { index, offset ->
                if (index == points.lastIndex) {
                    // Outer neon aura
                    drawCircle(
                        color = PremiumGold.copy(alpha = 0.4f),
                        radius = 8.dp.toPx(),
                        center = offset
                    )
                    // Inner gold core
                    drawCircle(
                        color = PremiumGold,
                        radius = 4.dp.toPx(),
                        center = offset
                    )
                } else {
                    drawCircle(
                        color = lineColor,
                        radius = 3.dp.toPx(),
                        center = offset
                    )
                }
            }
        }
    }
}

// Stats displaying metric card
@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color = HighContrastAlt,
    trendText: String? = null,
    trendColor: Color = ProfitGreen
) {
    GlowCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = title,
                    color = LowContrastWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.1f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (trendText != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "📈",
                    fontSize = 10.sp,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Text(
                    text = trendText,
                    color = trendColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// Elegant Customized Button supporting Frosted Glass & Luxury Gold modes
@Composable
fun FintechButton(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
    isSecondary: Boolean = false,
    isGold: Boolean = false,
    enabled: Boolean = true
) {
    val buttonBrush = when {
        !enabled -> Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.1f)))
        isGold -> Brush.horizontalGradient(GoldGradientColors)
        isSecondary -> Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.10f)))
        else -> Brush.horizontalGradient(listOf(Color.White, Color.White))
    }

    val textColor = when {
        !enabled -> Color.White.copy(alpha = 0.35f)
        isGold -> CosmicDark
        isSecondary -> Color.White
        else -> CosmicDark
    }

    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(buttonBrush)
            .clickable(enabled = enabled, onClick = onClick)
            .then(
                if (isSecondary && enabled) {
                    Modifier.border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), shape)
                } else Modifier
            )
            .padding(vertical = 14.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = if (isGold) 1.5.sp else 0.5.sp,
            textAlign = TextAlign.Center
        )
    }
}

// Interactive calculator for VIP expectations
@Composable
fun VipCalculator(
    modifier: Modifier = Modifier,
    planName: String,
    cost: Double,
    dailyGain: Double,
    duration: Int
) {
    var customAmountDays by remember { mutableStateOf(10f) }

    GlowCard(
        modifier = modifier,
        borderBrush = Brush.linearGradient(listOf(BorderGold, Color.Transparent))
    ) {
        Text(
            text = "🧮 Simulateur de Gains : $planName",
            color = PremiumGold,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Investissement", color = LowContrastWhite, fontSize = 11.sp)
                Text(text = "${String.format("%,.0f", cost)} FCFA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Gain par Jour", color = LowContrastWhite, fontSize = 11.sp)
                Text(text = "+${String.format("%,.0f", dailyGain)} FCFA", color = ProfitGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Durée sélectionnée : ${customAmountDays.toInt()} jours",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Slider(
            value = customAmountDays,
            onValueChange = { customAmountDays = it },
            valueRange = 1f..duration.toFloat(),
            steps = duration - 1,
            colors = SliderDefaults.colors(
                thumbColor = PremiumGold,
                activeTrackColor = PremiumGold,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        val computedGains = dailyGain * customAmountDays.toInt()
        val totalReturn = computedGains + cost // Releasing principal? The prompt calculates net daily gains. Let's showcase both.
        val roiPct = (computedGains / cost) * 100

        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Gain total estimé :", color = LowContrastWhite, fontSize = 12.sp)
                Text(
                    text = "${String.format("%,.0f", computedGains)} FCFA",
                    color = ProfitGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Rendement (ROI) :", color = LowContrastWhite, fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ProfitGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "+${roiPct.toInt()}%",
                        color = ProfitGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
