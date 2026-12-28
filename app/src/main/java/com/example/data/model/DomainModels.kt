package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

enum class AppLanguage(val code: String, val label: String, val nativeLabel: String) {
    ENGLISH("en", "English", "English"),
    MALAYALAM("ml", "Malayalam", "മലയാളം");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

@Keep
data class AppSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val guestMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val remindersEnabled: Boolean = true,
    val glowEffectsEnabled: Boolean = true,
    val autoSaveEnabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val fullName: String = "",
    val age: Int = 16,
    val location: String = "",
    val currentStage: String = "10th Class",
    val dreamHeadline: String = "",
    val language: String = AppLanguage.ENGLISH.code,
    val email: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
data class LifestyleGoals(
    val city: String = "global_hub",
    val homeType: String = "smart_apartment",
    val vehicle: String = "electric_car",
    val travelFrequency: String = "twice_year",
    val workBalance: String = "hybrid_flex",
    val dailyRoutine: String = "deep_creator",
    val wellnessFocus: String = "fitness_mind",
    val socialCircle: String = "ambitious_builders"
) {
    fun toMap(): Map<String, String> = mapOf(
        "city" to city,
        "homeType" to homeType,
        "vehicle" to vehicle,
        "travelFrequency" to travelFrequency,
        "workBalance" to workBalance,
        "dailyRoutine" to dailyRoutine,
        "wellnessFocus" to wellnessFocus,
        "socialCircle" to socialCircle
    )

    companion object {
        fun fromMap(map: Map<String, Any?>?): LifestyleGoals {
            if (map == null) return LifestyleGoals()
            return LifestyleGoals(
                city = map["city"] as? String ?: "global_hub",
                homeType = map["homeType"] as? String ?: "smart_apartment",
                vehicle = map["vehicle"] as? String ?: "electric_car",
                travelFrequency = map["travelFrequency"] as? String ?: "twice_year",
                workBalance = map["workBalance"] as? String ?: "hybrid_flex",
                dailyRoutine = map["dailyRoutine"] as? String ?: "deep_creator",
                wellnessFocus = map["wellnessFocus"] as? String ?: "fitness_mind",
                socialCircle = map["socialCircle"] as? String ?: "ambitious_builders"
            )
        }
    }
}

@Keep
data class FinancialGoals(
    val monthlyIncomeLakhs: Int = 3, // In INR Lakhs per month (1..30)
    val savingsPercent: Int = 35, // 5..80
    val netWorth25Lakhs: Int = 15,
    val netWorth30Lakhs: Int = 80,
    val netWorth40Lakhs: Int = 350,
    val emergencyMonths: Int = 12,
    val passiveIncomeLakhs: Int = 1,
    val investmentStyle: String = "balanced_growth"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "monthlyIncomeLakhs" to monthlyIncomeLakhs,
        "savingsPercent" to savingsPercent,
        "netWorth25Lakhs" to netWorth25Lakhs,
        "netWorth30Lakhs" to netWorth30Lakhs,
        "netWorth40Lakhs" to netWorth40Lakhs,
        "emergencyMonths" to emergencyMonths,
        "passiveIncomeLakhs" to passiveIncomeLakhs,
        "investmentStyle" to investmentStyle
    )

    companion object {
        fun fromMap(map: Map<String, Any?>?): FinancialGoals {
            if (map == null) return FinancialGoals()
            return FinancialGoals(
                monthlyIncomeLakhs = (map["monthlyIncomeLakhs"] as? Number)?.toInt() ?: 3,
                savingsPercent = (map["savingsPercent"] as? Number)?.toInt() ?: 35,
                netWorth25Lakhs = (map["netWorth25Lakhs"] as? Number)?.toInt() ?: 15,
                netWorth30Lakhs = (map["netWorth30Lakhs"] as? Number)?.toInt() ?: 80,
                netWorth40Lakhs = (map["netWorth40Lakhs"] as? Number)?.toInt() ?: 350,
                emergencyMonths = (map["emergencyMonths"] as? Number)?.toInt() ?: 12,
                passiveIncomeLakhs = (map["passiveIncomeLakhs"] as? Number)?.toInt() ?: 1,
                investmentStyle = map["investmentStyle"] as? String ?: "balanced_growth"
            )
        }
    }
}

