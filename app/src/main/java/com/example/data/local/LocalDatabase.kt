package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.FinancialGoals
import com.example.data.model.FuturePlan
import com.example.data.model.FutureReport
import com.example.data.model.LifestyleGoals
import com.example.data.model.TimelineMilestone
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "guest_profile")
data class GuestProfileEntity(
    @PrimaryKey val id: String = "info",
    val fullName: String = "Explorer",
    val age: Int = 16,
    val location: String = "Kerala",
    val currentStage: String = "10th Class",
    val dreamHeadline: String = "Building my best future.",
    val language: String = AppLanguage.ENGLISH.code,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "guest_plans")
data class GuestPlanEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetYear: Int,
    val active: Boolean,
    val tenthBoard: String,
    val tenthStream: String,
    val tenthTargetScore: Int,
    val tenthSubjectsJson: String,
    val educationPath: String,
    val educationRegion: String,
    val entranceExam: String,
    val learningMode: String,
    val careerTrack: String,
    val careerFocus: String,
    val answersJson: String,
    val lifestyleJson: String,
    val financialJson: String,
    val timelineJson: String,
    val completionPercent: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "guest_reports")
data class GuestReportEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val planTitle: String,
    val language: String,
    val visionTitle: String,
    val executiveSummary: String,
    val careerRoadmapJson: String,
    val educationStepsJson: String,
    val financialStrategy: String,
    val lifestyleInsight: String,
    val actionChecklistJson: String,
    val readinessScore: Int,
    val modelUsed: String,
    val createdAtMillis: Long
)

@Dao
interface GuestDao {
    @Query("SELECT * FROM guest_profile WHERE id = 'info' LIMIT 1")
    fun observeProfile(): Flow<GuestProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: GuestProfileEntity)

    @Query("SELECT * FROM guest_plans ORDER BY updatedAtMillis DESC")
    fun observePlans(): Flow<List<GuestPlanEntity>>

    @Query("SELECT * FROM guest_plans")
    suspend fun getAllPlansOnce(): List<GuestPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: GuestPlanEntity)

    @Query("UPDATE guest_plans SET active = CASE WHEN id = :activeId THEN 1 ELSE 0 END")
    suspend fun setActivePlan(activeId: String)

    @Query("DELETE FROM guest_plans WHERE id = :planId")
    suspend fun deletePlan(planId: String)

    @Query("SELECT * FROM guest_reports ORDER BY createdAtMillis DESC")
    fun observeReports(): Flow<List<GuestReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: GuestReportEntity)

    @Query("DELETE FROM guest_reports WHERE id = :reportId")
    suspend fun deleteReport(reportId: String)

    @Query("DELETE FROM guest_plans")
    suspend fun clearPlans()

    @Query("DELETE FROM guest_reports")
    suspend fun clearReports()

    @Query("DELETE FROM guest_profile")
    suspend fun clearProfile()
}

