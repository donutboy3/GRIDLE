package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.CellKey
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import com.example.ui.components.GriddleMascot
import com.example.ui.components.GriddleMascotLineup
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a crisp shareable PNG card containing only:
 *  - The puzzle number (#N)
 *  - The 5×5 tile grid with the circular rotating Gridle food mascot overlaid on top
 *  - The score (X pts)
 */
object ShareCardGenerator {

    fun createShareImageUri(
        context: Context,
        puzzle: PuzzleDefinition,
        status: PuzzleStatus,
        lockedCells: Set<CellKey>,
        totalScore: Int,
        mascot: GriddleMascot = GriddleMascotLineup.forPuzzle(puzzle.id)
    ): Uri? {
        return try {
            val bitmap = renderShareCard(puzzle, status, lockedCells, totalScore, mascot)
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "gridle_share.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun renderShareCard(
        puzzle: PuzzleDefinition,
        status: PuzzleStatus,
        lockedCells: Set<CellKey>,
        totalScore: Int,
        mascot: GriddleMascot
    ): Bitmap {
        val width = 720
        val height = 820
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val newsprint = Color.parseColor("#F7F6F2")
        val ink = Color.parseColor("#1A1A1A")
        val blackTile = Color.parseColor("#1B1B19")
        val greenTile = Color.parseColor("#538D4E")
        val goldTile = Color.parseColor("#D18A27")
        val grayTile = Color.parseColor("#D6D3C9")
        val won = status == PuzzleStatus.WON

        // Background
        canvas.drawColor(newsprint)

        // Subtle card frame
        val cardRect = RectF(28f, 28f, width - 28f, height - 28f)
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(cardRect, 40f, 40f, cardBgPaint)
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5E2DA")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(cardRect, 40f, 40f, cardStroke)

        // Puzzle number text (top)
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textAlign = Paint.Align.CENTER
            textSize = 68f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("#${puzzle.id}", width / 2f, 134f, numPaint)

        // 5x5 tile grid (center)
        val tileSize = 86f
        val gap = 12f
        val gridSpan = puzzle.size * tileSize + (puzzle.size - 1) * gap
        val startX = (width - gridSpan) / 2f
        val startY = 186f
        val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val gaveUp = status == PuzzleStatus.GAVE_UP

        for (r in 0 until puzzle.size) {
            for (c in 0 until puzzle.size) {
                val cell = CellKey(r, c)
                tilePaint.color = when {
                    puzzle.isBlack(r, c) -> blackTile
                    gaveUp -> goldTile
                    cell in lockedCells -> greenTile
                    else -> grayTile
                }
                val x = startX + c * (tileSize + gap)
                val y = startY + r * (tileSize + gap)
                canvas.drawRoundRect(RectF(x, y, x + tileSize, y + tileSize), 14f, 14f, tilePaint)
            }
        }

        // Circular Gridle food mascot badge overlaid directly over top of the 5x5 tiles
        val mascotCx = width / 2f
        val mascotCy = startY + gridSpan / 2f
        val mascotRadius = 112f

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, 0, 0, 0)
        }
        canvas.drawCircle(mascotCx, mascotCy + 6f, mascotRadius + 10f, shadowPaint)

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(mascotCx, mascotCy, mascotRadius + 10f, ringPaint)

        val bgFillHex = when (mascot) {
            GriddleMascot.PANCAKE -> "#FFF6E6"
            GriddleMascot.BACON -> "#FFEFEA"
            GriddleMascot.EGG -> "#FFFBE8"
            GriddleMascot.GRILLED_CHEESE -> "#FFF5DF"
            GriddleMascot.BURGER -> "#F1F7EE"
            GriddleMascot.HASHBROWN -> "#FFF3E0"
        }
        val bgCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(bgFillHex) }
        canvas.drawCircle(mascotCx, mascotCy, mascotRadius, bgCirclePaint)

        canvas.save()
        canvas.translate(mascotCx, mascotCy + 10f)
        canvas.scale(2.35f, 2.35f)
        drawBitmapMascot(canvas, mascot, won)
        canvas.restore()

        // Accent stroke around mascot badge
        val accentStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (won) greenTile else if (gaveUp) goldTile else Color.parseColor("#787C7E")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(mascotCx, mascotCy, mascotRadius + 10f, accentStroke)

        // Score text (bottom)
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (won) greenTile else ink
            textAlign = Paint.Align.CENTER
            textSize = 62f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("$totalScore pts", width / 2f, 742f, scorePaint)

        return bmp
    }

    private fun drawBitmapMascot(canvas: Canvas, mascot: GriddleMascot, won: Boolean) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#231F1C")
            strokeWidth = 2.6f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val limb = Paint(stroke).apply { strokeWidth = 4.2f }

        // Legs
        val footY = if (won) 31f else 29f
        canvas.drawLine(-11f, 18f, -13f, footY, limb)
        canvas.drawLine(11f, 18f, 13f, footY, limb)
        fill.color = Color.parseColor("#231F1C")
        canvas.drawOval(RectF(-19f, footY - 3f, -9f, footY + 3f), fill)
        canvas.drawOval(RectF(9f, footY - 3f, 19f, footY + 3f), fill)

        // Arms
        if (won) {
            val l = Path().apply { moveTo(-24f, 0f); quadTo(-35f, -12f, -38f, -24f) }
            val r = Path().apply { moveTo(24f, 0f); quadTo(35f, -12f, 38f, -24f) }
            canvas.drawPath(l, limb); canvas.drawPath(r, limb)
            canvas.drawCircle(-38f, -24f, 3.6f, fill); canvas.drawCircle(38f, -24f, 3.6f, fill)
        } else {
            val l = Path().apply { moveTo(-24f, 0f); quadTo(-32f, 12f, -32f, 22f) }
            val r = Path().apply { moveTo(24f, 0f); quadTo(32f, 12f, 32f, 22f) }
            canvas.drawPath(l, limb); canvas.drawPath(r, limb)
            canvas.drawCircle(-32f, 22f, 3.6f, fill); canvas.drawCircle(32f, 22f, 3.6f, fill)
        }

        // Body
        when (mascot) {
            GriddleMascot.PANCAKE -> {
                fill.color = Color.parseColor("#C77F2C")
                canvas.drawOval(RectF(-29f, 5f, 29f, 25f), fill); canvas.drawOval(RectF(-29f, 5f, 29f, 25f), stroke)
                canvas.drawOval(RectF(-28f, -5f, 28f, 17f), fill)
                fill.color = Color.parseColor("#E8A84D")
                canvas.drawOval(RectF(-28f, -9f, 28f, 12f), fill); canvas.drawOval(RectF(-28f, -5f, 28f, 17f), stroke)
                fill.color = Color.parseColor("#C77F2C")
                canvas.drawOval(RectF(-27f, -16f, 27f, 10f), fill)
                fill.color = Color.parseColor("#E8A84D")
                canvas.drawOval(RectF(-27f, -20f, 27f, 5f), fill)
                val syrup = Path().apply {
                    moveTo(-21f, -12f); quadTo(-18f, 0f, -14f, -4f); quadTo(-10f, -8f, -6f, -6f)
                    quadTo(-2f, 5f, 2f, -6f); quadTo(8f, -10f, 12f, -1f); quadTo(17f, 2f, 20f, -12f)
                    quadTo(0f, -23f, -21f, -12f); close()
                }
                fill.color = Color.parseColor("#7E3C12"); canvas.drawPath(syrup, fill)
                canvas.drawOval(RectF(-27f, -20f, 27f, 5f), stroke)
                fill.color = Color.parseColor("#FFE57F")
                canvas.drawRoundRect(RectF(-9f, -28f, 9f, -17f), 3f, 3f, fill)
                canvas.drawRoundRect(RectF(-9f, -28f, 9f, -17f), 3f, 3f, stroke)
            }
            GriddleMascot.BACON -> {
                val strip = Path().apply {
                    moveTo(-18f, -31f); cubicTo(-26f, -18f, -12f, -6f, -20f, 8f)
                    cubicTo(-26f, 18f, -19f, 26f, -12f, 27f); lineTo(16f, 27f)
                    cubicTo(10f, 16f, 26f, 6f, 18f, -8f); cubicTo(12f, -19f, 24f, -24f, 14f, -31f); close()
                }
                fill.color = Color.parseColor("#C94B41"); canvas.drawPath(strip, fill)
                val fatPaint = Paint(stroke).apply { color = Color.parseColor("#F9DDD2"); strokeWidth = 5f }
                val fat1 = Path().apply { moveTo(-8f, -28f); cubicTo(-14f, -16f, -2f, -4f, -9f, 10f); cubicTo(-12f, 17f, -9f, 22f, -7f, 24f) }
                val fat2 = Path().apply { moveTo(6f, -28f); cubicTo(0f, -16f, 12f, -4f, 5f, 10f); cubicTo(2f, 17f, 5f, 22f, 7f, 24f) }
                canvas.drawPath(fat1, fatPaint); canvas.drawPath(fat2, fatPaint)
                canvas.drawPath(strip, stroke)
            }
            GriddleMascot.EGG -> {
                val white = Path().apply {
                    moveTo(-26f, -10f); cubicTo(-33f, -24f, -12f, -33f, 2f, -29f)
                    cubicTo(18f, -33f, 34f, -20f, 28f, -4f); cubicTo(34f, 12f, 20f, 29f, 2f, 26f)
                    cubicTo(-18f, 30f, -35f, 16f, -29f, 2f); close()
                }
                fill.color = Color.parseColor("#FFFEF7"); canvas.drawPath(white, fill); canvas.drawPath(white, stroke)
                fill.color = Color.parseColor("#F8BC24"); canvas.drawCircle(0f, 1f, 17.5f, fill)
                fill.color = Color.parseColor("#FFDE73"); canvas.drawCircle(-6f, -6f, 5f, fill)
                canvas.drawCircle(0f, 1f, 17.5f, stroke)
            }
            GriddleMascot.GRILLED_CHEESE -> {
                val back = Path().apply { moveTo(-28f, 21f); lineTo(29f, 21f); lineTo(2f, -28f); close() }
                fill.color = Color.parseColor("#9F5B21"); canvas.drawPath(back, fill); canvas.drawPath(back, stroke)
                val cheese = Path().apply {
                    moveTo(-29f, 20f); lineTo(29f, 20f); lineTo(26f, 14f)
                    quadTo(14f, 28f, 6f, 17f); quadTo(-2f, 30f, -10f, 18f); quadTo(-18f, 28f, -25f, 14f); close()
                }
                fill.color = Color.parseColor("#FFCB3B"); canvas.drawPath(cheese, fill); canvas.drawPath(cheese, stroke)
                val front = Path().apply { moveTo(-25f, 17f); lineTo(26f, 17f); lineTo(0f, -26f); close() }
                fill.color = Color.parseColor("#E2A854"); canvas.drawPath(front, fill); canvas.drawPath(front, stroke)
            }
            GriddleMascot.BURGER -> {
                fill.color = Color.parseColor("#D99543")
                canvas.drawRoundRect(RectF(-26f, 12f, 26f, 24f), 6f, 6f, fill); canvas.drawRoundRect(RectF(-26f, 12f, 26f, 24f), 6f, 6f, stroke)
                fill.color = Color.parseColor("#6B3E26")
                canvas.drawRoundRect(RectF(-28f, 5f, 28f, 15f), 5f, 5f, fill); canvas.drawRoundRect(RectF(-28f, 5f, 28f, 15f), 5f, 5f, stroke)
                val cheese = Path().apply { moveTo(-24f, 4f); lineTo(24f, 4f); lineTo(14f, 13f); lineTo(-2f, 6f); lineTo(-14f, 12f); close() }
                fill.color = Color.parseColor("#FFCB3B"); canvas.drawPath(cheese, fill); canvas.drawPath(cheese, stroke)
                val lettuce = Path().apply {
                    moveTo(-27f, 3f); quadTo(-20f, -3f, -12f, 3f); quadTo(-5f, -3f, 2f, 3f)
                    quadTo(10f, -3f, 18f, 3f); quadTo(24f, -2f, 27f, 3f); lineTo(27f, 6f); lineTo(-27f, 6f); close()
                }
                fill.color = Color.parseColor("#5AA052"); canvas.drawPath(lettuce, fill); canvas.drawPath(lettuce, stroke)
                fill.color = Color.parseColor("#D99543")
                canvas.drawArc(RectF(-27f, -27f, 27f, 29f), 180f, 180f, true, fill)
                canvas.drawArc(RectF(-27f, -27f, 27f, 29f), 180f, 180f, true, stroke)
                fill.color = Color.parseColor("#FFF4DC")
                for ((x, y) in listOf(-12f to -17f, 0f to -21f, 13f to -16f, -5f to -12f, 8f to -12f)) {
                    canvas.drawOval(RectF(x - 2.4f, y - 1.3f, x + 2.4f, y + 1.3f), fill)
                }
            }
            GriddleMascot.HASHBROWN -> {
                fill.color = Color.parseColor("#DFA044")
                canvas.drawRoundRect(RectF(-25f, -26f, 25f, 24f), 12f, 12f, fill)
                fill.color = Color.parseColor("#AE6E22")
                for ((x, y) in listOf(-16f to -17f, -4f to -20f, 10f to -16f, -18f to 12f, -6f to 16f, 12f to 13f)) {
                    canvas.drawRoundRect(RectF(x, y, x + 5f, y + 3f), 1.5f, 1.5f, fill)
                }
                canvas.drawRoundRect(RectF(-25f, -26f, 25f, 24f), 12f, 12f, stroke)
            }
        }

        // Expressive face
        val yOff = when (mascot) {
            GriddleMascot.PANCAKE -> 0f
            GriddleMascot.BACON -> -2f
            GriddleMascot.EGG -> 3f
            GriddleMascot.GRILLED_CHEESE -> 2f
            GriddleMascot.BURGER -> -8f
            GriddleMascot.HASHBROWN -> -2f
        }
        val inkColor = Color.parseColor("#231F1C")
        if (won) {
            fill.color = Color.parseColor("#99F28B82")
            canvas.drawOval(RectF(-16f, yOff + 2f, -9f, yOff + 6.5f), fill)
            canvas.drawOval(RectF(9f, yOff + 2f, 16f, yOff + 6.5f), fill)
            canvas.drawArc(RectF(-11.5f, yOff - 6f, -3.5f, yOff + 1f), 195f, 150f, false, stroke)
            canvas.drawArc(RectF(3.5f, yOff - 6f, 11.5f, yOff + 1f), 195f, 150f, false, stroke)
            val smile = Path().apply { moveTo(-7f, yOff + 3f); quadTo(0f, yOff + 12f, 7f, yOff + 3f); close() }
            fill.color = Color.parseColor("#7D241E"); canvas.drawPath(smile, fill); canvas.drawPath(smile, stroke)
        } else {
            canvas.drawLine(-12f, yOff - 7f, -4f, yOff - 10f, stroke)
            canvas.drawLine(12f, yOff - 7f, 4f, yOff - 10f, stroke)
            fill.color = inkColor
            canvas.drawCircle(-7.5f, yOff - 2f, 2.7f, fill)
            canvas.drawCircle(7.5f, yOff - 2f, 2.7f, fill)
            fill.color = Color.parseColor("#55B0ED")
            canvas.drawCircle(10f, yOff + 4f, 2.5f, fill)
            canvas.drawArc(RectF(-6.5f, yOff + 5f, 6.5f, yOff + 13f), 195f, 150f, false, stroke)
        }
    }
}
