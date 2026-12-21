package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CellKey
import com.example.data.model.LetterFeedback
import com.example.data.model.PuzzleClue
import com.example.data.model.PuzzleDefinition
import com.example.data.model.WordGuess
import com.example.game.WordleEvaluator
import com.example.ui.FlipAnimationEvent
import com.example.ui.theme.LocalGridleColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun CrosswordGrid(
    puzzle: PuzzleDefinition,
    gridLetters: Map<CellKey, Char>,
    lockedCells: Set<CellKey>,
    wordHistories: Map<String, List<WordGuess>>,
    selectedCell: CellKey?,
    activeClue: PuzzleClue?,
    flipEvent: FlipAnimationEvent,
    shakeCounter: Int,
    onCellTap: (CellKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridleColors = LocalGridleColors.current
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(shakeCounter) {
        if (shakeCounter > 0) {
            val sequence = listOf(-16f, 16f, -12f, 12f, -6f, 6f, 0f)
            for (target in sequence) {
                shakeOffset.animateTo(target, tween(durationMillis = 38))
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val boardSize = minOf(maxWidth, maxHeight, 396.dp).coerceAtLeast(240.dp)

        Surface(
            modifier = Modifier
                .size(boardSize)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .testTag("crossword_grid"),
            shape = RoundedCornerShape(10.dp),
            color = gridleColors.gridFrame,
            border = BorderStroke(2.5.dp, gridleColors.gridFrame),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp)
            ) {
                for (r in 0 until puzzle.size) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (c in 0 until puzzle.size) {
                            val cellKey = CellKey(r, c)
                            if (puzzle.isBlack(r, c)) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(1.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(gridleColors.blackSquare)
                                )
                            } else {
                                val clueNumber = puzzle.cellNumbers[cellKey]
                                val letter = if (cellKey in lockedCells) {
                                    puzzle.answerCharAt(r, c)
                                } else {
                                    gridLetters[cellKey]
                                }
                                val isSelected = cellKey == selectedCell
                                val isInActiveWord = activeClue?.contains(cellKey) == true
                                val isLocked = cellKey in lockedCells
                                val cellFeedback = WordleEvaluator.cellHintState(
                                    cell = cellKey,
                                    puzzle = puzzle,
                                    currentLetters = gridLetters,
                                    lockedCells = lockedCells,
                                    wordHistories = wordHistories
                                )
                                val flipIdx = if (flipEvent.id > 0) flipEvent.cells.indexOf(cellKey) else -1

                                CrosswordCell(
                                    cellKey = cellKey,
                                    letter = letter,
                                    clueNumber = clueNumber,
                                    isSelected = isSelected,
                                    isInActiveWord = isInActiveWord,
                                    isLocked = isLocked,
                                    feedback = cellFeedback,
                                    flipTriggerId = flipEvent.id,
                                    flipDelayIndex = flipIdx,
                                    onClick = { onCellTap(cellKey) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrosswordCell(
    cellKey: CellKey,
    letter: Char?,
    clueNumber: Int?,
    isSelected: Boolean,
    isInActiveWord: Boolean,
    isLocked: Boolean,
    feedback: LetterFeedback,
    flipTriggerId: Int,
    flipDelayIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridleColors = LocalGridleColors.current
    val density = LocalDensity.current.density
    val rotationX = remember { Animatable(0f) }

    LaunchedEffect(flipTriggerId) {
        if (flipTriggerId > 0 && flipDelayIndex >= 0) {
            rotationX.snapTo(0f)
            delay(flipDelayIndex * 70L)
            rotationX.animateTo(
                targetValue = 90f,
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
            )
            rotationX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing)
            )
        }
    }

    val targetBg = when {
        feedback == LetterFeedback.CORRECT -> gridleColors.wordleGreen
        feedback == LetterFeedback.PRESENT -> gridleColors.wordleYellow
        feedback == LetterFeedback.ABSENT -> gridleColors.wordleAbsent
        isSelected -> gridleColors.activeCellBg
        isInActiveWord -> gridleColors.activeWordBg
        else -> gridleColors.tileSurface
    }

    val animatedBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(durationMillis = 220),
        label = "cellBg"
    )

    val isSolidFeedback = feedback == LetterFeedback.CORRECT ||
        feedback == LetterFeedback.PRESENT ||
        feedback == LetterFeedback.ABSENT

    val targetTextColor = when {
        isSolidFeedback -> gridleColors.onFeedback
        else -> MaterialTheme.colorScheme.onSurface
    }

    val animatedTextColor by animateColorAsState(
        targetValue = targetTextColor,
        animationSpec = tween(durationMillis = 200),
        label = "cellText"
    )

    val borderStroke = when {
        isSelected && isSolidFeedback -> BorderStroke(3.dp, gridleColors.activeCellBorder)
        isSelected -> BorderStroke(2.5.dp, gridleColors.activeCellBorder)
        isInActiveWord && isSolidFeedback -> BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f))
        isInActiveWord -> BorderStroke(1.dp, gridleColors.activeCellBorder.copy(alpha = 0.35f))
        else -> BorderStroke(0.dp, Color.Transparent)
    }

    val stateDesc = buildString {
        append("Row ${cellKey.row + 1} column ${cellKey.col + 1}")
        if (clueNumber != null) append(", clue $clueNumber")
        if (letter != null) append(", letter $letter") else append(", empty")
        if (isLocked) append(", locked correct")
        else if (feedback == LetterFeedback.PRESENT) append(", wrong spot in word")
        else if (feedback == LetterFeedback.ABSENT) append(", not in word")
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                this.rotationX = rotationX.value
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(3.dp))
            .background(animatedBg)
            .border(borderStroke, RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = stateDesc }
            .testTag("cell_${cellKey.row}_${cellKey.col}")
    ) {
        if (clueNumber != null) {
            Text(
                text = clueNumber.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (isSolidFeedback) {
                    gridleColors.onFeedback.copy(alpha = 0.85f)
                } else {
                    gridleColors.mutedInk
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 3.dp, top = 1.dp)
            )
        }

        if (isLocked) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = gridleColors.onFeedback.copy(alpha = 0.42f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 3.dp)
                    .size(10.dp)
            )
        }

        if (letter != null) {
            Text(
                text = letter.toString(),
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = animatedTextColor,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
