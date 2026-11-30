package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.DatingTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class RadialCrackSpec(
    val baseAngleRad: Double,
    val segments: List<Pair<Float, Double>>, // (normalizedDist, angleJitterRad)
    val strokeWidthDp: Float,
    val branchAtSegment: Int?,
    val branchAngleDeltaRad: Double,
    val branchLengthFraction: Float,
)

private data class SpiderRingSpec(
    val radiusFraction: Float,
    val rayOffsetFactors: List<Float>,
)

@Composable
fun CrackedGlassOverlay(
    crackProgress: Float,
    impactFlashAlpha: Float,
    seed: Int,
    modifier: Modifier = Modifier,
) {
    val extendedColors = DatingTheme.extendedColors

    val (rays, rings) = remember(seed) {
        generateCrackGeometry(seed = seed + 42)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (crackProgress <= 0f) return@Canvas

        val origin = Offset(size.width * 0.54f, size.height * 0.37f)
        val maxReach = hypot(size.width, size.height) * 0.92f

        // Subtle darkened scrim behind fractured glass
        drawRect(
            color = extendedColors.crackScrim.copy(
                alpha = extendedColors.crackScrim.alpha * crackProgress.coerceIn(0f, 1f),
            ),
        )

        // Precompute ray points scaled to current crackProgress
        val rayPointLists = rays.map { ray ->
            buildRayPoints(origin, ray, maxReach, crackProgress)
        }

        // Translucent angular glass shard glints near the epicenter
        if (crackProgress > 0.25f) {
            val shardAlphaFactor = ((crackProgress - 0.25f) / 0.75f).coerceIn(0f, 1f)
            for (i in 0 until rayPointLists.size step 2) {
                val r1 = rayPointLists[i]
                val r2 = rayPointLists[(i + 1) % rayPointLists.size]
                if (r1.size >= 3 && r2.size >= 3) {
                    val shardPath = Path().apply {
                        moveTo(origin.x, origin.y)
                        lineTo(r1[2].x, r1[2].y)
                        lineTo(r2[2].x, r2[2].y)
                        close()
                    }
                    drawPath(
                        path = shardPath,
                        color = extendedColors.crackShardGlint.copy(
                            alpha = extendedColors.crackShardGlint.alpha * shardAlphaFactor,
                        ),
                    )
                }
            }
        }

        // Draw concentric spiderweb rings connecting adjacent radial rays
        rings.forEach { ring ->
            val ringProgress = ((crackProgress - ring.radiusFraction * 0.55f) / 0.35f).coerceIn(0f, 1f)
            if (ringProgress > 0f) {
                drawSpiderRing(
                    origin = origin,
                    rays = rays,
                    ring = ring,
                    maxReach = maxReach,
                    alphaFactor = ringProgress,
                    darkColor = extendedColors.crackDarkLine,
                    highlightColor = extendedColors.crackHighlight,
                )
            }
        }

        // Draw primary jagged radial cracks + secondary forks
        rays.forEachIndexed { idx, ray ->
            val pts = rayPointLists[idx]
            if (pts.size >= 2) {
                val baseStrokePx = ray.strokeWidthDp * density
                drawFracturePolyline(
                    points = pts,
                    strokeWidthPx = baseStrokePx,
                    darkColor = extendedColors.crackDarkLine,
                    highlightColor = extendedColors.crackHighlight,
                )

                val branchIdx = ray.branchAtSegment
                if (branchIdx != null && branchIdx < pts.size - 1 && crackProgress > 0.45f) {
                    val branchProgress = ((crackProgress - 0.45f) / 0.55f).coerceIn(0f, 1f)
                    val branchStart = pts[branchIdx]
                    val branchAngle = ray.baseAngleRad + ray.branchAngleDeltaRad
                    val branchLen = maxReach * ray.branchLengthFraction * branchProgress
                    val mid = Offset(
                        x = branchStart.x + (cos(branchAngle + 0.08) * branchLen * 0.5f).toFloat(),
                        y = branchStart.y + (sin(branchAngle + 0.08) * branchLen * 0.5f).toFloat(),
                    )
                    val end = Offset(
                        x = branchStart.x + (cos(branchAngle - 0.05) * branchLen).toFloat(),
                        y = branchStart.y + (sin(branchAngle - 0.05) * branchLen).toFloat(),
                    )
                    drawFracturePolyline(
                        points = listOf(branchStart, mid, end),
                        strokeWidthPx = baseStrokePx * 0.68f,
                        darkColor = extendedColors.crackDarkLine,
                        highlightColor = extendedColors.crackHighlight,
                    )
                }
            }
        }

        // Crushed glass impact crater core
        val coreRadius = 11f * density * crackProgress.coerceAtMost(1f)
        drawCircle(
            color = extendedColors.crackDarkLine.copy(alpha = 0.72f),
            radius = coreRadius * 1.3f,
            center = origin,
        )
        drawCircle(
            color = extendedColors.crackImpactCore,
            radius = coreRadius * 0.72f,
            center = origin,
        )

        // Brief bright white flash right on impact
        if (impactFlashAlpha > 0.01f) {
            drawRect(color = Color.White.copy(alpha = impactFlashAlpha.coerceIn(0f, 0.75f)))
        }
    }
}

