package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AppLanguage
import com.example.data.model.FinancialGoals
import com.example.data.model.FuturePlan
import com.example.data.model.FutureReport
import com.example.data.model.LifestyleGoals
import com.example.data.model.TimelineMilestone
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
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
import java.util.UUID

class FirestoreRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/profile/info"
        emitAll(
            db.collection("users").document(uid).collection("profile").document("info")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/info"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("profile").document("info")
            docPath = ref.path
            val existing = ref.get().await()
            val cleanLang = AppLanguage.fromCode(profile.language).code
            val cleanAge = profile.age.coerceIn(5, 120)
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "fullName" to profile.fullName.take(100),
                    "age" to cleanAge,
                    "location" to profile.location.take(100),
                    "currentStage" to profile.currentStage.take(60),
                    "dreamHeadline" to profile.dreamHeadline.take(160),
                    "language" to cleanLang,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profile.email?.take(120)?.let { updates["email"] = it }
                ref.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "fullName" to profile.fullName.take(100),
                    "age" to cleanAge,
                    "location" to profile.location.take(100),
                    "currentStage" to profile.currentStage.take(60),
                    "dreamHeadline" to profile.dreamHeadline.take(160),
                    "language" to cleanLang,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                profile.email?.take(120)?.let { payload["email"] = it }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observePlans(): Flow<List<FuturePlan>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/plans"
        emitAll(
            db.collection("users").document(uid).collection("plans")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        documentToPlan(doc)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun savePlan(plan: FuturePlan): Result<FuturePlan> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/plans"
        return try {
            val uid = requireUserId()
            val planId = sanitizeDocId(plan.id.ifBlank { "plan_${UUID.randomUUID().toString().replace("-", "").take(12)}" })
            val ref = db.collection("users").document(uid).collection("plans").document(planId)
            docPath = ref.path
            val prepared = plan.copy(id = planId, userId = uid).withRecalculatedCompletion()
            val existing = ref.get().await()
            val mutableFields = planMutableMap(prepared)
            if (existing.exists()) {
                ref.update(mutableFields).await()
            } else {
                val createPayload = mutableFields.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createPayload).await()
            }
            Result.success(prepared)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setActivePlan(planId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/plans/$planId"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("plans")
            docPath = col.path
            val docs = col.get().await()
            val batch = db.batch()
            docs.documents.forEach { doc ->
                val shouldActivate = doc.id == planId
                batch.update(
                    doc.reference,
                    mapOf("active" to shouldActivate, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePlan(planId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/plans/$planId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("plans").document(sanitizeDocId(planId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeReports(): Flow<List<FutureReport>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/reports"
        emitAll(
            db.collection("users").document(uid).collection("reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc -> documentToReport(doc) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveReport(report: FutureReport): Result<FutureReport> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reports"
        return try {
            val uid = requireUserId()
            val reportId = sanitizeDocId(report.id.ifBlank { "rep_${UUID.randomUUID().toString().replace("-", "").take(12)}" })
            val ref = db.collection("users").document(uid).collection("reports").document(reportId)
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "planId" to report.planId.ifBlank { "default" }.take(128),
                "planTitle" to report.planTitle.ifBlank { "Future Plan" }.take(80),
                "language" to AppLanguage.fromCode(report.language).code,
                "visionTitle" to report.visionTitle.ifBlank { "Future Vision" }.take(160),
                "executiveSummary" to report.executiveSummary.ifBlank { "Personalized roadmap." }.take(3000),
                "careerRoadmap" to report.careerRoadmap.take(15).map { it.take(300) },
                "educationSteps" to report.educationSteps.take(15).map { it.take(300) },
                "financialStrategy" to report.financialStrategy.take(2500),
                "lifestyleInsight" to report.lifestyleInsight.take(2500),
                "actionChecklist" to report.actionChecklist.take(15).map { it.take(250) },
                "readinessScore" to report.readinessScore.coerceIn(0, 100),
                "modelUsed" to report.modelUsed.take(80),
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(report.copy(id = reportId, userId = uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReport(reportId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reports/$reportId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("reports").document(sanitizeDocId(reportId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun planMutableMap(plan: FuturePlan): Map<String, Any> = mapOf(
        "title" to plan.title.ifBlank { "My Future Plan" }.take(80),
        "targetYear" to plan.targetYear.coerceIn(2025, 2070),
        "active" to plan.active,
        "tenthBoard" to plan.tenthBoard.take(50),
        "tenthStream" to plan.tenthStream.take(80),
        "tenthTargetScore" to plan.tenthTargetScore.coerceIn(0, 100),
        "tenthSubjects" to plan.tenthSubjects.take(12).map { it.take(40) },
        "educationPath" to plan.educationPath.take(80),
        "educationRegion" to plan.educationRegion.take(60),
        "entranceExam" to plan.entranceExam.take(80),
        "learningMode" to plan.learningMode.take(50),
        "careerTrack" to plan.careerTrack.take(80),
        "careerFocus" to plan.careerFocus.take(100),
        "answers" to plan.answers.entries.take(80).associate { it.key.take(16) to it.value.take(40) },
        "lifestyle" to plan.lifestyle.toMap(),
        "financial" to plan.financial.toMap(),
        "timeline" to plan.timeline.take(25).map { it.toMap() },
        "completionPercent" to plan.completionPercent.coerceIn(0, 100),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    @Suppress("UNCHECKED_CAST")
    private fun documentToPlan(doc: DocumentSnapshot): FuturePlan? {
        val data = doc.data ?: return null
        val subjects = (data["tenthSubjects"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val answersRaw = data["answers"] as? Map<*, *>
        val answers = answersRaw?.entries?.mapNotNull { (k, v) ->
            val ks = k as? String
            val vs = v as? String
            if (ks != null && vs != null) ks to vs else null
        }?.toMap() ?: emptyMap()
        val lifestyleMap = data["lifestyle"] as? Map<String, Any?>
        val financialMap = data["financial"] as? Map<String, Any?>
        val timelineRaw = data["timeline"] as? List<*>
        val timeline = timelineRaw?.mapNotNull { item ->
            (item as? Map<String, Any?>)?.let { TimelineMilestone.fromMap(it) }
        } ?: emptyList()
        val updatedTs = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

        return FuturePlan(
            id = doc.id,
            userId = data["userId"] as? String ?: "",
            title = data["title"] as? String ?: "My Future Plan",
            targetYear = (data["targetYear"] as? Number)?.toInt() ?: 2035,
            active = data["active"] as? Boolean ?: false,
            tenthBoard = data["tenthBoard"] as? String ?: "",
            tenthStream = data["tenthStream"] as? String ?: "",
            tenthTargetScore = (data["tenthTargetScore"] as? Number)?.toInt() ?: 90,
            tenthSubjects = subjects,
            educationPath = data["educationPath"] as? String ?: "",
            educationRegion = data["educationRegion"] as? String ?: "",
            entranceExam = data["entranceExam"] as? String ?: "",
            learningMode = data["learningMode"] as? String ?: "",
            careerTrack = data["careerTrack"] as? String ?: "",
            careerFocus = data["careerFocus"] as? String ?: "",
            answers = answers,
            lifestyle = LifestyleGoals.fromMap(lifestyleMap),
            financial = FinancialGoals.fromMap(financialMap),
            timeline = timeline,
            completionPercent = (data["completionPercent"] as? Number)?.toInt() ?: 0,
            updatedAtMillis = updatedTs?.toDate()?.time ?: System.currentTimeMillis()
        )
    }

    private fun documentToReport(doc: DocumentSnapshot): FutureReport? {
        val data = doc.data ?: return null
        val createdTs = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?: Timestamp.now()
        return FutureReport(
            id = doc.id,
            userId = data["userId"] as? String ?: "",
            planId = data["planId"] as? String ?: "",
            planTitle = data["planTitle"] as? String ?: "",
            language = data["language"] as? String ?: AppLanguage.ENGLISH.code,
            visionTitle = data["visionTitle"] as? String ?: "",
            executiveSummary = data["executiveSummary"] as? String ?: "",
            careerRoadmap = (data["careerRoadmap"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            educationSteps = (data["educationSteps"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            financialStrategy = data["financialStrategy"] as? String ?: "",
            lifestyleInsight = data["lifestyleInsight"] as? String ?: "",
            actionChecklist = (data["actionChecklist"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            readinessScore = (data["readinessScore"] as? Number)?.toInt() ?: 0,
            modelUsed = data["modelUsed"] as? String ?: "",
            createdAtMillis = createdTs.toDate().time
        )
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128).ifBlank { "id_${System.currentTimeMillis()}" }
}
