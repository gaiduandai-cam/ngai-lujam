package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.ChristmasBerry
import com.example.ui.theme.ChristmasBulbGlowGreen
import com.example.ui.theme.ChristmasBulbGlowRed
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasGoldSoft
import com.example.ui.theme.ChristmasIvory
import com.example.ui.theme.ChristmasPineLeaf
import com.example.ui.theme.ChristmasPineLeafLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val PineGreen = ChristmasPineLeaf
private val PineGreenLight = ChristmasPineLeafLight
private val HollyBerryRed = ChristmasBerry
private val WarmGold = ChristmasGoldSoft
private val BrightGold = ChristmasGold
private val SoftIvory = ChristmasIvory

private data class SnowFlakeSpec(
    val x: Float,
    val y: Float,
    val radius: Float,
    val isCrystal: Boolean,
    val alpha: Float
)

private data class StaticStarSpec(
    val x: Float,
    val y: Float,
    val size: Float
)

private fun buildSnowFlakes(count: Int, seedOffset: Int = 0): List<SnowFlakeSpec> {
    return List(count) { i ->
        val n = i + 1 + seedOffset
        val h1 = ((n * 73) % 97) / 97f
        val h2 = ((n * 41) % 89) / 89f
        val h3 = ((n * 29) % 53) / 53f
        SnowFlakeSpec(
            x = h1,
            y = h2,
            radius = 1.6f + h3 * 3.4f,
            isCrystal = i % 4 == 0,
            alpha = 0.28f + h3 * 0.46f
        )
    }
}

private fun buildStaticStars(): List<StaticStarSpec> = listOf(
    StaticStarSpec(0.14f, 0.12f, 8f),
    StaticStarSpec(0.28f, 0.08f, 5f),
    StaticStarSpec(0.74f, 0.10f, 6f),
    StaticStarSpec(0.86f, 0.16f, 9f),
    StaticStarSpec(0.19f, 0.28f, 4.5f),
    StaticStarSpec(0.82f, 0.30f, 5.5f),
    StaticStarSpec(0.50f, 0.09f, 12f),
    StaticStarSpec(0.36f, 0.22f, 4f),
    StaticStarSpec(0.64f, 0.20f, 4.5f)
)

