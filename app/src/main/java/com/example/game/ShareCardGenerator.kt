package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.CellKey
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import java.io.File
import java.io.FileOutputStream

/**
 * Renders a crisp shareable PNG card containing only:
 *  - The puzzle number (#N)
 *  - The 5×5 tile grid with the circular CrossCheck penguin mascot overlaid on top
 *  - The score (X pts)
 */
object ShareCardGenerator {

    fun createShareImageUri(
        context: Context,
        puzzle: PuzzleDefinition,
        status: PuzzleStatus,
        lockedCells: Set<CellKey>,
        totalScore: Int
    ): Uri? {
        return try {
            val bitmap = renderShareCard(context, puzzle, status, lockedCells, totalScore)
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "crosscheck_share.png")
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
        context: Context,
        puzzle: PuzzleDefinition,
        status: PuzzleStatus,
        lockedCells: Set<CellKey>,
        totalScore: Int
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

        // Circular penguin mascot overlaid directly over top of the 5x5 tiles
        val mascotCx = width / 2f
        val mascotCy = startY + gridSpan / 2f
        val mascotRadius = 112f

        // Subtle drop shadow
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(45, 0, 0, 0)
        }
        canvas.drawCircle(mascotCx, mascotCy + 6f, mascotRadius + 10f, shadowPaint)

        // White border ring
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(mascotCx, mascotCy, mascotRadius + 10f, ringPaint)

        // Newsprint backing circle
        val bgCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = newsprint }
        canvas.drawCircle(mascotCx, mascotCy, mascotRadius, bgCirclePaint)

        val mascotBmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_crosscheck_penguin_1798055988067)
        if (mascotBmp != null) {
            canvas.save()
            val clipPath = Path().apply {
                addCircle(mascotCx, mascotCy, mascotRadius - 2f, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            val pad = 10f
            val inner = (mascotRadius - pad) * 2f
            val scale = minOf(inner / mascotBmp.width, inner / mascotBmp.height)
            val drawW = mascotBmp.width * scale
            val drawH = mascotBmp.height * scale
            val dst = RectF(
                mascotCx - drawW / 2f,
                mascotCy - drawH / 2f,
                mascotCx + drawW / 2f,
                mascotCy + drawH / 2f
            )
            val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(mascotBmp, null, dst, imgPaint)
            canvas.restore()
            mascotBmp.recycle()
        }

        // Green accent stroke around mascot badge
        val accentStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (status == PuzzleStatus.WON) greenTile else Color.parseColor("#787C7E")
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(mascotCx, mascotCy, mascotRadius + 10f, accentStroke)

        // Score text (bottom)
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (status == PuzzleStatus.WON) greenTile else ink
            textAlign = Paint.Align.CENTER
            textSize = 62f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("$totalScore pts", width / 2f, 742f, scorePaint)

        return bmp
    }
}
