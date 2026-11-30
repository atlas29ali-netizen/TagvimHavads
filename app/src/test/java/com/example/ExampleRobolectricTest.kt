package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.database.HavadethDatabase
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.repository.CalendarRepository
import com.example.domain.model.BirthdayProfile
import com.example.domain.model.EventCategory
import com.example.domain.model.PersonalNote
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: HavadethDatabase
    private lateinit var repository: CalendarRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, HavadethDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = CalendarRepository(database, SettingsDataStore(context))
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `app name matches exact Persian title`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("تقویم حوادث تولد", appName)
    }

    @Test
    fun `seed seeding and historical event search work locally`() = runTest {
        HavadethDatabase.ensureSeeded(database)
        val all = repository.observeAllEvents().first()
        assertTrue(all.isNotEmpty())

        val apollo = repository.searchEvents(
            query = "آپولو",
            month = null,
            day = null,
            category = EventCategory.SCIENCE_AND_SPACE
        ).first()
        assertEquals(1, apollo.size)
        assertEquals(4, apollo.first().persianMonth)
        assertEquals(29, apollo.first().persianDay)
    }

    @Test
    fun `personal note CRUD and backup restore preserve user data`() = runTest {
        val noteId = repository.saveNote(
            PersonalNote(
                title = "جلسه مهم",
                description = "بررسی برنامه سالانه",
                persianYear = 1405,
                persianMonth = 9,
                persianDay = 9,
                reminderEnabled = true
            )
        )
        assertTrue(noteId > 0)

        val savedNotes = repository.observeNotesForDate(1405, 9, 9).first()
        assertEquals(1, savedNotes.size)
        assertEquals("جلسه مهم", savedNotes.first().title)

        // Update note
        repository.saveNote(savedNotes.first().copy(title = "جلسه به‌روزرسانی‌شده"))
        val updated = repository.observeAllNotes().first()
        assertEquals("جلسه به‌روزرسانی‌شده", updated.first().title)

        // Save birthday
        repository.saveBirthdayProfile(
            BirthdayProfile(name = "علی", birthYear = 1374, birthMonth = 6, birthDay = 1)
        )
        assertNotNull(repository.getBirthdayProfileSnapshot())

        // Export JSON backup
        val backupJson = repository.exportUserBackupJson()
        assertTrue(backupJson.contains("جلسه به‌روزرسانی‌شده"))
        assertTrue(backupJson.contains("علی"))

        // Clear and restore
        repository.deleteAllNotes()
        repository.deleteBirthdayProfile()
        assertTrue(repository.observeAllNotes().first().isEmpty())
        assertNull(repository.getBirthdayProfileSnapshot())

        val summary = repository.importUserBackupJson(backupJson)
        assertEquals(1, summary.restoredNotesCount)
        assertTrue(summary.restoredBirthday)
        assertEquals(1, repository.observeAllNotes().first().size)
        assertEquals("علی", repository.getBirthdayProfileSnapshot()?.name)
    }
}
