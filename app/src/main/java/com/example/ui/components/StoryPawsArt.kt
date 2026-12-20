package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarAccessory
import com.example.data.AvatarAnimal
import com.example.data.AvatarFrame
import com.example.data.BadgeId
import com.example.data.PetSpecies
import com.example.data.VisualScene
import com.example.ui.theme.AvatarBgColors
import com.example.ui.theme.HeartPink
import com.example.ui.theme.LeafGreen
import com.example.ui.theme.StarGold
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CustomAvatar(
    animal: AvatarAnimal,
    bgKey: String,
    accessory: AvatarAccessory = AvatarAccessory.NONE,
    frame: AvatarFrame = AvatarFrame.CLASSIC,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val bgColor = AvatarBgColors[bgKey] ?: AvatarBgColors["SUNSHINE"]!!
    val ringColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer decorative frame + user-selected color halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val r = minOf(w, h) / 2f

            when (frame) {
                AvatarFrame.CLASSIC -> drawCircle(ringColor.copy(alpha = 0.28f), r)
                AvatarFrame.RAINBOW -> drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color(0xFFFF6B9D),
                            StarGold,
                            LeafGreen,
                            Color(0xFF38BDF8),
                            Color(0xFFB388FF),
                            Color(0xFFFF6B9D)
                        )
                    ),
                    radius = r
                )
                AvatarFrame.GOLD_STARS -> drawCircle(StarGold, r)
                AvatarFrame.MINT_LEAF -> drawCircle(LeafGreen, r)
            }

            // Inner tinted color ring behind portrait
            drawCircle(bgColor, r * 0.90f)
        }

        // Realistic painterly animal portrait
        Image(
            painter = painterResource(id = animal.drawableRes),
            contentDescription = "${animal.label} avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.84f)
                .clip(CircleShape)
        )

        // Subtle inner rim + tasteful layered accessory overlays
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) / 2f

            drawCircle(
                color = bgColor.copy(alpha = 0.22f),
                radius = r * 0.84f,
                style = Stroke(width = maxOf(1.5f, r * 0.04f))
            )

            if (frame == AvatarFrame.GOLD_STARS) {
                val starOffsets = listOf(
                    Offset(cx - r * 0.68f, cy - r * 0.64f),
                    Offset(cx + r * 0.68f, cy - r * 0.62f),
                    Offset(cx + r * 0.72f, cy + r * 0.56f)
                )
                starOffsets.forEach { pos ->
                    drawCircle(Color.White, r * 0.085f, pos)
                    drawCircle(StarGold, r * 0.055f, pos)
                }
            }

            val eyeY = cy + r * 0.02f
            when (accessory) {
                AvatarAccessory.EXPLORER_HAT -> {
                    drawRoundRect(
                        Color(0xFF2A9D8F),
                        Offset(cx - r * 0.42f, cy - r * 0.72f),
                        Size(r * 0.84f, r * 0.11f),
                        CornerRadius(r * 0.06f, r * 0.06f)
                    )
                    drawOval(
                        Color(0xFF1E7B70),
                        Offset(cx - r * 0.28f, cy - r * 0.90f),
                        Size(r * 0.56f, r * 0.26f)
                    )
                    drawRoundRect(
                        StarGold,
                        Offset(cx - r * 0.25f, cy - r * 0.76f),
                        Size(r * 0.50f, r * 0.045f),
                        CornerRadius(r * 0.02f, r * 0.02f)
                    )
                }
                AvatarAccessory.FLOWER_CROWN -> {
                    val palette = listOf(
                        Color(0xFFFF6B9D),
                        Color(0xFFFFD166),
                        Color(0xFFFFFFFF),
                        Color(0xFFB388FF),
                        Color(0xFFFF8FAB)
                    )
                    palette.forEachIndexed { idx, petalColor ->
                        val t = (idx - 2) * 0.165f
                        val fx = cx + t * r * 1.15f
                        val fy = cy - r * 0.58f + (t * t) * r * 0.52f
                        drawCircle(petalColor, r * 0.085f, Offset(fx, fy))
                        drawCircle(StarGold, r * 0.036f, Offset(fx, fy))
                    }
                }
                AvatarAccessory.GLASSES -> {
                    val stroke = Stroke(width = maxOf(2f, r * 0.048f))
                    val glassColor = Color(0xFF2B2D42)
                    drawCircle(Color.White.copy(alpha = 0.18f), r * 0.16f, Offset(cx - r * 0.21f, eyeY))
                    drawCircle(Color.White.copy(alpha = 0.18f), r * 0.16f, Offset(cx + r * 0.21f, eyeY))
                    drawCircle(glassColor, r * 0.16f, Offset(cx - r * 0.21f, eyeY), style = stroke)
                    drawCircle(glassColor, r * 0.16f, Offset(cx + r * 0.21f, eyeY), style = stroke)
                    drawLine(
                        glassColor,
                        Offset(cx - r * 0.05f, eyeY),
                        Offset(cx + r * 0.05f, eyeY),
                        strokeWidth = maxOf(2f, r * 0.042f)
                    )
                }
                AvatarAccessory.WIZARD_STAR -> {
                    drawTriangleEar(
                        cx - r * 0.28f, cy - r * 0.56f,
                        cx + r * 0.28f, cy - r * 0.56f,
                        cx + r * 0.05f, cy - r * 1.00f,
                        Color(0xFF6A4C93)
                    )
                    drawCircle(StarGold, r * 0.075f, Offset(cx + r * 0.01f, cy - r * 0.72f))
                    drawCircle(Color.White, r * 0.03f, Offset(cx + r * 0.01f, cy - r * 0.72f))
                }
                AvatarAccessory.HEADPHONES -> {
                    drawArc(
                        Color(0xFFFF6D3B),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.78f, cy - r * 0.80f),
                        size = Size(r * 1.56f, r * 1.18f),
                        style = Stroke(width = maxOf(3f, r * 0.08f), cap = StrokeCap.Round)
                    )
                    drawRoundRect(
                        Color(0xFFFF6D3B),
                        Offset(cx - r * 0.86f, cy - r * 0.18f),
                        Size(r * 0.17f, r * 0.36f),
                        CornerRadius(r * 0.08f, r * 0.08f)
                    )
                    drawRoundRect(
                        Color(0xFFFF6D3B),
                        Offset(cx + r * 0.69f, cy - r * 0.18f),
                        Size(r * 0.17f, r * 0.36f),
                        CornerRadius(r * 0.08f, r * 0.08f)
                    )
                }
                AvatarAccessory.NONE -> Unit
            }
        }
    }
}

