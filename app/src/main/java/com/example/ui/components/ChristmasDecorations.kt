package com.example.ui.components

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val PineGreen = Color(0xFF2E5A3C)
private val PineGreenLight = Color(0xFF3E704D)
private val HollyBerryRed = Color(0xFFB33238)
private val WarmGold = Color(0xFFE6C27A)
private val SoftIvory = Color(0xFFFAF6F0)

private data class SnowFlakeSpec(
    val startX: Float,
    val startY: Float,
    val radius: Float,
    val speedFactor: Float,
    val driftAmplitude: Float,
    val phase: Float,
    val isCrystal: Boolean,
    val baseAlpha: Float
)

private data class TwinkleStarSpec(
    val x: Float,
    val y: Float,
    val size: Float,
    val phase: Float,
    val speed: Float
)

private fun buildSnowFlakes(count: Int, seedOffset: Int = 0): List<SnowFlakeSpec> {
    return List(count) { i ->
        val n = i + 1 + seedOffset
        val h1 = ((n * 73) % 97) / 97f
        val h2 = ((n * 41) % 89) / 89f
        val h3 = ((n * 29) % 53) / 53f
        val h4 = ((n * 61) % 71) / 71f
        SnowFlakeSpec(
            startX = h1,
            startY = h2,
            radius = 1.6f + h3 * 3.4f,
            speedFactor = 0.55f + h4 * 0.9f,
            driftAmplitude = 8f + h3 * 18f,
            phase = h4 * (2f * PI.toFloat()),
            isCrystal = i % 4 == 0,
            baseAlpha = 0.25f + h3 * 0.5f
        )
    }
}

private fun buildTwinkleStars(): List<TwinkleStarSpec> = listOf(
    TwinkleStarSpec(0.14f, 0.12f, 8f, 0.2f, 1.0f),
    TwinkleStarSpec(0.28f, 0.08f, 5f, 1.5f, 1.4f),
    TwinkleStarSpec(0.74f, 0.10f, 6f, 2.4f, 1.2f),
    TwinkleStarSpec(0.86f, 0.16f, 9f, 0.8f, 0.9f),
    TwinkleStarSpec(0.19f, 0.28f, 4.5f, 3.1f, 1.5f),
    TwinkleStarSpec(0.82f, 0.30f, 5.5f, 4.2f, 1.1f),
    TwinkleStarSpec(0.50f, 0.09f, 12f, 0.0f, 0.8f),
    TwinkleStarSpec(0.36f, 0.22f, 4f, 2.0f, 1.6f),
    TwinkleStarSpec(0.64f, 0.20f, 4.5f, 5.0f, 1.3f)
)

