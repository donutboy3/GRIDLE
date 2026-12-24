package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class GriddleMascot(
    val displayName: String,
    val foodLabel: String,
    val accentColor: Color,
    val badgeBg: Color
) {
    PANCAKE(
        displayName = "Stacky",
        foodLabel = "Buttermilk Pancake",
        accentColor = Color(0xFFD18A27),
        badgeBg = Color(0xFFFFF6E6)
    ),
    BACON(
        displayName = "Sizzle",
        foodLabel = "Crispy Bacon",
        accentColor = Color(0xFFC44D42),
        badgeBg = Color(0xFFFFEFEA)
    ),
    EGG(
        displayName = "Sunny",
        foodLabel = "Sunny-Side Egg",
        accentColor = Color(0xFFE5A11A),
        badgeBg = Color(0xFFFFFBE8)
    ),
    GRILLED_CHEESE(
        displayName = "Melty",
        foodLabel = "Grilled Cheese",
        accentColor = Color(0xFFC98A24),
        badgeBg = Color(0xFFFFF5DF)
    ),
    BURGER(
        displayName = "Flippy",
        foodLabel = "Smash Burger",
        accentColor = Color(0xFF538D4E),
        badgeBg = Color(0xFFF1F7EE)
    ),
    HASHBROWN(
        displayName = "Crisp",
        foodLabel = "Hash Brown",
        accentColor = Color(0xFFB97B2A),
        badgeBg = Color(0xFFFFF3E0)
    )
}

enum class GriddleMascotMood {
    HAPPY,
    NEUTRAL,
    SAD
}

object GriddleMascotLineup {
    val all: List<GriddleMascot> = GriddleMascot.entries

    fun forPuzzle(puzzleId: Int): GriddleMascot {
        val n = all.size
        return all[((puzzleId % n) + n) % n]
    }

    fun rotated(index: Int): GriddleMascot {
        val n = all.size
        return all[((index % n) + n) % n]
    }
}

private val InkLine = Color(0xFF231F1C)
private val BlushPink = Color(0xFFF28B82)
private val TearAqua = Color(0xFF55B0ED)
private val PancakeTop = Color(0xFFE8A84D)
private val PancakeSide = Color(0xFFC77F2C)
private val SyrupAmber = Color(0xFF7E3C12)
private val ButterGold = Color(0xFFFFE57F)
private val BaconMeat = Color(0xFFC94B41)
private val BaconFat = Color(0xFFF9DDD2)
private val EggWhite = Color(0xFFFFFEF7)
private val EggYolk = Color(0xFFF8BC24)
private val BreadGolden = Color(0xFFE2A854)
private val BreadCrust = Color(0xFF9F5B21)
private val CheeseMelt = Color(0xFFFFCB3B)
private val BurgerBun = Color(0xFFD99543)
private val BurgerPatty = Color(0xFF6B3E26)
private val LettuceGreen = Color(0xFF5AA052)
private val HashGold = Color(0xFFDFA044)
private val HashCrisp = Color(0xFFAE6E22)

@Composable
fun GriddleMascotBadge(
    mascot: GriddleMascot,
    mood: GriddleMascotMood = GriddleMascotMood.NEUTRAL,
    size: Dp = 76.dp,
    borderColor: Color = mascot.accentColor,
    borderWidth: Dp = 2.5.dp,
    shadowElevation: Dp = 3.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = mascot.badgeBg,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = shadowElevation,
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = "${mascot.displayName} the ${mascot.foodLabel.lowercase()} Gridle mascot"
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.08f)
        ) {
            val scaleFactor = minOf(this.size.width, this.size.height) / 108f
            drawGriddleFoodMascot(
                mascot = mascot,
                center = Offset(this.size.width / 2f, this.size.height * 0.56f),
                scaleFactor = scaleFactor,
                mood = mood,
                phase = 0f,
                alpha = 1f
            )
        }
    }
}

@Composable
fun RotatingGriddleLineupBadge(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    borderWidth: Dp = 3.dp,
    borderColor: Color = Color.White,
    shadowElevation: Dp = 4.dp,
    intervalMs: Long = 2400L,
    startIndex: Int = 0
) {
    var index by remember(startIndex) { mutableIntStateOf(startIndex) }
    LaunchedEffect(startIndex, intervalMs) {
        while (true) {
            delay(intervalMs)
            index = (index + 1) % GriddleMascotLineup.all.size
        }
    }
    Crossfade(
        targetState = GriddleMascotLineup.rotated(index),
        animationSpec = tween(durationMillis = 360),
        label = "griddleMascotRotation",
        modifier = modifier
    ) { active ->
        GriddleMascotBadge(
            mascot = active,
            mood = GriddleMascotMood.HAPPY,
            size = size,
            borderColor = borderColor,
            borderWidth = borderWidth,
            shadowElevation = shadowElevation
        )
    }
}

