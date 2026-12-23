package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.CellKey
import com.example.data.model.GameStats
import com.example.data.model.LetterFeedback
import com.example.data.model.PuzzleClue
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import com.example.data.model.WordGuess
import com.example.data.model.WordleState
import com.example.data.model.WordleStatus
import com.example.game.ClueSolveTiming
import com.example.game.GridleScorer
import com.example.data.online.OnlinePostState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalGridleColors
import com.example.ui.theme.NewsprintCanvas
import com.example.ui.theme.PlusJakartaSansFontFamily

fun formatTimer(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    val gridleColors = LocalGridleColors.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_how_to_play),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.label_close)
                        )
                    }
                }

                Text(
                    text = "Every clue in the 5×5 Mini Crossword is missing a key 5-letter word (_____). Tap Wordle on any clue to solve a standard 6-try Wordle and reveal that missing word right inside the clue! Every Wordle answer used deducts 100 points from your score, so solving directly earns more. Correct checks are free; only wrong checks are tracked with no limit.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                ExampleWordRow(
                    word = "GRAVE",
                    feedbacks = listOf(
                        LetterFeedback.CORRECT,
                        LetterFeedback.NONE,
                        LetterFeedback.NONE,
                        LetterFeedback.NONE,
                        LetterFeedback.NONE
                    )
                )
                Text(
                    text = "Green locks the letter right into the grid — solving crossing clues automatically!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                ExampleWordRow(
                    word = "RULER",
                    feedbacks = listOf(
                        LetterFeedback.NONE,
                        LetterFeedback.PRESENT,
                        LetterFeedback.NONE,
                        LetterFeedback.NONE,
                        LetterFeedback.NONE
                    )
                )
                Text(
                    text = "Gold means that letter appears elsewhere in this word.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                ExampleWordRow(
                    word = "ALARM",
                    feedbacks = listOf(
                        LetterFeedback.NONE,
                        LetterFeedback.NONE,
                        LetterFeedback.NONE,
                        LetterFeedback.ABSENT,
                        LetterFeedback.NONE
                    )
                )
                Text(
                    text = "Gray means that letter is not in this word. Tap any active cell again to flip Across / Down.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tutorial_play_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = gridleColors.wordleGreen)
                ) {
                    Text(
                        text = stringResource(R.string.label_got_it),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ExampleWordRow(
    word: String,
    feedbacks: List<LetterFeedback>
) {
    val gridleColors = LocalGridleColors.current

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        word.forEachIndexed { idx, ch ->
            val fb = feedbacks[idx]
            val bg = when (fb) {
                LetterFeedback.CORRECT -> gridleColors.wordleGreen
                LetterFeedback.PRESENT -> gridleColors.wordleYellow
                LetterFeedback.ABSENT -> gridleColors.wordleAbsent
                LetterFeedback.NONE -> gridleColors.tileSurface
            }
            val fg = if (fb == LetterFeedback.NONE) {
                MaterialTheme.colorScheme.onSurface
            } else {
                gridleColors.onFeedback
            }
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(6.dp),
                color = bg,
                border = if (fb == LetterFeedback.NONE) {
                    BorderStroke(1.5.dp, gridleColors.tileBorder)
                } else null
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = ch.toString(),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = fg
                    )
                }
            }
        }
    }
}