private fun DrawScope.drawTriangleEar(
    x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, color: Color
) {
    val p = Path().apply {
        moveTo(x1, y1)
        lineTo(x2, y2)
        lineTo(x3, y3)
        close()
    }
    drawPath(p, color)
}

@Composable
fun VirtualPetCanvas(
    species: PetSpecies,
    stage: Int,
    happiness: Int,
    size: Dp = 180.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "petBounce")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val glow by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val bobY = -bounce * (h * 0.045f)
        val cy = h * 0.56f + bobY
        val baseScale = 0.68f + (stage.coerceIn(1, 5) * 0.07f)
        val r = minOf(w, h) * 0.32f * baseScale

        // Soft ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.14f * (1.1f - bounce * 0.2f)),
            topLeft = Offset(cx - r * 0.9f, h * 0.80f),
            size = Size(r * 1.8f, h * 0.09f)
        )

        val bodyColor = when (species) {
            PetSpecies.DRAGON -> Color(0xFF45C49E)
            PetSpecies.BUNNY -> Color(0xFFFFB5C9)
            PetSpecies.PUP -> Color(0xFFFFA552)
        }
        val bellyColor = when (species) {
            PetSpecies.DRAGON -> Color(0xFFFFEBA8)
            PetSpecies.BUNNY -> Color(0xFFFFF4F7)
            PetSpecies.PUP -> Color(0xFFFFE4C4)
        }

        // Glow halo for higher stages
        if (stage >= 4) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(StarGold.copy(alpha = 0.38f * glow), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.75f
                ),
                radius = r * 1.75f,
                center = Offset(cx, cy)
            )
        }

        if (stage == 1) {
            // Cozy Magical Egg
            drawOval(bodyColor, Offset(cx - r * 0.82f, cy - r * 1.05f), Size(r * 1.64f, r * 2.0f))
            drawCircle(bellyColor.copy(alpha = 0.85f), r * 0.22f, Offset(cx - r * 0.30f, cy - r * 0.2f))
            drawCircle(bellyColor.copy(alpha = 0.85f), r * 0.15f, Offset(cx + r * 0.32f, cy + r * 0.25f))
            drawCircle(StarGold, r * 0.12f, Offset(cx + r * 0.12f, cy - r * 0.45f))
            // Crack smile sparkle
            drawArc(
                Color.White.copy(alpha = 0.8f),
                200f, 60f, false,
                Offset(cx - r * 0.6f, cy - r * 0.82f),
                Size(r * 1.2f, r * 1.2f),
                style = Stroke(r * 0.10f, cap = StrokeCap.Round)
            )
        } else {
            // Wings (Dragon stage 3+)
            if (species == PetSpecies.DRAGON && stage >= 3) {
                drawOval(Color(0xFFFFCE5C), Offset(cx - r * 1.45f, cy - r * 0.50f), Size(r * 0.72f, r * 0.52f))
                drawOval(Color(0xFFFFCE5C), Offset(cx + r * 0.73f, cy - r * 0.50f), Size(r * 0.72f, r * 0.52f))
            }

            // Ears
            when (species) {
                PetSpecies.BUNNY -> {
                    drawOval(bodyColor, Offset(cx - r * 0.58f, cy - r * 1.55f), Size(r * 0.38f, r * 0.90f))
                    drawOval(bodyColor, Offset(cx + r * 0.20f, cy - r * 1.55f), Size(r * 0.38f, r * 0.90f))
                    drawOval(Color.White, Offset(cx - r * 0.47f, cy - r * 1.40f), Size(r * 0.16f, r * 0.62f))
                    drawOval(Color.White, Offset(cx + r * 0.31f, cy - r * 1.40f), Size(r * 0.16f, r * 0.62f))
                }
                PetSpecies.PUP -> {
                    drawOval(Color(0xFFD9722E), Offset(cx - r * 1.05f, cy - r * 0.62f), Size(r * 0.45f, r * 0.80f))
                    drawOval(Color(0xFFD9722E), Offset(cx + r * 0.60f, cy - r * 0.62f), Size(r * 0.45f, r * 0.80f))
                }
                PetSpecies.DRAGON -> {
                    drawTriangleEar(cx - r * 0.48f, cy - r * 0.66f, cx - r * 0.72f, cy - r * 1.18f, cx - r * 0.16f, cy - r * 0.82f, Color(0xFFFFCE5C))
                    drawTriangleEar(cx + r * 0.48f, cy - r * 0.66f, cx + r * 0.72f, cy - r * 1.18f, cx + r * 0.16f, cy - r * 0.82f, Color(0xFFFFCE5C))
                }
            }

            // Round cozy body
            drawOval(bodyColor, Offset(cx - r * 0.92f, cy - r * 0.84f), Size(r * 1.84f, r * 1.72f))
            // Soft tummy
            drawOval(bellyColor, Offset(cx - r * 0.56f, cy + r * 0.04f), Size(r * 1.12f, r * 0.72f))

            // Little feet
            drawOval(bodyColor, Offset(cx - r * 0.62f, cy + r * 0.68f), Size(r * 0.44f, r * 0.28f))
            drawOval(bodyColor, Offset(cx + r * 0.18f, cy + r * 0.68f), Size(r * 0.44f, r * 0.28f))

            // Sprout / Crown by evolution stage
            if (stage == 3) {
                drawLine(LeafGreen, Offset(cx, cy - r * 0.82f), Offset(cx, cy - r * 1.24f), strokeWidth = r * 0.10f)
                drawOval(LeafGreen, Offset(cx - r * 0.30f, cy - r * 1.36f), Size(r * 0.32f, r * 0.20f))
                drawOval(LeafGreen, Offset(cx + r * 0.02f, cy - r * 1.36f), Size(r * 0.32f, r * 0.20f))
            } else if (stage >= 5) {
                drawTriangleEar(cx - r * 0.36f, cy - r * 0.84f, cx - r * 0.42f, cy - r * 1.30f, cx - r * 0.10f, cy - r * 1.02f, StarGold)
                drawTriangleEar(cx - r * 0.16f, cy - r * 0.84f, cx, cy - r * 1.42f, cx + r * 0.16f, cy - r * 0.84f, StarGold)
                drawTriangleEar(cx + r * 0.10f, cy - r * 1.02f, cx + r * 0.42f, cy - r * 1.30f, cx + r * 0.36f, cy - r * 0.84f, StarGold)
            }

            // Cheeks
            drawCircle(HeartPink.copy(alpha = 0.42f), r * 0.18f, Offset(cx - r * 0.50f, cy - r * 0.04f))
            drawCircle(HeartPink.copy(alpha = 0.42f), r * 0.18f, Offset(cx + r * 0.50f, cy - r * 0.04f))

            // Happy eyes
            if (happiness >= 75) {
                drawArc(
                    Color(0xFF2D221D), 200f, 140f, false,
                    Offset(cx - r * 0.46f, cy - r * 0.38f),
                    Size(r * 0.28f, r * 0.24f),
                    style = Stroke(r * 0.085f, cap = StrokeCap.Round)
                )
                drawArc(
                    Color(0xFF2D221D), 200f, 140f, false,
                    Offset(cx + r * 0.18f, cy - r * 0.38f),
                    Size(r * 0.28f, r * 0.24f),
                    style = Stroke(r * 0.085f, cap = StrokeCap.Round)
                )
            } else {
                drawCircle(Color(0xFF2D221D), r * 0.11f, Offset(cx - r * 0.32f, cy - r * 0.28f))
                drawCircle(Color(0xFF2D221D), r * 0.11f, Offset(cx + r * 0.32f, cy - r * 0.28f))
                drawCircle(Color.White, r * 0.04f, Offset(cx - r * 0.36f, cy - r * 0.32f))
                drawCircle(Color.White, r * 0.04f, Offset(cx + r * 0.28f, cy - r * 0.32f))
            }

            // Cute smile
            drawArc(
                Color(0xFF2D221D), 15f, 150f, false,
                Offset(cx - r * 0.20f, cy - r * 0.18f),
                Size(r * 0.40f, r * 0.26f),
                style = Stroke(r * 0.07f, cap = StrokeCap.Round)
            )
        }

        // Orbiting sparkles for stage >= 2
        val sparkles = stage.coerceIn(1, 5)
        for (i in 0 until sparkles) {
            val angle = (i * (360f / sparkles) + bounce * 30f) * (Math.PI / 180.0)
            val sx = cx + cos(angle).toFloat() * (r * 1.45f)
            val sy = cy - r * 0.2f + sin(angle).toFloat() * (r * 0.85f)
            drawCircle(StarGold.copy(alpha = glow), r * 0.11f, Offset(sx, sy))
        }
    }
}

