package com.mindmatrix.kreedaprerana.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KreedaDao {
    @Query("SELECT * FROM athletes ORDER BY name")
    fun observeAthletes(): Flow<List<AthleteEntity>>

    @Query("SELECT * FROM athletes WHERE athleteId = :athleteId")
    fun observeAthlete(athleteId: String): Flow<AthleteEntity?>

    @Query("SELECT * FROM athletes WHERE athleteId = :athleteId")
    suspend fun getAthlete(athleteId: String): AthleteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAthlete(athlete: AthleteEntity)

    @Update
    suspend fun updateAthlete(athlete: AthleteEntity)

    @Query("DELETE FROM athletes WHERE athleteId = :athleteId")
    suspend fun deleteAthlete(athleteId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrial(trial: TrialEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadge(badge: BadgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity)

    @Query("SELECT * FROM trials WHERE athleteId = :athleteId AND event = :event ORDER BY trialDate")
    fun observeTrials(athleteId: String, event: AthleticEvent): Flow<List<TrialEntity>>

    @Query("SELECT * FROM trials WHERE athleteId = :athleteId ORDER BY trialDate DESC")
    fun observeHistory(athleteId: String): Flow<List<TrialEntity>>

    @Query("SELECT * FROM badges WHERE athleteId = :athleteId ORDER BY awardedDate DESC")
    fun observeBadges(athleteId: String): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM badges WHERE athleteId = :athleteId AND event = :event AND badgeLevel = :level LIMIT 1")
    suspend fun getBadge(athleteId: String, event: AthleticEvent, level: BadgeLevel): BadgeEntity?

    @Query(
        """
        SELECT a.athleteId, a.name, a.age, a.classSection, t.event, t.performanceValue AS value, t.unit
        FROM trials t
        INNER JOIN athletes a ON a.athleteId = t.athleteId
        WHERE t.event = :event
        AND (:classFilter = 'All' OR a.classSection = :classFilter)
        AND (:sportFilter = 'All' OR a.sports LIKE '%' || :sportFilter || '%')
        AND t.performanceValue = CASE
            WHEN :lowerIsBetter THEN (
                SELECT MIN(t2.performanceValue) FROM trials t2
                WHERE t2.athleteId = t.athleteId AND t2.event = :event
            )
            ELSE (
                SELECT MAX(t2.performanceValue) FROM trials t2
                WHERE t2.athleteId = t.athleteId AND t2.event = :event
            )
        END
        ORDER BY CASE WHEN :lowerIsBetter = 1 THEN t.performanceValue END ASC,
                 CASE WHEN :lowerIsBetter = 0 THEN t.performanceValue END DESC
        """
    )
    fun observeLeaderboard(
        event: AthleticEvent,
        classFilter: String,
        sportFilter: String,
        lowerIsBetter: Boolean
    ): Flow<List<LeaderboardRow>>

    @Query("SELECT * FROM athletes WHERE synced = 0")
    suspend fun unsyncedAthletes(): List<AthleteEntity>

    @Query("SELECT * FROM trials WHERE synced = 0")
    suspend fun unsyncedTrials(): List<TrialEntity>

    @Query("SELECT * FROM badges WHERE synced = 0")
    suspend fun unsyncedBadges(): List<BadgeEntity>

    @Query("UPDATE athletes SET synced = 1 WHERE athleteId IN (:ids)")
    suspend fun markAthletesSynced(ids: List<String>)

    @Query("UPDATE trials SET synced = 1 WHERE trialId IN (:ids)")
    suspend fun markTrialsSynced(ids: List<String>)

    @Query("UPDATE badges SET synced = 1 WHERE badgeId IN (:ids)")
    suspend fun markBadgesSynced(ids: List<String>)

    @Transaction
    suspend fun saveBatch(session: SessionEntity, trials: List<TrialEntity>) {
        insertSession(session)
        trials.forEach { insertTrial(it) }
    }
}
