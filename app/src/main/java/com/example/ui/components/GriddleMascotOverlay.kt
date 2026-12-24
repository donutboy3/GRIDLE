package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class GriddleAnimationMode {
    WIN,
    LOSS
}

private data class GriddleConfetti(
    val seedAngle: Float,
    val speed: Float,
    val color: Color,
    val size: Float,
    val spin: Float,
    val drift: Float
)

private val WinBgTint = Color(0xFFFFF8EC)
private val LossBgTint = Color(0xFFDFE5EA)
private val CastIronDark = Color(0xFF2B2D30)
private val CastIronRim = Color(0xFF42464B)
private val SizzleGreen = Color(0xFF538D4E)
private val ButterGoldAccent = Color(0xFFE0A526)
private val InkOutline = Color(0xFF1A1A1A)
private val SmokeGray = Color(0xFF99A3AD)
private val SmokeShade = Color(0xFF7B858F)

/**
 * Full-screen sizzling griddle overlay that loops continuously until the player taps the screen:
 * - WIN: The featured rotating griddle food dances joyfully on the cast-iron griddle with two
 *   backup food buddies bouncing in rhythm, confetti, butter-gold sparkles, and rising steam.
 * - LOSS: The featured griddle food sits sad, slumped, and defeated on a cooled smoky griddle
 *   with a glistening tear and small gray puff cloud overhead.
 */
