package com.example.data.ai

import android.util.Log
import com.example.data.content.FutureQuestionsBank
import com.example.data.content.PlanningCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.FuturePlan
import com.example.data.model.FutureReport
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FutureReportAiService"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class FutureReportAiService {

    private val reportSchema = Schema.obj(
        properties = mapOf(
            "visionTitle" to Schema.string(description = "Inspiring concise title for the user's future map (max 10 words)"),
            "executiveSummary" to Schema.string(description = "Warm, personalized 3-4 sentence overview connecting strengths, career, education, and lifestyle"),
            "careerRoadmap" to Schema.array(
                items = Schema.string(),
                description = "5 concrete chronological steps from today to achieving the chosen career"
            ),
            "educationSteps" to Schema.array(
                items = Schema.string(),
                description = "4 practical academic, entrance exam, and skill-building steps"
            ),
            "financialStrategy" to Schema.string(description = "Practical savings, investing, and income milestone strategy tailored to their target income"),
            "lifestyleInsight" to Schema.string(description = "Personalized advice balancing their dream lifestyle, wellness, and location"),
            "actionChecklist" to Schema.array(
                items = Schema.string(),
                description = "5 immediate 30-day actions the user can start this week"
            ),
            "readinessScore" to Schema.integer(description = "Realistic readiness score from 35 to 98 based on plan completeness and clarity")
        )
    )

    private fun reportConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = reportSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = reportConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = reportConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    suspend fun generateReport(
        profile: UserProfile?,
        plan: FuturePlan,
        language: AppLanguage,
        onStreamProgress: (Int) -> Unit = {}
    ): FutureReport {
        val prompt = buildPrompt(profile, plan, language)
        var usedModel = PRIMARY_MODEL_NAME

        val rawJson = try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                streamJson(primaryModel, prompt, onStreamProgress)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            usedModel = FALLBACK_MODEL_NAME
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamJson(fallbackModel, prompt, onStreamProgress)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                Log.e(TAG, "Non-transient Firebase AI failure", e)
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
            usedModel = FALLBACK_MODEL_NAME
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamJson(fallbackModel, prompt, onStreamProgress)
            }
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty report. Please try again.")
        }

        return parseReportJson(rawJson, plan, language, usedModel)
    }

    private suspend fun streamJson(
        model: GenerativeModel,
        prompt: String,
        onStreamProgress: (Int) -> Unit
    ): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onStreamProgress(buffer.length)
            }
        }
        return buffer.toString()
    }

    private fun parseReportJson(
        rawJson: String,
        plan: FuturePlan,
        language: AppLanguage,
        modelUsed: String
    ): FutureReport {
        val json = JSONObject(rawJson)
        val careerArr = json.optJSONArray("careerRoadmap")
        val eduArr = json.optJSONArray("educationSteps")
        val actionArr = json.optJSONArray("actionChecklist")

        return FutureReport(
            planId = plan.id,
            planTitle = plan.title,
            language = language.code,
            visionTitle = json.optString("visionTitle", "${plan.title} Blueprint").take(160),
            executiveSummary = json.optString("executiveSummary", "").take(3000),
            careerRoadmap = (0 until (careerArr?.length() ?: 0)).mapNotNull { careerArr?.optString(it)?.takeIf { s -> s.isNotBlank() } }.take(15),
            educationSteps = (0 until (eduArr?.length() ?: 0)).mapNotNull { eduArr?.optString(it)?.takeIf { s -> s.isNotBlank() } }.take(15),
            financialStrategy = json.optString("financialStrategy", "").take(2500),
            lifestyleInsight = json.optString("lifestyleInsight", "").take(2500),
            actionChecklist = (0 until (actionArr?.length() ?: 0)).mapNotNull { actionArr?.optString(it)?.takeIf { s -> s.isNotBlank() } }.take(15),
            readinessScore = json.optInt("readinessScore", (45 + plan.completionPercent / 2).coerceIn(35, 98)).coerceIn(0, 100),
            modelUsed = modelUsed,
            createdAtMillis = System.currentTimeMillis()
        )
    }

    private fun buildPrompt(profile: UserProfile?, plan: FuturePlan, language: AppLanguage): String {
        val langInstruction = if (language == AppLanguage.MALAYALAM) {
            "IMPORTANT: Write ALL string values in natural, clear, inspiring Malayalam (മലയാളം). Keep technical acronyms like AI, IIT, MBBS, CA, SIP in English where natural."
        } else {
            "IMPORTANT: Write ALL string values in crisp, inspiring, practical English tailored for an ambitious student/young planner."
        }

        val streamLabel = PlanningCatalog.tenthStreams.firstOrNull { it.id == plan.tenthStream }?.en ?: plan.tenthStream.ifBlank { "Undecided" }
        val eduLabel = PlanningCatalog.educationPaths.firstOrNull { it.id == plan.educationPath }?.en ?: plan.educationPath.ifBlank { "Undecided" }
        val regionLabel = PlanningCatalog.educationRegions.firstOrNull { it.id == plan.educationRegion }?.en ?: plan.educationRegion.ifBlank { "Flexible" }
        val examLabel = PlanningCatalog.entranceExams.firstOrNull { it.id == plan.entranceExam }?.en ?: plan.entranceExam.ifBlank { "Flexible" }
        val careerLabel = PlanningCatalog.careerTracks.firstOrNull { it.id == plan.careerTrack }?.en ?: plan.careerTrack.ifBlank { "Exploring" }
        val cityLabel = PlanningCatalog.lifestyleCities.firstOrNull { it.id == plan.lifestyle.city }?.en ?: plan.lifestyle.city
        val homeLabel = PlanningCatalog.lifestyleHomes.firstOrNull { it.id == plan.lifestyle.homeType }?.en ?: plan.lifestyle.homeType
        val travelLabel = PlanningCatalog.lifestyleTravel.firstOrNull { it.id == plan.lifestyle.travelFrequency }?.en ?: plan.lifestyle.travelFrequency

        val answeredSummary = plan.answers.entries.take(24).mapNotNull { (qId, optId) ->
            val question = FutureQuestionsBank.questions.firstOrNull { it.id == qId } ?: return@mapNotNull null
            val opt = question.options.firstOrNull { it.id == optId } ?: return@mapNotNull null
            "- ${question.promptEn} -> ${opt.en}"
        }.joinToString("\n")

        return """
            You are a world-class futuristic life, career, education, and financial strategist inside the mobile app FUTURE MAP.
            Create a deeply personalized, encouraging, realistic, and structured Future Report for this user.
            $langInstruction

            USER PROFILE:
            - Name: ${profile?.fullName?.ifBlank { "Future Explorer" } ?: "Future Explorer"}
            - Age: ${profile?.age ?: 16}
            - Location: ${profile?.location?.ifBlank { "Kerala, India" } ?: "Kerala, India"}
            - Stage: ${profile?.currentStage?.ifBlank { "10th Class" } ?: "10th Class"}
            - Motto: ${profile?.dreamHeadline?.ifBlank { "Designing my future" } ?: "Designing my future"}

            PLAN DETAILS:
            - Plan Title: ${plan.title} (Target Year: ${plan.targetYear})
            - 10th Board: ${plan.tenthBoard.ifBlank { "Kerala SSLC / CBSE" }} | Stream: $streamLabel | Target Score: ${plan.tenthTargetScore}%
            - Favorite Subjects: ${plan.tenthSubjects.joinToString(", ").ifBlank { "Exploring" }}
            - Education Path: $eduLabel | Region: $regionLabel | Entrance Exam: $examLabel
            - Primary Career Track: $careerLabel | Focus: ${plan.careerFocus.ifBlank { "Growth & mastery" }}
            - Dream Lifestyle: City=$cityLabel, Home=$homeLabel, Travel=$travelLabel, Balance=${plan.lifestyle.workBalance}, Wellness=${plan.lifestyle.wellnessFocus}
            - Financial Goals: Monthly Income ₹${plan.financial.monthlyIncomeLakhs} Lakhs, Savings Rate ${plan.financial.savingsPercent}%, Net Worth Targets (Age 25: ₹${plan.financial.netWorth25Lakhs}L, Age 30: ₹${plan.financial.netWorth30Lakhs}L, Age 40: ₹${plan.financial.netWorth40Lakhs}L), Emergency Fund ${plan.financial.emergencyMonths} months, Style=${plan.financial.investmentStyle}
            - Plan Completeness: ${plan.completionPercent}% | Questions Answered: ${plan.answers.size}/45

            SELECTED QUESTIONNAIRE HIGHLIGHTS:
            ${answeredSummary.ifBlank { "User is just getting started; give strong foundational direction." }}

            Make every recommendation concrete, culturally relevant (Kerala / India / Global context), optimistic, and actionable on a mobile checklist.
        """.trimIndent()
    }
}