@Composable
fun GiveUpConfirmDialog(
    isAnonymous: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val gridleColors = LocalGridleColors.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Give up this puzzle?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isAnonymous) {
                        "This will reveal the full solution locally. Sign in with Google to pick your own player name and post stats online."
                    } else {
                        "This will reveal the full solution and post your current stats (time, checks, and cells solved) to the live online feed."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = gridleColors.mutedInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("give_up_cancel_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.label_cancel))
                    }
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("give_up_confirm_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = gridleColors.hintGold)
                    ) {
                        Text(
                            text = stringResource(R.string.label_give_up),
                            color = gridleColors.onFeedback
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChangeNameDialog(
    currentName: String,
    isSaving: Boolean,
    errorMessage: String?,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val gridleColors = LocalGridleColors.current
    var text by remember(currentName) { mutableStateOf(currentName.take(24)) }
    val valid = text.trim().length in 2..24

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.label_change_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 24) text = it },
                    label = { Text("Display name") },
                    singleLine = true,
                    supportingText = { Text("${text.trim().length}/24 characters (min 2)") },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (valid && !isSaving) onSave(text.trim()) }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("change_name_input")
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = gridleColors.warning
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.label_cancel))
                    }
                    Button(
                        onClick = { onSave(text.trim()) },
                        enabled = valid && !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("change_name_save_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = gridleColors.wordleGreen)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = gridleColors.onFeedback,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsDialog(
    stats: GameStats,
    onDismiss: () -> Unit
) {
    val gridleColors = LocalGridleColors.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_statistics),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.label_close)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBadge(stats.played.toString(), stringResource(R.string.label_stats_played))
                    StatBadge("${stats.winPercent}", stringResource(R.string.label_stats_win_pct))
                    StatBadge(stats.currentStreak.toString(), stringResource(R.string.label_stats_streak))
                    StatBadge(stats.maxStreak.toString(), stringResource(R.string.label_stats_best_streak))
                    StatBadge(
                        stats.fastestSeconds?.let(::formatTimer) ?: "—",
                        stringResource(R.string.label_stats_best_time)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = stringResource(R.string.label_stats_distribution),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (stats.won == 0) {
                    Text(
                        text = stringResource(R.string.label_stats_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = gridleColors.mutedInk
                    )
                } else {
                    val maxVal = (stats.checkDistribution.values.maxOrNull() ?: 1).coerceAtLeast(1)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        stats.checkDistribution.forEach { (label, count) ->
                            val fraction = (count.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                            val barColor = if (count > 0) gridleColors.wordleGreen else gridleColors.keyBg
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(48.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(24.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(22.dp)
                                    ) {
                                        val barW = (size.width * fraction).coerceAtLeast(28f)
                                        drawRoundRect(
                                            color = barColor,
                                            size = Size(barW, size.height),
                                            cornerRadius = CornerRadius(6f, 6f)
                                        )
                                    }
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (count > 0) gridleColors.onFeedback
                                        else gridleColors.mutedInk,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun ScoreLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ResultDialog(
    puzzle: PuzzleDefinition,
    playerName: String,
    status: PuzzleStatus,
    checksUsed: Int,
    elapsedSeconds: Int,
    solvedCells: Int,
    isZen: Boolean,
    streak: Int,
    lockedCells: Set<CellKey>,
    clueTimings: Map<String, ClueSolveTiming> = emptyMap(),
    wordlesUsed: Int = 0,
    onlinePostState: OnlinePostState,
    onRetryPost: () -> Unit,
    onSignInClick: () -> Unit,
    onOpenFeed: () -> Unit,
    onShare: () -> Unit,
    onNextPuzzle: () -> Unit,
    onPlayAgain: () -> Unit,
    onReviewBoard: () -> Unit,
    onReplayAnimation: () -> Unit = {}
) {
    val gridleColors = LocalGridleColors.current
    val won = status == PuzzleStatus.WON
    val gaveUp = status == PuzzleStatus.GAVE_UP

    Dialog(onDismissRequest = onReviewBoard) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (r in 0 until puzzle.size) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (c in 0 until puzzle.size) {
                                    val cell = CellKey(r, c)
                                    val color = when {
                                        puzzle.isBlack(r, c) -> gridleColors.blackSquare
                                        gaveUp -> gridleColors.hintGold.copy(alpha = 0.7f)
                                        cell in lockedCells -> gridleColors.wordleGreen
                                        else -> gridleColors.tileBorder
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(color)
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = NewsprintCanvas,
                        border = BorderStroke(
                            width = 2.5.dp,
                            color = when {
                                won -> gridleColors.wordleGreen
                                gaveUp -> gridleColors.hintGold
                                else -> MaterialTheme.colorScheme.outline
                            }
                        ),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_crosscheck_penguin_1798055988067),
                            contentDescription = "CrossCheck hockey penguin mascot",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                        )
                    }
                }
                TextButton(
                    onClick = onReplayAnimation,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("result_replay_skate_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        tint = if (won) gridleColors.wordleGreen else gridleColors.mutedInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (won) "Replay Goal Skate" else "Replay Skate",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (won) gridleColors.wordleGreen else gridleColors.mutedInk
                    )
                }
                Text(
                    text = when {
                        won -> stringResource(R.string.label_solved)
                        gaveUp -> stringResource(R.string.label_gave_up)
                        else -> stringResource(R.string.label_out_of_checks)
                    },
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp),
                    color = when {
                        won -> gridleColors.wordleGreen
                        gaveUp -> gridleColors.hintGold
                        else -> gridleColors.warning
                    }
                )
                Text(
                    text = "${playerName.ifBlank { "Player" }} · ${puzzle.dayOfWeekName} (Lv ${puzzle.difficultyLevel}) · ${puzzle.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Online post status badge
                when (onlinePostState) {
                    OnlinePostState.Posting -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = gridleColors.activeWordBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Posting stats online...",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    OnlinePostState.Posted -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = gridleColors.wordleGreenSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = gridleColors.wordleGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Stats posted online!",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = gridleColors.wordleGreen
                                )
                            }
                        }
                    }

                    is OnlinePostState.Failed -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Post failed",
                                style = MaterialTheme.typography.labelSmall,
                                color = gridleColors.warning
                            )
                            TextButton(onClick = onRetryPost) {
                                Text("Retry")
                            }
                        }
                    }

                    OnlinePostState.SignInRequired -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = gridleColors.activeWordBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Playing as \"anonymous\" — sign in to post",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gridleColors.mutedInk,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onSignInClick,
                                    modifier = Modifier.testTag("result_sign_in_button")
                                ) {
                                    Text(
                                        text = "Sign in",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = gridleColors.wordleGreen
                                    )
                                }
                            }
                        }
                    }

                    OnlinePostState.Idle -> Unit
                }

                // Mini grid is displayed above with mascot overlaid

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBadge(formatTimer(elapsedSeconds), "Time")
                    StatBadge(
                        "$checksUsed",
                        "Checks"
                    )
                    StatBadge("$solvedCells/${puzzle.whiteCells.size}", "Cells")
                    StatBadge(streak.toString(), "Streak")
                }

                val score = remember(puzzle.id, status, elapsedSeconds, checksUsed, solvedCells, isZen, streak, clueTimings, wordlesUsed) {
                    GridleScorer.calculateForPuzzle(
                        puzzle = puzzle,
                        status = status,
                        elapsedSeconds = elapsedSeconds,
                        checksUsed = checksUsed,
                        solvedCells = solvedCells,
                        isZen = isZen,
                        streak = streak,
                        clueTimings = clueTimings,
                        wordlesUsed = wordlesUsed
                    )
                }

                // Highlighted Score card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = gridleColors.wordleGreenSoft.copy(alpha = if (won) 1f else 0.35f),
                    border = BorderStroke(
                        1.dp,
                        if (won) gridleColors.wordleGreen.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Column {
                            Text(
                                text = if (score.isPartial) "PROGRESS POINTS" else "CROSSCHECK SCORE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = gridleColors.mutedInk
                            )
                            Text(
                                text = "${score.totalScore} pts",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = if (won) gridleColors.wordleGreen else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (!score.isPartial) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            ScoreLine("Base (Lv ${puzzle.difficultyLevel} · ${String.format("%.1f", score.diffMultiplier)}×)", "+${score.baseScore}")
                            if (score.speedBonus > 0) {
                                ScoreLine("Time speed bonus", "+${score.speedBonus}")
                            }
                            ScoreLine(
                                if (checksUsed == 0 && !isZen) "Flawless accuracy bonus" else "Wrong checks ($checksUsed)",
                                if (score.accuracyDelta >= 0) "+${score.accuracyDelta}" else "${score.accuracyDelta}"
                            )
                            if (score.wordlesUsed > 0) {
                                ScoreLine("Wordle clues (${score.wordlesUsed})", "${score.wordlePenalty}")
                            }
                            if (score.hasPerClueData && score.clueBonus > 0) {
                                ScoreLine("Clues (${score.clueCleanCount} clean · speed)", "+${score.clueBonus}")
                            }
                            if (score.streakBonus > 0) {
                                ScoreLine("Streak bonus ($streak×)", "+${score.streakBonus}")
                            }
                            if (isZen) {
                                ScoreLine("Zen mode modifier", "×0.75")
                            }
                        } else if (score.wordlesUsed > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            ScoreLine("Solved cells ($solvedCells)", "+${score.baseScore}")
                            ScoreLine("Wordle clues (${score.wordlesUsed})", "${score.wordlePenalty}")
                            if (isZen) {
                                ScoreLine("Zen mode modifier", "×0.75")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenFeed,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("result_feed_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = gridleColors.wordleGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.label_live_feed),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("result_share_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Share",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = if (won || gaveUp) onReviewBoard else onPlayAgain,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("result_secondary_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (won || gaveUp) stringResource(R.string.label_review_board)
                            else stringResource(R.string.label_play_again),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = onNextPuzzle,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("result_next_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_next_puzzle),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    playerName: String,
    isAnonymous: Boolean,
    darkTheme: Boolean,
    zenMode: Boolean,
    hapticsEnabled: Boolean,
    onChangeName: () -> Unit,
    onToggleDark: () -> Unit,
    onToggleZen: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResetPuzzle: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val gridleColors = LocalGridleColors.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_settings),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.label_close)
                        )
                    }
                }

                // Player name row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isAnonymous) gridleColors.activeWordBg else gridleColors.wordleGreenSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isAnonymous, onClick = onChangeName)
                        .testTag("settings_change_name_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Player Name",
                                style = MaterialTheme.typography.labelSmall,
                                color = gridleColors.mutedInk
                            )
                            Text(
                                text = playerName.ifBlank { "Set display name" },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isAnonymous) {
                                Text(
                                    text = "Sign in with Google to pick your own name & post online",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gridleColors.mutedInk
                                )
                            }
                        }
                        if (!isAnonymous) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.label_change_name),
                                tint = gridleColors.wordleGreen
                            )
                        }
                    }
                }

                SettingSwitchRow(
                    title = stringResource(R.string.label_dark_mode),
                    subtitle = stringResource(R.string.label_dark_mode_desc),
                    checked = darkTheme,
                    onToggle = onToggleDark,
                    tag = "switch_dark_mode"
                )
                SettingSwitchRow(
                    title = stringResource(R.string.label_zen_mode),
                    subtitle = stringResource(R.string.label_zen_mode_desc),
                    checked = zenMode,
                    onToggle = onToggleZen,
                    tag = "switch_zen_mode"
                )
                SettingSwitchRow(
                    title = stringResource(R.string.label_haptics),
                    subtitle = stringResource(R.string.label_haptics_desc),
                    checked = hapticsEnabled,
                    onToggle = onToggleHaptics,
                    tag = "switch_haptics"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                OutlinedButton(
                    onClick = onResetPuzzle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_reset_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.label_reset_puzzle))
                }

                if (isAnonymous) {
                    Button(
                        onClick = onSignIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_sign_in_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = gridleColors.wordleGreen)
                    ) {
                        Text(
                            text = stringResource(R.string.label_sign_in_google),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    TextButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = gridleColors.warning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.label_sign_out),
                            color = gridleColors.warning
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag(tag)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllCluesBottomSheet(
    puzzle: PuzzleDefinition,
    activeClue: PuzzleClue?,
    lockedCells: Set<CellKey>,
    wordHistories: Map<String, List<WordGuess>>,
    clueWordles: Map<String, WordleState> = emptyMap(),
    revealAllWordles: Boolean = false,
    onOpenClueWordle: ((String) -> Unit)? = null,
    onSelectClue: (PuzzleClue) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.label_all_clues),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.label_across),
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalGridleColors.current.mutedInk
                    )
                }
                items(puzzle.acrossClueList(), key = { it.wordKey }) { clue ->
                    val cw = clueWordles[clue.wordKey]
                    val unlocked = revealAllWordles || (cw?.unlockedCrossword == true)
                    val attLabel = if (cw?.status == WordleStatus.WON) "${cw.guesses.size}/6" else null
                    ClueListItemRow(
                        clue = clue,
                        isSelected = clue.wordKey == activeClue?.wordKey,
                        isSolved = clue.cells.all { it in lockedCells },
                        attemptsCount = wordHistories[clue.wordKey]?.size ?: 0,
                        wordleClueWord = puzzle.wordleWordForClue(clue.wordKey),
                        isWordleUnlocked = unlocked,
                        wordleAttemptsLabel = attLabel,
                        onOpenWordle = onOpenClueWordle?.let { fn -> { onDismiss(); fn(clue.wordKey) } },
                        onClick = { onSelectClue(clue) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.label_down),
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalGridleColors.current.mutedInk
                    )
                }
                items(puzzle.downClueList(), key = { it.wordKey }) { clue ->
                    val cw = clueWordles[clue.wordKey]
                    val unlocked = revealAllWordles || (cw?.unlockedCrossword == true)
                    val attLabel = if (cw?.status == WordleStatus.WON) "${cw.guesses.size}/6" else null
                    ClueListItemRow(
                        clue = clue,
                        isSelected = clue.wordKey == activeClue?.wordKey,
                        isSolved = clue.cells.all { it in lockedCells },
                        attemptsCount = wordHistories[clue.wordKey]?.size ?: 0,
                        wordleClueWord = puzzle.wordleWordForClue(clue.wordKey),
                        isWordleUnlocked = unlocked,
                        wordleAttemptsLabel = attLabel,
                        onOpenWordle = onOpenClueWordle?.let { fn -> { onDismiss(); fn(clue.wordKey) } },
                        onClick = { onSelectClue(clue) }
                    )
                }
            }
        }
    }
}

