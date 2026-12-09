package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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

class StudyompRepository(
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

    private fun <T> Flow<T>.logFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeProfile(userId: String): Flow<UserStudyProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserStudyProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeCustomMaterials(userId: String): Flow<List<CustomStudyMaterial>> = flow {
        val path = "users/$userId/custom_materials"
        emitAll(
            db.collection("users").document(userId).collection("custom_materials")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomStudyMaterial::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observePracticeReports(userId: String): Flow<List<PracticeReport>> = flow {
        val path = "users/$userId/practice_reports"
        emitAll(
            db.collection("users").document(userId).collection("practice_reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PracticeReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeSearchHistory(userId: String): Flow<List<SearchHistoryEntry>> = flow {
        val path = "users/$userId/search_history"
        emitAll(
            db.collection("users").document(userId).collection("search_history")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SearchHistoryEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeAiNotes(userId: String): Flow<List<AiSavedResource>> = flow {
        val path = "users/$userId/ai_notes"
        emitAll(
            db.collection("users").document(userId).collection("ai_notes")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AiSavedResource::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun ensureProfileInitialized(defaultDisplayName: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = defaultDisplayName.trim().ifBlank { "Scholar" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "selectedClass" to 10,
                    "selectedBoard" to "NCERT",
                    "dailyGoalMinutes" to 45,
                    "dailyGoalQuestions" to 20,
                    "minutesStudiedToday" to 0,
                    "questionsSolvedToday" to 0,
                    "streakDays" to 1,
                    "preferredLanguage" to StudyLanguage.BILINGUAL.code,
                    "darkThemePreferred" to true,
                    "dashboardSections" to DashboardSection.entries.map { it.key },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val mutable = fields.toMutableMap()
            mutable["updatedAt"] = FieldValue.serverTimestamp()
            docRef.update(mutable).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomMaterial(
        board: String,
        classLevel: Int,
        subjectName: String,
        chapterTitle: String,
        topicTitle: String,
        materialType: MaterialType,
        title: String,
        hindiTitle: String,
        content: String,
        sourceLabel: String
    ): Result<Unit> {
        var docPath = "users/unknown/custom_materials"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("custom_materials").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "board" to board.trim().ifBlank { "NCERT" }.take(50),
                "classLevel" to classLevel.coerceIn(6, 12),
                "subjectName" to subjectName.trim().ifBlank { "General" }.take(80),
                "chapterTitle" to chapterTitle.trim().ifBlank { "Custom Chapter" }.take(120),
                "topicTitle" to topicTitle.trim().ifBlank { "Overview" }.take(120),
                "materialType" to materialType.code,
                "title" to title.trim().take(160),
                "hindiTitle" to hindiTitle.trim().take(160),
                "content" to content.trim().take(4000),
                "sourceLabel" to sourceLabel.trim().ifBlank { "User Verified Material" }.take(160),
                "bookmarked" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleMaterialBookmark(materialId: String, bookmarked: Boolean): Result<Unit> {
        var docPath = "users/unknown/custom_materials/$materialId"
        return try {
            val uid = requireUserId()
            require(materialId.isNotBlank()) { "Material ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("custom_materials").document(materialId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "bookmarked" to bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomMaterial(materialId: String): Result<Unit> {
        var docPath = "users/unknown/custom_materials/$materialId"
        return try {
            val uid = requireUserId()
            require(materialId.isNotBlank()) { "Material ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("custom_materials").document(materialId)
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

    suspend fun savePracticeReport(
        subjectName: String,
        chapterTitle: String,
        mode: String,
        difficulty: DifficultyLevel,
        questionType: String,
        totalQuestions: Int,
        correctCount: Int,
        durationSeconds: Int,
        weakTopics: List<String>
    ): Result<Unit> {
        var docPath = "users/unknown/practice_reports"
        return try {
            val uid = requireUserId()
            val safeTotal = totalQuestions.coerceIn(1, 100)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val accuracy = ((safeCorrect.toFloat() / safeTotal.toFloat()) * 100f).toInt().coerceIn(0, 100)
            val docRef = db.collection("users").document(uid).collection("practice_reports").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subjectName" to subjectName.trim().ifBlank { "Mixed" }.take(80),
                "chapterTitle" to chapterTitle.trim().ifBlank { "Practice Set" }.take(120),
                "mode" to mode.trim().ifBlank { "Practice" }.take(60),
                "difficulty" to difficulty.label,
                "questionType" to questionType.trim().ifBlank { "MCQ" }.take(60),
                "totalQuestions" to safeTotal,
                "correctCount" to safeCorrect,
                "accuracyPercent" to accuracy,
                "durationSeconds" to durationSeconds.coerceIn(0, 86400),
                "weakTopics" to weakTopics.take(10).map { it.take(120) },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Increment today's solved questions and minutes atomically
            val addedMinutes = (durationSeconds / 60).coerceAtLeast(1)
            db.collection("users").document(uid).update(
                mapOf(
                    "questionsSolvedToday" to FieldValue.increment(safeTotal.toLong()),
                    "minutesStudiedToday" to FieldValue.increment(addedMinutes.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordSearchHistory(query: String, category: String): Result<Unit> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return Result.success(Unit)
        var docPath = "users/unknown/search_history"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("search_history").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "query" to trimmed.take(120),
                "category" to category.trim().ifBlank { "All" }.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSearchHistory(historyId: String): Result<Unit> {
        var docPath = "users/unknown/search_history/$historyId"
        return try {
            val uid = requireUserId()
            require(historyId.isNotBlank()) { "History ID must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("search_history").document(historyId)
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

    suspend fun saveAiResource(
        title: String,
        subjectName: String,
        promptText: String,
        responseText: String,
        language: StudyLanguage
    ): Result<Unit> {
        var docPath = "users/unknown/ai_notes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("ai_notes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().ifBlank { "AI Study Note" }.take(160),
                "subjectName" to subjectName.trim().ifBlank { "General" }.take(80),
                "promptText" to promptText.trim().ifBlank { "Study Prompt" }.take(500),
                "responseText" to responseText.trim().take(8000),
                "language" to language.code,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
