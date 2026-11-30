package com.example.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoricalEventDao {

    @Query("SELECT * FROM historical_events ORDER BY persianMonth ASC, persianDay ASC, id ASC")
    fun getAllEvents(): Flow<List<HistoricalEventEntity>>

    @Query(
        "SELECT * FROM historical_events " +
            "WHERE persianMonth = :month AND persianDay = :day " +
            "ORDER BY id ASC"
    )
    fun getEventsForMonthDay(month: Int, day: Int): Flow<List<HistoricalEventEntity>>

    @Query("SELECT * FROM historical_events WHERE persianMonth = :month ORDER BY persianDay ASC, id ASC")
    fun getEventsForMonth(month: Int): Flow<List<HistoricalEventEntity>>

    @Query(
        "SELECT * FROM historical_events " +
            "WHERE (:month IS NULL OR persianMonth = :month) " +
            "AND (:day IS NULL OR persianDay = :day) " +
            "AND (:category IS NULL OR category = :category) " +
            "AND (:query = '' OR normalizedTitle LIKE '%' || :query || '%' OR normalizedDescription LIKE '%' || :query || '%') " +
            "ORDER BY persianMonth ASC, persianDay ASC, id ASC"
    )
    fun searchEvents(
        query: String,
        month: Int?,
        day: Int?,
        category: String?
    ): Flow<List<HistoricalEventEntity>>

    @Query("SELECT COUNT(*) FROM historical_events")
    suspend fun getEventCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<HistoricalEventEntity>)

    @Query("DELETE FROM historical_events")
    suspend fun clearAll()
}

@Dao
interface PersonalNoteDao {

    @Query("SELECT * FROM personal_notes ORDER BY persianYear DESC, persianMonth DESC, persianDay DESC, updatedAt DESC")
    fun getAllNotes(): Flow<List<PersonalNoteEntity>>

    @Query(
        "SELECT * FROM personal_notes " +
            "WHERE persianYear = :year AND persianMonth = :month AND persianDay = :day " +
            "ORDER BY updatedAt DESC"
    )
    fun getNotesForDate(year: Int, month: Int, day: Int): Flow<List<PersonalNoteEntity>>

    @Query("SELECT * FROM personal_notes WHERE persianYear = :year AND persianMonth = :month ORDER BY persianDay ASC")
    fun getNotesForMonth(year: Int, month: Int): Flow<List<PersonalNoteEntity>>

    @Query("SELECT * FROM personal_notes ORDER BY persianYear DESC, persianMonth DESC, persianDay DESC")
    suspend fun getAllNotesSnapshot(): List<PersonalNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: PersonalNoteEntity): Long

    @Update
    suspend fun updateNote(note: PersonalNoteEntity)

    @Delete
    suspend fun deleteNote(note: PersonalNoteEntity)

    @Query("DELETE FROM personal_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM personal_notes")
    suspend fun deleteAllNotes()
}

@Dao
interface BirthdayProfileDao {

    @Query("SELECT * FROM birthday_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<BirthdayProfileEntity?>

    @Query("SELECT * FROM birthday_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileSnapshot(): BirthdayProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: BirthdayProfileEntity)

    @Query("DELETE FROM birthday_profile")
    suspend fun deleteProfile()
}
