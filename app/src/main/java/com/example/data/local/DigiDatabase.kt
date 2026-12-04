package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalPlayerStats::class,
        LocalPartner::class,
        LocalBattleLog::class,
        LocalDigidexUnlock::class,
        LocalStepFitness::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DigiDatabase : RoomDatabase() {
    abstract fun digiDao(): DigiDao

    companion object {
        @Volatile
        private var INSTANCE: DigiDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `step_fitness` (
                        `userId` TEXT NOT NULL,
                        `todayDateKey` TEXT NOT NULL,
                        `todaySteps` INTEGER NOT NULL,
                        `lastAppliedSteps` INTEGER NOT NULL,
                        `totalLifetimeSteps` INTEGER NOT NULL,
                        `dailyGoalSteps` INTEGER NOT NULL,
                        `fitnessScore` INTEGER NOT NULL,
                        `sensorBaselineDayKey` TEXT NOT NULL,
                        `sensorDayStartTotal` INTEGER NOT NULL,
                        `stepSource` TEXT NOT NULL,
                        `lastStepSyncMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`userId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): DigiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DigiDatabase::class.java,
                    "digivpet_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
