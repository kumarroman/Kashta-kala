package com.mindmatrix.kreedaprerana.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun eventToString(value: AthleticEvent): String = value.name
    @TypeConverter fun stringToEvent(value: String): AthleticEvent = AthleticEvent.valueOf(value)
    @TypeConverter fun badgeToString(value: BadgeLevel): String = value.name
    @TypeConverter fun stringToBadge(value: String): BadgeLevel = BadgeLevel.valueOf(value)
}
