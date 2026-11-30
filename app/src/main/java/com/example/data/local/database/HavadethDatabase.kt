package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.seed.VerifiedHistoricalEventsSeed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        HistoricalEventEntity::class,
        PersonalNoteEntity::class,
        BirthdayProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HavadethDatabase : RoomDatabase() {
    abstract fun historicalEventDao(): HistoricalEventDao
    abstract fun personalNoteDao(): PersonalNoteDao
    abstract fun birthdayProfileDao(): BirthdayProfileDao

    companion object {
        @Volatile
        private var instance: HavadethDatabase? = null

        fun getInstance(context: Context): HavadethDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { db ->
                    instance = db
                    CoroutineScope(Dispatchers.IO).launch {
                        ensureSeeded(db)
                    }
                }
            }
        }

        private fun buildDatabase(appContext: Context): HavadethDatabase {
            return Room.databaseBuilder(
                appContext,
                HavadethDatabase::class.java,
                "havadeth_tavalod.db"
            ).build()
        }

        suspend fun ensureSeeded(db: HavadethDatabase) {
            val dao = db.historicalEventDao()
            if (dao.getEventCount() == 0) {
                dao.insertAll(VerifiedHistoricalEventsSeed.initialEvents)
            }
        }
    }
}
