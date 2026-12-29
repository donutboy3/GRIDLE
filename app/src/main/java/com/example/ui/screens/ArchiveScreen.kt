package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PuzzleCatalog
import com.example.data.SavedPuzzleState
import com.example.data.model.CellKey
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import com.example.ui.components.formatTimer
import com.example.ui.theme.LocalGridleColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveScreen(
    currentPuzzleId: Int,
    progressMap: Map<Int, SavedPuzzleState>,
    onSelectPuzzle: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val gridleColors = LocalGridleColors.current
    var clockTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            clockTick = System.currentTimeMillis()
        }
    }
    val todayOffset = remember(clockTick) { PuzzleCatalog.daysSinceLaunch() }
    val activeWeekIdx = remember(todayOffset) { PuzzleCatalog.currentWeekIndex(todayOffset) }
    val weekRange = remember(activeWeekIdx) { PuzzleCatalog.formatWeekRange(activeWeekIdx) }
    val puzzles = remember(activeWeekIdx) { PuzzleCatalog.currentWeekPuzzles(todayOffset) }
    val todayPuzzle = remember(todayOffset) { PuzzleCatalog.getTodayPuzzle(todayOffset) }
    val publishedCount = remember(puzzles, todayOffset) {
        puzzles.count { PuzzleCatalog.isPublished(it, todayOffset) }
    }
    val nextDropCountdown = remember(clockTick) { PuzzleCatalog.formatNextWeeklyDropCountdown() }
    val nextDropLabel = remember(activeWeekIdx) { PuzzleCatalog.formatNextWeeklyDropLabel() }

    Scaffold(
        containerColor = gridleColors.canvas,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = gridleColors.canvas
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("archive_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.label_archive),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_archive_banner_1797771123850),
                                contentDescription = stringResource(R.string.cd_archive_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )
                            val solvedTotal = puzzles.count { progressMap[it.id]?.status == PuzzleStatus.WON }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Week ${activeWeekIdx + 1} · $weekRange",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$publishedCount/7 live · Today: ${todayPuzzle.dayOfWeekName} (Lv ${todayPuzzle.difficultyLevel} · ${PuzzleCatalog.tierDescription(todayPuzzle.difficultyLevel)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = gridleColors.mutedInk
                                        )
                                        Text(
                                            text = "Next week generates $nextDropLabel · in $nextDropCountdown",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = gridleColors.wordleGreen
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = gridleColors.wordleGreenSoft
                                    ) {
                                        Text(
                                            text = "$solvedTotal / $publishedCount",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = gridleColors.wordleGreen,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                // 7-level Monday -> Sunday difficulty ladder
                                DifficultyLadderRow(activeLevel = todayPuzzle.difficultyLevel)
                            }
                        }
                    }
                }

                items(puzzles, key = { it.id }) { puzzle ->
                    val saved = progressMap[puzzle.id]
                    val isPublished = PuzzleCatalog.isPublished(puzzle, todayOffset)
                    val isToday = puzzle.id == todayPuzzle.id
                    ArchivePuzzleCard(
                        puzzle = puzzle,
                        isCurrent = puzzle.id == currentPuzzleId,
                        isToday = isToday,
                        isPublished = isPublished,
                        savedState = saved,
                        onClick = { onSelectPuzzle(puzzle.id) }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun DifficultyLadderRow(activeLevel: Int) {
    val gridleColors = LocalGridleColors.current
    val days = listOf("M", "T", "W", "T", "F", "S", "S")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Mon · Easiest (Lv 1)",
                style = MaterialTheme.typography.labelSmall,
                color = gridleColors.mutedInk
            )
            Text(
                text = "Sun · Hardest (Lv 7)",
                style = MaterialTheme.typography.labelSmall,
                color = gridleColors.mutedInk
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            days.forEachIndexed { idx, letter ->
                val level = idx + 1
                val isToday = level == activeLevel
                val color = difficultyLevelColor(level, gridleColors.wordleGreen, gridleColors.hintGold, gridleColors.warning)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = color.copy(alpha = if (isToday) 1f else 0.25f),
                    border = if (isToday) BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface) else null,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isToday) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$level",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) Color.White.copy(alpha = 0.9f) else gridleColors.mutedInk
                        )
                    }
                }
            }
        }
    }
}

