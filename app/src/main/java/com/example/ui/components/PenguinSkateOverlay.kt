package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PenguinAnimationMode {
    WIN,
    LOSS
}

private data class ConfettiPiece(
    val seedAngle: Float,
    val speed: Float,
    val color: Color,
    val size: Float,
    val spin: Float,
    val drift: Float
)

private val RinkIceTint = Color(0xFFEAF4FB)
private val RinkIceMist = Color(0xFFDDE7EF)
private val RinkRedLine = Color(0xFFC94F4F)
private val RinkBlueLine = Color(0xFF3E78B2)
private val PenguinBlack = Color(0xFF22252A)
private val PenguinBelly = Color(0xFFFDFCF8)
private val PenguinBeak = Color(0xFFEFA52B)
private val JerseyGreen = Color(0xFF538D4E)
private val JerseyGold = Color(0xFFC9B458)
private val HelmetCharcoal = Color(0xFF474A50)
private val HelmetShade = Color(0xFF303338)
private val StickWood = Color(0xFFC48F52)
private val StickTape = Color(0xFF232528)
private val SkateSteel = Color(0xFFD7DEE5)
private val InkOutline = Color(0xFF1A1A1A)
private val TearBlue = Color(0xFF59B0EC)
private val CloudGray = Color(0xFF9AA7B2)
private val CloudShade = Color(0xFF7B8996)

/**
 * Full-screen rink overlay animating the CrossCheck hockey penguin mascot:
 * - WIN: skates briskly around the screen dribbling the mini solved 5×5 puzzle, winds up
 *   and slaps it into the hockey net, flashes the red goal light with confetti, and celebrates!
 * - LOSS: skates slowly in a drooping figure-8 around the ice dragging his stick sadly beneath
 *   a tiny raincloud with falling snowflakes.
 */