@Composable
fun ClueListItemRow(
    clue: PuzzleClue,
    isSelected: Boolean,
    isSolved: Boolean,
    attemptsCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isWordleAnchor: Boolean = false,
    wordleClueWord: String? = null,
    isWordleUnlocked: Boolean = false,
    wordleAttemptsLabel: String? = null,
    onOpenWordle: (() -> Unit)? = null
) {
    val gridleColors = LocalGridleColors.current
    val bg = when {
        isSelected -> gridleColors.activeWordBg
        isSolved -> gridleColors.wordleGreenSoft
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = if (isSelected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = clue.wordKey,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSolved) gridleColors.wordleGreen else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(30.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = buildClueAnnotatedText(
                        template = clue.clueText,
                        unlockedWord = wordleClueWord,
                        isUnlocked = isWordleUnlocked
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (!wordleClueWord.isNullOrBlank() && onOpenWordle != null) {
                val badgeText = when {
                    isWordleUnlocked && !wordleAttemptsLabel.isNullOrBlank() -> "✓ $wordleAttemptsLabel"
                    isWordleUnlocked -> "✓"
                    else -> stringResource(R.string.label_wordle_solve_btn)
                }
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = if (isWordleUnlocked) gridleColors.wordleGreenSoft else gridleColors.wordleYellowSoft,
                    border = BorderStroke(
                        1.dp,
                        if (isWordleUnlocked) gridleColors.wordleGreen.copy(alpha = 0.45f)
                        else gridleColors.wordleYellow.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenWordle)
                        .testTag("clue_row_wordle_${clue.wordKey}")
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isWordleUnlocked) gridleColors.wordleGreen else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (isSolved) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.label_word_solved),
                    tint = gridleColors.wordleGreen,
                    modifier = Modifier.size(18.dp)
                )
            } else if (attemptsCount > 0) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = gridleColors.wordleYellow
                ) {
                    Text(
                        text = "$attemptsCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = gridleColors.onFeedback,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WordleRecapDialog(
    puzzle: PuzzleDefinition,
    wordleState: WordleState,
    onDismiss: () -> Unit
) {
    val gridleColors = LocalGridleColors.current
    val anchor = puzzle.wordleAnchorClue
    val won = wordleState.status == WordleStatus.WON

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_wordle_recap),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (won) "Solved in ${wordleState.guesses.size}/6 · Clue for ${anchor.wordKey}: ${puzzle.wordleTargetWord}"
                            else "Clue for ${anchor.wordKey}: ${puzzle.wordleTargetWord}",
                            style = MaterialTheme.typography.bodySmall,
                            color = gridleColors.wordleGreen
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.label_close)
                        )
                    }
                }

                WordleBoardGrid(
                    wordleState = wordleState.copy(flipTriggerId = 0),
                    tileSize = 42.dp,
                    spacing = 5.dp
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("wordle_recap_close_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = gridleColors.wordleGreen)
                ) {
                    Text(stringResource(R.string.label_close), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