/**
 * Draws an articulated anthropomorphic griddle food mascot centered at [center].
 * Nominal bounding box is roughly ~92×96 units when [scaleFactor] == 1f.
 */
fun DrawScope.drawGriddleFoodMascot(
    mascot: GriddleMascot,
    center: Offset,
    scaleFactor: Float,
    mood: GriddleMascotMood,
    phase: Float,
    alpha: Float = 1f
) {
    val happy = mood == GriddleMascotMood.HAPPY
    val sad = mood == GriddleMascotMood.SAD

    val hopY = when {
        happy -> -abs(sin(phase)) * 8f
        sad -> sin(phase * 0.6f) * 1.5f + 4f
        else -> 0f
    }
    val tiltDeg = when {
        happy -> sin(phase * 0.8f) * 7f
        sad -> sin(phase * 0.45f) * 4f + 5f
        else -> 0f
    }

    translate(center.x, center.y + hopY * scaleFactor) {
        scale(scaleFactor, scaleFactor, pivot = Offset.Zero) {
            rotate(tiltDeg, pivot = Offset(0f, 12f)) {
                drawLimbs(happy = happy, sad = sad, phase = phase, alpha = alpha)
                when (mascot) {
                    GriddleMascot.PANCAKE -> drawPancakeBody(alpha)
                    GriddleMascot.BACON -> drawBaconBody(alpha)
                    GriddleMascot.EGG -> drawEggBody(alpha)
                    GriddleMascot.GRILLED_CHEESE -> drawGrilledCheeseBody(alpha)
                    GriddleMascot.BURGER -> drawBurgerBody(alpha)
                    GriddleMascot.HASHBROWN -> drawHashBrownBody(alpha)
                }
                val faceY = when (mascot) {
                    GriddleMascot.PANCAKE -> 0f
                    GriddleMascot.BACON -> -2f
                    GriddleMascot.EGG -> 3f
                    GriddleMascot.GRILLED_CHEESE -> 2f
                    GriddleMascot.BURGER -> -8f
                    GriddleMascot.HASHBROWN -> -2f
                }
                drawMascotFace(yOffset = faceY, mood = mood, phase = phase, alpha = alpha)
            }
        }
    }
}

private fun DrawScope.drawLimbs(happy: Boolean, sad: Boolean, phase: Float, alpha: Float) {
    val legSwing = when {
        happy -> sin(phase * 1.4f) * 7f
        sad -> 0f
        else -> 0f
    }
    val armAngle = when {
        happy -> -52f + sin(phase * 1.6f) * 18f
        sad -> 54f + sin(phase * 0.5f) * 4f
        else -> -12f
    }
    val stroke = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val ink = InkLine.copy(alpha = alpha)

    // Little feet/legs
    val footDrop = if (sad) 29f else 33f
    drawLine(ink, Offset(-11f, 18f), Offset(-13f - legSwing * 0.4f, footDrop), 4.2f, cap = StrokeCap.Round)
    drawLine(ink, Offset(11f, 18f), Offset(13f + legSwing * 0.4f, footDrop), 4.2f, cap = StrokeCap.Round)
    drawOval(ink, Offset(-19f - legSwing * 0.4f, footDrop - 3f), Size(10f, 6f))
    drawOval(ink, Offset(9f + legSwing * 0.4f, footDrop - 3f), Size(10f, 6f))

    // Left arm
    rotate(armAngle, pivot = Offset(-24f, 0f)) {
        drawPath(
            Path().apply {
                moveTo(-24f, 0f)
                quadraticTo(-35f, -4f, -38f, -13f)
            },
            color = ink,
            style = stroke
        )
        drawCircle(ink, 3.6f, Offset(-38f, -13f))
    }
    // Right arm
    rotate(-armAngle, pivot = Offset(24f, 0f)) {
        drawPath(
            Path().apply {
                moveTo(24f, 0f)
                quadraticTo(35f, -4f, 38f, -13f)
            },
            color = ink,
            style = stroke
        )
        drawCircle(ink, 3.6f, Offset(38f, -13f))
    }
}