@Database(
    entities = [GuestProfileEntity::class, GuestPlanEntity::class, GuestReportEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FutureMapLocalDatabase : RoomDatabase() {
    abstract fun guestDao(): GuestDao

    companion object {
        @Volatile
        private var INSTANCE: FutureMapLocalDatabase? = null

        fun getInstance(context: Context): FutureMapLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FutureMapLocalDatabase::class.java,
                    "future_map_guest.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}

// Local Entity <-> Domain Model Mappers
fun GuestProfileEntity.toDomain(): UserProfile = UserProfile(
    userId = "guest",
    fullName = fullName,
    age = age,
    location = location,
    currentStage = currentStage,
    dreamHeadline = dreamHeadline,
    language = language
)

fun UserProfile.toEntity(): GuestProfileEntity = GuestProfileEntity(
    id = "info",
    fullName = fullName,
    age = age,
    location = location,
    currentStage = currentStage,
    dreamHeadline = dreamHeadline,
    language = language,
    updatedAtMillis = System.currentTimeMillis()
)

fun FuturePlan.toEntity(): GuestPlanEntity = GuestPlanEntity(
    id = id,
    title = title,
    targetYear = targetYear,
    active = active,
    tenthBoard = tenthBoard,
    tenthStream = tenthStream,
    tenthTargetScore = tenthTargetScore,
    tenthSubjectsJson = JSONArray(tenthSubjects).toString(),
    educationPath = educationPath,
    educationRegion = educationRegion,
    entranceExam = entranceExam,
    learningMode = learningMode,
    careerTrack = careerTrack,
    careerFocus = careerFocus,
    answersJson = JSONObject(answers).toString(),
    lifestyleJson = JSONObject(lifestyle.toMap()).toString(),
    financialJson = JSONObject(financial.toMap()).toString(),
    timelineJson = JSONArray(timeline.map { JSONObject(it.toMap()) }).toString(),
    completionPercent = completionPercent,
    updatedAtMillis = updatedAtMillis
)

fun GuestPlanEntity.toDomain(): FuturePlan {
    val subjects = parseStringList(tenthSubjectsJson)
    val answersMap = parseStringMap(answersJson)
    val lifestyleMap = parseAnyMap(lifestyleJson)
    val financialMap = parseAnyMap(financialJson)
    val timelineList = parseTimelineList(timelineJson)
    return FuturePlan(
        id = id,
        userId = "guest",
        title = title,
        targetYear = targetYear,
        active = active,
        tenthBoard = tenthBoard,
        tenthStream = tenthStream,
        tenthTargetScore = tenthTargetScore,
        tenthSubjects = subjects,
        educationPath = educationPath,
        educationRegion = educationRegion,
        entranceExam = entranceExam,
        learningMode = learningMode,
        careerTrack = careerTrack,
        careerFocus = careerFocus,
        answers = answersMap,
        lifestyle = LifestyleGoals.fromMap(lifestyleMap),
        financial = FinancialGoals.fromMap(financialMap),
        timeline = timelineList,
        completionPercent = completionPercent,
        updatedAtMillis = updatedAtMillis
    )
}

fun FutureReport.toEntity(): GuestReportEntity = GuestReportEntity(
    id = id,
    planId = planId,
    planTitle = planTitle,
    language = language,
    visionTitle = visionTitle,
    executiveSummary = executiveSummary,
    careerRoadmapJson = JSONArray(careerRoadmap).toString(),
    educationStepsJson = JSONArray(educationSteps).toString(),
    financialStrategy = financialStrategy,
    lifestyleInsight = lifestyleInsight,
    actionChecklistJson = JSONArray(actionChecklist).toString(),
    readinessScore = readinessScore,
    modelUsed = modelUsed,
    createdAtMillis = createdAtMillis
)

fun GuestReportEntity.toDomain(): FutureReport = FutureReport(
    id = id,
    userId = "guest",
    planId = planId,
    planTitle = planTitle,
    language = language,
    visionTitle = visionTitle,
    executiveSummary = executiveSummary,
    careerRoadmap = parseStringList(careerRoadmapJson),
    educationSteps = parseStringList(educationStepsJson),
    financialStrategy = financialStrategy,
    lifestyleInsight = lifestyleInsight,
    actionChecklist = parseStringList(actionChecklistJson),
    readinessScore = readinessScore,
    modelUsed = modelUsed,
    createdAtMillis = createdAtMillis
)

private fun parseStringList(json: String): List<String> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).map { arr.optString(it) }
} catch (_: Exception) {
    emptyList()
}

private fun parseStringMap(json: String): Map<String, String> = try {
    val obj = JSONObject(json)
    buildMap {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            put(k, obj.optString(k))
        }
    }
} catch (_: Exception) {
    emptyMap()
}

private fun parseAnyMap(json: String): Map<String, Any?> = try {
    val obj = JSONObject(json)
    buildMap {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            put(k, obj.opt(k))
        }
    }
} catch (_: Exception) {
    emptyMap()
}

private fun parseTimelineList(json: String): List<TimelineMilestone> = try {
    val arr = JSONArray(json)
    (0 until arr.length()).mapNotNull { idx ->
        val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
        TimelineMilestone(
            milestoneId = obj.optString("milestoneId", "m$idx"),
            year = obj.optInt("year", 2027),
            phase = obj.optString("phase", "short_term"),
            title = obj.optString("title", ""),
            description = obj.optString("description", ""),
            completed = obj.optBoolean("completed", false)
        )
    }
} catch (_: Exception) {
    emptyList()
}