private fun difficultyLevelColor(
    level: Int,
    easyGreen: Color,
    midGold: Color,
    hardCoral: Color
): Color = when (level) {
    1 -> easyGreen
    2 -> Color(0xFF4F9A6E)
    3 -> Color(0xFF7FA35C)
    4 -> midGold
    5 -> Color(0xFFD17D38)
    6 -> Color(0xFFC85B40)
    else -> hardCoral
}

@Composable
private fun ArchivePuzzleCard(
    puzzle: PuzzleDefinition,
    isCurrent: Boolean,
    isToday: Boolean,
    isPublished: Boolean,
    savedState: SavedPuzzleState?,
    onClick: () -> Unit
) {
    val gridleColors = LocalGridleColors.current
    val status = savedState?.status ?: PuzzleStatus.IN_PROGRESS
    val isWon = status == PuzzleStatus.WON
    val isStarted = savedState != null && (savedState.checksUsed > 0 || savedState.gridLetters.isNotEmpty())
    val tierColor = difficultyLevelColor(
        puzzle.difficultyLevel,
        gridleColors.wordleGreen,
        gridleColors.hintGold,
        gridleColors.warning
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isPublished) 1f else 0.62f)
            .clickable(enabled = isPublished, onClick = onClick)
            .testTag("archive_puzzle_${puzzle.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isCurrent || isToday) 2.dp else 1.dp,
            color = when {
                isCurrent -> gridleColors.wordleGreen
                isToday -> tierColor
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        tonalElevation = if (isCurrent || isToday) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MiniGridThumbnail(
                puzzle = puzzle,
                lockedCells = if (isPublished) savedState?.lockedCells.orEmpty() else emptySet()
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = PuzzleCatalog.formatPublishDate(puzzle),
                        style = MaterialTheme.typography.labelMedium,
                        color = gridleColors.mutedInk
                    )
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = tierColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "Lv ${puzzle.difficultyLevel} · ${PuzzleCatalog.tierDescription(puzzle.difficultyLevel)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (isToday) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = gridleColors.wordleGreen
                        ) {
                            Text(
                                text = "TODAY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = gridleColors.onFeedback,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = if (isPublished) puzzle.title else "${puzzle.dayOfWeekName} Edition",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!isPublished) {
                    Text(
                        text = "Publishes ${PuzzleCatalog.formatPublishDate(puzzle)} · ${puzzle.clues.size} clues",
                        style = MaterialTheme.typography.bodySmall,
                        color = gridleColors.mutedInk
                    )
                } else if (savedState != null && isStarted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = gridleColors.mutedInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = formatTimer(savedState.elapsedSeconds),
                                style = MaterialTheme.typography.labelSmall,
                                color = gridleColors.mutedInk
                            )
                        }
                        Text(
                            text = "${savedState.checksUsed} wrong",
                            style = MaterialTheme.typography.labelSmall,
                            color = gridleColors.mutedInk
                        )
                    }
                } else {
                    Text(
                        text = "${puzzle.clues.size} clues",
                        style = MaterialTheme.typography.bodySmall,
                        color = gridleColors.mutedInk
                    )
                }
            }

            when {
                !isPublished -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked until ${PuzzleCatalog.formatPublishDate(puzzle)}",
                                tint = gridleColors.mutedInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                isWon -> {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.label_solved),
                        tint = gridleColors.wordleGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }

                else -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) gridleColors.wordleGreen else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play ${puzzle.title}",
                                tint = if (isCurrent) gridleColors.onFeedback
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniGridThumbnail(
    puzzle: PuzzleDefinition,
    lockedCells: Set<CellKey>
) {
    val gridleColors = LocalGridleColors.current

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(gridleColors.gridFrame)
            .padding(2.dp),
        verticalArrangement = Arrangement.spacedBy(1.5.dp)
    ) {
        for (r in 0 until puzzle.size) {
            Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                for (c in 0 until puzzle.size) {
                    val cell = CellKey(r, c)
                    val color = when {
                        puzzle.isBlack(r, c) -> gridleColors.blackSquare
                        cell in lockedCells -> gridleColors.wordleGreen
                        else -> gridleColors.tileSurface
                    }
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(color)
                    )
                }
            }
        }
    }
}
