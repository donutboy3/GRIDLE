package com.example.data.online

import android.content.Context
import com.example.R
import com.example.data.model.PuzzleDefinition
import com.example.data.model.PuzzleStatus
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class OnlineRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeMyProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getMyProfile(userId: String): Result<UserProfile?> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val snap = db.collection("users").document(userId).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun savePlayerName(rawName: String, hasExistingProfile: Boolean): Result<String> {
        val cleanName = rawName.trim().take(24)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
        }
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            if (hasExistingProfile) {
                docRef.update(
                    mapOf(
                        "playerName" to cleanName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "playerName" to cleanName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(cleanName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (hasExistingProfile) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun postGameResult(
        playerName: String,
        puzzle: PuzzleDefinition,
        status: PuzzleStatus,
        checksUsed: Int,
        hintsUsed: Int,
        elapsedSeconds: Int,
        solvedCells: Int,
        zenMode: Boolean
    ): Result<String> {
        var docPath = "game_results"
        return try {
            val uid = requireUserId()
            val cleanName = playerName.trim().take(24)
            require(cleanName.length >= 2) { "Player name must be at least 2 characters." }
            val allowedStatus = when (status) {
                PuzzleStatus.WON -> "WON"
                PuzzleStatus.GAVE_UP -> "GAVE_UP"
                else -> "LOST"
            }
            val totalCells = puzzle.whiteCells.size.coerceIn(1, 25)
            val safeSolved = solvedCells.coerceIn(0, totalCells)

            val docRef = db.collection("game_results").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "playerName" to cleanName,
                "puzzleId" to puzzle.id.coerceIn(1, 100),
                "puzzleTitle" to puzzle.title.take(40),
                "status" to allowedStatus,
                "checksUsed" to checksUsed.coerceIn(0, 500),
                "hintsUsed" to hintsUsed.coerceIn(0, 50),
                "elapsedSeconds" to elapsedSeconds.coerceIn(0, 86400),
                "solvedCells" to safeSolved,
                "totalCells" to totalCells,
                "zenMode" to zenMode,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observePublicFeed(currentUserId: String): Flow<List<OnlineGameResult>> = flow {
        val path = "game_results"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OnlineGameResult::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter {
                        (it.createdAt?.toDate()?.time ?: 0L) >= com.example.data.PuzzleCatalog.STATS_RESET_EPOCH_MS
                    }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                        .take(100)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun deleteMyResult(resultId: String): Result<Unit> {
        var docPath = "game_results/$resultId"
        return try {
            requireUserId()
            require(resultId.isNotBlank()) { "Result ID must not be blank." }
            val docRef = db.collection("game_results").document(resultId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
