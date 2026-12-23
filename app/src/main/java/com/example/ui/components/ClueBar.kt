package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Direction
import com.example.data.model.LetterFeedback
import com.example.data.model.PuzzleClue
import com.example.data.model.WordGuess
import com.example.ui.theme.LocalGridleColors
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun buildClueAnnotatedText(
    template: String,
    unlockedWord: String?,
    isUnlocked: Boolean
) = buildAnnotatedString {
    val gridleColors = LocalGridleColors.current
    val marker = "_____"
    val idx = template.indexOf(marker)
    if (idx < 0) {
        append(template)
        return@buildAnnotatedString
    }
    append(template.substring(0, idx))
    if (isUnlocked && !unlockedWord.isNullOrBlank()) {
        withStyle(SpanStyle(color = gridleColors.wordleGreen, fontWeight = FontWeight.ExtraBold)) {
            append(unlockedWord.uppercase())
        }
    } else {
        withStyle(SpanStyle(color = gridleColors.wordleYellow, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)) {
            append("_____")
        }
    }
    append(template.substring(idx + marker.length))
}

@Composable
fun ClueBar(
    clue: PuzzleClue?,
    isSolved: Boolean,
    history: List<WordGuess>,
    onPrevClue: () -> Unit,
    onNextClue: () -> Unit,
    onToggleDirection: () -> Unit,
    onOpenAllClues: () -> Unit,
    modifier: Modifier = Modifier,
    isWordleAnchor: Boolean = false,
    wordleClueWord: String? = null,
    isWordleUnlocked: Boolean = false,
    wordleAttemptsLabel: String? = null,
    onOpenWordle: (() -> Unit)? = null
) {
    val gridleColors = LocalGridleColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clue_bar"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSolved) gridleColors.wordleGreen.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outline
        ),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevClue,
                    modifier = Modifier.testTag("prev_clue_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.cd_prev_clue),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleDirection)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (clue != null) {
                            val dirLabel = if (clue.direction == Direction.ACROSS) {
                                stringResource(R.string.label_across)
                            } else {
                                stringResource(R.string.label_down)
                            }
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = if (isSolved) gridleColors.wordleGreen
                                else gridleColors.activeWordBg
                            ) {
                                Text(
                                    text = "${clue.number} $dirLabel · ${clue.length}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isSolved) gridleColors.onFeedback
                                    else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (!wordleClueWord.isNullOrBlank() && onOpenWordle != null) {
                                val chipLabel = when {
                                    isWordleUnlocked && !wordleAttemptsLabel.isNullOrBlank() -> "✓ $wordleAttemptsLabel"
                                    isWordleUnlocked -> "✓ Wordle"
                                    else -> stringResource(R.string.label_wordle_solve_btn)
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isWordleUnlocked) gridleColors.wordleGreenSoft else gridleColors.wordleYellowSoft,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isWordleUnlocked) gridleColors.wordleGreen.copy(alpha = 0.45f)
                                        else gridleColors.wordleYellow.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(onClick = onOpenWordle)
                                        .testTag("clue_bar_wordle_button")
                                ) {
                                    Text(
                                        text = chipLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.3.sp
                                        ),
                                        color = if (isWordleUnlocked) gridleColors.wordleGreen else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            if (isSolved) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.label_word_solved),
                                    tint = gridleColors.wordleGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    val renderedClue = if (clue == null) {
                        buildAnnotatedString { append("Tap any box to select a clue") }
                    } else {
                        buildClueAnnotatedText(
                            template = clue.clueText,
                            unlockedWord = wordleClueWord,
                            isUnlocked = isWordleUnlocked
                        )
                    }
                    Text(
                        text = renderedClue,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 19.sp
                        ),
                        color = if (clue != null) MaterialTheme.colorScheme.onSurface else gridleColors.mutedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onOpenAllClues,
                    modifier = Modifier.testTag("all_clues_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                        contentDescription = stringResource(R.string.cd_all_clues),
                        tint = gridleColors.mutedInk
                    )
                }

                IconButton(
                    onClick = onNextClue,
                    modifier = Modifier.testTag("next_clue_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.cd_next_clue),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Compact Wordle guess history strip for the active word
            if (history.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 4.dp, top = 2.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    history.reversed().forEach { attempt ->
                        WordGuessHistoryPill(attempt = attempt)
                    }
                }
            } else if (clue != null) {
                Text(
                    text = stringResource(R.string.label_clues_history_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = gridleColors.mutedInk,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
fun WordGuessHistoryPill(
    attempt: WordGuess,
    modifier: Modifier = Modifier
) {
    val gridleColors = LocalGridleColors.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        attempt.guess.forEachIndexed { idx, ch ->
            val fb = attempt.feedback.getOrElse(idx) { LetterFeedback.ABSENT }
            val bg = when (fb) {
                LetterFeedback.CORRECT -> gridleColors.wordleGreen
                LetterFeedback.PRESENT -> gridleColors.wordleYellow
                else -> gridleColors.wordleAbsent
            }
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ch.toString(),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = gridleColors.onFeedback
                )
            }
        }
    }
}