@Composable
fun StoryVisualCanvas(
    scene: VisualScene,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "sceneAnim")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val colors = when (scene) {
            VisualScene.SPACE -> listOf(Color(0xFF1D2B64), Color(0xFF4B4E8A))
            VisualScene.OCEAN -> listOf(Color(0xFF0A84B8), Color(0xFF45D1C8))
            VisualScene.RAINBOW -> listOf(Color(0xFF74C9FF), Color(0xFFFFE0A3))
            VisualScene.GARDEN -> listOf(Color(0xFF7AD6A2), Color(0xFFFFF4BE))
            VisualScene.FRIENDS -> listOf(Color(0xFFFFB285), Color(0xFFFFE599))
            VisualScene.FOREST -> listOf(Color(0xFF2E8F69), Color(0xFF8CD9A1))
        }
        drawRect(Brush.verticalGradient(colors))

        when (scene) {
            VisualScene.SPACE -> {
                // Orbit rings & planet
                drawCircle(Color(0xFFFFCF5C), h * 0.20f, Offset(w * 0.75f, h * 0.44f + pulse * 8f))
                drawOval(
                    Color.White.copy(alpha = 0.55f),
                    Offset(w * 0.56f, h * 0.40f + pulse * 8f),
                    Size(w * 0.38f, h * 0.14f),
                    style = Stroke(5f)
                )
                drawCircle(Color(0xFFA7C7E7), h * 0.11f, Offset(w * 0.24f, h * 0.52f - pulse * 10f))
                listOf(
                    0.12f to 0.22f, 0.35f to 0.18f, 0.54f to 0.28f,
                    0.88f to 0.22f, 0.18f to 0.78f, 0.48f to 0.72f, 0.80f to 0.78f
                ).forEachIndexed { idx, (fx, fy) ->
                    val sr = if (idx % 2 == 0) 5f + pulse * 3f else 7f - pulse * 2f
                    drawCircle(Color.White.copy(alpha = 0.75f + 0.25f * pulse), sr, Offset(w * fx, h * fy))
                }
            }
            VisualScene.RAINBOW -> {
                val rainbow = listOf(Color(0xFFFF6B8B), Color(0xFFFFA54F), StarGold, LeafGreen, Color(0xFF45B7FF))
                rainbow.forEachIndexed { i, col ->
                    val inset = i * (h * 0.10f)
                    drawArc(
                        col.copy(alpha = 0.9f), 180f, 180f, false,
                        Offset(w * 0.10f + inset, h * 0.22f + inset * 0.8f),
                        Size(w * 0.80f - inset * 2f, h * 1.4f - inset * 1.6f),
                        style = Stroke(h * 0.09f)
                    )
                }
                drawCircle(Color.White, h * 0.14f, Offset(w * 0.20f + pulse * 14f, h * 0.76f))
                drawCircle(Color.White, h * 0.11f, Offset(w * 0.28f + pulse * 14f, h * 0.80f))
                drawCircle(Color.White, h * 0.15f, Offset(w * 0.78f - pulse * 12f, h * 0.78f))
            }
            VisualScene.OCEAN -> {
                drawCircle(Color.White.copy(alpha = 0.3f), h * 0.06f, Offset(w * 0.22f, h * (0.75f - pulse * 0.35f)))
                drawCircle(Color.White.copy(alpha = 0.25f), h * 0.045f, Offset(w * 0.68f, h * (0.80f - pulse * 0.42f)))
                drawCircle(Color.White.copy(alpha = 0.35f), h * 0.07f, Offset(w * 0.48f, h * (0.68f - pulse * 0.25f)))
                val wave = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.3f, h * (0.60f + pulse * 0.08f), w * 0.65f, h * (0.82f - pulse * 0.08f), w, h * 0.70f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(wave, Color(0xFF0A668E).copy(alpha = 0.55f))
                drawCircle(Color(0xFFFFA552), h * 0.09f, Offset(w * (0.25f + pulse * 0.45f), h * 0.42f))
            }
            else -> {
                // Rolling sunlit hills + floating pollen sparkles
                val backHill = Path().apply {
                    moveTo(0f, h * 0.76f)
                    cubicTo(w * 0.32f, h * 0.45f, w * 0.68f, h * 0.90f, w, h * 0.64f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(backHill, Color(0xFF1E7E5B).copy(alpha = 0.35f))
                drawCircle(StarGold, h * 0.16f, Offset(w * 0.80f, h * 0.28f + pulse * 6f))
                listOf(0.18f to 0.32f, 0.38f to 0.48f, 0.62f to 0.26f, 0.84f to 0.62f).forEach { (fx, fy) ->
                    drawCircle(Color.White.copy(alpha = 0.7f), 6f + pulse * 4f, Offset(w * fx, h * (fy - pulse * 0.05f)))
                }
                drawCircle(Color(0xFFFF7AA2), h * 0.08f, Offset(w * 0.16f, h * 0.76f))
                drawCircle(StarGold, h * 0.04f, Offset(w * 0.16f, h * 0.76f))
                drawCircle(Color.White, h * 0.07f, Offset(w * 0.30f, h * 0.82f))
                drawCircle(StarGold, h * 0.035f, Offset(w * 0.30f, h * 0.82f))
            }
        }
    }
}