private fun generateCrackGeometry(seed: Int): Pair<List<RadialCrackSpec>, List<SpiderRingSpec>> {
    val rng = Random(seed)
    val rayCount = 15
    val rays = List(rayCount) { index ->
        val baseAngle = (2.0 * PI * index / rayCount) + rng.nextDouble(-0.14, 0.14)
        val segmentCount = 7
        val segments = List(segmentCount) { segIdx ->
            val t = (segIdx + 1).toFloat() / segmentCount
            val jitter = rng.nextDouble(-0.11, 0.11)
            t to jitter
        }
        val strokeWidth = if (index % 3 == 0) 2.5f else if (index % 2 == 0) 1.8f else 1.25f
        val hasBranch = index % 2 == 0
        RadialCrackSpec(
            baseAngleRad = baseAngle,
            segments = segments,
            strokeWidthDp = strokeWidth,
            branchAtSegment = if (hasBranch) rng.nextInt(2, 5) else null,
            branchAngleDeltaRad = if (rng.nextBoolean()) rng.nextDouble(0.26, 0.52) else rng.nextDouble(-0.52, -0.26),
            branchLengthFraction = rng.nextFloat() * 0.22f + 0.16f,
        )
    }

    val ringFractions = listOf(0.055f, 0.115f, 0.195f, 0.295f)
    val rings = ringFractions.map { frac ->
        SpiderRingSpec(
            radiusFraction = frac,
            rayOffsetFactors = List(rayCount) { rng.nextFloat() * 0.24f + 0.88f },
        )
    }

    return rays to rings
}

private fun buildRayPoints(
    origin: Offset,
    ray: RadialCrackSpec,
    maxReach: Float,
    crackProgress: Float,
): List<Offset> {
    val result = mutableListOf(origin)
    val activeReach = maxReach * crackProgress.coerceIn(0f, 1f)
    var currentAngle = ray.baseAngleRad
    var prevDist = 0f

    for ((normDist, jitter) in ray.segments) {
        val segTargetDist = maxReach * normDist
        currentAngle += jitter * 0.55
        if (segTargetDist <= activeReach) {
            val delta = segTargetDist - prevDist
            val last = result.last()
            result.add(
                Offset(
                    x = last.x + (cos(currentAngle) * delta).toFloat(),
                    y = last.y + (sin(currentAngle) * delta).toFloat(),
                ),
            )
            prevDist = segTargetDist
        } else {
            val remaining = (activeReach - prevDist).coerceAtLeast(0f)
            if (remaining > 0f) {
                val last = result.last()
                result.add(
                    Offset(
                        x = last.x + (cos(currentAngle) * remaining).toFloat(),
                        y = last.y + (sin(currentAngle) * remaining).toFloat(),
                    ),
                )
            }
            break
        }
    }
    return result
}

private fun DrawScope.drawSpiderRing(
    origin: Offset,
    rays: List<RadialCrackSpec>,
    ring: SpiderRingSpec,
    maxReach: Float,
    alphaFactor: Float,
    darkColor: Color,
    highlightColor: Color,
) {
    val points = rays.mapIndexed { idx, ray ->
        val dist = maxReach * ring.radiusFraction * ring.rayOffsetFactors[idx]
        Offset(
            x = origin.x + (cos(ray.baseAngleRad) * dist).toFloat(),
            y = origin.y + (sin(ray.baseAngleRad) * dist).toFloat(),
        )
    }

    val ringPath = Path().apply {
        points.forEachIndexed { idx, pt ->
            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
        }
        close()
    }

    val strokePx = 1.25f * density
    drawPath(
        path = ringPath,
        color = darkColor.copy(alpha = darkColor.alpha * 0.8f * alphaFactor),
        style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Bevel),
    )

    val highlightPath = Path().apply {
        points.forEachIndexed { idx, pt ->
            val ox = pt.x + 1.1f * density
            val oy = pt.y + 1.1f * density
            if (idx == 0) moveTo(ox, oy) else lineTo(ox, oy)
        }
        close()
    }
    drawPath(
        path = highlightPath,
        color = highlightColor.copy(alpha = highlightColor.alpha * 0.7f * alphaFactor),
        style = Stroke(width = strokePx * 0.7f, cap = StrokeCap.Round, join = StrokeJoin.Bevel),
    )
}

private fun DrawScope.drawFracturePolyline(
    points: List<Offset>,
    strokeWidthPx: Float,
    darkColor: Color,
    highlightColor: Color,
) {
    val mainPath = Path().apply {
        points.forEachIndexed { idx, pt ->
            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
        }
    }
    val highlightOffset = 1.3f * density
    val highlightPath = Path().apply {
        points.forEachIndexed { idx, pt ->
            val hx = pt.x + highlightOffset
            val hy = pt.y + highlightOffset
            if (idx == 0) moveTo(hx, hy) else lineTo(hx, hy)
        }
    }

    // Dark fracture fissure
    drawPath(
        path = mainPath,
        color = darkColor,
        style = Stroke(
            width = strokeWidthPx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Bevel,
        ),
    )
    // Glossy glass-edge reflection parallel to fissure
    drawPath(
        path = highlightPath,
        color = highlightColor,
        style = Stroke(
            width = strokeWidthPx * 0.65f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Bevel,
        ),
    )
}