@Keep
data class TimelineMilestone(
    val milestoneId: String = UUID.randomUUID().toString().take(8),
    val year: Int = 2027,
    val phase: String = "short_term", // short_term, college, launch, peak
    val title: String = "",
    val description: String = "",
    val completed: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "milestoneId" to milestoneId,
        "year" to year,
        "phase" to phase,
        "title" to title.take(100),
        "description" to description.take(240),
        "completed" to completed
    )

    companion object {
        fun fromMap(map: Map<String, Any?>): TimelineMilestone = TimelineMilestone(
            milestoneId = map["milestoneId"] as? String ?: UUID.randomUUID().toString().take(8),
            year = (map["year"] as? Number)?.toInt() ?: 2027,
            phase = map["phase"] as? String ?: "short_term",
            title = map["title"] as? String ?: "",
            description = map["description"] as? String ?: "",
            completed = map["completed"] as? Boolean ?: false
        )
    }
}

@Keep
data class FuturePlan(
    val id: String = "",
    val userId: String = "",
    val title: String = "My 2035 Vision",
    val targetYear: Int = 2035,
    val active: Boolean = true,
    val tenthBoard: String = "",
    val tenthStream: String = "",
    val tenthTargetScore: Int = 92,
    val tenthSubjects: List<String> = emptyList(),
    val educationPath: String = "",
    val educationRegion: String = "",
    val entranceExam: String = "",
    val learningMode: String = "",
    val careerTrack: String = "",
    val careerFocus: String = "",
    val answers: Map<String, String> = emptyMap(),
    val lifestyle: LifestyleGoals = LifestyleGoals(),
    val financial: FinancialGoals = FinancialGoals(),
    val timeline: List<TimelineMilestone> = defaultTimelineMilestones(),
    val completionPercent: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun recalculateCompletion(): Int {
        var score = 0
        if (tenthBoard.isNotBlank() && tenthStream.isNotBlank()) score += 15
        if (tenthSubjects.isNotEmpty()) score += 5
        if (educationPath.isNotBlank() && educationRegion.isNotBlank()) score += 15
        if (careerTrack.isNotBlank()) score += 15
        val questionScore = ((answers.size.coerceAtMost(45) / 45f) * 30f).toInt()
        score += questionScore
        if (lifestyle.city.isNotBlank() && lifestyle.homeType.isNotBlank()) score += 10
        if (financial.monthlyIncomeLakhs > 0 && financial.savingsPercent > 0) score += 5
        if (timeline.isNotEmpty()) score += 5
        return score.coerceIn(0, 100)
    }

    fun withRecalculatedCompletion(): FuturePlan =
        copy(completionPercent = recalculateCompletion(), updatedAtMillis = System.currentTimeMillis())
}

@Keep
@IgnoreExtraProperties
data class FutureReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val planTitle: String = "",
    val language: String = AppLanguage.ENGLISH.code,
    val visionTitle: String = "",
    val executiveSummary: String = "",
    val careerRoadmap: List<String> = emptyList(),
    val educationSteps: List<String> = emptyList(),
    val financialStrategy: String = "",
    val lifestyleInsight: String = "",
    val actionChecklist: List<String> = emptyList(),
    val readinessScore: Int = 0,
    val modelUsed: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun defaultTimelineMilestones(isMalayalam: Boolean = false): List<TimelineMilestone> =
    if (isMalayalam) {
        listOf(
            TimelineMilestone("m1", 2027, "short_term", "പത്താം ക്ലാസ് വിജയം", "90%+ മാർക്കും ഇഷ്ട സ്ട്രീം തിരഞ്ഞെടുപ്പും.", false),
            TimelineMilestone("m2", 2029, "college", "പ്ലസ് ടു & എൻട്രൻസ്", "പ്രധാന പ്രവേശന പരീക്ഷയ്ക്ക് തയ്യാറെടുക്കുക.", false),
            TimelineMilestone("m3", 2033, "launch", "ബിരുദവും ആദ്യ ജോലിയും", "സ്കില്ലുകളും ഇന്റേൺഷിപ്പുകളും വഴി കരിയർ ആരംഭിക്കുക.", false),
            TimelineMilestone("m4", 2036, "peak", "സ്വപ്ന ജീവിതവും സാമ്പത്തിക സ്വാതന്ത്ര്യവും", "ലക്ഷ്യ വരുമാനവും സ്വപ്ന ജീവിതശൈലിയും നേടുക.", false)
        )
    } else {
        listOf(
            TimelineMilestone("m1", 2027, "short_term", "Ace 10th Board Exams", "Target 90%+ and lock in your dream Plus Two stream.", false),
            TimelineMilestone("m2", 2029, "college", "Entrance & Top Admission", "Crack target entrance exam and enter your chosen college.", false),
            TimelineMilestone("m3", 2033, "launch", "Graduate & Launch Career", "Complete internships, portfolio, and land your first role.", false),
            TimelineMilestone("m4", 2036, "peak", "Dream Lifestyle & Wealth Milestone", "Hit your financial independence target and ideal lifestyle.", false)
        )
    }
