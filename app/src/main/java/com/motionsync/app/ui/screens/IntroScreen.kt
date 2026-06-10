package com.motionsync.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun IntroScreen(
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.82f) }
    val logoAlpha = remember { Animatable(0f) }
    val orbProgress = remember { Animatable(0f) }
    val waveProgress = remember { Animatable(0f) }
    val dotProgress = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1.08f, tween(durationMillis = 760, easing = FastOutSlowInEasing))
            logoScale.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        }
        launch {
            orbProgress.animateTo(1f, tween(durationMillis = 780, easing = FastOutSlowInEasing))
        }
        launch {
            delay(260)
            waveProgress.animateTo(1f, tween(durationMillis = 1050, easing = FastOutSlowInEasing))
        }
        launch {
            delay(760)
            dotProgress.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
        }
        delay(550)
        contentAlpha.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
        delay(1300)
        exitAlpha.animateTo(0f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        onAnimationComplete()
    }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .alpha(exitAlpha.value)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BrandMark(
                    modifier = Modifier
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value),
                    orbProgress = orbProgress.value,
                    waveProgress = waveProgress.value,
                    dotProgress = dotProgress.value
                )
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    modifier = Modifier.alpha(contentAlpha.value),
                    text = "Motion Cue",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    modifier = Modifier.alpha(contentAlpha.value),
                    text = "Visual motion cues for smoother travel",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun BrandMark(
    modifier: Modifier = Modifier,
    orbProgress: Float,
    waveProgress: Float,
    dotProgress: Float
) {
    Box(
        modifier = modifier.size(176.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val primary = Color(0xFF1565C0)
            val accent = Color(0xFF2196F3)
            val softBlue = Color(0xFFEAF5FF)
            val innerBlue = Color(0xFFD4ECFF)
            val traceBlue = Color(0xFF90CAF9)
            val iconInset = size.minDimension * 0.10f
            val iconSize = size.minDimension - iconInset * 2f
            val radius = size.minDimension * 0.37f
            val primaryStroke = size.minDimension * (7f / 108f)
            val secondaryStroke = size.minDimension * (5f / 108f)
            val traceStroke = size.minDimension * (2f / 108f)
            val dotRadius = size.minDimension * (4.2f / 108f)

            drawRoundRect(
                color = Color.White.copy(alpha = orbProgress),
                topLeft = Offset(iconInset, iconInset),
                size = Size(iconSize, iconSize),
                cornerRadius = CornerRadius(size.minDimension * 0.20f, size.minDimension * 0.20f)
            )
            drawCircle(
                color = softBlue.copy(alpha = orbProgress),
                radius = radius * (0.55f + 0.45f * orbProgress),
                center = center
            )
            drawCircle(
                color = innerBlue.copy(alpha = orbProgress),
                radius = size.minDimension * 0.287f * (0.65f + 0.35f * orbProgress),
                center = center
            )
            rotate(degrees = -8f + 8f * orbProgress, pivot = center) {
                drawArc(
                    color = primary.copy(alpha = 0.16f * orbProgress),
                    startAngle = -190f,
                    sweepAngle = 300f * orbProgress,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.12f, size.height * 0.12f),
                    size = Size(size.width * 0.76f, size.height * 0.76f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            val upperTrace = Path().apply {
                moveTo(size.width * 0.278f, size.height * 0.315f)
                cubicTo(
                    size.width * 0.361f,
                    size.height * 0.269f,
                    size.width * 0.463f,
                    size.height * 0.250f,
                    size.width * 0.565f,
                    size.height * 0.278f
                )
                cubicTo(
                    size.width * 0.630f,
                    size.height * 0.296f,
                    size.width * 0.685f,
                    size.height * 0.324f,
                    size.width * 0.741f,
                    size.height * 0.370f
                )
            }
            drawPath(
                path = upperTrace,
                color = traceBlue.copy(alpha = 0.65f * waveProgress),
                style = Stroke(width = traceStroke, cap = StrokeCap.Round)
            )

            val primaryWave = Path().apply {
                moveTo(size.width * 0.222f, size.height * 0.472f)
                cubicTo(size.width * 0.315f, size.height * 0.370f, size.width * 0.426f, size.height * 0.352f, size.width * 0.528f, size.height * 0.407f)
                cubicTo(size.width * 0.620f, size.height * 0.454f, size.width * 0.676f, size.height * 0.537f, size.width * 0.778f, size.height * 0.472f)
            }
            drawPath(
                path = primaryWave,
                color = primary,
                style = Stroke(width = primaryStroke * waveProgress.coerceAtLeast(0.08f), cap = StrokeCap.Round)
            )

            val secondaryWave = Path().apply {
                moveTo(size.width * 0.250f, size.height * 0.593f)
                cubicTo(size.width * 0.361f, size.height * 0.519f, size.width * 0.472f, size.height * 0.519f, size.width * 0.583f, size.height * 0.583f)
                cubicTo(size.width * 0.667f, size.height * 0.630f, size.width * 0.741f, size.height * 0.630f, size.width * 0.806f, size.height * 0.574f)
            }
            drawPath(
                path = secondaryWave,
                color = accent.copy(alpha = waveProgress),
                style = Stroke(width = secondaryStroke * waveProgress.coerceAtLeast(0.08f), cap = StrokeCap.Round)
            )

            val dotAlpha = dotProgress.coerceIn(0f, 1f)
            listOf(
                Offset(size.width * 0.326f, size.height * 0.694f),
                Offset(size.width * 0.498f, size.height * 0.731f),
                Offset(size.width * 0.669f, size.height * 0.685f)
            ).forEach { offset ->
                drawCircle(
                    color = Color(0xFF64B5F6).copy(alpha = dotAlpha),
                    radius = dotRadius * (0.4f + 0.6f * dotAlpha),
                    center = offset
                )
            }
        }
    }
}