@Composable
fun BadgeMedallion(
    badge: BadgeId,
    unlocked: Boolean,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val bg = when (badge) {
        BadgeId.FIRST_STORY -> Color(0xFF28B485)
        BadgeId.CURIOUS_CHATTER -> Color(0xFF4F8DFF)
        BadgeId.STREAK_3 -> Color(0xFFFF8F3F)
        BadgeId.STREAK_7 -> Color(0xFFFF5C8A)
        BadgeId.STAR_COLLECTOR -> StarGold
        BadgeId.PET_FRIEND -> Color(0xFF39C6B8)
        BadgeId.THEME_ARTIST -> Color(0xFF9B6BFF)
        BadgeId.CLUB_CHEER -> Color(0xFFFF6B9D)
    }
    val icon = when (badge) {
        BadgeId.FIRST_STORY -> Icons.Rounded.Book
        BadgeId.CURIOUS_CHATTER -> Icons.Rounded.Forum
        BadgeId.STREAK_3 -> Icons.Rounded.LocalFireDepartment
        BadgeId.STREAK_7 -> Icons.Rounded.EmojiEvents
        BadgeId.STAR_COLLECTOR -> Icons.Rounded.AutoAwesome
        BadgeId.PET_FRIEND -> Icons.Rounded.Pets
        BadgeId.THEME_ARTIST -> Icons.Rounded.Palette
        BadgeId.CLUB_CHEER -> Icons.Rounded.Favorite
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = minOf(this.size.width, this.size.height) / 2f
            drawCircle(
                color = if (unlocked) bg.copy(alpha = 0.22f) else Color.Gray.copy(alpha = 0.16f),
                radius = r
            )
            drawCircle(
                color = if (unlocked) bg else Color.Gray.copy(alpha = 0.38f),
                radius = r * 0.82f
            )
            if (unlocked) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.30f),
                    radius = r * 0.82f,
                    style = Stroke(width = 4f)
                )
            }
        }
        Icon(
            imageVector = if (unlocked) icon else Icons.Rounded.Lock,
            contentDescription = badge.title,
            tint = if (unlocked) Color.White else Color.DarkGray.copy(alpha = 0.7f),
            modifier = Modifier.size(size * 0.42f)
        )
    }
}

