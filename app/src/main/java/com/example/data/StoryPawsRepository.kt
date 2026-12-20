package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StoryPawsRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to save progress.")

    private fun handleStreamError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(uid: String, defaultDisplayName: String?): Result<Unit> {
        val docPath = "users/$uid"
        return try {
            val activeUid = requireUserId()
            require(activeUid == uid) { "Account mismatch while creating profile." }
            val docRef = db.collection("users").document(activeUid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeNick = defaultDisplayName
                    ?.substringBefore(" ")
                    ?.trim()
                    ?.take(16)
                    ?.ifBlank { "Little Reader" }
                    ?: "Little Reader"
                val payload = mapOf(
                    "userId" to activeUid,
                    "nickname" to safeNick,
                    "childAge" to 0L,
                    "onboardingDone" to false,
                    "avatarAnimal" to AvatarAnimal.FOX.name,
                    "avatarBg" to "SUNSHINE",
                    "avatarAccessory" to AvatarAccessory.EXPLORER_HAT.name,
                    "avatarFrame" to AvatarFrame.CLASSIC.name,
                    "petSpecies" to PetSpecies.DRAGON.name,
                    "petName" to PetSpecies.DRAGON.defaultName,
                    "petXp" to 20L,
                    "petHappiness" to 85L,
                    "stars" to 30L,
                    "currentStreak" to 0L,
                    "bestStreak" to 0L,
                    "lastReadDate" to "",
                    "dailyMinutesGoal" to 10L,
                    "todayMinutes" to 0L,
                    "totalMinutes" to 0L,
                    "lessonsCompleted" to 0L,
                    "chatTurnsCount" to 0L,
                    "cheersGiven" to 0L,
                    "themeChanges" to 0L,
                    "earnedBadges" to emptyList<String>(),
                    "themeId" to AppThemeId.MEADOW.name,
                    "darkMode" to false,
                    "autoVoice" to false,
                    "voiceId" to VoiceOption.KORE.name,
                    "clubhousePosting" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uid"
        return try {
            val activeUid = requireUserId()
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(activeUid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTheme(profile: UserProfile, themeId: AppThemeId, darkMode: Boolean): Result<List<String>> {
        val nextThemeChanges = if (profile.themeId != themeId.name) profile.themeChanges + 1L else profile.themeChanges
        val nextBadges = computeNextBadges(
            existing = profile.earnedBadges,
            lessonsCompleted = profile.lessonsCompleted,
            chatTurnsCount = profile.chatTurnsCount,
            currentStreak = profile.currentStreak,
            stars = profile.stars,
            petXp = profile.petXp,
            themeChanges = nextThemeChanges,
            cheersGiven = profile.cheersGiven
        )
        val result = updateProfileFields(
            mapOf(
                "themeId" to themeId.name,
                "darkMode" to darkMode,
                "themeChanges" to nextThemeChanges.coerceAtMost(10000L),
                "earnedBadges" to nextBadges
            )
        )
        return result.map { nextBadges.filter { it !in profile.earnedBadges } }
    }

    suspend fun updateVoice(voice: VoiceOption): Result<Unit> =
        updateProfileFields(mapOf("voiceId" to voice.name))

    suspend fun completeOnboarding(
        nickname: String,
        childAge: Int,
        animal: AvatarAnimal
    ): Result<Unit> {
        val cleanNick = nickname.trim().take(20).ifBlank { "Little Reader" }
        val cleanAge = childAge.coerceIn(3, 12).toLong()
        return updateProfileFields(
            mapOf(
                "nickname" to cleanNick,
                "childAge" to cleanAge,
                "onboardingDone" to true,
                "avatarAnimal" to animal.name
            )
        )
    }

    suspend fun updateAvatar(
        nickname: String,
        childAge: Int,
        animal: AvatarAnimal,
        bg: String,
        accessory: AvatarAccessory,
        frame: AvatarFrame
    ): Result<Unit> {
        val cleanNick = nickname.trim().take(20).ifBlank { "Little Reader" }
        val cleanAge = childAge.coerceIn(0, 18).toLong()
        return updateProfileFields(
            mapOf(
                "nickname" to cleanNick,
                "childAge" to cleanAge,
                "avatarAnimal" to animal.name,
                "avatarBg" to bg.take(16),
                "avatarAccessory" to accessory.name,
                "avatarFrame" to frame.name
            )
        )
    }

    suspend fun updatePetChoice(species: PetSpecies, petName: String): Result<Unit> {
        val cleanName = petName.trim().take(16).ifBlank { species.defaultName }
        return updateProfileFields(
            mapOf(
                "petSpecies" to species.name,
                "petName" to cleanName
            )
        )
    }

    suspend fun interactWithPet(
        profile: UserProfile,
        xpGain: Long,
        happinessGain: Long,
        starCost: Long
    ): Result<List<String>> {
        if (profile.stars < starCost) {
            return Result.failure(IllegalStateException("Read a story to earn more stars first!"))
        }
        val nextXp = (profile.petXp + xpGain).coerceIn(0L, 100000L)
        val nextHappiness = (profile.petHappiness + happinessGain).coerceIn(0L, 100L)
        val nextStars = (profile.stars - starCost).coerceAtLeast(0L)
        val nextBadges = computeNextBadges(
            existing = profile.earnedBadges,
            lessonsCompleted = profile.lessonsCompleted,
            chatTurnsCount = profile.chatTurnsCount,
            currentStreak = profile.currentStreak,
            stars = nextStars,
            petXp = nextXp,
            themeChanges = profile.themeChanges,
            cheersGiven = profile.cheersGiven
        )
        val res = updateProfileFields(
            mapOf(
                "petXp" to nextXp,
                "petHappiness" to nextHappiness,
                "stars" to nextStars,
                "earnedBadges" to nextBadges
            )
        )
        return res.map { nextBadges.filter { it !in profile.earnedBadges } }
    }

    suspend fun recordChatTurn(profile: UserProfile): Result<List<String>> {
        val nextTurns = (profile.chatTurnsCount + 1L).coerceAtMost(100000L)
        val nextStars = (profile.stars + 3L).coerceAtMost(1000000L)
        val nextXp = (profile.petXp + 6L).coerceAtMost(100000L)
        val nextBadges = computeNextBadges(
            existing = profile.earnedBadges,
            lessonsCompleted = profile.lessonsCompleted,
            chatTurnsCount = nextTurns,
            currentStreak = profile.currentStreak,
            stars = nextStars,
            petXp = nextXp,
            themeChanges = profile.themeChanges,
            cheersGiven = profile.cheersGiven
        )
        val res = updateProfileFields(
            mapOf(
                "chatTurnsCount" to nextTurns,
                "stars" to nextStars,
                "petXp" to nextXp,
                "earnedBadges" to nextBadges
            )
        )
        return res.map { nextBadges.filter { it !in profile.earnedBadges } }
    }

    suspend fun completeLesson(
        profile: UserProfile,
        lessonType: LessonType,
        guideName: String,
        topic: String,
        minutes: Int,
        starsEarned: Int
    ): Result<List<String>> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val lessonPath = "users/$uid/lessons"
        return try {
            val activeUid = requireUserId()
            val today = todayDateKey()
            val yesterday = yesterdayDateKey()
            val nextTodayMinutes = (
                if (profile.lastReadDate == today) profile.todayMinutes + minutes else minutes.toLong()
            ).coerceIn(0L, 300L)

            val nextStreak = when (profile.lastReadDate) {
                today -> if (profile.currentStreak == 0L) 1L else profile.currentStreak
                yesterday -> profile.currentStreak + 1L
                else -> 1L
            }.coerceAtMost(10000L)

            val nextBestStreak = maxOf(profile.bestStreak, nextStreak).coerceAtMost(10000L)
            val nextTotalMinutes = (profile.totalMinutes + minutes).coerceAtMost(100000L)
            val nextLessons = (profile.lessonsCompleted + 1L).coerceAtMost(100000L)
            val nextStars = (profile.stars + starsEarned).coerceAtMost(1000000L)
            val nextXp = (profile.petXp + (starsEarned * 2L)).coerceAtMost(100000L)
            val nextHappiness = (profile.petHappiness + 8L).coerceIn(0L, 100L)
            val nextBadges = computeNextBadges(
                existing = profile.earnedBadges,
                lessonsCompleted = nextLessons,
                chatTurnsCount = profile.chatTurnsCount,
                currentStreak = nextStreak,
                stars = nextStars,
                petXp = nextXp,
                themeChanges = profile.themeChanges,
                cheersGiven = profile.cheersGiven
            )

            val lessonDoc = db.collection("users").document(activeUid).collection("lessons").document()
            val userDoc = db.collection("users").document(activeUid)

            val batch = db.batch()
            batch.set(
                lessonDoc,
                mapOf(
                    "userId" to activeUid,
                    "lessonType" to lessonType.name,
                    "guideName" to guideName.trim().take(30).ifBlank { "StoryPaws Guide" },
                    "topic" to topic.trim().take(60).ifBlank { "Reading Adventure" },
                    "minutes" to minutes.coerceIn(1, 60).toLong(),
                    "starsEarned" to starsEarned.coerceIn(1, 100).toLong(),
                    "dateKey" to today,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userDoc,
                mapOf(
                    "lastReadDate" to today,
                    "todayMinutes" to nextTodayMinutes,
                    "totalMinutes" to nextTotalMinutes,
                    "currentStreak" to nextStreak,
                    "bestStreak" to nextBestStreak,
                    "lessonsCompleted" to nextLessons,
                    "stars" to nextStars,
                    "petXp" to nextXp,
                    "petHappiness" to nextHappiness,
                    "earnedBadges" to nextBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(nextBadges.filter { it !in profile.earnedBadges })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, lessonPath)
            Result.failure(e)
        }
    }

    fun observeLessons(uid: String): Flow<List<LessonRecord>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/lessons"
        emitAll(
            db.collection("users").document(uid).collection("lessons")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LessonRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeClubhouseMessages(uid: String): Flow<List<ClubhouseMessage>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "clubhouseMessages"
        emitAll(
            db.collection("clubhouseMessages")
                .whereEqualTo("room", "achievements")
                .whereEqualTo("moderationStatus", "APPROVED")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ClubhouseMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun postClubhouseMessage(
        profile: UserProfile,
        text: String,
        messageType: String
    ): Result<List<String>> {
        val path = "clubhouseMessages"
        return try {
            val activeUid = requireUserId()
            val cleanText = text.trim().take(200)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }
            val topBadge = profile.earnedBadges.lastOrNull()?.let { id ->
                BadgeId.entries.firstOrNull { it.id == id }?.title
            } ?: "Rising Reader"

            val docRef = db.collection("clubhouseMessages").document()
            docRef.set(
                mapOf(
                    "userId" to activeUid,
                    "senderName" to profile.nickname.take(20).ifBlank { "Reader" },
                    "senderAnimal" to profile.avatarAnimal,
                    "senderBg" to profile.avatarBg,
                    "badgeLabel" to topBadge.take(30),
                    "messageType" to if (messageType in listOf("ACHIEVEMENT", "CHEER", "CHAT")) messageType else "CHAT",
                    "text" to cleanText,
                    "room" to "achievements",
                    "moderationStatus" to "APPROVED",
                    "cheersCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val nextCheers = (profile.cheersGiven + 1L).coerceAtMost(100000L)
            val nextBadges = computeNextBadges(
                existing = profile.earnedBadges,
                lessonsCompleted = profile.lessonsCompleted,
                chatTurnsCount = profile.chatTurnsCount,
                currentStreak = profile.currentStreak,
                stars = profile.stars,
                petXp = profile.petXp,
                themeChanges = profile.themeChanges,
                cheersGiven = nextCheers
            )
            updateProfileFields(
                mapOf(
                    "cheersGiven" to nextCheers,
                    "earnedBadges" to nextBadges
                )
            )
            Result.success(nextBadges.filter { it !in profile.earnedBadges })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cheerClubhouseMessage(profile: UserProfile, messageId: String): Result<List<String>> {
        val path = "clubhouseMessages/$messageId"
        return try {
            requireUserId()
            require(messageId.isNotBlank()) { "Invalid message id." }
            db.collection("clubhouseMessages").document(messageId)
                .update(
                    mapOf(
                        "cheersCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            val nextCheers = (profile.cheersGiven + 1L).coerceAtMost(100000L)
            val nextBadges = computeNextBadges(
                existing = profile.earnedBadges,
                lessonsCompleted = profile.lessonsCompleted,
                chatTurnsCount = profile.chatTurnsCount,
                currentStreak = profile.currentStreak,
                stars = profile.stars,
                petXp = profile.petXp,
                themeChanges = profile.themeChanges,
                cheersGiven = nextCheers
            )
            updateProfileFields(
                mapOf(
                    "cheersGiven" to nextCheers,
                    "earnedBadges" to nextBadges
                )
            )
            Result.success(nextBadges.filter { it !in profile.earnedBadges })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteClubhouseMessage(messageId: String): Result<Unit> {
        val path = "clubhouseMessages/$messageId"
        return try {
            requireUserId()
            db.collection("clubhouseMessages").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