@Composable
fun ChristmasLaunchOverlay(
    modifier: Modifier = Modifier
) {
    val flakes = remember { buildSnowFlakes(count = 28) }
    val stars = remember { buildTwinkleStars() }

    val infiniteTransition = rememberInfiniteTransition(label = "christmas_launch_motion")
    val fallProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_fall"
    )
    val twinklePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_twinkle"
    )
    val haloPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bethlehem_halo"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Soft Bethlehem star halo glow behind upper center emblem
        val glowCenter = Offset(w * 0.5f, h * 0.38f)
        val glowRadius = (minOf(w, h) * 0.42f) * haloPulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    WarmGold.copy(alpha = 0.22f),
                    WarmGold.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = glowCenter,
                radius = glowRadius
            ),
            radius = glowRadius,
            center = glowCenter
        )

        // Twinkling stars in upper sky
        stars.forEachIndexed { idx, star ->
            val pulse = 0.35f + 0.65f * ((sin(twinklePhase * star.speed + star.phase) + 1f) * 0.5f)
            val center = Offset(w * star.x, h * star.y)
            val isMainStar = idx == 6
            drawFourPointStar(
                center = center,
                outerRadius = star.size.dp.toPx() * (if (isMainStar) 0.92f + 0.14f * pulse else 0.78f + 0.3f * pulse),
                innerRadius = star.size.dp.toPx() * 0.22f,
                color = WarmGold.copy(alpha = if (isMainStar) 0.55f + 0.4f * pulse else 0.28f + 0.52f * pulse)
            )
            if (isMainStar) {
                drawCircle(
                    color = WarmGold.copy(alpha = 0.18f * pulse),
                    radius = star.size.dp.toPx() * 1.9f,
                    center = center
                )
            }
        }

        // Falling snowflakes with gentle horizontal sway
        flakes.forEach { flake ->
            val rawY = (flake.startY + fallProgress * flake.speedFactor) % 1.08f - 0.04f
            val sway = sin(fallProgress * 2f * PI.toFloat() + flake.phase) * flake.driftAmplitude.dp.toPx()
            val pos = Offset(
                x = (w * flake.startX + sway).coerceIn(-10f, w + 10f),
                y = h * rawY
            )
            val r = flake.radius.dp.toPx()
            val color = if (flake.isCrystal) {
                WarmGold.copy(alpha = flake.baseAlpha * 0.75f)
            } else {
                SoftIvory.copy(alpha = flake.baseAlpha * 0.65f)
            }

            if (flake.isCrystal) {
                drawMiniSnowflake(center = pos, radius = r * 1.45f, color = color)
            } else {
                drawCircle(color = color, radius = r, center = pos)
            }
        }

        // Soft evergreen pine silhouettes framing bottom corners
        drawCornerPineTree(
            baseCenterX = w * 0.04f,
            baseY = h,
            treeWidth = w * 0.28f,
            treeHeight = h * 0.19f,
            color = Color(0xFF1E3B27).copy(alpha = 0.48f),
            lightPulse = twinklePhase
        )
        drawCornerPineTree(
            baseCenterX = w * 0.96f,
            baseY = h,
            treeWidth = w * 0.28f,
            treeHeight = h * 0.19f,
            color = Color(0xFF1E3B27).copy(alpha = 0.48f),
            lightPulse = twinklePhase + 1.4f
        )
    }
}

@Composable
fun ChristmasHeaderBackdrop(
    isDark: Boolean = false,
    modifier: Modifier = Modifier
) {
    val flakes = remember { buildSnowFlakes(count = 10, seedOffset = 17) }
    val infiniteTransition = rememberInfiniteTransition(label = "christmas_header_motion")
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "header_shimmer"
    )
    val driftProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "header_snow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pineColor = if (isDark) PineGreenLight.copy(alpha = 0.28f) else PineGreen.copy(alpha = 0.18f)
        val berryColor = HollyBerryRed.copy(alpha = if (isDark) 0.55f else 0.34f)
        val starColor = WarmGold.copy(alpha = if (isDark) 0.55f else 0.42f)

        // Subtle curved garland line along the top edge
        val garlandPath = Path().apply {
            moveTo(0f, h * 0.08f)
            quadraticTo(w * 0.25f, h * 0.24f, w * 0.5f, h * 0.09f)
            quadraticTo(w * 0.75f, h * 0.24f, w, h * 0.08f)
        }
        drawPath(
            path = garlandPath,
            color = WarmGold.copy(alpha = if (isDark) 0.24f else 0.26f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Warm twinkling lights along the garland curve
        val lightFractions = listOf(0.10f, 0.22f, 0.35f, 0.65f, 0.78f, 0.90f)
        lightFractions.forEachIndexed { idx, frac ->
            val lx = w * frac
            val localT = if (frac < 0.5f) frac * 2f else (1f - frac) * 2f
            val ly = h * (0.08f + 0.14f * sin(localT * PI.toFloat()))
            val pulse = 0.4f + 0.6f * ((sin(shimmerPhase * 1.4f + idx * 1.1f) + 1f) * 0.5f)
            val bulbColor = if (idx % 2 == 0) WarmGold else HollyBerryRed
            drawCircle(
                color = bulbColor.copy(alpha = (0.14f + 0.22f * pulse) * if (isDark) 1.3f else 1f),
                radius = 5.dp.toPx(),
                center = Offset(lx, ly)
            )
            drawCircle(
                color = bulbColor.copy(alpha = (0.35f + 0.40f * pulse)),
                radius = 2.dp.toPx(),
                center = Offset(lx, ly)
            )
        }

        // Holly & pine sprigs tucked neatly in left & right top corners
        drawHollySprig(
            origin = Offset(0f, 0f),
            direction = 1f,
            scale = 1.0f,
            leafColor = pineColor,
            berryColor = berryColor
        )
        drawHollySprig(
            origin = Offset(w, 0f),
            direction = -1f,
            scale = 1.0f,
            leafColor = pineColor,
            berryColor = berryColor
        )

        // Delicate twinkling star accents flanking the centered app title
        val leftPulse = 0.4f + 0.6f * ((sin(shimmerPhase) + 1f) * 0.5f)
        val rightPulse = 0.4f + 0.6f * ((sin(shimmerPhase + 1.8f) + 1f) * 0.5f)
        drawFourPointStar(
            center = Offset(w * 0.10f, h * 0.44f),
            outerRadius = 6.dp.toPx() * (0.85f + 0.25f * leftPulse),
            innerRadius = 1.6.dp.toPx(),
            color = starColor.copy(alpha = 0.25f + 0.4f * leftPulse)
        )
        drawFourPointStar(
            center = Offset(w * 0.90f, h * 0.44f),
            outerRadius = 6.dp.toPx() * (0.85f + 0.25f * rightPulse),
            innerRadius = 1.6.dp.toPx(),
            color = starColor.copy(alpha = 0.25f + 0.4f * rightPulse)
        )

        // Whisper-soft drifting snowflakes
        flakes.forEach { flake ->
            val yFrac = (flake.startY + driftProgress * flake.speedFactor) % 1f
            val xPos = w * flake.startX + sin(driftProgress * 2f * PI.toFloat() + flake.phase) * 6.dp.toPx()
            val snowColor = if (isDark) {
                SoftIvory.copy(alpha = 0.16f * flake.baseAlpha)
            } else {
                WarmGold.copy(alpha = 0.26f * flake.baseAlpha)
            }
            drawCircle(
                color = snowColor,
                radius = (flake.radius * 0.65f).dp.toPx(),
                center = Offset(xPos, h * yFrac)
            )
        }
    }
}

