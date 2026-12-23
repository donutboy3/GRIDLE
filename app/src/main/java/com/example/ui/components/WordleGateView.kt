package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LetterFeedback
import com.example.data.model.WordGuess
import com.example.data.model.WordleState
import com.example.data.model.WordleStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalGridleColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Computes classic Wordle per-letter keyboard states across all submitted guesses.
 */
fun computeWordleKeyboardStates(guesses: List<WordGuess>): Map<Char, LetterFeedback> {
    val result = mutableMapOf<Char, LetterFeedback>()
    fun rank(fb: LetterFeedback) = when (fb) {
        LetterFeedback.NONE -> 0
        LetterFeedback.ABSENT -> 1
        LetterFeedback.PRESENT -> 2
        LetterFeedback.CORRECT -> 3
    }
    for (g in guesses) {
        g.guess.forEachIndexed { idx, ch ->
            val fb = g.feedback.getOrElse(idx) { LetterFeedback.ABSENT }
            val upper = ch.uppercaseChar()
            val cur = result[upper] ?: LetterFeedback.NONE
            if (rank(fb) > rank(cur)) {
                result[upper] = fb
            }
        }
    }
    return result
}

@Composable
fun WordleGateView(
    puzzleId: Int,
    puzzleTitle: String,
    anchorWord: String,
    anchorClueKey: String,
    clueTemplate: String,
    wordleState: WordleState,
    onBack: () -> Unit,
    onKeyTap: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    onProceedToCrossword: () -> Unit,
    onRetryWordle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridleColors = LocalGridleColors.current
    val keyStates = remember(wordleState.guesses) {
        computeWordleKeyboardStates(wordleState.guesses)
    }

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(wordleState.shakeCounter) {
        if (wordleState.shakeCounter > 0) {
            for (delta in listOf(-12f, 12f, -8f, 8f, -4f, 0f)) {
                shakeOffset.animateTo(delta, tween(42))
            }
        }
    }
    val density = LocalDensity.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header row with Back button, badge, and clue preview
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .testTag("wordle_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.label_wordle_back),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = gridleColors.wordleGreenSoft,
                    border = BorderStroke(1.dp, gridleColors.wordleGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        text = stringResource(R.string.label_wordle_step, anchorClueKey),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        ),
                        color = gridleColors.wordleGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Text(
                    text = buildClueAnnotatedText(
                        template = clueTemplate,
                        unlockedWord = anchorWord,
                        isUnlocked = wordleState.status != WordleStatus.PLAYING
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Text(
                text = "Puzzle #$puzzleId · $puzzleTitle · ${wordleState.guesses.size}/${wordleState.maxAttempts}",
                style = MaterialTheme.typography.labelSmall,
                color = gridleColors.mutedInk
            )
        }

        // Responsive 6x5 Wordle board
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val spacing = 6.dp
            val maxByWidth = (maxWidth - spacing * 4 - 8.dp) / 5f
            val maxByHeight = (maxHeight - spacing * 5 - 8.dp) / 6f
            val tileSize = min(min(maxByWidth, maxByHeight), 62.dp).coerceAtLeast(36.dp)

            WordleBoardGrid(
                wordleState = wordleState,
                tileSize = tileSize,
                spacing = spacing,
                activeRowShakePx = with(density) { shakeOffset.value.dp.toPx() }
            )
        }

        // Completion CTA card or Keyboard
        if (wordleState.status != WordleStatus.PLAYING) {
            val won = wordleState.status == WordleStatus.WON
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (won) gridleColors.wordleGreen.copy(alpha = 0.55f)
                    else gridleColors.warning.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(bottom = 14.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (won) "Solved in ${wordleState.guesses.size}/6!" else "Wordle Complete",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (won) gridleColors.wordleGreen else gridleColors.warning
                    )
                    Text(
                        text = if (won) {
                            "Missing word for clue $anchorClueKey unlocked:"
                        } else {
                            "The missing word for clue $anchorClueKey was:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = gridleColors.mutedInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        anchorWord.uppercase().forEach { ch ->
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (won) gridleColors.wordleGreen else gridleColors.wordleYellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch.toString(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = gridleColors.onFeedback
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!won) {
                            OutlinedButton(
                                onClick = onRetryWordle,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("retry_wordle_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.label_retry_wordle))
                            }
                        }
                        Button(
                            onClick = onProceedToCrossword,
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("start_crossword_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = gridleColors.wordleGreen)
                        ) {
                            Text(
                                text = stringResource(
                                    if (won) R.string.label_start_crossword
                                    else R.string.label_continue_crossword
                                ),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        } else {
            GameKeyboard(
                keyStates = keyStates,
                canSubmit = wordleState.currentGuess.length == wordleState.wordLength,
                enabled = true,
                submitLabel = stringResource(R.string.label_enter),
                onKeyTap = onKeyTap,
                onBackspace = onBackspace,
                onCheck = onSubmit,
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    }
}

@Composable
fun WordleBoardGrid(
    wordleState: WordleState,
    tileSize: Dp,
    spacing: Dp,
    activeRowShakePx: Float = 0f,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val activeRowIdx = wordleState.guesses.size
        for (row in 0 until wordleState.maxAttempts) {
            val isSubmitted = row < wordleState.guesses.size
            val isActive = row == activeRowIdx && wordleState.status == WordleStatus.PLAYING
            val guessObj = if (isSubmitted) wordleState.guesses[row] else null
            val rowOffset = if (isActive) activeRowShakePx.roundToInt() else 0

            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier.offset { IntOffset(rowOffset, 0) }
            ) {
                for (col in 0 until wordleState.wordLength) {
                    val letter = when {
                        isSubmitted -> guessObj?.guess?.getOrNull(col)
                        isActive -> wordleState.currentGuess.getOrNull(col)
                        else -> null
                    }
                    val feedback = when {
                        isSubmitted -> guessObj?.feedback?.getOrElse(col) { LetterFeedback.ABSENT }
                            ?: LetterFeedback.ABSENT
                        else -> LetterFeedback.NONE
                    }
                    val shouldFlip = isSubmitted &&
                        row == wordleState.flipRowIndex &&
                        wordleState.flipTriggerId > 0

                    WordleTile(
                        letter = letter,
                        feedback = feedback,
                        isFilledActive = isActive && letter != null,
                        size = tileSize,
                        flipTriggerId = if (shouldFlip) wordleState.flipTriggerId else 0,
                        flipColDelay = col
                    )
                }
            }
        }
    }
}

@Composable
private fun WordleTile(
    letter: Char?,
    feedback: LetterFeedback,
    isFilledActive: Boolean,
    size: Dp,
    flipTriggerId: Int,
    flipColDelay: Int
) {
    val gridleColors = LocalGridleColors.current
    val flipAnim = remember { Animatable(0f) }

    LaunchedEffect(flipTriggerId) {
        if (flipTriggerId > 0) {
            flipAnim.snapTo(0f)
            delay(flipColDelay * 80L)
            flipAnim.animateTo(
                targetValue = 180f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
            flipAnim.snapTo(0f)
        }
    }

    val isSolid = feedback != LetterFeedback.NONE
    val targetBg = when (feedback) {
        LetterFeedback.CORRECT -> gridleColors.wordleGreen
        LetterFeedback.PRESENT -> gridleColors.wordleYellow
        LetterFeedback.ABSENT -> gridleColors.wordleAbsent
        LetterFeedback.NONE -> MaterialTheme.colorScheme.surface
    }
    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(180),
        label = "wordleTileBg"
    )
    val borderColor = when {
        isSolid -> targetBg
        isFilledActive -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)
    }
    val textColor = if (isSolid) gridleColors.onFeedback else MaterialTheme.colorScheme.onSurface
    val scaleY = if (flipAnim.value > 0f) abs(1f - (flipAnim.value / 90f)).coerceAtLeast(0.08f) else 1f
    val fontSize = (size.value * 0.48f).coerceIn(14f, 28f).sp

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { this.scaleY = scaleY }
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(
                width = if (isFilledActive) 2.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (letter != null) {
            Text(
                text = letter.uppercaseChar().toString(),
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize,
                color = textColor
            )
        }
    }
}
