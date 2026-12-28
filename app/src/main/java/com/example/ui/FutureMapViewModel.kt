package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppPreferences
import com.example.data.ai.FutureReportAiService
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.FinancialGoals
import com.example.data.model.FuturePlan
import com.example.data.model.FutureReport
import com.example.data.model.LifestyleGoals
import com.example.data.model.TimelineMilestone
import com.example.data.model.UserProfile
import com.example.data.model.defaultTimelineMilestones
import com.example.data.repository.FutureMapRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiReportUiState {
    data object Idle : AiReportUiState
    data class Generating(val charsReceived: Int) : AiReportUiState
    data class Success(val report: FutureReport) : AiReportUiState
    data class Error(val message: String) : AiReportUiState
}

data class WorkspaceUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val plans: List<FuturePlan> = emptyList(),
    val reports: List<FutureReport> = emptyList(),
    val errorMessage: String? = null
) {
    val activePlan: FuturePlan?
        get() = plans.firstOrNull { it.active } ?: plans.firstOrNull()
}

class FutureMapViewModel(
    private val repository: FutureMapRepository,
    private val preferences: AppPreferences,
    private val aiService: FutureReportAiService,
    private val isGuest: Boolean,
    private val defaultDisplayName: String,
    private val defaultEmail: String?
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _aiState = MutableStateFlow<AiReportUiState>(AiReportUiState.Idle)
    val aiState: StateFlow<AiReportUiState> = _aiState.asStateFlow()

    val settings: StateFlow<AppSettings> = preferences.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AppSettings(guestMode = isGuest)
        )

    private val _bootstrapDone = MutableStateFlow(false)

    val workspace: StateFlow<WorkspaceUiState> = combine(
        repository.observeProfile(),
        repository.observePlans(),
        repository.observeReports()
    ) { profile, plans, reports ->
        WorkspaceUiState(
            isLoading = false,
            profile = profile,
            plans = plans,
            reports = reports,
            errorMessage = null
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.e("FutureMapVM", "Workspace stream error", rootError)
        emit(
            WorkspaceUiState(
                isLoading = false,
                errorMessage = rootError.localizedMessage ?: "Unable to sync your Future Map."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = WorkspaceUiState(isLoading = true)
    )

    init {
        ensureInitialData()
    }

    private fun ensureInitialData() {
        viewModelScope.launch {
            if (_bootstrapDone.value) return@launch
            _bootstrapDone.value = true
            try {
                if (!isGuest) {
                    val migrated = repository.migrateGuestPlansToCloud()
                    if (migrated > 0) {
                        _toastMessage.value = "Synced $migrated guest plan(s) to your account."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("FutureMapVM", "Guest migration skipped: ${e.message}")
            }

            try {
                val snap = workspace.value
                // Wait briefly for initial emission via a one-shot check by saving defaults only when empty
                repository.observePlans().catch { emit(emptyList()) }.collect { currentPlans ->
                    if (currentPlans.isEmpty()) {
                        val lang = settings.value.language
                        val seedPlan = FuturePlan(
                            id = "plan_primary",
                            title = if (lang == AppLanguage.MALAYALAM) "എന്റെ 2035 സ്വപ്നം" else "My 2035 Vision",
                            targetYear = 2035,
                            active = true,
                            tenthBoard = "Kerala SSLC",
                            tenthStream = "science_cs",
                            tenthTargetScore = 95,
                            tenthSubjects = listOf("maths", "cs", "physics"),
                            educationPath = "btech",
                            educationRegion = "india",
                            entranceExam = "jee",
                            learningMode = "practical",
                            careerTrack = "ai_engineer",
                            careerFocus = "Building future-ready AI products",
                            timeline = defaultTimelineMilestones(lang == AppLanguage.MALAYALAM)
                        ).withRecalculatedCompletion()
                        repository.savePlan(seedPlan)
                    }
                    throw StopBootstrapSignal()
                }
            } catch (_: StopBootstrapSignal) {
                // Initial plan check completed
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("FutureMapVM", "Initial plan seed skipped: ${e.message}")
            }

            try {
                repository.observeProfile().catch { emit(null) }.collect { currentProfile ->
                    if (currentProfile == null) {
                        val lang = settings.value.language
                        repository.saveProfile(
                            UserProfile(
                                fullName = defaultDisplayName.ifBlank { if (isGuest) "Future Explorer" else "Explorer" },
                                age = 16,
                                location = "Kerala, India",
                                currentStage = "10th Class",
                                dreamHeadline = if (lang == AppLanguage.MALAYALAM) "എന്റെ സ്വപ്ന ഭാവി ഞാൻ നിർമ്മിക്കുന്നു." else "Your Life. Your Goals. Your Future.",
                                language = lang.code,
                                email = defaultEmail
                            )
                        )
                    }
                    throw StopBootstrapSignal()
                }
            } catch (_: StopBootstrapSignal) {
                // Initial profile check completed
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("FutureMapVM", "Initial profile seed skipped: ${e.message}")
            }
        }
    }

    private class StopBootstrapSignal : Exception()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferences.setLanguage(language)
            val current = workspace.value.profile
            if (current != null) {
                repository.saveProfile(current.copy(language = language.code))
            }
        }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { preferences.setHaptics(enabled) }
    }

    fun toggleReminders(enabled: Boolean) {
        viewModelScope.launch { preferences.setReminders(enabled) }
    }

    fun toggleGlowEffects(enabled: Boolean) {
        viewModelScope.launch { preferences.setGlowEffects(enabled) }
    }

    fun toggleAutoSave(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoSave(enabled) }
    }

    fun saveProfile(profile: UserProfile, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.saveProfile(profile.copy(email = profile.email ?: defaultEmail))
            res.onSuccess {
                _toastMessage.value = if (settings.value.language == AppLanguage.MALAYALAM) {
                    "പ്രൊഫൈൽ സേവ് ചെയ്തു"
                } else {
                    "Profile saved successfully"
                }
                onDone()
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to save profile"
            }
        }
    }

    fun updateActivePlan(transform: (FuturePlan) -> FuturePlan) {
        val current = workspace.value.activePlan ?: return
        val updated = transform(current).withRecalculatedCompletion()
        viewModelScope.launch {
            repository.savePlan(updated).onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Could not save changes"
            }
        }
    }

    fun saveQuestionAnswer(questionId: String, optionId: String) {
        updateActivePlan { plan ->
            val newAnswers = plan.answers.toMutableMap().apply { put(questionId, optionId) }
            plan.copy(answers = newAnswers)
        }
    }

    fun updateLifestyle(lifestyle: LifestyleGoals) {
        updateActivePlan { it.copy(lifestyle = lifestyle) }
    }

    fun updateFinancial(financial: FinancialGoals) {
        updateActivePlan { it.copy(financial = financial) }
    }

    fun toggleMilestoneCompleted(milestoneId: String) {
        updateActivePlan { plan ->
            plan.copy(
                timeline = plan.timeline.map {
                    if (it.milestoneId == milestoneId) it.copy(completed = !it.completed) else it
                }
            )
        }
    }

    fun addMilestone(year: Int, phase: String, title: String, description: String) {
        if (title.isBlank()) return
        val milestone = TimelineMilestone(
            milestoneId = UUID.randomUUID().toString().take(8),
            year = year.coerceIn(2025, 2070),
            phase = phase,
            title = title.trim().take(100),
            description = description.trim().take(240),
            completed = false
        )
        updateActivePlan { plan ->
            plan.copy(timeline = (plan.timeline + milestone).sortedBy { it.year })
        }
    }

    fun deleteMilestone(milestoneId: String) {
        updateActivePlan { plan ->
            plan.copy(timeline = plan.timeline.filterNot { it.milestoneId == milestoneId })
        }
    }

    fun createNewPlan(title: String, targetYear: Int) {
        val lang = settings.value.language
        val cleanTitle = title.trim().ifBlank {
            if (lang == AppLanguage.MALAYALAM) "പുതിയ ഫ്യൂച്ചർ പ്ലാൻ" else "New Future Plan"
        }.take(80)
        viewModelScope.launch {
            val newPlan = FuturePlan(
                id = "plan_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                title = cleanTitle,
                targetYear = targetYear.coerceIn(2026, 2065),
                active = true,
                timeline = defaultTimelineMilestones(lang == AppLanguage.MALAYALAM)
            ).withRecalculatedCompletion()
            repository.savePlan(newPlan).onSuccess { saved ->
                repository.setActivePlan(saved.id)
                _toastMessage.value = if (lang == AppLanguage.MALAYALAM) "പുതിയ പ്ലാൻ സൃഷ്ടിച്ചു" else "Created \"$cleanTitle\""
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to create plan"
            }
        }
    }

    fun duplicatePlan(plan: FuturePlan) {
        val lang = settings.value.language
        viewModelScope.launch {
            val copy = plan.copy(
                id = "plan_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                title = "${plan.title.take(65)} (Copy)",
                active = false,
                updatedAtMillis = System.currentTimeMillis()
            )
            repository.savePlan(copy).onSuccess {
                _toastMessage.value = if (lang == AppLanguage.MALAYALAM) "പ്ലാൻ പകർത്തി" else "Plan duplicated"
            }
        }
    }

    fun renamePlan(plan: FuturePlan, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            repository.savePlan(plan.copy(title = newTitle.trim().take(80)))
        }
    }

    fun selectActivePlan(planId: String) {
        viewModelScope.launch {
            repository.setActivePlan(planId).onSuccess {
                val lang = settings.value.language
                _toastMessage.value = if (lang == AppLanguage.MALAYALAM) "ആക്ടീവ് പ്ലാൻ മാറ്റി" else "Active plan switched"
            }
        }
    }

    fun deletePlan(planId: String) {
        val plans = workspace.value.plans
        if (plans.size <= 1) {
            val lang = settings.value.language
            _toastMessage.value = if (lang == AppLanguage.MALAYALAM) "കുറഞ്ഞത് ഒരു പ്ലാൻ വേണം" else "Keep at least one future plan"
            return
        }
        viewModelScope.launch {
            val wasActive = plans.firstOrNull { it.id == planId }?.active == true
            repository.deletePlan(planId).onSuccess {
                if (wasActive) {
                    val next = plans.firstOrNull { it.id != planId }
                    if (next != null) repository.setActivePlan(next.id)
                }
            }
        }
    }

    fun deleteReport(reportId: String) {
        viewModelScope.launch {
            repository.deleteReport(reportId)
        }
    }

    fun generateAiReport() {
        val plan = workspace.value.activePlan ?: return
        val profile = workspace.value.profile
        val lang = settings.value.language
        if (_aiState.value is AiReportUiState.Generating) return

        viewModelScope.launch {
            _aiState.value = AiReportUiState.Generating(0)
            try {
                val generated = aiService.generateReport(
                    profile = profile,
                    plan = plan,
                    language = lang,
                    onStreamProgress = { chars ->
                        _aiState.value = AiReportUiState.Generating(chars)
                    }
                )
                val saveRes = repository.saveReport(generated)
                val savedReport = saveRes.getOrElse { generated }
                _aiState.value = AiReportUiState.Success(savedReport)
                _toastMessage.value = if (lang == AppLanguage.MALAYALAM) {
                    "AI ഫ്യൂച്ചർ റിപ്പോർട്ട് തയ്യാറായി!"
                } else {
                    "AI Future Report ready!"
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("FutureMapVM", "AI report generation timed out", e)
                _aiState.value = AiReportUiState.Error(
                    if (lang == AppLanguage.MALAYALAM) {
                        "സമയം കഴിഞ്ഞു. ദയവായി വീണ്ടും ശ്രമിക്കുക."
                    } else {
                        "Report generation timed out. Please try again."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FutureMapVM", "AI report generation failed", e)
                _aiState.value = AiReportUiState.Error(
                    e.localizedMessage ?: "Failed to generate AI Future Report."
                )
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiReportUiState.Idle
    }

    fun clearGuestData() {
        viewModelScope.launch {
            repository.clearAllGuestData()
            preferences.setGuestMode(false)
        }
    }
}
