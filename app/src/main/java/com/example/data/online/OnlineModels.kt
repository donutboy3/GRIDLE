package com.example.data.online

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineGameResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val puzzleId: Long = 0L,
    val puzzleTitle: String = "",
    val status: String = "WON", // "WON", "GAVE_UP", "LOST"
    val checksUsed: Long = 0L,
    val hintsUsed: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val solvedCells: Long = 0L,
    val totalCells: Long = 1L,
    val zenMode: Boolean = false,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface OnlinePostState {
    data object Idle : OnlinePostState
    data object Posting : OnlinePostState
    data object Posted : OnlinePostState
    data object SignInRequired : OnlinePostState
    data class Failed(val message: String) : OnlinePostState
}

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data object RequiresSignIn : FeedUiState
    data class Success(val items: List<OnlineGameResult>) : FeedUiState
    data class Error(val message: String) : FeedUiState
}