@Composable
fun GriddleMascotOverlay(
    mode: GriddleAnimationMode,
    mascotIndex: Int,
    replayKey: Int,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(mode, replayKey) { Animatable(0f) }
    val introAlpha = remember(mode, replayKey) { Animatable(0f) }
    val durationMs = 3000

    val featured = GriddleMascotLineup.rotated(mascotIndex)
    val leftBuddy = GriddleMascotLineup.rotated(mascotIndex + 1)
    val rightBuddy = GriddleMascotLineup.rotated(mascotIndex + 2)

    val confetti = remember(replayKey) {
        val palette = listOf(SizzleGreen, ButterGoldAccent, Color(0xFFEC6B56), Color.White, Color(0xFF81B64C))
        List(42) { i ->
            val t = i / 42f
            GriddleConfetti(
                seedAngle = (-165f + (i * 31 % 150)) * (PI.toFloat() / 180f),
                speed = 0.50f + ((i * 37) % 100) / 115f,
                color = palette[i % palette.size],
                size = 7f + (i % 5) * 2.2f,
                spin = (if (i % 2 == 0) 1f else -1f) * (2.5f + (i % 4) * 1.4f),
                drift = ((i * 19 % 100) / 100f - 0.5f) * 2f * t
            )
        }
    }

    LaunchedEffect(mode, replayKey) {
        introAlpha.snapTo(0f)
        introAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 180, easing = LinearEasing)
        )
    }

    LaunchedEffect(mode, replayKey) {
        while (true) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
            )
        }
    }

    val p = progress.value
    val isWin = mode == GriddleAnimationMode.WIN
    val overlayAlpha = introAlpha.value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background((if (isWin) WinBgTint else LossBgTint).copy(alpha = 0.90f * overlayAlpha))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
            .semantics {
                contentDescription = if (isWin) {
                    "${featured.displayName} the ${featured.foodLabel.lowercase()} dancing on a griddle in celebration"
                } else {
                    "${featured.displayName} the ${featured.foodLabel.lowercase()} looking sad and defeated on the griddle"
                }
            }
            .testTag("griddle_mascot_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val griddleY = h * 0.61f
            val baseScale = (minOf(w, h) / 360f).coerceIn(0.86f, 1.55f)

            drawCastIronGriddle(cx = cx, y = griddleY, w = w, isWin = isWin, p = p, alpha = overlayAlpha)

            if (isWin) {
                val phase = p * PI.toFloat() * 6f
                // Soft celebratory glow
                drawCircle(
                    color = ButterGoldAccent.copy(alpha = 0.14f * overlayAlpha),
                    radius = minOf(w, h) * 0.38f,
                    center = Offset(cx, griddleY - 58f * baseScale)
                )
                // Dancing backup food buddies behind center star
                drawGriddleFoodMascot(
                    mascot = leftBuddy,
                    center = Offset(cx - 108f * baseScale, griddleY - 46f * baseScale),
                    scaleFactor = 0.88f * baseScale,
                    mood = GriddleMascotMood.HAPPY,
                    phase = phase + 1.2f,
                    alpha = overlayAlpha
                )
                drawGriddleFoodMascot(
                    mascot = rightBuddy,
                    center = Offset(cx + 108f * baseScale, griddleY - 46f * baseScale),
                    scaleFactor = 0.88f * baseScale,
                    mood = GriddleMascotMood.HAPPY,
                    phase = phase + 2.4f,
                    alpha = overlayAlpha
                )
                // Featured dancing griddle food star!
                val grooveX = sin(p * PI.toFloat() * 4f) * 20f * baseScale
                drawGriddleFoodMascot(
                    mascot = featured,
                    center = Offset(cx + grooveX, griddleY - 56f * baseScale),
                    scaleFactor = 1.48f * baseScale,
                    mood = GriddleMascotMood.HAPPY,
                    phase = phase,
                    alpha = overlayAlpha
                )
                // Rising warm steam wisps
                drawSteamWisps(cx = cx, baseY = griddleY - 12f * baseScale, spread = 128f * baseScale, p = p, alpha = 0.42f * overlayAlpha)
                // Confetti shower
                drawCelebrationConfetti(w = w, h = h, cx = cx, originY = griddleY - 90f * baseScale, p = p, pieces = confetti, alpha = overlayAlpha)
            } else {
                val phase = p * PI.toFloat() * 2f
                // Dim smoky rain/smoke puff overhead
                drawSmokeCloud(
                    center = Offset(cx, griddleY - 142f * baseScale + sin(phase) * 4f),
                    scaleFactor = baseScale,
                    p = p,
                    alpha = overlayAlpha
                )
                // Sad, slumped, defeated griddle food
                drawGriddleFoodMascot(
                    mascot = featured,
                    center = Offset(cx, griddleY - 44f * baseScale),
                    scaleFactor = 1.42f * baseScale,
                    mood = GriddleMascotMood.SAD,
                    phase = phase,
                    alpha = overlayAlpha
                )
                // Faint cooled smoke wisps
                drawSteamWisps(cx = cx, baseY = griddleY - 12f * baseScale, spread = 85f * baseScale, p = p, alpha = 0.24f * overlayAlpha)
            }
        }

        // Top headline banner
        if (overlayAlpha > 0.1f) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isWin) SizzleGreen.copy(alpha = 0.96f * overlayAlpha)
                    else Color(0xFF424B54).copy(alpha = 0.92f * overlayAlpha),
                    border = BorderStroke(
                        width = if (isWin) 2.dp else 1.dp,
                        color = if (isWin) ButterGoldAccent else Color.White.copy(alpha = 0.25f)
                    ),
                    shadowElevation = if (isWin) 6.dp else 2.dp
                ) {
                    Text(
                        text = if (isWin) "Gridle Solved!" else "Better luck next batch…",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isWin) 30.sp else 21.sp,
                        color = Color.White,
                        modifier = Modifier.padding(
                            horizontal = if (isWin) 26.dp else 18.dp,
                            vertical = if (isWin) 10.dp else 8.dp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isWin) {
                        "${featured.displayName} & crew are sizzling!"
                    } else {
                        "${featured.displayName} feels burnt out…"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = InkOutline.copy(alpha = 0.80f * overlayAlpha)
                )
            }
        }

        // Tap-to-continue button at bottom
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.94f * overlayAlpha),
            border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.16f)),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
                .minimumInteractiveComponentSize()
                .widthIn(min = 148.dp)
                .clickable(onClick = onFinished)
                .testTag("griddle_skip_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isWin) "Tap for Score" else "Tap for Stats",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkOutline
                )
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = null,
                    tint = SizzleGreen,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(18.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawCastIronGriddle(
    cx: Float,
    y: Float,
    w: Float,
    isWin: Boolean,
    p: Float,
    alpha: Float
) {
    val panW = minOf(w * 0.86f, 520f)
    val panH = 38f
    // Warm heat shimmer under griddle on win
    if (isWin) {
        val pulse = 0.16f + sin(p * PI.toFloat() * 6f) * 0.06f
        drawOval(
            color = Color(0xFFFF8C2B).copy(alpha = pulse * alpha),
            topLeft = Offset(cx - panW * 0.48f, y + panH * 0.35f),
            size = Size(panW * 0.96f, 34f)
        )
    }
    // Cast-iron side handles
    drawRoundRect(
        color = CastIronRim.copy(alpha = alpha),
        topLeft = Offset(cx - panW / 2f - 28f, y + 6f),
        size = Size(34f, 14f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    drawRoundRect(
        color = CastIronRim.copy(alpha = alpha),
        topLeft = Offset(cx + panW / 2f - 6f, y + 6f),
        size = Size(34f, 14f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    // Main cast-iron skillet/griddle body
    drawRoundRect(
        color = CastIronDark.copy(alpha = alpha),
        topLeft = Offset(cx - panW / 2f, y),
        size = Size(panW, panH),
        cornerRadius = CornerRadius(18f, 18f)
    )
    // Cooking surface rim sheen
    drawRoundRect(
        color = (if (isWin) Color(0xFF4C5057) else Color(0xFF3E444A)).copy(alpha = alpha),
        topLeft = Offset(cx - panW / 2f + 12f, y + 5f),
        size = Size(panW - 24f, 10f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    // Soft floor shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.12f * alpha),
        topLeft = Offset(cx - panW * 0.46f, y + panH + 8f),
        size = Size(panW * 0.92f, 16f)
    )
}

private fun DrawScope.drawSteamWisps(
    cx: Float,
    baseY: Float,
    spread: Float,
    p: Float,
    alpha: Float
) {
    val offsets = listOf(-0.85f, -0.35f, 0.35f, 0.85f)
    offsets.forEachIndexed { idx, frac ->
        val t = (p + idx * 0.25f) % 1f
        val x = cx + frac * spread
        val yStart = baseY - t * 90f
        val sway = sin(t * PI.toFloat() * 3f + idx) * 9f
        val wispPath = Path().apply {
            moveTo(x, yStart)
            quadraticTo(x + sway, yStart - 18f, x - sway * 0.5f, yStart - 34f)
        }
        drawPath(
            path = wispPath,
            color = Color.White.copy(alpha = alpha * (1f - t)),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawSmokeCloud(center: Offset, scaleFactor: Float, p: Float, alpha: Float) {
    val rx = center.x
    val ry = center.y
    val s = scaleFactor
    // Gentle falling teardrops/drizzle
    for (i in -1..1) {
        val dropOffset = ((p * 2f + (i + 1) * 0.33f) % 1f) * 24f * s
        drawLine(
            color = Color(0xFF6AAEE0).copy(alpha = 0.65f * alpha),
            start = Offset(rx + i * 16f * s, ry + 14f * s + dropOffset),
            end = Offset(rx + (i * 16f - 2f) * s, ry + 22f * s + dropOffset),
            strokeWidth = 2.6f * s,
            cap = StrokeCap.Round
        )
    }
    drawCircle(SmokeShade.copy(alpha = 0.9f * alpha), 15f * s, Offset(rx - 18f * s, ry + 2f * s))
    drawCircle(SmokeGray.copy(alpha = 0.95f * alpha), 18f * s, Offset(rx, ry - 5f * s))
    drawCircle(SmokeShade.copy(alpha = 0.9f * alpha), 14f * s, Offset(rx + 18f * s, ry + 3f * s))
    drawRoundRect(
        color = SmokeGray.copy(alpha = 0.95f * alpha),
        topLeft = Offset(rx - 28f * s, ry - 2f * s),
        size = Size(56f * s, 17f * s),
        cornerRadius = CornerRadius(8f * s, 8f * s)
    )
}

private fun DrawScope.drawCelebrationConfetti(
    w: Float,
    h: Float,
    cx: Float,
    originY: Float,
    p: Float,
    pieces: List<GriddleConfetti>,
    alpha: Float
) {
    pieces.forEach { piece ->
        val burst = 1f - (1f - p) * (1f - p) * (1f - p)
        val dist = burst * minOf(w, h) * 0.62f * piece.speed
        val px = cx + cos(piece.seedAngle) * dist + piece.drift * w * 0.30f * p
        val py = originY + sin(piece.seedAngle) * dist * 0.85f + p * p * h * 0.56f
        val cAlpha = (1f - p * 0.68f) * alpha
        if (py < h + 20f && cAlpha > 0.04f) {
            rotate(degrees = p * 360f * piece.spin, pivot = Offset(px, py)) {
                drawRect(
                    color = piece.color.copy(alpha = cAlpha),
                    topLeft = Offset(px - piece.size / 2f, py - piece.size * 0.32f),
                    size = Size(piece.size, piece.size * 0.64f)
                )
            }
        }
    }
}
