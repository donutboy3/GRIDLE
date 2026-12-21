package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.online.FeedUiState
import com.example.data.online.OnlineGameResult
import com.example.ui.components.formatTimer
import com.example.ui.theme.LocalGridleColors
import com.google.firebase.Timestamp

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
    var filterCurrentPuzzle by remember { mutableStateOf(false) }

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
                        text = "Live Stats Feed",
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !filterCurrentPuzzle,
                            onClick = { filterCurrentPuzzle = false },
                            label = { Text("All Puzzles") },
                            modifier = Modifier.testTag("feed_filter_all")
                        )
                        FilterChip(
                            selected = filterCurrentPuzzle,
                            onClick = { filterCurrentPuzzle = true },
                            label = { Text("Puzzle #$currentPuzzleId") },
                            modifier = Modifier.testTag("feed_filter_current")
                        )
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
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = gridleColors.wordleGreen,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Join the Live Stats Feed",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "You're playing as \"anonymous\". Sign in with Google to claim your own display name, see everyone's scores, and post your game stats live.",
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
                        val visibleItems = remember(feedState.items, filterCurrentPuzzle, currentPuzzleId) {
                            if (filterCurrentPuzzle) {
                                feedState.items.filter { it.puzzleId.toInt() == currentPuzzleId }
                            } else {
                                feedState.items
                            }
                        }

                        if (visibleItems.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = gridleColors.mutedInk,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No games posted yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Complete a puzzle or tap Give Up to post the first score!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = gridleColors.mutedInk,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(visibleItems, key = { it.id.ifBlank { "${it.userId}_${it.puzzleId}_${it.elapsedSeconds}" } }) { entry ->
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatChip("Time", formatTimer(result.elapsedSeconds.toInt()))
                MiniStatChip("Checks", result.checksUsed.toString())
                MiniStatChip("Cells", "${result.solvedCells}/${result.totalCells}")
                if (result.hintsUsed > 0L) {
                    MiniStatChip("Hints", result.hintsUsed.toString())
                }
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
