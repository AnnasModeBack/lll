package com.annas.grafikmc.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ElementBoxOverlay(
    accentColor: Color,
    isActive: Boolean
) {
    val transition = rememberInfiniteTransition(label = "element_overlay_v28")
    val sweep by transition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep_beam"
    )
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
        label = "voxel_phase"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val beamX = size.width * sweep
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    accentColor.copy(alpha = if (isActive) 0.24f * glowPulse else 0.09f),
                    Color.Transparent
                ),
                startX = beamX - 210f,
                endX = beamX + 210f
            )
        )

        var x = 0f
        while (x <= size.width) {
            drawLine(Color.White.copy(alpha = 0.035f), Offset(x, 0f), Offset(x, size.height), 1f)
            x += 32f
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(accentColor.copy(alpha = 0.04f), Offset(0f, y), Offset(size.width, y), 1f)
            y += 32f
        }

        val dotCount = 8
        for (i in 0 until dotCount) {
            val px = ((i + 0.5f) / dotCount) * size.width
            val wave = (sin(phase + i * 0.85f) + 1f) * 0.5f
            val py = size.height * (0.18f + 0.64f * wave)
            val r = if (isActive) (5f + wave * 4f) else 4f
            drawRect(
                color = accentColor.copy(alpha = if (isActive) 0.42f else 0.16f),
                topLeft = Offset(px - r, py - r),
                size = Size(r * 2f, r * 2f)
            )
        }

        if (isActive) {
            drawRect(
                color = accentColor.copy(alpha = 0.22f * glowPulse),
                style = Stroke(width = 2f)
            )
        }
    }
}

@Composable
fun ShizukuRadarCanvas(
    isConnected: Boolean,
    isConnecting: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shizuku_radar_v28")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(if (isConnecting) 750 else 2100, easing = LinearEasing), RepeatMode.Restart),
        label = "radar_angle"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "radar_pulse"
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = minOf(size.width, size.height) * 0.46f
        val ringColor = when {
            isConnected -> Color(0xFF10B981)
            isConnecting -> Color(0xFF38BDF8)
            else -> Color(0xFF818CF8)
        }
        listOf(0.32f, 0.62f, 0.94f).forEach { factor ->
            drawCircle(
                color = ringColor.copy(alpha = 0.28f * pulse),
                radius = maxR * factor,
                center = center,
                style = Stroke(width = 2.6f)
            )
        }
        drawArc(
            color = ringColor.copy(alpha = 0.45f),
            startAngle = angle - 48f,
            sweepAngle = 48f,
            useCenter = true,
            topLeft = Offset(center.x - maxR, center.y - maxR),
            size = Size(maxR * 2f, maxR * 2f)
        )
        val rad = angle * (PI / 180.0)
        val tip = Offset(center.x + (cos(rad) * maxR).toFloat(), center.y + (sin(rad) * maxR).toFloat())
        drawLine(ringColor, center, tip, strokeWidth = 4.5f, cap = StrokeCap.Round)
        drawCircle(ringColor, radius = 10f * pulse, center = center)
    }
}