@Composable
fun WeeklyBarChart(
    dayMinutes: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val count = dayMinutes.size.coerceAtLeast(1)
        val maxVal = (dayMinutes.maxOfOrNull { it.second } ?: 10).coerceAtLeast(10)
        val slotW = size.width / count
        val barW = slotW * 0.52f
        val chartBottom = size.height - 34f
        val chartHeight = (chartBottom - 26f).coerceAtLeast(40f)

        dayMinutes.forEachIndexed { idx, (label, minutes) ->
            val left = idx * slotW + (slotW - barW) / 2f
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(left, 20f),
                size = Size(barW, chartHeight),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
            val fillH = (minutes.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * chartHeight
            if (fillH > 0f) {
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, chartBottom - fillH),
                    size = Size(barW, fillH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
            val measuredVal = textMeasurer.measure(
                text = if (minutes > 0) "${minutes}m" else "",
                style = TextStyle(color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            )
            if (minutes > 0) {
                drawText(
                    measuredVal,
                    topLeft = Offset(
                        left + (barW - measuredVal.size.width) / 2f,
                        (chartBottom - fillH - measuredVal.size.height - 2f).coerceAtLeast(0f)
                    )
                )
            }
            val measuredLabel = textMeasurer.measure(
                text = label,
                style = TextStyle(color = labelColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            )
            drawText(
                measuredLabel,
                topLeft = Offset(
                    left + (barW - measuredLabel.size.width) / 2f,
                    size.height - measuredLabel.size.height
                )
            )
        }
    }
}
