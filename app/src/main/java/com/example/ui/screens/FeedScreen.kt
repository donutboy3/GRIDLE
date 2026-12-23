package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PuzzleCatalog
import com.example.data.online.FeedUiState
import com.example.data.online.OnlineGameResult
import com.example.game.GridleScorer
import com.example.ui.components.formatTimer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalGridleColors
import com.example.ui.theme.NewsprintCanvas
import com.google.firebase.Timestamp
import kotlin.math.roundToInt

private data class LeaderboardRow(
    val userId: String,
    val playerName: String,
    val totalScore: Int,
    val wins: Int,
    val played: Int,
    val winPct: Int,
    val avgChecks: Double?,
    val bestTimeSeconds: Int?,
    val avgTimeSeconds: Double?,
    val latestPuzzleStatus: String? = null,
    val bestSolvedCells: Int = 0,
    val totalCells: Int = 0,
    val avgWordles: Double? = null
)

private fun scoreForResult(result: OnlineGameResult): Int {
    val puzzle = PuzzleCatalog.getPuzzleById(result.puzzleId.toInt())
    return GridleScorer.calculateLeaderboardScore(
        difficultyLevel = puzzle.difficultyLevel,
        status = result.status,
        elapsedSeconds = result.elapsedSeconds.toInt(),
        checksUsed = result.checksUsed.toInt(),
        solvedCells = result.solvedCells.toInt(),
        zenMode = result.zenMode,
        wordlesUsed = result.hintsUsed.toInt()
    )
}

private fun buildLeaderboard(
    items: List<OnlineGameResult>,
    puzzleIdFilter: Int?
): List<LeaderboardRow> {
    if (puzzleIdFilter != null) {
        return items
            .filter { it.puzzleId.toInt() == puzzleIdFilter }
            .groupBy { it.userId }
            .map { (uid, results) ->
                val latestName = results.maxByOrNull { it.createdAt?.seconds ?: 0L }
                    ?.playerName?.ifBlank { "Player" } ?: "Player"
                val best = results.sortedWith(
                    compareByDescending<OnlineGameResult> { scoreForResult(it) }
                        .thenBy { if (it.status == "WON") 0 else 1 }
                        .thenBy { it.checksUsed }
                        .thenBy { it.elapsedSeconds }
                ).first()
                val won = best.status == "WON"
                LeaderboardRow(
                    userId = uid,
                    playerName = latestName,
                    totalScore = scoreForResult(best),
                    wins = if (won) 1 else 0,
                    played = results.size,
                    winPct = if (won) 100 else 0,
                    avgChecks = best.checksUsed.toDouble(),
                    bestTimeSeconds = best.elapsedSeconds.toInt(),
                    avgTimeSeconds = best.elapsedSeconds.toDouble(),
                    latestPuzzleStatus = best.status,
                    bestSolvedCells = best.solvedCells.toInt(),
                    totalCells = best.totalCells.toInt(),
                    avgWordles = best.hintsUsed.toDouble()
                )
            }
            .sortedWith(
                compareByDescending<LeaderboardRow> { it.totalScore }
                    .thenByDescending { it.wins }
                    .thenBy { it.avgChecks ?: Double.MAX_VALUE }
                    .thenBy { it.bestTimeSeconds ?: Int.MAX_VALUE }
            )
    }

    return items
        .groupBy { it.userId }
        .map { (uid, results) ->
            val latestName = results.maxByOrNull { it.createdAt?.seconds ?: 0L }
                ?.playerName?.ifBlank { "Player" } ?: "Player"
            // Sum each player's BEST score per puzzle so replaying doesn't inflate totals
            val bestPerPuzzle = results.groupBy { it.puzzleId.toInt() }
                .values
                .map { group -> group.maxOf { scoreForResult(it) } }
            val totalScore = bestPerPuzzle.sum()
            val winResults = results.filter { it.status == "WON" }
            val played = results.size
            val wins = winResults.size
            LeaderboardRow(
                userId = uid,
                playerName = latestName,
                totalScore = totalScore,
                wins = wins,
                played = played,
                winPct = if (played == 0) 0 else ((wins * 100.0) / played).roundToInt(),
                avgChecks = if (winResults.isEmpty()) null else winResults.map { it.checksUsed }.average(),
                bestTimeSeconds = winResults.minOfOrNull { it.elapsedSeconds.toInt() },
                avgTimeSeconds = if (winResults.isEmpty()) null else winResults.map { it.elapsedSeconds }.average(),
                avgWordles = if (winResults.isEmpty()) null else winResults.map { it.hintsUsed }.average()
            )
        }
        .sortedWith(
            compareByDescending<LeaderboardRow> { it.totalScore }
                .thenByDescending { it.wins }
                .thenBy { it.avgChecks ?: Double.MAX_VALUE }
                .thenBy { it.avgTimeSeconds ?: Double.MAX_VALUE }
        )
}

