package com.mindmatrix.kreedaprerana.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "athletes")
data class AthleteEntity(
    @PrimaryKey val athleteId: String,
    val name: String,
    val age: Int,
    val classSection: String,
    val primarySport: String,
    val sports: String,
    val profileImageUri: String?,
    val schoolId: String,
    val createdDate: Long,
    val updatedAt: Long,
    val synced: Boolean = false
)

@Entity(
    tableName = "trials",
    foreignKeys = [
        ForeignKey(
            entity = AthleteEntity::class,
            parentColumns = ["athleteId"],
            childColumns = ["athleteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("athleteId"), Index("event")]
)
data class TrialEntity(
    @PrimaryKey val trialId: String,
    val athleteId: String,
    val event: AthleticEvent,
    val performanceValue: Double,
    val unit: String,
    val trialDate: Long,
    val sessionId: String?,
    val isBest: Boolean,
    val updatedAt: Long,
    val synced: Boolean = false
)

@Entity(
    tableName = "badges",
    foreignKeys = [
        ForeignKey(
            entity = AthleteEntity::class,
            parentColumns = ["athleteId"],
            childColumns = ["athleteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("athleteId"), Index("event")]
)
data class BadgeEntity(
    @PrimaryKey val badgeId: String,
    val athleteId: String,
    val event: AthleticEvent,
    val badgeLevel: BadgeLevel,
    val awardedDate: Long,
    val benchmarkValue: Double,
    val synced: Boolean = false
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val sessionId: String,
    val teacherId: String,
    val event: AthleticEvent,
    val date: Long,
    val participantCount: Int,
    val schoolId: String,
    val synced: Boolean = false
)

enum class AthleticEvent(val label: String, val unit: String, val lowerIsBetter: Boolean) {
    Sprint100m("100m Sprint", "sec", true),
    Sprint200m("200m Sprint", "sec", true),
    LongJump("Long Jump", "m", false),
    HighJump("High Jump", "m", false),
    ShotPut("Shot Put", "m", false),
    Relay("Relay", "sec", true)
}

enum class BadgeLevel(val label: String) {
    School("School Ready"),
    District("District Level Ready"),
    State("State Level Ready")
}

data class AthleteSummary(
    val athlete: AthleteEntity,
    val bestValue: Double?,
    val bestEvent: AthleticEvent?,
    val badges: String
)

data class LeaderboardRow(
    val athleteId: String,
    val name: String,
    val age: Int,
    val classSection: String,
    val event: AthleticEvent,
    val value: Double,
    val unit: String
)
