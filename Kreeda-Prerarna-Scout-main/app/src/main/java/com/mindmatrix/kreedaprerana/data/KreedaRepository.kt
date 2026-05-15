package com.mindmatrix.kreedaprerana.data

import com.mindmatrix.kreedaprerana.domain.BenchmarkConfig
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class KreedaRepository(private val dao: KreedaDao) {
    val athletes: Flow<List<AthleteEntity>> = dao.observeAthletes()

    suspend fun saveAthlete(
        id: String?,
        name: String,
        age: Int,
        classSection: String,
        sports: String,
        imageUri: String?
    ) {
        require(name.isNotBlank()) { "Athlete name is required" }
        require(age in 5..25) { "Age must be between 5 and 25" }
        val now = System.currentTimeMillis()
        val current = id?.let { dao.getAthlete(it) }
        dao.upsertAthlete(
            AthleteEntity(
                athleteId = id ?: UUID.randomUUID().toString(),
                name = name.trim(),
                age = age,
                classSection = classSection.trim().ifBlank { "Unassigned" },
                primarySport = sports.split(",").firstOrNull()?.trim().orEmpty().ifBlank { "Athletics" },
                sports = sports.trim().ifBlank { "Athletics" },
                profileImageUri = imageUri,
                schoolId = current?.schoolId ?: "demo-school",
                createdDate = current?.createdDate ?: now,
                updatedAt = now,
                synced = false
            )
        )
    }

    suspend fun deleteAthlete(id: String) = dao.deleteAthlete(id)

    fun observeHistory(athleteId: String): Flow<List<TrialEntity>> = dao.observeHistory(athleteId)
    fun observeTrials(athleteId: String, event: AthleticEvent): Flow<List<TrialEntity>> = dao.observeTrials(athleteId, event)
    fun observeBadges(athleteId: String): Flow<List<BadgeEntity>> = dao.observeBadges(athleteId)

    fun leaderboard(event: AthleticEvent, classFilter: String, sportFilter: String): Flow<List<LeaderboardRow>> =
        dao.observeLeaderboard(event, classFilter, sportFilter, event.lowerIsBetter)

    suspend fun saveTrial(athleteId: String, event: AthleticEvent, value: Double, sessionId: String? = null) {
        validatePerformance(event, value)
        val trial = TrialEntity(
            trialId = UUID.randomUUID().toString(),
            athleteId = athleteId,
            event = event,
            performanceValue = value,
            unit = event.unit,
            trialDate = System.currentTimeMillis(),
            sessionId = sessionId,
            isBest = true,
            updatedAt = System.currentTimeMillis()
        )
        dao.insertTrial(trial)
        awardBadges(trial)
    }

    suspend fun saveBatch(event: AthleticEvent, teacherId: String, schoolId: String, results: Map<String, Double>) {
        results.values.forEach { validatePerformance(event, it) }
        val sessionId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        dao.saveBatch(
            SessionEntity(sessionId, teacherId, event, now, results.size, schoolId),
            results.map { (athleteId, value) ->
                TrialEntity(
                    trialId = UUID.randomUUID().toString(),
                    athleteId = athleteId,
                    event = event,
                    performanceValue = value,
                    unit = event.unit,
                    trialDate = now,
                    sessionId = sessionId,
                    isBest = true,
                    updatedAt = now
                )
            }
        )
        results.forEach { (athleteId, value) ->
            awardBadges(
                TrialEntity(UUID.randomUUID().toString(), athleteId, event, value, event.unit, now, sessionId, true, now)
            )
        }
    }

    private suspend fun awardBadges(trial: TrialEntity) {
        BenchmarkConfig.earnedLevels(trial.event, trial.performanceValue).forEach { level ->
            if (dao.getBadge(trial.athleteId, trial.event, level) == null) {
                dao.insertBadge(
                    BadgeEntity(
                        badgeId = UUID.randomUUID().toString(),
                        athleteId = trial.athleteId,
                        event = trial.event,
                        badgeLevel = level,
                        awardedDate = System.currentTimeMillis(),
                        benchmarkValue = BenchmarkConfig.threshold(trial.event, level)
                    )
                )
            }
        }
    }

    private fun validatePerformance(event: AthleticEvent, value: Double) {
        require(value > 0.0) { "Performance must be greater than zero" }
        when (event) {
            AthleticEvent.Sprint100m -> require(value in 8.0..60.0) { "100m time looks physically impossible" }
            AthleticEvent.Sprint200m -> require(value in 16.0..120.0) { "200m time looks physically impossible" }
            AthleticEvent.Relay -> require(value in 30.0..300.0) { "Relay time looks physically impossible" }
            AthleticEvent.LongJump -> require(value in 0.5..9.5) { "Long jump distance looks physically impossible" }
            AthleticEvent.HighJump -> require(value in 0.4..2.6) { "High jump height looks physically impossible" }
            AthleticEvent.ShotPut -> require(value in 1.0..25.0) { "Shot put distance looks physically impossible" }
        }
    }
}
