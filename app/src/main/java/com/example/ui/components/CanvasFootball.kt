package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CanvasFootball(
    tier: Int,
    specialType: String = "normal",
    modifier: Modifier = Modifier
) {
    val tierColors = getTierStyle(tier, specialType)

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(radius, radius)

        // 1. Draw outer glow aura if rare or above
        if (tier >= 10 || specialType != "normal") {
            val glowColor = tierColors.glowColor.copy(alpha = 0.35f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = center,
                    radius = radius * 1.3f
                ),
                radius = radius * 1.3f,
                center = center
            )
        }

        // 2. Draw outer special ball accents (Flames, Ice, Lightning, Galaxy rings)
        when (specialType) {
            "fire" -> {
                // Draw 4 flaming flame spikes
                val path = Path()
                for (angle in listOf(45, 135, 225, 315)) {
                    val rad = Math.toRadians(angle.toDouble())
                    val px = center.x + cos(rad).toFloat() * radius * 0.9f
                    val py = center.y + sin(rad).toFloat() * radius * 0.9f
                    val tipX = center.x + cos(rad).toFloat() * radius * 1.4f
                    val tipY = center.y + sin(rad).toFloat() * radius * 1.4f
                    path.moveTo(px, py)
                    path.quadraticTo(tipX * 1.05f, tipY * 0.95f, tipX, tipY)
                    path.quadraticTo(px * 0.95f, py * 1.05f, px, py)
                }
                drawPath(path, brush = Brush.linearGradient(listOf(Color(0xFFFF3D00), Color(0xFFFF9100))))
            }
            "ice" -> {
                // Draw cool outer crystalline shards
                for (i in 0 until 6) {
                    val angle = i * 60f
                    val rad = Math.toRadians(angle.toDouble())
                    val px = center.x + cos(rad).toFloat() * radius * 0.95f
                    val py = center.y + sin(rad).toFloat() * radius * 0.95f
                    val tipX = center.x + cos(rad).toFloat() * radius * 1.25f
                    val tipY = center.y + sin(rad).toFloat() * radius * 1.25f
                    drawLine(
                        color = Color(0xFF00E5FF),
                        start = Offset(px, py),
                        end = Offset(tipX, tipY),
                        strokeWidth = 4f
                    )
                }
            }
            "thunder" -> {
                // Lightning bolts
                for (i in 0 until 4) {
                    val angle = i * 90f + 30f
                    val rad = Math.toRadians(angle.toDouble())
                    val p1 = Offset(center.x + cos(rad).toFloat() * radius, center.y + sin(rad).toFloat() * radius)
                    val p2 = Offset(center.x + cos(rad).toFloat() * radius * 1.2f, center.y + sin(rad).toFloat() * radius * 1.1f)
                    val p3 = Offset(center.x + cos(rad).toFloat() * radius * 1.15f, center.y + sin(rad).toFloat() * radius * 1.35f)
                    drawLine(color = Color(0xFFFFEB3B), start = p1, end = p2, strokeWidth = 5f)
                    drawLine(color = Color(0xFFFFEB3B), start = p2, end = p3, strokeWidth = 5f)
                }
            }
            "galaxy" -> {
                // Orbital space ring
                drawCircle(
                    color = Color(0xFFE040FB),
                    radius = radius * 1.25f,
                    center = center,
                    style = Stroke(width = 4f)
                )
            }
        }

        // 3. Draw base ball circle gradient background
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tierColors.bgCenter, tierColors.bgOuter),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // 4. Draw Classic Soccer Ball Panel Lines (Geodesic Wireframe Hexagon overlay)
        // Let's draw a beautiful center pentagon
        val pentagonPath = Path()
        val pentagonRadius = radius * 0.35f
        val startAngle = -Math.PI / 2.0 // point up

        val points = mutableListOf<Offset>()
        for (i in 0 until 5) {
            val angle = startAngle + i * (2 * Math.PI / 5)
            val px = center.x + cos(angle).toFloat() * pentagonRadius
            val py = center.y + sin(angle).toFloat() * pentagonRadius
            points.add(Offset(px, py))
            if (i == 0) pentagonPath.moveTo(px, py) else pentagonPath.lineTo(px, py)
        }
        pentagonPath.close()

        // Fill center pentagon with slightly darker shade for realism
        drawPath(
            path = pentagonPath,
            color = tierColors.panelColor.copy(alpha = 0.55f)
        )
        // Outline center pentagon
        drawPath(
            path = pentagonPath,
            color = tierColors.lineColor,
            style = Stroke(width = 3.5f)
        )

        // Draw seam lines from pentagon vertices out to outer edge
        for (i in 0 until 5) {
            val p = points[i]
            val angle = startAngle + i * (2 * Math.PI / 5)
            // extend line to the edge
            val edgeX = center.x + cos(angle).toFloat() * radius
            val edgeY = center.y + sin(angle).toFloat() * radius
            drawLine(
                color = tierColors.lineColor,
                start = p,
                end = Offset(edgeX, edgeY),
                strokeWidth = 3f
            )

            // Draw branching helper lines to form classic soccer hexagons
            val nextAngle = startAngle + (i + 0.5) * (2 * Math.PI / 5)
            val subX = center.x + cos(nextAngle).toFloat() * radius * 0.7f
            val subY = center.y + sin(nextAngle).toFloat() * radius * 0.7f
            drawLine(
                color = tierColors.lineColor,
                start = Offset(edgeX, edgeY),
                end = Offset(subX, subY),
                strokeWidth = 2.5f
            )
        }

        // 5. Draw decorative stars inside for Legendary, Mythic or Divine balls
        if (tier >= 30) {
            drawStar(center, pentagonRadius * 0.5f, tierColors.starColor)
        }

        // 6. Draw clean outer circle stroke
        drawCircle(
            color = tierColors.lineColor,
            radius = radius - 1.5f,
            center = center,
            style = Stroke(width = 4f)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(center: Offset, size: Float, color: Color) {
    val path = Path()
    val angleStep = Math.PI / 5.0
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) size else size * 0.4f
        val angle = i * angleStep - Math.PI / 2.0
        val x = center.x + cos(angle).toFloat() * r
        val y = center.y + sin(angle).toFloat() * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

data class TierColors(
    val bgCenter: Color,
    val bgOuter: Color,
    val lineColor: Color,
    val panelColor: Color,
    val glowColor: Color,
    val starColor: Color = Color.White
)

private fun getTierStyle(tier: Int, specialType: String): TierColors {
    if (specialType != "normal") {
        return when (specialType) {
            "fire" -> TierColors(Color(0xFFFFCC00), Color(0xFFFF3D00), Color(0xFF3E2723), Color(0xFFFF9100), Color(0xFFFF5722))
            "ice" -> TierColors(Color(0xFFE0F7FA), Color(0xFF00E5FF), Color(0xFF006064), Color(0xFFB2EBF2), Color(0xFF00E5FF))
            "thunder" -> TierColors(Color(0xFFFFFDE7), Color(0xFFFFEB3B), Color(0xFFF57F17), Color(0xFFFFF9C4), Color(0xFFFFEB3B))
            "galaxy" -> TierColors(Color(0xFFEA80FC), Color(0xFF651FFF), Color(0xFF311B92), Color(0xFFD500F9), Color(0xFFE040FB))
            "golden" -> TierColors(Color(0xFFFFF9C4), Color(0xFFFFD54F), Color(0xFF5D4037), Color(0xFFFFC107), Color(0xFFFFD700))
            else -> TierColors(Color.White, Color.Gray, Color.Black, Color.DarkGray, Color.White)
        }
    }

    return when (tier) {
        // Tiers 1-10: Common Green Grades
        in 1..10 -> {
            val scale = (tier - 1) / 9f
            TierColors(
                bgCenter = Color.White,
                bgOuter = Color(0xFF4CAF50).interpolate(Color(0xFF00E676), scale),
                lineColor = Color(0xFF1B5E20),
                panelColor = Color(0xFFA5D6A7),
                glowColor = Color(0xFF81C784)
            )
        }
        // Tiers 11-20: Rare Blue Grades
        in 11..20 -> {
            val scale = (tier - 11) / 9f
            TierColors(
                bgCenter = Color(0xFFE0F7FA),
                bgOuter = Color(0xFF1E88E5).interpolate(Color(0xFF2979FF), scale),
                lineColor = Color(0xFF0D47A1),
                panelColor = Color(0xFF90CAF9),
                glowColor = Color(0xFF4FC3F7)
            )
        }
        // Tiers 21-30: Epic Purple / Magenta Grades
        in 21..30 -> {
            val scale = (tier - 21) / 9f
            TierColors(
                bgCenter = Color(0xFFF3E5F5),
                bgOuter = Color(0xFF8E24AA).interpolate(Color(0xFFD500F9), scale),
                lineColor = Color(0xFF4A148C),
                panelColor = Color(0xFFCE93D8),
                glowColor = Color(0xFFE040FB)
            )
        }
        // Tiers 31-40: Legendary Orange / Crimson Grades
        in 31..40 -> {
            val scale = (tier - 31) / 9f
            TierColors(
                bgCenter = Color(0xFFFFF3E0),
                bgOuter = Color(0xFFE65100).interpolate(Color(0xFFDD2C00), scale),
                lineColor = Color(0xFF3E2723),
                panelColor = Color(0xFFFFB74D),
                glowColor = Color(0xFFFF9100),
                starColor = Color(0xFFFFD700)
            )
        }
        // Tiers 41-48: Mythic Radiant Cyan Grades
        in 41..48 -> {
            val scale = (tier - 41) / 7f
            TierColors(
                bgCenter = Color(0xFFE0F2F1),
                bgOuter = Color(0xFF009688).interpolate(Color(0xFF00B0FF), scale),
                lineColor = Color(0xFF004D40),
                panelColor = Color(0xFF80CBC4),
                glowColor = Color(0xFF00E5FF),
                starColor = Color(0xFFFFE082)
            )
        }
        // Tiers 49-50: Divine & Ultimate Golden Legendary
        else -> {
            TierColors(
                bgCenter = Color(0xFFFFFDE7),
                bgOuter = Color(0xFFFFD700),
                lineColor = Color(0xFF3E2723),
                panelColor = Color(0xFFFFA000),
                glowColor = Color(0xFFFFEB3B),
                starColor = Color.White
            )
        }
    }
}

private fun Color.interpolate(other: Color, faction: Float): Color {
    val r = this.red + (other.red - this.red) * faction
    val g = this.green + (other.green - this.green) * faction
    val b = this.blue + (other.blue - this.blue) * faction
    val a = this.alpha + (other.alpha - this.alpha) * faction
    return Color(r, g, b, a)
}
