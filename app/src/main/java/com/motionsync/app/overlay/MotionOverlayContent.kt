package com.motionsync.app.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

@Composable
fun MotionOverlayContent(
    state: OverlayRenderState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val visibility = state.visibility.coerceIn(0f, 1f)
            val alpha = state.settings.opacity.coerceIn(0f, 1f) *
                state.settings.overlayTransparency.coerceIn(0f, 1f) *
                visibility

            state.bubbles.forEach { bubble ->
                val radius = state.settings.bubbleSizeDp.dp.toPx() * bubble.radiusScale
                val x = bubble.edgeAnchorX * width + bubble.offsetX * width
                val y = bubble.edgeAnchorY * height + bubble.offsetY * height
                drawCircle(
                    color = Color(state.settings.bubbleColor).copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x.coerceIn(radius, width - radius), y.coerceIn(radius, height - radius))
                )
            }

            val horizonAlpha = alpha * 0.78f
            val horizonY = height * (0.5f + state.horizon.verticalOffsetFraction)
            rotate(degrees = state.horizon.tiltDegrees, pivot = Offset(width / 2f, horizonY)) {
                drawLine(
                    color = Color(state.settings.horizonColor).copy(alpha = horizonAlpha),
                    start = Offset(width * 0.18f, horizonY),
                    end = Offset(width * 0.82f, horizonY),
                    strokeWidth = state.settings.horizonThicknessDp.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            val cubeSize = 22.dp.toPx()
            val cubeTravel = 30.dp.toPx()
            val cubeCenter = Offset(
                x = width * 0.5f + (state.acceleration.lateral / 3f).coerceIn(-1f, 1f) * cubeTravel,
                y = height * 0.82f + (-state.acceleration.forward / 3f).coerceIn(-1f, 1f) * cubeTravel
            )
            drawRoundRect(
                color = Color(state.settings.horizonColor).copy(alpha = alpha * 0.72f),
                topLeft = Offset(cubeCenter.x - cubeSize / 2f, cubeCenter.y - cubeSize / 2f),
                size = Size(cubeSize, cubeSize),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
        }
    }
}
