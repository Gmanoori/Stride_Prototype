package com.runclubv1.stride

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun StrideBackdrop(
    mode: StrideThemeMode,
    modifier: Modifier = Modifier,
) {
    val palette = LocalStridePalette.current
    val transition = rememberInfiniteTransition(label = "stride-backdrop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "backdrop-motion",
    )
    val stars = remember {
        List(38) { index ->
            Star(
                x = ((index * 47 + 13) % 97) / 97f,
                y = ((index * 71 + 29) % 101) / 101f,
                radius = 0.8f + (index % 3) * 0.55f,
                phase = index * 0.71f,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(palette.background)
        if (mode == StrideThemeMode.DAY) {
            val travel = size.height * 1.2f
            repeat(3) { index ->
                val progress = (phase + index * 0.37f) % 1f
                val y = progress * travel - size.height * 0.1f
                val path = Path().apply {
                    moveTo(-size.width * 0.12f, y)
                    cubicTo(
                        size.width * 0.18f,
                        y + size.height * 0.08f,
                        size.width * 0.32f,
                        y - size.height * 0.04f,
                        size.width * 0.52f,
                        y + size.height * 0.07f,
                    )
                    cubicTo(
                        size.width * 0.75f,
                        y + size.height * 0.19f,
                        size.width * 0.88f,
                        y + size.height * 0.02f,
                        size.width * 1.12f,
                        y + size.height * 0.1f,
                    )
                }
                drawPath(
                    path = path,
                    color = palette.waterHighlight.copy(alpha = 0.15f),
                    style = Stroke(width = size.width * 0.11f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = path,
                    color = palette.water.copy(alpha = 0.16f),
                    style = Stroke(width = size.width * 0.025f, cap = StrokeCap.Round),
                )
            }
        } else {
            stars.forEach { star ->
                val twinkle = (sin((phase * 2.0 * PI + star.phase).toFloat()) + 1f) / 2f
                val driftY = (star.y + phase * 0.055f) % 1f
                drawCircle(
                    color = palette.star.copy(alpha = 0.24f + twinkle * 0.58f),
                    radius = star.radius.dp.toPx(),
                    center = Offset(star.x * size.width, driftY * size.height),
                )
            }
        }
    }
}

private data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float,
)