private data class WeekTab(
    val weekIndex: Int?, // null = All Time
    val label: String,
    val subtitle: String
)

private fun buildWeekTabs(items: List<OnlineGameResult>): List<WeekTab> {
    val currentWeek = PuzzleCatalog.currentWeekIndex()
    val weeks = mutableSetOf<Int>()
    for (w in 0..currentWeek) weeks.add(w)
    for (r in items) {
        val p = PuzzleCatalog.getPuzzleById(r.puzzleId.toInt())
        weeks.add(PuzzleCatalog.weekIndexForPuzzle(p))
    }
    val ordered = weeks.sortedDescending().map { w ->
        val ago = currentWeek - w
        val label = when {
            ago == 0 -> "This Week"
            ago == 1 -> "Last Week"
            ago > 1 -> "Wk ${w + 1}"
            else -> "Wk ${w + 1}"
        }
        WeekTab(
            weekIndex = w,
            label = label,
            subtitle = "Week ${w + 1} · ${PuzzleCatalog.formatWeekRange(w)}"
        )
    }
    return ordered + WeekTab(
        weekIndex = null,
        label = "All Time",
        subtitle = "All published weeks"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    feedState: FeedUiState,
    currentUserId: String,
    currentPuzzleId: Int,
    onDeleteMyResult: (String) -> Unit,
    onSignInClick: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val gridleColors = LocalGridleColors.current
    val feedItems = (feedState as? FeedUiState.Success)?.items.orEmpty()
    val weekTabs = remember(feedItems) { buildWeekTabs(feedItems) }
    var selectedWeekIdx by remember { mutableIntStateOf(0) } // 0 = This Week
    var showRecentFeed by remember { mutableStateOf(false) }
    var filterCurrentPuzzle by remember { mutableStateOf(false) }
    val safeWeekIdx = selectedWeekIdx.coerceIn(0, (weekTabs.size - 1).coerceAtLeast(0))
    val activeWeekTab = weekTabs.getOrNull(safeWeekIdx)
    val currentPuzzleWeek = remember(currentPuzzleId) {
        PuzzleCatalog.weekIndexForPuzzle(PuzzleCatalog.getPuzzleById(currentPuzzleId))
    }
    val currentPuzzleInActiveWeek = activeWeekTab?.weekIndex == null || activeWeekTab.weekIndex == currentPuzzleWeek

    Scaffold(
        containerColor = gridleColors.canvas,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = gridleColors.canvas),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("feed_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.label_live_feed),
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                if (feedState != FeedUiState.RequiresSignIn) {
                    ScrollableTabRow(
                        selectedTabIndex = safeWeekIdx,
                        containerColor = gridleColors.canvas,
                        contentColor = gridleColors.wordleGreen,
                        edgePadding = 12.dp
                    ) {
                        weekTabs.forEachIndexed { idx, tab ->
                            Tab(
                                selected = idx == safeWeekIdx,
                                onClick = {
                                    selectedWeekIdx = idx
                                    val w = tab.weekIndex
                                    if (w != null && w != currentPuzzleWeek) {
                                        filterCurrentPuzzle = false
                                    }
                                },
                                text = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (idx == safeWeekIdx) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("feed_week_tab_${tab.weekIndex ?: "all"}")
                            )
                        }
                    }

                    if (activeWeekTab != null) {
                        Text(
                            text = activeWeekTab.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = gridleColors.mutedInk,
                            modifier = Modifier.padding(start = 16.dp, top = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !showRecentFeed,
                            onClick = { showRecentFeed = false },
                            label = { Text("Leaderboard") },
                            modifier = Modifier.testTag("feed_tab_leaderboard")
                        )
                        FilterChip(
                            selected = showRecentFeed,
                            onClick = { showRecentFeed = true },
                            label = { Text("Recent Feed") },
                            modifier = Modifier.testTag("feed_tab_recent")
                        )
                        if (currentPuzzleInActiveWeek) {
                            FilterChip(
                                selected = filterCurrentPuzzle,
                                onClick = { filterCurrentPuzzle = !filterCurrentPuzzle },
                                label = { Text("Puzzle #$currentPuzzleId") },
                                modifier = Modifier.testTag("feed_filter_current")
                            )
                        }
                    }
                }

                when (feedState) {
                    FeedUiState.RequiresSignIn -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = gridleColors.wordleGreenSoft
                            ) {
                                Box(
                                    modifier = Modifier.size(60.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = gridleColors.wordleGreen,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Join the Player Leaderboard",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "You're playing as \"anonymous\". Sign in with Google to claim your own player name, climb the rankings, and post your scores live.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = gridleColors.mutedInk,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = onSignInClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 300.dp)
                                    .height(50.dp)
                                    .testTag("feed_sign_in_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = gridleColors.wordleGreen)
                            ) {
                                Text(
                                    text = stringResource(R.string.label_sign_in_google),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    FeedUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = gridleColors.wordleGreen)
                        }
                    }

                    is FeedUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = feedState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = gridleColors.warning,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    is FeedUiState.Success -> {
                        val weekFilteredItems = remember(feedState.items, activeWeekTab?.weekIndex) {
                            val targetWeek = activeWeekTab?.weekIndex
                            if (targetWeek == null) {
                                feedState.items
                            } else {
                                feedState.items.filter { entry ->
                                    val p = PuzzleCatalog.getPuzzleById(entry.puzzleId.toInt())
                                    PuzzleCatalog.weekIndexForPuzzle(p) == targetWeek
                                }
                            }
                        }

                        if (!showRecentFeed) {
                            val puzzleFilter = if (filterCurrentPuzzle && currentPuzzleInActiveWeek) currentPuzzleId else null
                            val rankings = remember(weekFilteredItems, puzzleFilter) {
                                buildLeaderboard(
                                    items = weekFilteredItems,
                                    puzzleIdFilter = puzzleFilter
                                )
                            }
                            if (rankings.isEmpty()) {
                                EmptyLeaderboardState(activeWeekTab?.label ?: "this week")
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(rankings, key = { _, row -> row.userId }) { idx, row ->
                                        LeaderboardCard(
                                            rank = idx + 1,
                                            row = row,
                                            isSinglePuzzle = puzzleFilter != null,
                                            isMine = row.userId == currentUserId
                                        )
                                    }
                                    item { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                        } else {
                            val visibleItems = remember(weekFilteredItems, filterCurrentPuzzle, currentPuzzleId, currentPuzzleInActiveWeek) {
                                if (filterCurrentPuzzle && currentPuzzleInActiveWeek) {
                                    weekFilteredItems.filter { it.puzzleId.toInt() == currentPuzzleId }
                                } else {
                                    weekFilteredItems
                                }
                            }

                            if (visibleItems.isEmpty()) {
                                EmptyLeaderboardState(activeWeekTab?.label ?: "this week")
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(
                                        visibleItems,
                                        key = { it.id.ifBlank { "${it.userId}_${it.puzzleId}_${it.elapsedSeconds}" } }
                                    ) { entry ->
                                        FeedResultCard(
                                            result = entry,
                                            isMine = entry.userId == currentUserId,
                                            onDelete = { onDeleteMyResult(entry.id) }
                                        )
                                    }
                                    item { Spacer(modifier = Modifier.height(16.dp)) }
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
private fun EmptyLeaderboardState(scopeLabel: String) {
    val gridleColors = LocalGridleColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = NewsprintCanvas,
            border = BorderStroke(2.dp, gridleColors.wordleGreen.copy(alpha = 0.35f)),
            modifier = Modifier.size(96.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.crosscheck_hockey_mascot_1798055179773),
                contentDescription = "CrossCheck hockey beaver mascot",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No games for $scopeLabel yet",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Complete a puzzle or tap Give Up to claim #1!",
            style = MaterialTheme.typography.bodySmall,
            color = gridleColors.mutedInk,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LeaderboardCard(
    rank: Int,
    row: LeaderboardRow,
    isSinglePuzzle: Boolean,
    isMine: Boolean
) {
    val gridleColors = LocalGridleColors.current
    val badgeBg = when (rank) {
        1 -> Color(0xFFD99B1E)
        2 -> Color(0xFF7B8794)
        3 -> Color(0xFFB56E3E)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isMine) 1.5.dp else 1.dp,
            color = if (isMine) gridleColors.wordleGreen.copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    color = badgeFg
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = row.playerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isMine) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = gridleColors.wordleGreenSoft
                        ) {
                            Text(
                                text = "You",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = gridleColors.wordleGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isSinglePuzzle) {
                        MiniStatChip(
                            label = if (row.wins > 0) "Solved" else "Cells",
                            value = if (row.wins > 0) "✓" else "${row.bestSolvedCells}/${row.totalCells}"
                        )
                        MiniStatChip("Wrong", "${row.avgChecks?.roundToInt() ?: 0}")
                        MiniStatChip("Wordles", "${row.avgWordles?.roundToInt() ?: 0}")
                        MiniStatChip("Time", row.bestTimeSeconds?.let(::formatTimer) ?: "—")
                    } else {
                        MiniStatChip("Wins", "${row.wins}")
                        MiniStatChip(
                            "Avg Wrong",
                            row.avgChecks?.let { String.format("%.1f", it) } ?: "—"
                        )
                        MiniStatChip(
                            "Wordles",
                            row.avgWordles?.let { String.format("%.1f", it) } ?: "—"
                        )
                        MiniStatChip("Best", row.bestTimeSeconds?.let(::formatTimer) ?: "—")
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${row.totalScore}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = gridleColors.wordleGreen
                )
                Text(
                    text = "pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = gridleColors.mutedInk
                )
            }
        }
    }
}

@Composable
private fun FeedResultCard(
    result: OnlineGameResult,
    isMine: Boolean,
    onDelete: () -> Unit
) {
    val gridleColors = LocalGridleColors.current
    val statusBg = when (result.status) {
        "WON" -> gridleColors.wordleGreen
        "GAVE_UP" -> gridleColors.hintGold
        else -> gridleColors.wordleAbsent
    }
    val statusLabel = when (result.status) {
        "WON" -> "SOLVED"
        "GAVE_UP" -> "GAVE UP"
        else -> "OUT"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isMine) 1.5.dp else 1.dp,
            color = if (isMine) gridleColors.wordleGreen.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = result.playerName.ifBlank { "Player" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isMine) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = gridleColors.wordleGreenSoft
                        ) {
                            Text(
                                text = "You",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = gridleColors.wordleGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusBg
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = gridleColors.onFeedback,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (isMine && result.id.isNotBlank()) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete posted game",
                            tint = gridleColors.mutedInk,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#${result.puzzleId} · ${result.puzzleTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = gridleColors.mutedInk
                )
                Text(
                    text = formatRelativeTime(result.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = gridleColors.mutedInk
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniStatChip("Score", "${scoreForResult(result)}")
                MiniStatChip("Time", formatTimer(result.elapsedSeconds.toInt()))
                MiniStatChip("Wrong", result.checksUsed.toString())
                MiniStatChip("Wordles", result.hintsUsed.toString())
            }
        }
    }
}

@Composable
private fun MiniStatChip(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LocalGridleColors.current.mutedInk
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun formatRelativeTime(timestamp: Timestamp?): String {
    if (timestamp == null) return "Just now"
    val diffSec = ((System.currentTimeMillis() - timestamp.toDate().time) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> "Just now"
        diffSec < 3600 -> "${diffSec / 60}m ago"
        diffSec < 86400 -> "${diffSec / 3600}h ago"
        else -> "${diffSec / 86400}d ago"
    }
}
