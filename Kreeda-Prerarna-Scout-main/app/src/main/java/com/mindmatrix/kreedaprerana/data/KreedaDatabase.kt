package com.mindmatrix.kreedaprerana.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [AthleteEntity::class, TrialEntity::class, BadgeEntity::class, SessionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class KreedaDatabase : RoomDatabase() {
    abstract fun dao(): KreedaDao

    companion object {
        @Volatile private var instance: KreedaDatabase? = null

        fun get(context: Context): KreedaDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                KreedaDatabase::class.java,
                "kreeda_prerana.db"
            ).build().also { instance = it }
        }
    }
}