@Composable
fun ChristmasLaunchOverlay(
    modifier: Modifier = Modifier
) {
    val flakes = remember { buildSnowFlakes(count = 28) }
    val stars = remember { buildStaticStars() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Static Bethlehem star halo glow behind upper center emblem
        val glowCenter = Offset(w * 0.5f, h * 0.38f)
        val glowRadius = minOf(w, h) * 0.42f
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

        // Crisp static stars in upper sky
        stars.forEachIndexed { idx, star ->
            val center = Offset(w * star.x, h * star.y)
            val isMainStar = idx == 6
            drawFourPointStar(
                center = center,
                outerRadius = star.size.dp.toPx(),
                innerRadius = star.size.dp.toPx() * 0.22f,
                color = WarmGold.copy(alpha = if (isMainStar) 0.90f else 0.65f)
            )
            if (isMainStar) {
                drawCircle(
                    color = WarmGold.copy(alpha = 0.18f),
                    radius = star.size.dp.toPx() * 1.9f,
                    center = center
                )
            }
        }

        // Static snowflakes
        flakes.forEach { flake ->
            val pos = Offset(x = w * flake.x, y = h * flake.y)
            val r = flake.radius.dp.toPx()
            val color = if (flake.isCrystal) {
                WarmGold.copy(alpha = flake.alpha * 0.72f)
            } else {
                SoftIvory.copy(alpha = flake.alpha * 0.62f)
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
            color = Color(0xFF1E3B27).copy(alpha = 0.50f)
        )
        drawCornerPineTree(
            baseCenterX = w * 0.96f,
            baseY = h,
            treeWidth = w * 0.28f,
            treeHeight = h * 0.19f,
            color = Color(0xFF1E3B27).copy(alpha = 0.50f)
        )
    }
}

@Composable
fun ChristmasHeaderBackdrop(
    isDark: Boolean = false,
    modifier: Modifier = Modifier
) {
    val flakes = remember { buildSnowFlakes(count = 16, seedOffset = 17) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pineColor = if (isDark) PineGreen.copy(alpha = 0.72f) else PineGreenLight.copy(alpha = 0.68f)
        val berryColor = HollyBerryRed.copy(alpha = 0.92f)
        val starColor = BrightGold

        // Soft warm Bethlehem radial glow behind the centered title
        val glowCenter = Offset(w * 0.5f, h * 0.34f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BrightGold.copy(alpha = if (isDark) 0.14f else 0.18f),
                    BrightGold.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = glowCenter,
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = glowCenter
        )

        // Static soft ivory & gold snowflakes across velvet crimson header
        flakes.forEachIndexed { idx, flake ->
            val pos = Offset(w * flake.x, h * flake.y)
            val alpha = 0.22f + 0.34f * flake.alpha
            if (flake.isCrystal || idx % 5 == 0) {
                drawMiniSnowflake(
                    center = pos,
                    radius = (flake.radius * 0.85f).dp.toPx(),
                    color = if (idx % 2 == 0) SoftIvory.copy(alpha = alpha) else BrightGold.copy(alpha = alpha * 0.85f)
                )
            } else {
                drawCircle(
                    color = SoftIvory.copy(alpha = alpha * 0.85f),
                    radius = (flake.radius * 0.58f).dp.toPx(),
                    center = pos
                )
            }
        }

        // Curved golden fairy-light garland sweeping along the top edge
        val garlandPath = Path().apply {
            moveTo(0f, h * 0.07f)
            quadraticTo(w * 0.25f, h * 0.22f, w * 0.5f, h * 0.08f)
            quadraticTo(w * 0.75f, h * 0.22f, w, h * 0.07f)
        }
        drawPath(
            path = garlandPath,
            color = WarmGold.copy(alpha = 0.55f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
        )

        // Static warm gold, holly-red, and pine-emerald fairy lights along garland
        val lightFractions = listOf(0.08f, 0.18f, 0.29f, 0.40f, 0.60f, 0.71f, 0.82f, 0.92f)
        lightFractions.forEachIndexed { idx, frac ->
            val lx = w * frac
            val localT = if (frac < 0.5f) frac * 2f else (1f - frac) * 2f
            val ly = h * (0.07f + 0.135f * sin(localT * PI.toFloat()))
            val bulbColor = when (idx % 3) {
                0 -> BrightGold
                1 -> ChristmasBulbGlowGreen
                else -> ChristmasBulbGlowRed
            }
            drawCircle(
                color = bulbColor.copy(alpha = 0.30f),
                radius = 6.dp.toPx(),
                center = Offset(lx, ly)
            )
            drawCircle(
                color = bulbColor.copy(alpha = 0.92f),
                radius = 2.3.dp.toPx(),
                center = Offset(lx, ly)
            )
            drawCircle(
                color = SoftIvory.copy(alpha = 0.82f),
                radius = 1.0.dp.toPx(),
                center = Offset(lx, ly - 0.5.dp.toPx())
            )
        }

        // Lush evergreen holly sprigs with bright berries tucked into top corners
        drawHollySprig(
            origin = Offset(0f, 0f),
            direction = 1f,
            scale = 1.15f,
            leafColor = pineColor,
            berryColor = berryColor
        )
        drawHollySprig(
            origin = Offset(w, 0f),
            direction = -1f,
            scale = 1.15f,
            leafColor = pineColor,
            berryColor = berryColor
        )

        // Static gold Bethlehem stars flanking the centered app title
        drawFourPointStar(
            center = Offset(w * 0.085f, h * 0.42f),
            outerRadius = 7.dp.toPx(),
            innerRadius = 1.8.dp.toPx(),
            color = starColor.copy(alpha = 0.88f)
        )
        drawFourPointStar(
            center = Offset(w * 0.915f, h * 0.42f),
            outerRadius = 7.dp.toPx(),
            innerRadius = 1.8.dp.toPx(),
            color = starColor.copy(alpha = 0.88f)
        )
    }
}

@Composable
fun ChristmasFooterBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val flakes = remember { buildSnowFlakes(count = 12, seedOffset = 31) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pineAccent = if (isDark) PineGreen.copy(alpha = 0.60f) else PineGreenLight.copy(alpha = 0.56f)
        val berryColor = HollyBerryRed.copy(alpha = 0.92f)

        // Subtle golden fairy-light glow behind center footer
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BrightGold.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.25f),
                radius = w * 0.44f
            ),
            radius = w * 0.44f,
            center = Offset(w * 0.5f, h * 0.25f)
        )

        // Delicate scalloped golden garland near the bottom edge
        val trimPath = Path().apply {
            moveTo(0f, h * 0.88f)
            quadraticTo(w * 0.25f, h * 0.68f, w * 0.5f, h * 0.86f)
            quadraticTo(w * 0.75f, h * 0.68f, w, h * 0.88f)
        }
        drawPath(
            path = trimPath,
            color = WarmGold.copy(alpha = 0.42f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // Static warm gold & berry micro-lights along footer curve
        val lightFractions = listOf(0.14f, 0.32f, 0.50f, 0.68f, 0.86f)
        lightFractions.forEachIndexed { idx, frac ->
            val lx = w * frac
            val localT = if (frac < 0.5f) frac * 2f else (1f - frac) * 2f
            val ly = h * (0.87f - 0.14f * sin(localT * PI.toFloat()))
            val bulbColor = if (idx % 2 == 0) BrightGold else ChristmasBulbGlowRed
            drawCircle(
                color = bulbColor.copy(alpha = 0.26f),
                radius = 5.dp.toPx(),
                center = Offset(lx, ly)
            )
            drawCircle(
                color = bulbColor.copy(alpha = 0.86f),
                radius = 2.dp.toPx(),
                center = Offset(lx, ly)
            )
        }

        // Holly & bright red berry sprigs anchored along bottom corners
        drawHollySprig(
            origin = Offset(0f, h),
            direction = 1f,
            flipVertical = true,
            scale = 1.0f,
            leafColor = pineAccent,
            berryColor = berryColor
        )
        drawHollySprig(
            origin = Offset(w, h),
            direction = -1f,
            flipVertical = true,
            scale = 1.0f,
            leafColor = pineAccent,
            berryColor = berryColor
        )

        // Static stars & snow specks across the deep pine footer
        flakes.forEachIndexed { idx, flake ->
            val center = Offset(w * flake.x, h * (0.14f + 0.66f * flake.y))
            val speckColor = if (idx % 2 == 0) {
                SoftIvory.copy(alpha = 0.32f)
            } else {
                BrightGold.copy(alpha = 0.42f)
            }
            if (idx % 3 == 0) {
                drawFourPointStar(
                    center = center,
                    outerRadius = 4.6.dp.toPx(),
                    innerRadius = 1.2.dp.toPx(),
                    color = speckColor
                )
            } else {
                drawCircle(
                    color = speckColor,
                    radius = 1.9.dp.toPx(),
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
    color: Color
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

    // Tiny warm static lights on the pine silhouette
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
            val c = if (idx % 2 == 0) WarmGold else HollyBerryRed
            drawCircle(
                color = c.copy(alpha = 0.72f),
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