@Composable
fun PenguinSkateOverlay(
    mode: PenguinAnimationMode,
    replayKey: Int,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(mode, replayKey) { Animatable(0f) }
    val durationMs = 3000

    val confetti = remember(replayKey) {
        val palette = listOf(JerseyGreen, JerseyGold, Color(0xFF5FA8E6), Color.White, RinkRedLine)
        List(44) { i ->
            val t = i / 44f
            ConfettiPiece(
                seedAngle = (-155f + (i * 29 % 130)) * (PI.toFloat() / 180f),
                speed = 0.55f + ((i * 37) % 100) / 115f,
                color = palette[i % palette.size],
                size = 7f + (i % 5) * 2.2f,
                spin = (if (i % 2 == 0) 1f else -1f) * (2.5f + (i % 4) * 1.4f),
                drift = ((i * 19 % 100) / 100f - 0.5f) * 2f * t
            )
        }
    }

    val introAlpha = remember(mode, replayKey) { Animatable(0f) }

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
    val isWin = mode == PenguinAnimationMode.WIN
    val overlayAlpha = introAlpha.value.coerceIn(0f, 1f)

    val goalPop = isWin && p >= 0.52f && p <= 0.96f
    val bannerText = when {
        isWin && p < 0.38f -> "Taking the shot…"
        isWin && p < 0.52f -> "Wind up!"
        isWin -> "GOAL!"
        else -> "Better luck next shift…"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                (if (isWin) RinkIceTint else RinkIceMist).copy(alpha = 0.88f * overlayAlpha)
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
            .semantics {
                contentDescription = if (isWin) {
                    "CrossCheck penguin skating and shooting the solved puzzle into the hockey net"
                } else {
                    "Sad CrossCheck penguin skating slowly around the ice"
                }
            }
            .testTag("penguin_skate_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRinkMarkings(w, h, isWin, overlayAlpha)

            if (isWin) {
                drawWinScene(w, h, p, confetti, overlayAlpha)
            } else {
                drawLossScene(w, h, p, overlayAlpha)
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
                    color = when {
                        goalPop -> JerseyGreen.copy(alpha = 0.96f * overlayAlpha)
                        isWin -> Color.White.copy(alpha = 0.92f * overlayAlpha)
                        else -> Color(0xFF3E4B57).copy(alpha = 0.90f * overlayAlpha)
                    },
                    border = BorderStroke(
                        width = if (goalPop) 2.dp else 1.dp,
                        color = when {
                            goalPop -> JerseyGold
                            isWin -> JerseyGreen.copy(alpha = 0.35f)
                            else -> Color.White.copy(alpha = 0.25f)
                        }
                    ),
                    shadowElevation = if (goalPop) 6.dp else 2.dp
                ) {
                    Text(
                        text = bannerText,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (goalPop) 34.sp else 20.sp,
                        color = when {
                            goalPop -> Color.White
                            isWin -> InkOutline
                            else -> Color(0xFFF1F5F8)
                        },
                        modifier = Modifier.padding(
                            horizontal = if (goalPop) 26.dp else 18.dp,
                            vertical = if (goalPop) 10.dp else 8.dp
                        )
                    )
                }
                if (goalPop) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CrossCheck solved!",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkOutline.copy(alpha = 0.85f * overlayAlpha)
                    )
                }
            }
        }

        // Skip button at bottom
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.92f * overlayAlpha),
            border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.16f)),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
                .minimumInteractiveComponentSize()
                .widthIn(min = 148.dp)
                .clickable(onClick = onFinished)
                .testTag("penguin_skip_button")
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
                    tint = JerseyGreen,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(18.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawRinkMarkings(w: Float, h: Float, isWin: Boolean, alpha: Float) {
    val lineAlpha = (if (isWin) 0.22f else 0.15f) * alpha
    val cy = h * 0.56f
    // Subtle center red line
    drawLine(
        color = RinkRedLine.copy(alpha = lineAlpha),
        start = Offset(0f, cy),
        end = Offset(w, cy),
        strokeWidth = 5f
    )
    // Two blue lines
    drawLine(
        color = RinkBlueLine.copy(alpha = lineAlpha),
        start = Offset(0f, cy - h * 0.19f),
        end = Offset(w, cy - h * 0.19f),
        strokeWidth = 4f
    )
    drawLine(
        color = RinkBlueLine.copy(alpha = lineAlpha),
        start = Offset(0f, cy + h * 0.19f),
        end = Offset(w, cy + h * 0.19f),
        strokeWidth = 4f
    )
    // Center face-off circle
    val radius = minOf(w, h) * 0.19f
    drawCircle(
        color = RinkBlueLine.copy(alpha = lineAlpha),
        radius = radius,
        center = Offset(w * 0.5f, cy),
        style = Stroke(width = 3.5f)
    )
    drawCircle(
        color = RinkRedLine.copy(alpha = lineAlpha * 1.4f),
        radius = 8f,
        center = Offset(w * 0.5f, cy)
    )
}

private fun DrawScope.drawWinScene(
    w: Float,
    h: Float,
    p: Float,
    confetti: List<ConfettiPiece>,
    alpha: Float
) {
    val netCenterX = w * 0.80f
    val netCenterY = h * 0.45f
    val netScale = (minOf(w, h) / 420f).coerceIn(0.8f, 1.55f)
    val pengScale = (minOf(w, h) / 380f).coerceIn(0.82f, 1.45f)

    // Compute penguin path & state
    val shootSpotX = w * 0.30f
    val shootSpotY = h * 0.58f

    var px: Float
    var py: Float
    var facingRight = true
    var stickAngleDeg = -18f
    var celebrate = false
    var leanDeg = 0f
    var bobY = 0f
    var stridePhase = p * 28f

    when {
        p < 0.36f -> {
            // Sweeping skating loop around the screen, carrying the puzzle
            val t = p / 0.36f
            val angle = t * (PI.toFloat() * 1.85f)
            val loopCx = w * 0.42f
            val loopCy = h * 0.56f
            val rx = w * 0.28f
            val ry = h * 0.18f
            // Blend final third cleanly into shooting lane
            val baseLx = loopCx - cos(angle) * rx
            val baseLy = loopCy + sin(angle) * ry * 0.9f
            val blend = ((t - 0.65f) / 0.35f).coerceIn(0f, 1f)
            val ease = blend * blend * (3f - 2f * blend)
            px = lerp(baseLx, shootSpotX, ease)
            py = lerp(baseLy, shootSpotY, ease)
            facingRight = if (t < 0.65f) sin(angle) >= -0.15f else true
            leanDeg = (if (facingRight) 9f else -9f) * (1f - ease * 0.4f)
            bobY = -kotlin.math.abs(sin(stridePhase)) * 7f
            stickAngleDeg = -16f + sin(stridePhase) * 6f
        }
        p < 0.50f -> {
            // Wind up and slapshot!
            val t = (p - 0.36f) / 0.14f
            px = shootSpotX
            py = shootSpotY
            facingRight = true
            if (t < 0.62f) {
                val wt = t / 0.62f
                leanDeg = lerp(4f, -13f, wt)
                stickAngleDeg = lerp(-16f, -92f, wt)
                bobY = wt * 4f
            } else {
                val ft = (t - 0.62f) / 0.38f
                leanDeg = lerp(-13f, 18f, ft)
                stickAngleDeg = lerp(-92f, 38f, ft)
                bobY = -ft * 5f
            }
        }
        p < 0.66f -> {
            // Watch the shot slam into the net!
            val t = (p - 0.50f) / 0.16f
            px = lerp(shootSpotX, w * 0.36f, t)
            py = lerp(shootSpotY, h * 0.57f, t)
            facingRight = true
            leanDeg = lerp(18f, 0f, t)
            stickAngleDeg = lerp(38f, -12f, t)
            bobY = -sin(t * PI.toFloat()) * 10f
            celebrate = t > 0.35f
        }
        else -> {
            // Victory skate & joyful stick-in-the-air celebration!
            val t = (p - 0.66f) / 0.34f
            val arc = t * PI.toFloat() * 1.4f
            px = lerp(w * 0.36f, w * 0.50f, (t * 1.5f).coerceAtMost(1f)) + sin(arc) * w * 0.16f
            py = h * 0.58f - sin(arc * 2f) * h * 0.05f
            facingRight = cos(arc) >= 0f
            leanDeg = sin(arc * 2f) * 6f
            bobY = -kotlin.math.abs(sin(t * 20f)) * 16f
            stickAngleDeg = -110f + sin(t * 18f) * 14f
            celebrate = true
        }
    }

    // Draw ice skate trails during skate-in and celebration
    if (p < 0.42f || p > 0.66f) {
        drawSkateTrail(
            w = w,
            h = h,
            p = p,
            isWin = true,
            alpha = alpha * 0.45f
        )
    }

    // Puzzle puck / mini 5x5 crossword position
    val puzzleStart = Offset(shootSpotX + 46f * pengScale, shootSpotY + 26f * pengScale)
    val puzzleTarget = Offset(netCenterX + 4f * netScale, netCenterY + 6f * netScale)
    val puzzlePos: Offset
    val puzzleRotDeg: Float
    val puzzleScaleFactor: Float

    when {
        p < 0.45f -> {
            // Stick-handling the mini puzzle right beside the stick blade
            val offsetX = if (facingRight) 44f * pengScale else -44f * pengScale
            puzzlePos = Offset(px + offsetX, py + 28f * pengScale)
            puzzleRotDeg = sin(stridePhase) * 8f
            puzzleScaleFactor = 0.92f
        }
        p < 0.56f -> {
            // SLAPSHOT! Flying straight into the net!
            val ft = ((p - 0.45f) / 0.11f).coerceIn(0f, 1f)
            val ease = 1f - (1f - ft) * (1f - ft)
            val arcLift = sin(ft * PI.toFloat()) * (-h * 0.09f)
            puzzlePos = Offset(
                lerp(puzzleStart.x, puzzleTarget.x, ease),
                lerp(puzzleStart.y, puzzleTarget.y, ease) + arcLift
            )
            puzzleRotDeg = ft * 540f
            puzzleScaleFactor = lerp(0.95f, 0.72f, ease)

            // Golden shot streak trail
            drawLine(
                color = JerseyGold.copy(alpha = 0.7f * alpha),
                start = puzzleStart,
                end = puzzlePos,
                strokeWidth = 10f * pengScale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.75f * alpha),
                start = Offset(lerp(puzzleStart.x, puzzlePos.x, 0.4f), lerp(puzzleStart.y, puzzlePos.y, 0.4f)),
                end = puzzlePos,
                strokeWidth = 5f * pengScale,
                cap = StrokeCap.Round
            )
        }
        else -> {
            // Resting inside the net mesh!
            val settle = ((p - 0.56f) / 0.08f).coerceIn(0f, 1f)
            val bounce = sin(settle * PI.toFloat()) * 14f * (1f - settle)
            puzzlePos = Offset(puzzleTarget.x + 8f * netScale, puzzleTarget.y + 10f * netScale - bounce)
            puzzleRotDeg = 12f
            puzzleScaleFactor = 0.68f
        }
    }

    // Net impact wobble + flashing red goal light
    val impactWindow = ((p - 0.54f) / 0.18f).coerceIn(0f, 1f)
    val netShake = if (p in 0.54f..0.72f) sin(impactWindow * 26f) * (1f - impactWindow) * 14f else 0f
    val goalLightOn = p >= 0.54f && ((p * 18f).toInt() % 2 == 0)

    // Draw net behind puzzle when puzzle is inside
    drawHockeyNet(
        center = Offset(netCenterX, netCenterY),
        scaleFactor = netScale,
        bulge = if (p >= 0.54f) (1f - impactWindow * 0.5f) * 16f else 0f,
        shakeX = netShake,
        goalLightOn = goalLightOn,
        alpha = alpha
    )

    // Ice spray burst on slapshot
    if (p in 0.44f..0.58f) {
        val st = (p - 0.44f) / 0.14f
        for (i in 0 until 8) {
            val a = (-30f - i * 16f) * (PI.toFloat() / 180f)
            val dist = (20f + st * 68f) * pengScale
            drawCircle(
                color = Color.White.copy(alpha = (1f - st) * 0.9f * alpha),
                radius = (4.5f - st * 2f) * pengScale,
                center = Offset(
                    shootSpotX + 34f * pengScale + cos(a) * dist,
                    shootSpotY + 30f * pengScale + sin(a) * dist
                )
            )
        }
    }

    // Draw mini 5×5 solved crossword puzzle puck
    drawMiniCrosswordPuzzle(
        center = puzzlePos,
        sizePx = 42f * pengScale * puzzleScaleFactor,
        rotationDeg = puzzleRotDeg,
        alpha = alpha
    )

    // Draw our articulated CrossCheck hockey penguin!
    drawHockeyPenguin(
        center = Offset(px, py + bobY),
        scaleFactor = pengScale,
        facingRight = facingRight,
        leanDeg = leanDeg,
        stridePhase = stridePhase,
        stickAngleDeg = stickAngleDeg,
        celebrate = celebrate,
        sad = false,
        alpha = alpha
    )

    // Victory confetti burst from the goal!
    if (p >= 0.54f) {
        val ct = ((p - 0.54f) / 0.46f).coerceIn(0f, 1f)
        confetti.forEach { piece ->
            val burst = 1f - (1f - ct) * (1f - ct) * (1f - ct)
            val dist = burst * minOf(w, h) * 0.65f * piece.speed
            val cx = lerp(netCenterX, w * 0.5f, ct * 0.35f) + cos(piece.seedAngle) * dist + piece.drift * w * 0.35f * ct
            val cy = netCenterY + sin(piece.seedAngle) * dist * 0.7f + ct * ct * h * 0.55f
            val cAlpha = (1f - ct * 0.65f) * alpha
            if (cy < h + 20f && cAlpha > 0.04f) {
                rotate(degrees = ct * 360f * piece.spin, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = piece.color.copy(alpha = cAlpha),
                        topLeft = Offset(cx - piece.size / 2f, cy - piece.size * 0.3f),
                        size = Size(piece.size, piece.size * 0.6f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawLossScene(
    w: Float,
    h: Float,
    p: Float,
    alpha: Float
) {
    val pengScale = (minOf(w, h) / 380f).coerceIn(0.84f, 1.42f)

    // Gentle figure-8 skating loop around the screen
    val theta = p * PI.toFloat() * 2.0f + PI.toFloat() * 0.15f
    val cx = w * 0.5f
    val cy = h * 0.57f
    val rx = w * 0.28f
    val ry = h * 0.13f
    val px = cx + sin(theta) * rx
    val py = cy + sin(theta * 2f) * ry
    val dx = cos(theta)
    val facingRight = dx >= 0f
    val sway = sin(p * 12f) * 3.5f
    val bobY = sin(p * 10f) * 4f

    // Falling gentle snowflakes across the rink
    for (i in 0 until 26) {
        val sx = ((i * 73) % 100) / 100f * w + sin(p * 5f + i) * 14f
        val sy = (((i * 41) / 100f + p * (0.45f + (i % 4) * 0.08f)) % 1f) * h
        drawCircle(
            color = Color.White.copy(alpha = 0.7f * alpha),
            radius = 2.5f + (i % 3) * 1.3f,
            center = Offset(sx, sy)
        )
    }

    drawSkateTrail(w = w, h = h, p = p, isWin = false, alpha = alpha * 0.38f)

    // Subtle tiny raincloud hovering over the sad penguin
    val cloudPos = Offset(px, py - 84f * pengScale + sin(p * 8f) * 3f)
    drawRainCloud(center = cloudPos, scaleFactor = pengScale, p = p, alpha = alpha)

    // Sad penguin dragging stick behind him
    drawHockeyPenguin(
        center = Offset(px, py + bobY),
        scaleFactor = pengScale,
        facingRight = facingRight,
        leanDeg = (if (facingRight) 6f else -6f) + sway,
        stridePhase = p * 9f,
        stickAngleDeg = 42f,
        celebrate = false,
        sad = true,
        alpha = alpha
    )
}

private fun DrawScope.drawSkateTrail(w: Float, h: Float, p: Float, isWin: Boolean, alpha: Float) {
    val path = Path()
    val trailColor = (if (isWin) Color.White else Color(0xFFB5C7D6)).copy(alpha = alpha)
    val samples = 24
    for (i in 0..samples) {
        val frac = i / samples.toFloat()
        val sp = (p - (1f - frac) * 0.14f).coerceAtLeast(0f)
        val x: Float
        val y: Float
        if (isWin) {
            val t = (sp / 0.36f).coerceIn(0f, 1f)
            val angle = t * (PI.toFloat() * 1.85f)
            x = w * 0.42f - cos(angle) * w * 0.28f
            y = h * 0.56f + sin(angle) * h * 0.16f + 36f
        } else {
            val theta = sp * PI.toFloat() * 2.0f + PI.toFloat() * 0.15f
            x = w * 0.5f + sin(theta) * w * 0.28f
            y = h * 0.57f + sin(theta * 2f) * h * 0.13f + 38f
        }
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path = path, color = trailColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawRainCloud(center: Offset, scaleFactor: Float, p: Float, alpha: Float) {
    translate(center.x, center.y) {
        scale(scaleFactor, scaleFactor, pivot = Offset.Zero) {
            // Soft raindrops
            for (i in -1..1) {
                val dropOffset = ((p * 9f + (i + 1) * 0.35f) % 1f) * 20f
                drawLine(
                    color = TearBlue.copy(alpha = 0.65f * alpha),
                    start = Offset(i * 10f, 10f + dropOffset),
                    end = Offset(i * 10f - 2f, 17f + dropOffset),
                    strokeWidth = 2.2f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(CloudShade.copy(alpha = 0.9f * alpha), 11f, Offset(-12f, 1f))
            drawCircle(CloudGray.copy(alpha = 0.95f * alpha), 13f, Offset(0f, -4f))
            drawCircle(CloudShade.copy(alpha = 0.9f * alpha), 10f, Offset(13f, 2f))
            drawRoundRect(
                color = CloudGray.copy(alpha = 0.95f * alpha),
                topLeft = Offset(-20f, -2f),
                size = Size(40f, 13f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
    }
}

private fun DrawScope.drawHockeyNet(
    center: Offset,
    scaleFactor: Float,
    bulge: Float,
    shakeX: Float,
    goalLightOn: Boolean,
    alpha: Float
) {
    translate(center.x + shakeX, center.y) {
        scale(scaleFactor, scaleFactor, pivot = Offset.Zero) {
            // Ice shadow under net
            drawOval(
                color = Color(0xFFB5CDD9).copy(alpha = 0.55f * alpha),
                topLeft = Offset(-36f, 44f),
                size = Size(88f, 20f)
            )

            // Back mesh with dynamic bulge
            val meshPath = Path().apply {
                moveTo(-26f, -38f)
                lineTo(24f + bulge * 0.3f, -30f)
                quadraticTo(42f + bulge, 10f, 26f + bulge * 0.4f, 48f)
                lineTo(-26f, 48f)
                close()
            }
            drawPath(meshPath, color = Color.White.copy(alpha = 0.65f * alpha))

            // Crosshatch netting
            val netLineColor = Color(0xFF8A949E).copy(alpha = 0.55f * alpha)
            for (i in 0..4) {
                val y = -30f + i * 18f
                drawLine(netLineColor, Offset(-24f, y), Offset(28f + bulge * 0.5f, y + 3f), 1.6f)
            }
            for (i in 0..3) {
                val x = -14f + i * 13f
                drawLine(netLineColor, Offset(x, -34f + i * 2f), Offset(x + bulge * 0.25f, 48f), 1.6f)
            }

            // Red goal frame pipes
            drawPath(
                path = Path().apply {
                    moveTo(26f, 48f)
                    lineTo(-26f, 48f)
                    lineTo(-26f, -38f)
                    lineTo(24f, -30f)
                },
                color = RinkRedLine.copy(alpha = alpha),
                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Front goal post
            drawLine(
                color = Color(0xFFD93F3F).copy(alpha = alpha),
                start = Offset(-26f, -40f),
                end = Offset(-26f, 50f),
                strokeWidth = 7.5f,
                cap = StrokeCap.Round
            )

            // Red goal lamp on top of the net!
            if (goalLightOn) {
                drawCircle(
                    color = Color(0xFFFF4242).copy(alpha = 0.35f * alpha),
                    radius = 24f,
                    center = Offset(-2f, -48f)
                )
            }
            drawRoundRect(
                color = InkOutline.copy(alpha = alpha),
                topLeft = Offset(-10f, -42f),
                size = Size(16f, 7f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawCircle(
                color = (if (goalLightOn) Color(0xFFFF3B3B) else Color(0xFF9C3030)).copy(alpha = alpha),
                radius = 7f,
                center = Offset(-2f, -48f)
            )
        }
    }
}

private fun DrawScope.drawMiniCrosswordPuzzle(
    center: Offset,
    sizePx: Float,
    rotationDeg: Float,
    alpha: Float
) {
    translate(center.x, center.y) {
        rotate(rotationDeg, pivot = Offset.Zero) {
            val half = sizePx / 2f
            drawRoundRect(
                color = InkOutline.copy(alpha = alpha),
                topLeft = Offset(-half - 2f, -half - 2f),
                size = Size(sizePx + 4f, sizePx + 4f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            val cell = sizePx / 5f
            val blacks = setOf(
                0 to 0, 0 to 1, 1 to 0, 3 to 4, 4 to 3, 4 to 4
            )
            for (r in 0..4) {
                for (c in 0..4) {
                    val fill = when {
                        (r to c) in blacks -> InkOutline
                        (r + c) % 3 == 0 -> JerseyGold
                        else -> JerseyGreen
                    }
                    drawRect(
                        color = fill.copy(alpha = alpha),
                        topLeft = Offset(-half + c * cell + 0.8f, -half + r * cell + 0.8f),
                        size = Size(cell - 1.6f, cell - 1.6f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawHockeyPenguin(
    center: Offset,
    scaleFactor: Float,
    facingRight: Boolean,
    leanDeg: Float,
    stridePhase: Float,
    stickAngleDeg: Float,
    celebrate: Boolean,
    sad: Boolean,
    alpha: Float
) {
    translate(center.x, center.y) {
        val sx = if (facingRight) scaleFactor else -scaleFactor
        scale(sx, scaleFactor, pivot = Offset.Zero) {
            // Soft oval shadow on ice
            drawOval(
                color = Color(0xFFB3C7D6).copy(alpha = 0.55f * alpha),
                topLeft = Offset(-30f, 34f),
                size = Size(60f, 13f)
            )

            rotate(leanDeg, pivot = Offset(0f, 12f)) {
                val leftFootSwing = sin(stridePhase) * (if (sad) 4f else 9f)
                val rightFootSwing = -leftFootSwing

                // Back skate
                drawSkate(Offset(-11f + leftFootSwing, 33f), alpha)
                // Front skate
                drawSkate(Offset(11f + rightFootSwing, 33f), alpha)

                // Hockey stick behind/in front depending on pose
                if (sad) {
                    drawHockeyStick(pivot = Offset(-6f, 14f), angleDeg = 148f, alpha = alpha)
                }

                // Back flipper
                rotate(if (celebrate) -132f else if (sad) 28f else -25f, pivot = Offset(-18f, -2f)) {
                    drawOval(
                        color = JerseyGreen.copy(alpha = alpha),
                        topLeft = Offset(-28f, -6f),
                        size = Size(16f, 28f)
                    )
                    drawOval(
                        color = InkOutline.copy(alpha = alpha),
                        topLeft = Offset(-28f, -6f),
                        size = Size(16f, 28f),
                        style = Stroke(2.2f)
                    )
                    // Glove
                    drawCircle(JerseyGold.copy(alpha = alpha), 7f, Offset(-20f, 21f))
                    drawCircle(InkOutline.copy(alpha = alpha), 7f, Offset(-20f, 21f), style = Stroke(2f))
                }

                // Plump penguin body / green-and-gold CrossCheck sweater
                drawOval(
                    color = PenguinBlack.copy(alpha = alpha),
                    topLeft = Offset(-24f, -18f),
                    size = Size(48f, 52f)
                )
                // Green jersey torso
                drawRoundRect(
                    color = JerseyGreen.copy(alpha = alpha),
                    topLeft = Offset(-25f, -15f),
                    size = Size(50f, 40f),
                    cornerRadius = CornerRadius(20f, 20f)
                )
                // Gold shoulder stripes
                drawRoundRect(
                    color = JerseyGold.copy(alpha = alpha),
                    topLeft = Offset(-22f, -13f),
                    size = Size(44f, 8f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // Checkered hem stripe
                for (i in 0 until 8) {
                    val col = if (i % 2 == 0) PenguinBelly else InkOutline
                    drawRect(
                        color = col.copy(alpha = alpha),
                        topLeft = Offset(-20f + i * 5f, 16f),
                        size = Size(5f, 5f)
                    )
                }
                // Mini white shield crest ("CC")
                drawPath(
                    path = Path().apply {
                        moveTo(-8f, -4f)
                        lineTo(8f, -4f)
                        lineTo(8f, 6f)
                        lineTo(0f, 12f)
                        lineTo(-8f, 6f)
                        close()
                    },
                    color = PenguinBelly.copy(alpha = alpha)
                )
                drawPath(
                    path = Path().apply {
                        moveTo(-8f, -4f)
                        lineTo(8f, -4f)
                        lineTo(8f, 6f)
                        lineTo(0f, 12f)
                        lineTo(-8f, 6f)
                        close()
                    },
                    color = JerseyGreen.copy(alpha = alpha),
                    style = Stroke(2f)
                )
                // Jersey outline
                drawRoundRect(
                    color = InkOutline.copy(alpha = alpha),
                    topLeft = Offset(-25f, -15f),
                    size = Size(50f, 40f),
                    cornerRadius = CornerRadius(20f, 20f),
                    style = Stroke(2.6f)
                )

                // Head
                val headTilt = if (sad) 16f else if (celebrate) -8f else 0f
                rotate(headTilt, pivot = Offset(0f, -18f)) {
                    drawCircle(PenguinBlack.copy(alpha = alpha), 22f, Offset(0f, -31f))
                    // White penguin face
                    drawOval(
                        color = PenguinBelly.copy(alpha = alpha),
                        topLeft = Offset(-15f, -43f),
                        size = Size(30f, 27f)
                    )
                    // Vintage charcoal hockey helmet
                    drawArc(
                        color = HelmetCharcoal.copy(alpha = alpha),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(-24f, -55f),
                        size = Size(48f, 34f)
                    )
                    drawRoundRect(
                        color = HelmetShade.copy(alpha = alpha),
                        topLeft = Offset(-24f, -41f),
                        size = Size(48f, 7f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    // Helmet vents
                    drawRect(InkOutline.copy(alpha = alpha), Offset(-12f, -40f), Size(7f, 3f))
                    drawRect(InkOutline.copy(alpha = alpha), Offset(5f, -40f), Size(7f, 3f))
                    drawArc(
                        color = InkOutline.copy(alpha = alpha),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(-24f, -55f),
                        size = Size(48f, 34f),
                        style = Stroke(2.6f)
                    )

                    // Expressive eyes
                    if (celebrate) {
                        // Happy arched celebrating eyes
                        drawArc(InkOutline.copy(alpha = alpha), 195f, 150f, false, Offset(-11f, -33f), Size(8f, 7f), style = Stroke(2.4f, cap = StrokeCap.Round))
                        drawArc(InkOutline.copy(alpha = alpha), 195f, 150f, false, Offset(4f, -33f), Size(8f, 7f), style = Stroke(2.4f, cap = StrokeCap.Round))
                    } else if (sad) {
                        // Droopy sad eyes + brows + teardrop
                        drawCircle(InkOutline.copy(alpha = alpha), 2.8f, Offset(-6f, -29f))
                        drawCircle(InkOutline.copy(alpha = alpha), 2.8f, Offset(8f, -29f))
                        drawLine(InkOutline.copy(alpha = alpha), Offset(-10f, -33f), Offset(-3f, -36f), 2.2f, cap = StrokeCap.Round)
                        drawLine(InkOutline.copy(alpha = alpha), Offset(12f, -33f), Offset(5f, -36f), 2.2f, cap = StrokeCap.Round)
                        // Glistening teardrop
                        drawCircle(TearBlue.copy(alpha = alpha), 2.6f, Offset(11f, -23f))
                    } else {
                        // Confident bright eyes
                        drawCircle(InkOutline.copy(alpha = alpha), 3.1f, Offset(-6f, -30f))
                        drawCircle(InkOutline.copy(alpha = alpha), 3.1f, Offset(8f, -30f))
                        drawCircle(Color.White.copy(alpha = alpha), 1.1f, Offset(-5f, -31.2f))
                        drawCircle(Color.White.copy(alpha = alpha), 1.1f, Offset(9f, -31.2f))
                    }

                    // Beak
                    val beakPath = if (sad) {
                        Path().apply {
                            moveTo(-5f, -22f)
                            quadraticTo(2f, -27f, 9f, -21f)
                            quadraticTo(2f, -23f, -5f, -22f)
                            close()
                        }
                    } else {
                        Path().apply {
                            moveTo(-5f, -25f)
                            quadraticTo(3f, -29f, 11f, -24f)
                            quadraticTo(3f, -18f, -5f, -25f)
                            close()
                        }
                    }
                    drawPath(beakPath, color = PenguinBeak.copy(alpha = alpha))
                    drawPath(beakPath, color = InkOutline.copy(alpha = alpha), style = Stroke(2f, join = StrokeJoin.Round))
                }

                // Front flipper + hockey stick
                if (!sad) {
                    drawHockeyStick(pivot = Offset(14f, 8f), angleDeg = stickAngleDeg, alpha = alpha)
                }
                rotate(if (celebrate) -128f else if (sad) 35f else 18f, pivot = Offset(16f, -2f)) {
                    drawOval(
                        color = JerseyGreen.copy(alpha = alpha),
                        topLeft = Offset(10f, -6f),
                        size = Size(16f, 28f)
                    )
                    drawOval(
                        color = InkOutline.copy(alpha = alpha),
                        topLeft = Offset(10f, -6f),
                        size = Size(16f, 28f),
                        style = Stroke(2.2f)
                    )
                    drawCircle(JerseyGold.copy(alpha = alpha), 7f, Offset(18f, 21f))
                    drawCircle(InkOutline.copy(alpha = alpha), 7f, Offset(18f, 21f), style = Stroke(2f))
                }
            }
        }
    }
}

private fun DrawScope.drawSkate(pos: Offset, alpha: Float) {
    // Boot
    drawRoundRect(
        color = InkOutline.copy(alpha = alpha),
        topLeft = Offset(pos.x - 9f, pos.y - 6f),
        size = Size(18f, 11f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Blade
    drawLine(
        color = SkateSteel.copy(alpha = alpha),
        start = Offset(pos.x - 10f, pos.y + 8f),
        end = Offset(pos.x + 12f, pos.y + 8f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawHockeyStick(pivot: Offset, angleDeg: Float, alpha: Float) {
    rotate(angleDeg, pivot = pivot) {
        // Shaft
        drawLine(
            color = InkOutline.copy(alpha = alpha),
            start = Offset(pivot.x - 12f, pivot.y - 2f),
            end = Offset(pivot.x + 42f, pivot.y + 26f),
            strokeWidth = 8.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = StickWood.copy(alpha = alpha),
            start = Offset(pivot.x - 12f, pivot.y - 2f),
            end = Offset(pivot.x + 42f, pivot.y + 26f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        // Curved taped blade
        drawLine(
            color = StickTape.copy(alpha = alpha),
            start = Offset(pivot.x + 42f, pivot.y + 26f),
            end = Offset(pivot.x + 56f, pivot.y + 18f),
            strokeWidth = 7f,
            cap = StrokeCap.Round
        )
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
