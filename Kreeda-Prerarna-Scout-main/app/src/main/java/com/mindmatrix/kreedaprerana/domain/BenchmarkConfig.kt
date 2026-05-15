package com.mindmatrix.kreedaprerana.domain

import com.mindmatrix.kreedaprerana.data.AthleticEvent
import com.mindmatrix.kreedaprerana.data.BadgeLevel

data class EventBenchmarks(
    val school: Double,
    val district: Double,
    val state: Double
)

object BenchmarkConfig {
    private val defaults = mapOf(
        AthleticEvent.Sprint100m to EventBenchmarks(15.2, 13.8, 12.6),
        AthleticEvent.Sprint200m to EventBenchmarks(32.0, 29.0, 26.5),
        AthleticEvent.LongJump to EventBenchmarks(3.4, 4.1, 4.8),
        AthleticEvent.HighJump to EventBenchmarks(1.15, 1.35, 1.55),
        AthleticEvent.ShotPut to EventBenchmarks(6.0, 7.5, 9.0),
        AthleticEvent.Relay to EventBenchmarks(68.0, 60.0, 54.0)
    )

    fun threshold(event: AthleticEvent, level: BadgeLevel): Double {
        val item = defaults.getValue(event)
        return when (level) {
            BadgeLevel.School -> item.school
            BadgeLevel.District -> item.district
            BadgeLevel.State -> item.state
        }
    }

    fun earnedLevels(event: AthleticEvent, value: Double): List<BadgeLevel> =
        BadgeLevel.entries.filter { level ->
            val threshold = threshold(event, level)
            if (event.lowerIsBetter) value <= threshold else value >= threshold
        }
}