private fun DrawScope.drawPancakeBody(alpha: Float) {
    val ink = InkLine.copy(alpha = alpha)
    // Bottom pancake layer
    drawOval(PancakeSide.copy(alpha = alpha), Offset(-29f, 5f), Size(58f, 20f))
    drawOval(ink, Offset(-29f, 5f), Size(58f, 20f), style = Stroke(2.6f))
    // Middle pancake layer
    drawOval(PancakeSide.copy(alpha = alpha), Offset(-28f, -5f), Size(56f, 22f))
    drawOval(PancakeTop.copy(alpha = alpha), Offset(-28f, -9f), Size(56f, 21f))
    drawOval(ink, Offset(-28f, -5f), Size(56f, 22f), style = Stroke(2.4f))
    // Top pancake
    drawOval(PancakeSide.copy(alpha = alpha), Offset(-27f, -16f), Size(54f, 26f))
    drawOval(PancakeTop.copy(alpha = alpha), Offset(-27f, -20f), Size(54f, 25f))
    // Glossy maple syrup drizzle
    val syrup = Path().apply {
        moveTo(-21f, -12f)
        quadraticTo(-18f, 0f, -14f, -4f)
        quadraticTo(-10f, -8f, -6f, -6f)
        quadraticTo(-2f, 5f, 2f, -6f)
        quadraticTo(8f, -10f, 12f, -1f)
        quadraticTo(17f, 2f, 20f, -12f)
        quadraticTo(0f, -23f, -21f, -12f)
        close()
    }
    drawPath(syrup, SyrupAmber.copy(alpha = alpha))
    drawOval(ink, Offset(-27f, -20f), Size(54f, 25f), style = Stroke(2.6f))
    // Melting butter pat hat
    rotate(-8f, pivot = Offset(0f, -22f)) {
        drawRoundRect(
            ButterGold.copy(alpha = alpha),
            Offset(-9f, -28f),
            Size(18f, 11f),
            CornerRadius(3f, 3f)
        )
        drawRoundRect(
            ink,
            Offset(-9f, -28f),
            Size(18f, 11f),
            CornerRadius(3f, 3f),
            style = Stroke(2.2f)
        )
    }
}

private fun DrawScope.drawBaconBody(alpha: Float) {
    val ink = InkLine.copy(alpha = alpha)
    val strip = Path().apply {
        moveTo(-18f, -31f)
        cubicTo(-26f, -18f, -12f, -6f, -20f, 8f)
        cubicTo(-26f, 18f, -19f, 26f, -12f, 27f)
        lineTo(16f, 27f)
        cubicTo(10f, 16f, 26f, 6f, 18f, -8f)
        cubicTo(12f, -19f, 24f, -24f, 14f, -31f)
        close()
    }
    drawPath(strip, BaconMeat.copy(alpha = alpha))
    // Creamy marbled fat ribbons
    val fat1 = Path().apply {
        moveTo(-8f, -28f)
        cubicTo(-14f, -16f, -2f, -4f, -9f, 10f)
        cubicTo(-12f, 17f, -9f, 22f, -7f, 24f)
    }
    val fat2 = Path().apply {
        moveTo(6f, -28f)
        cubicTo(0f, -16f, 12f, -4f, 5f, 10f)
        cubicTo(2f, 17f, 5f, 22f, 7f, 24f)
    }
    drawPath(fat1, BaconFat.copy(alpha = 0.85f * alpha), style = Stroke(5.5f, cap = StrokeCap.Round))
    drawPath(fat2, BaconFat.copy(alpha = 0.72f * alpha), style = Stroke(4.5f, cap = StrokeCap.Round))
    drawPath(strip, ink, style = Stroke(2.8f, join = StrokeJoin.Round))
}

private fun DrawScope.drawEggBody(alpha: Float) {
    val ink = InkLine.copy(alpha = alpha)
    val white = Path().apply {
        moveTo(-26f, -10f)
        cubicTo(-33f, -24f, -12f, -33f, 2f, -29f)
        cubicTo(18f, -33f, 34f, -20f, 28f, -4f)
        cubicTo(34f, 12f, 20f, 29f, 2f, 26f)
        cubicTo(-18f, 30f, -35f, 16f, -29f, 2f)
        close()
    }
    drawPath(white, EggWhite.copy(alpha = alpha))
    drawPath(white, ink, style = Stroke(2.6f, join = StrokeJoin.Round))
    // Golden yolk
    drawCircle(EggYolk.copy(alpha = alpha), 17.5f, Offset(0f, 1f))
    drawCircle(Color(0xFFFFDE73).copy(alpha = 0.8f * alpha), 5f, Offset(-6f, -6f))
    drawCircle(ink, 17.5f, Offset(0f, 1f), style = Stroke(2.3f))
}