@Composable
fun ChristmasFooterBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val flakes = remember { buildSnowFlakes(count = 8, seedOffset = 31) }
    val infiniteTransition = rememberInfiniteTransition(label = "christmas_footer_motion")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "footer_twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pineColor = if (isDark) PineGreenLight.copy(alpha = 0.26f) else PineGreen.copy(alpha = 0.14f)
        val berryColor = HollyBerryRed.copy(alpha = if (isDark) 0.48f else 0.26f)

        // Subtle golden wave line near bottom edge
        val trimPath = Path().apply {
            moveTo(0f, h * 0.90f)
            quadraticTo(w * 0.25f, h * 0.72f, w * 0.5f, h * 0.88f)
            quadraticTo(w * 0.75f, h * 0.72f, w, h * 0.90f)
        }
        drawPath(
            path = trimPath,
            color = WarmGold.copy(alpha = if (isDark) 0.18f else 0.22f),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        )

        // Holly corners anchored along bottom left and bottom right
        drawHollySprig(
            origin = Offset(0f, h),
            direction = 1f,
            flipVertical = true,
            scale = 0.88f,
            leafColor = pineColor,
            berryColor = berryColor
        )
        drawHollySprig(
            origin = Offset(w, h),
            direction = -1f,
            flipVertical = true,
            scale = 0.88f,
            leafColor = pineColor,
            berryColor = berryColor
        )

        // Gentle twinkling gold specks & mini snowflakes
        flakes.forEachIndexed { idx, flake ->
            val pulse = 0.35f + 0.65f * ((sin(phase + flake.phase) + 1f) * 0.5f)
            val center = Offset(w * flake.startX, h * (0.18f + 0.64f * flake.startY))
            val speckColor = if (isDark) {
                SoftIvory.copy(alpha = 0.16f * pulse)
            } else {
                WarmGold.copy(alpha = 0.24f * pulse)
            }
            if (idx % 3 == 0) {
                drawFourPointStar(
                    center = center,
                    outerRadius = 4.2.dp.toPx(),
                    innerRadius = 1.2.dp.toPx(),
                    color = speckColor
                )
            } else {
                drawCircle(
                    color = speckColor,
                    radius = 2.dp.toPx(),
                    center = center
                )
            }
        }
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path().apply {
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0) - PI / 2.0
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = center.x + (cos(angle) * r).toFloat()
            val y = center.y + (sin(angle) * r).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawMiniSnowflake(
    center: Offset,
    radius: Float,
    color: Color
) {
    val strokeWidth = 1.dp.toPx()
    for (i in 0 until 3) {
        val angle = i * (PI / 3.0)
        val dx = (cos(angle) * radius).toFloat()
        val dy = (sin(angle) * radius).toFloat()
        drawLine(
            color = color,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCornerPineTree(
    baseCenterX: Float,
    baseY: Float,
    treeWidth: Float,
    treeHeight: Float,
    color: Color,
    lightPulse: Float
) {
    val tiers = 3
    for (t in 0 until tiers) {
        val ratio = 1f - t * 0.24f
        val tierBottom = baseY - t * (treeHeight * 0.28f)
        val tierTop = tierBottom - treeHeight * 0.46f * ratio
        val halfW = (treeWidth * 0.5f) * ratio

        val path = Path().apply {
            moveTo(baseCenterX, tierTop)
            lineTo(baseCenterX - halfW, tierBottom)
            lineTo(baseCenterX + halfW, tierBottom)
            close()
        }
        drawPath(path = path, color = color)
    }

    // Tiny warm lights on the pine silhouette
    val bulbOffsets = listOf(
        Offset(-treeWidth * 0.16f, -treeHeight * 0.22f),
        Offset(treeWidth * 0.14f, -treeHeight * 0.34f),
        Offset(-treeWidth * 0.06f, -treeHeight * 0.54f),
        Offset(treeWidth * 0.08f, -treeHeight * 0.68f)
    )
    bulbOffsets.forEachIndexed { idx, offset ->
        val x = baseCenterX + offset.x
        val y = baseY + offset.y
        if (x in 0f..size.width) {
            val pulse = 0.4f + 0.6f * ((sin(lightPulse * 1.2f + idx * 1.3f) + 1f) * 0.5f)
            val c = if (idx % 2 == 0) WarmGold else HollyBerryRed
            drawCircle(
                color = c.copy(alpha = 0.35f + 0.45f * pulse),
                radius = 2.4.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

private fun DrawScope.drawHollySprig(
    origin: Offset,
    direction: Float,
    scale: Float,
    leafColor: Color,
    berryColor: Color,
    flipVertical: Boolean = false
) {
    val vy = if (flipVertical) -1f else 1f
    val s = scale * 1.dp.toPx()

    // Leaf 1 (sweeping along edge)
    val leaf1 = Path().apply {
        moveTo(origin.x, origin.y)
        quadraticTo(origin.x + direction * 22f * s, origin.y + vy * 2f * s, origin.x + direction * 46f * s, origin.y + vy * 14f * s)
        quadraticTo(origin.x + direction * 20f * s, origin.y + vy * 22f * s, origin.x, origin.y)
        close()
    }
    drawPath(leaf1, color = leafColor)

    // Leaf 2 (tucked lower/higher into corner)
    val leaf2 = Path().apply {
        moveTo(origin.x, origin.y + vy * 4f * s)
        quadraticTo(origin.x + direction * 18f * s, origin.y + vy * 18f * s, origin.x + direction * 26f * s, origin.y + vy * 38f * s)
        quadraticTo(origin.x + direction * 6f * s, origin.y + vy * 28f * s, origin.x, origin.y + vy * 4f * s)
        close()
    }
    drawPath(leaf2, color = leafColor)

    // Three tiny holly berries
    val berryR = 2.6f * s
    drawCircle(berryColor, berryR, Offset(origin.x + direction * 10f * s, origin.y + vy * 10f * s))
    drawCircle(berryColor, berryR * 0.9f, Offset(origin.x + direction * 16f * s, origin.y + vy * 8f * s))
    drawCircle(berryColor, berryR * 0.9f, Offset(origin.x + direction * 12f * s, origin.y + vy * 16f * s))
}
