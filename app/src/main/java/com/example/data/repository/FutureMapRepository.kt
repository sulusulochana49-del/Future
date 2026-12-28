package com.example.data.repository

import com.example.data.local.GuestDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.FuturePlan
import com.example.data.model.FutureReport
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FutureMapRepository(
    private val isGuest: Boolean,
    private val guestDao: GuestDao,
    private val firestoreRepository: FirestoreRepository?
) {
    fun observeProfile(): Flow<UserProfile?> =
        if (isGuest) guestDao.observeProfile().map { it?.toDomain() }
        else firestoreRepository!!.observeProfile()

    suspend fun saveProfile(profile: UserProfile): Result<Unit> =
        if (isGuest) {
            runCatching { guestDao.upsertProfile(profile.toEntity()) }
        } else {
            firestoreRepository!!.saveProfile(profile)
        }

    fun observePlans(): Flow<List<FuturePlan>> =
        if (isGuest) guestDao.observePlans().map { list -> list.map { it.toDomain() } }
        else firestoreRepository!!.observePlans()

    suspend fun savePlan(plan: FuturePlan): Result<FuturePlan> =
        if (isGuest) {
            runCatching {
                val id = plan.id.ifBlank { "plan_${UUID.randomUUID().toString().replace("-", "").take(10)}" }
                val prepared = plan.copy(id = id, userId = "guest").withRecalculatedCompletion()
                guestDao.upsertPlan(prepared.toEntity())
                prepared
            }
        } else {
            firestoreRepository!!.savePlan(plan)
        }

    suspend fun setActivePlan(planId: String): Result<Unit> =
        if (isGuest) runCatching { guestDao.setActivePlan(planId) }
        else firestoreRepository!!.setActivePlan(planId)

    suspend fun deletePlan(planId: String): Result<Unit> =
        if (isGuest) runCatching { guestDao.deletePlan(planId) }
        else firestoreRepository!!.deletePlan(planId)

    fun observeReports(): Flow<List<FutureReport>> =
        if (isGuest) guestDao.observeReports().map { list -> list.map { it.toDomain() } }
        else firestoreRepository!!.observeReports()

    suspend fun saveReport(report: FutureReport): Result<FutureReport> =
        if (isGuest) {
            runCatching {
                val id = report.id.ifBlank { "rep_${UUID.randomUUID().toString().replace("-", "").take(10)}" }
                val prepared = report.copy(id = id, userId = "guest")
                guestDao.insertReport(prepared.toEntity())
                prepared
            }
        } else {
            firestoreRepository!!.saveReport(report)
        }

    suspend fun deleteReport(reportId: String): Result<Unit> =
        if (isGuest) runCatching { guestDao.deleteReport(reportId) }
        else firestoreRepository!!.deleteReport(reportId)

    suspend fun clearAllGuestData(): Result<Unit> = runCatching {
        guestDao.clearPlans()
        guestDao.clearReports()
        guestDao.clearProfile()
    }

    suspend fun migrateGuestPlansToCloud(): Int {
        if (isGuest || firestoreRepository == null) return 0
        val guestPlans = guestDao.getAllPlansOnce().map { it.toDomain() }
        var migrated = 0
        guestPlans.forEach { plan ->
            if (firestoreRepository.savePlan(plan.copy(id = "")).isSuccess) {
                migrated++
            }
        }
        if (migrated > 0) {
            guestDao.clearPlans()
        }
        return migrated
    }
}
