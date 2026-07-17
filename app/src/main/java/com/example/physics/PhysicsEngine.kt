package com.example.physics

import kotlin.math.sqrt
import java.util.Random

data class PhysicsBall(
    val id: Long,
    val tier: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val mass: Float = radius * radius,
    var isMerging: Boolean = false,
    val specialType: String = "normal" // "normal", "fire", "ice", "thunder", "galaxy", "golden"
)

data class GameParticle(
    val id: Long,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Long, // Hex color value
    val size: Float,
    var alpha: Float = 1.0f,
    val maxLife: Int,
    var currentLife: Int = maxLife
)

data class ScorePopup(
    val id: Long,
    val text: String,
    var x: Float,
    var y: Float,
    val color: Long,
    var alpha: Float = 1.0f,
    var life: Int = 40 // frames
)

class PhysicsEngine(
    var width: Float = 1000f,
    var height: Float = 1500f
) {
    private val random = Random()
    var gravity = 0.4f
    var restitution = 0.45f // bounciness
    var friction = 0.99f // air resistance
    var groundFriction = 0.95f // sliding friction

    fun update(
        balls: MutableList<PhysicsBall>,
        particles: MutableList<GameParticle>,
        popups: MutableList<ScorePopup>,
        onMerge: (tier1: Int, tier2: Int, x: Float, y: Float, specialType: String) -> Unit
    ) {
        // 1. Move balls and apply gravity
        for (ball in balls) {
            if (ball.isMerging) continue
            
            ball.vy += gravity
            ball.vx *= friction
            ball.vy *= friction
            
            ball.x += ball.vx
            ball.y += ball.vy
        }

        // 2. Resolve Ball-to-Wall Collisions
        val warningLineY = height * 0.15f
        for (ball in balls) {
            if (ball.isMerging) continue
            
            // Left boundary
            if (ball.x < ball.radius) {
                ball.x = ball.radius
                ball.vx = -ball.vx * restitution
            }
            // Right boundary
            if (ball.x > width - ball.radius) {
                ball.x = width - ball.radius
                ball.vx = -ball.vx * restitution
            }
            // Bottom boundary
            if (ball.y > height - ball.radius) {
                ball.y = height - ball.radius
                ball.vy = -ball.vy * restitution
                ball.vx *= groundFriction // sliding friction on ground
            }
            // Top boundary (let's keep them from flying out too high)
            if (ball.y < -ball.radius * 2) {
                ball.y = -ball.radius * 2
                ball.vy = 0f
            }
        }

        // 3. Resolve Ball-to-Ball Collisions & Merges
        val ballsToMerge = mutableSetOf<Long>()
        val mergeEvents = mutableListOf<Triple<PhysicsBall, PhysicsBall, FloatArray>>() // ball1, ball2, mergeCoords

        for (i in 0 until balls.size) {
            val b1 = balls[i]
            if (b1.id in ballsToMerge || b1.isMerging) continue
            
            for (j in i + 1 until balls.size) {
                val b2 = balls[j]
                if (b2.id in ballsToMerge || b2.id in ballsToMerge || b2.isMerging) continue

                val dx = b2.x - b1.x
                val dy = b2.y - b1.y
                val dist = sqrt(dx * dx + dy * dy)
                val minDist = b1.radius + b2.radius

                if (dist < minDist) {
                    // Check for MERGE trigger
                    if (b1.tier == b2.tier && b1.tier < 50) {
                        ballsToMerge.add(b1.id)
                        ballsToMerge.add(b2.id)
                        
                        // Merge point is midpoint
                        val mx = (b1.x + b2.x) / 2f
                        val my = (b1.y + b2.y) / 2f
                        mergeEvents.add(Triple(b1, b2, floatArrayOf(mx, my)))
                        break
                    } else {
                        // Regular Elastic 2D Collision Resolution with Overlap correction
                        val overlap = minDist - dist
                        
                        // Normalize normal vector
                        val nx = dx / if (dist == 0f) 1f else dist
                        val ny = dy / if (dist == 0f) 1f else dist

                        // Overlap resolution (push apart proportional to inverse mass)
                        val totalMass = b1.mass + b2.mass
                        val ratio1 = b2.mass / totalMass
                        val ratio2 = b1.mass / totalMass

                        b1.x -= nx * overlap * ratio1
                        b1.y -= ny * overlap * ratio1
                        b2.x += nx * overlap * ratio2
                        b2.y += ny * overlap * ratio2

                        // Relative velocity
                        val rvx = b2.vx - b1.vx
                        val rvy = b2.vy - b1.vy

                        // Velocity along normal
                        val velAlongNormal = rvx * nx + rvy * ny

                        // Only resolve if velocities are moving towards each other
                        if (velAlongNormal < 0) {
                            // Calculate impulse scalar
                            val e = restitution
                            val impulseScalar = -(1f + e) * velAlongNormal / (1f / b1.mass + 1f / b2.mass)

                            // Apply impulse
                            b1.vx -= (impulseScalar / b1.mass) * nx
                            b1.vy -= (impulseScalar / b1.mass) * ny
                            b2.vx += (impulseScalar / b2.mass) * nx
                            b2.vy += (impulseScalar / b2.mass) * ny
                        }
                    }
                }
            }
        }

        // Execute mergers
        for (event in mergeEvents) {
            val b1 = event.first
            val b2 = event.second
            val mx = event.third[0]
            val my = event.third[1]

            // Remove b1 and b2 from list in ViewModel
            onMerge(b1.tier, b2.tier, mx, my, b1.specialType)
        }

        balls.removeAll { it.id in ballsToMerge }

        // 4. Update Particles
        val particleIterator = particles.iterator()
        while (particleIterator.hasNext()) {
            val p = particleIterator.next()
            p.x += p.vx
            p.y += p.vy
            p.vy += 0.08f // minor particle gravity
            p.currentLife--
            p.alpha = p.currentLife.toFloat() / p.maxLife.toFloat()
            if (p.currentLife <= 0) {
                particleIterator.remove()
            }
        }

        // 5. Update Popups
        val popupIterator = popups.iterator()
        while (popupIterator.hasNext()) {
            val pop = popupIterator.next()
            pop.y -= 1.2f // float upwards
            pop.life--
            pop.alpha = pop.life.toFloat() / 40f
            if (pop.life <= 0) {
                popupIterator.remove()
            }
        }
    }

    // Spawn merge particles
    fun spawnMergeParticles(particles: MutableList<GameParticle>, x: Float, y: Float, tier: Int) {
        val colorPalette = getPaletteForTier(tier)
        val count = 15 + tier / 2
        for (i in 0 until count) {
            val angle = random.nextDouble() * 2.0 * Math.PI
            val speed = 1f + random.nextFloat() * (4f + tier * 0.1f)
            val pColor = colorPalette[random.nextInt(colorPalette.size)]
            particles.add(
                GameParticle(
                    id = random.nextLong(),
                    x = x,
                    y = y,
                    vx = (speed * Math.cos(angle)).toFloat(),
                    vy = (speed * Math.sin(angle)).toFloat(),
                    color = pColor,
                    size = 6f + random.nextFloat() * 10f,
                    maxLife = 20 + random.nextInt(20)
                )
            )
        }
    }

    // Special booster effects particles (Thunder, Fire etc.)
    fun spawnSpecialParticles(particles: MutableList<GameParticle>, x: Float, y: Float, type: String) {
        val colorPalette = when (type) {
            "fire" -> listOf(0xFFFF3300, 0xFFFF6600, 0xFFFFCC00, 0xFFFFFFFF)
            "ice" -> listOf(0xFF00CCFF, 0xFF33FFFF, 0xFFE0FFFF, 0xFFFFFFFF)
            "thunder" -> listOf(0xFFFFFF00, 0xFFFFE600, 0xFFBFFF00, 0xFFFFFFFF)
            "galaxy" -> listOf(0xFF9900FF, 0xFFFF00FF, 0xFF00FFFF, 0xFF000033)
            "golden" -> listOf(0xFFFFD700, 0xFFFFA500, 0xFFFFF8DC, 0xFFDAA520)
            else -> listOf(0xFF888888, 0xFFCCCCCC)
        }
        val count = 30
        for (i in 0 until count) {
            val angle = random.nextDouble() * 2.0 * Math.PI
            val speed = 2f + random.nextFloat() * 8f
            val pColor = colorPalette[random.nextInt(colorPalette.size)]
            particles.add(
                GameParticle(
                    id = random.nextLong(),
                    x = x,
                    y = y,
                    vx = (speed * Math.cos(angle)).toFloat(),
                    vy = (speed * Math.sin(angle)).toFloat(),
                    color = pColor,
                    size = 5f + random.nextFloat() * 12f,
                    maxLife = 15 + random.nextInt(25)
                )
            )
        }
    }

    private fun getPaletteForTier(tier: Int): List<Long> {
        return when (tier) {
            in 1..5 -> listOf(0xFFFFFFFF, 0xFFBBBBBB, 0xFF4CAF50) // common greens
            in 6..15 -> listOf(0xFF00E5FF, 0xFF2979FF, 0xFFFFFFFF) // rare blues
            in 16..25 -> listOf(0xFFFF007F, 0xFF9C27B0, 0xFFFFD700) // epic purples
            in 26..35 -> listOf(0xFFFF9100, 0xFFFF3D00, 0xFFFFD700) // legendary oranges
            in 36..45 -> listOf(0xFF76FF03, 0xFF00E676, 0xFF2196F3, 0xFFD500F9) // mythic cyans
            else -> listOf(0xFFFFD700, 0xFFFFE082, 0xFFFF7043, 0xFFE040FB) // divine gold
        }
    }
}
