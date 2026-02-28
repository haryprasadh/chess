package com.example.chess.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

private data class Particle(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color,
    val angle: Float,
    val speedY: Float,
    val speedX: Float,
    val rotationSpeed: Float
)

@Composable
fun Confetti(
    modifier: Modifier = Modifier,
    durationMs: Int = 4000,
    onComplete: () -> Unit = {}
) {
    val particles = remember {
        List(80) {
            Particle(
                x = Random.nextFloat(),
                y = -0.1f - Random.nextFloat() * 0.2f,
                size = 6f + Random.nextFloat() * 10f,
                color = listOf(
                    Color(0xFFFFD700),
                    Color(0xFFFF6B6B),
                    Color(0xFF4ECDC4),
                    Color(0xFFFFE66D),
                    Color(0xFF95E1D3),
                    Color(0xFFF38181)
                ).random(),
                angle = Random.nextFloat() * 360f,
                speedY = 0.3f + Random.nextFloat() * 0.4f,
                speedX = (Random.nextFloat() - 0.5f) * 0.2f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 10f
            )
        }
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMs))
        onComplete()
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = progress.value
        particles.forEach { p ->
            val x = (p.x + p.speedX * t) * w
            val y = (p.y + p.speedY * t) * h
            val rot = p.angle + p.rotationSpeed * t * 360
            rotate(rot, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(x - p.size, y - p.size / 2),
                    size = androidx.compose.ui.geometry.Size(p.size * 2, p.size)
                )
            }
        }
    }
}