private fun DrawScope.drawGrilledCheeseBody(alpha: Float) {
    val ink = InkLine.copy(alpha = alpha)
    // Back crust layer
    val back = Path().apply {
        moveTo(-28f, 21f)
        lineTo(29f, 21f)
        lineTo(2f, -28f)
        close()
    }
    drawPath(back, BreadCrust.copy(alpha = alpha))
    drawPath(back, ink, style = Stroke(3.2f, join = StrokeJoin.Round))

    // Gooey melted cheddar dripping along bottom & sides
    val cheese = Path().apply {
        moveTo(-29f, 20f)
        lineTo(29f, 20f)
        lineTo(26f, 14f)
        quadraticTo(14f, 28f, 6f, 17f)
        quadraticTo(-2f, 30f, -10f, 18f)
        quadraticTo(-18f, 28f, -25f, 14f)
        close()
    }
    drawPath(cheese, CheeseMelt.copy(alpha = alpha))
    drawPath(cheese, ink, style = Stroke(2.2f, join = StrokeJoin.Round))

    // Front toasted golden bread triangle
    val front = Path().apply {
        moveTo(-25f, 17f)
        lineTo(26f, 17f)
        lineTo(0f, -26f)
        close()
    }
    drawPath(front, BreadGolden.copy(alpha = alpha))
    drawPath(front, ink, style = Stroke(2.7f, join = StrokeJoin.Round))
    // Grill marks
    drawLine(BreadCrust.copy(alpha = 0.45f * alpha), Offset(-9f, -7f), Offset(9f, -7f), 2.8f, cap = StrokeCap.Round)
    drawLine(BreadCrust.copy(alpha = 0.45f * alpha), Offset(-14f, -15f), Offset(10f, -15f), 2.2f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBurgerBody(alpha: Float) {
    val ink = InkLine.copy(alpha = alpha)
    // Bottom bun
    drawRoundRect(BurgerBun.copy(alpha = alpha), Offset(-26f, 12f), Size(52f, 12f), CornerRadius(6f, 6f))
    drawRoundRect(ink, Offset(-26f, 12f), Size(52f, 12f), CornerRadius(6f, 6f), style = Stroke(2.4f))
    // Smash patty
    drawRoundRect(BurgerPatty.copy(alpha = alpha), Offset(-28f, 5f), Size(56f, 10f), CornerRadius(5f, 5f))
    drawRoundRect(ink, Offset(-28f, 5f), Size(56f, 10f), CornerRadius(5f, 5f), style = Stroke(2.4f))
    // Melted cheese triangle
    val cheese = Path().apply {
        moveTo(-24f, 4f)
        lineTo(24f, 4f)
        lineTo(14f, 13f)
        lineTo(-2f, 6f)
        lineTo(-14f, 12f)
        close()
    }
    drawPath(cheese, CheeseMelt.copy(alpha = alpha))
    drawPath(cheese, ink, style = Stroke(2f, join = StrokeJoin.Round))
    // Wavy lettuce ruffle
    val lettuce = Path().apply {
        moveTo(-27f, 3f)
        quadraticTo(-20f, -3f, -12f, 3f)
        quadraticTo(-5f, -3f, 2f, 3f)
        quadraticTo(10f, -3f, 18f, 3f)
        quadraticTo(24f, -2f, 27f, 3f)
        lineTo(27f, 6f)
        lineTo(-27f, 6f)
        close()
    }
    drawPath(lettuce, LettuceGreen.copy(alpha = alpha))
    drawPath(lettuce, ink, style = Stroke(2f, join = StrokeJoin.Round))
    // Toasted dome bun top
    drawArc(
        color = BurgerBun.copy(alpha = alpha),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(-27f, -27f),
        size = Size(54f, 56f)
    )
    drawArc(
        color = ink,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(-27f, -27f),
        size = Size(54f, 56f),
        style = Stroke(2.7f)
    )
    // Sesame seeds
    listOf(Offset(-12f, -17f), Offset(0f, -21f), Offset(13f, -16f), Offset(-5f, -12f), Offset(8f, -12f)).forEach { pt ->
        drawOval(Color(0xFFFFF4DC).copy(alpha = alpha), Offset(pt.x - 2.4f, pt.y - 1.3f), Size(4.8f, 2.6f))
    }
}

private fun DrawScope.drawHashBrownBody(alpha: Float) {
    val ink = InkLine.copy(alpha = alpha)
    drawRoundRect(
        color = HashGold.copy(alpha = alpha),
        topLeft = Offset(-25f, -26f),
        size = Size(50f, 50f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Crispy golden potato texture flecks
    val flecks = listOf(
        Offset(-16f, -17f), Offset(-4f, -20f), Offset(10f, -16f),
        Offset(-18f, 12f), Offset(-6f, 16f), Offset(12f, 13f),
        Offset(16f, -5f), Offset(-17f, 0f)
    )
    flecks.forEachIndexed { idx, pt ->
        drawRoundRect(
            color = HashCrisp.copy(alpha = 0.55f * alpha),
            topLeft = pt,
            size = Size(if (idx % 2 == 0) 6f else 4.5f, 3f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
    }
    drawRoundRect(
        color = ink,
        topLeft = Offset(-25f, -26f),
        size = Size(50f, 50f),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(2.8f)
    )
}

private fun DrawScope.drawMascotFace(
    yOffset: Float,
    mood: GriddleMascotMood,
    phase: Float,
    alpha: Float
) {
    val ink = InkLine.copy(alpha = alpha)
    when (mood) {
        GriddleMascotMood.HAPPY -> {
            // Rosy blush cheeks
            drawOval(BlushPink.copy(alpha = 0.6f * alpha), Offset(-16f, yOffset + 2f), Size(7f, 4.5f))
            drawOval(BlushPink.copy(alpha = 0.6f * alpha), Offset(9f, yOffset + 2f), Size(7f, 4.5f))
            // Happy arched eyes
            drawArc(ink, 195f, 150f, false, Offset(-11.5f, yOffset - 6f), Size(8f, 7f), style = Stroke(2.6f, cap = StrokeCap.Round))
            drawArc(ink, 195f, 150f, false, Offset(3.5f, yOffset - 6f), Size(8f, 7f), style = Stroke(2.6f, cap = StrokeCap.Round))
            // Big joyful open grin
            val smile = Path().apply {
                moveTo(-7f, yOffset + 3f)
                quadraticTo(0f, yOffset + 12f, 7f, yOffset + 3f)
                close()
            }
            drawPath(smile, Color(0xFF7D241E).copy(alpha = alpha))
            drawPath(smile, ink, style = Stroke(2.2f, join = StrokeJoin.Round))
        }
        GriddleMascotMood.SAD -> {
            // Droopy sad eyebrows
            drawLine(ink, Offset(-12f, yOffset - 7f), Offset(-4f, yOffset - 10f), 2.3f, cap = StrokeCap.Round)
            drawLine(ink, Offset(12f, yOffset - 7f), Offset(4f, yOffset - 10f), 2.3f, cap = StrokeCap.Round)
            // Sad eyes
            drawCircle(ink, 2.7f, Offset(-7.5f, yOffset - 2f))
            drawCircle(ink, 2.7f, Offset(7.5f, yOffset - 2f))
            // Animated glistening tear
            val tearDrop = ((phase * 0.55f) % 1f) * 8f
            drawCircle(TearAqua.copy(alpha = (1f - tearDrop / 10f) * alpha), 2.4f, Offset(10f, yOffset + 2f + tearDrop))
            // Wobbly frown
            drawArc(ink, 195f, 150f, false, Offset(-6.5f, yOffset + 5f), Size(13f, 8f), style = Stroke(2.4f, cap = StrokeCap.Round))
        }
        GriddleMascotMood.NEUTRAL -> {
            // Subtle blush cheeks
            drawOval(BlushPink.copy(alpha = 0.42f * alpha), Offset(-15.5f, yOffset + 2.5f), Size(6.5f, 4f))
            drawOval(BlushPink.copy(alpha = 0.42f * alpha), Offset(9f, yOffset + 2.5f), Size(6.5f, 4f))
            // Bright eyes with shine
            drawCircle(ink, 2.9f, Offset(-7.5f, yOffset - 2.5f))
            drawCircle(ink, 2.9f, Offset(7.5f, yOffset - 2.5f))
            drawCircle(Color.White.copy(alpha = alpha), 1.0f, Offset(-6.6f, yOffset - 3.6f))
            drawCircle(Color.White.copy(alpha = alpha), 1.0f, Offset(8.4f, yOffset - 3.6f))
            // Cute warm smile
            drawArc(ink, 15f, 150f, false, Offset(-6f, yOffset + 1f), Size(12f, 7f), style = Stroke(2.3f, cap = StrokeCap.Round))
        }
    }
}
