package com.example.data.repository

import com.example.data.local.database.BirthdayProfileDao
import com.example.data.local.database.HavadethDatabase
import com.example.data.local.database.HistoricalEventDao
import com.example.data.local.database.HistoricalEventEntity
import com.example.data.local.database.PersonalNoteDao
import com.example.data.local.database.toDomain
import com.example.data.local.database.toEntity
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.seed.VerifiedHistoricalEventsSeed
import com.example.domain.model.AppSettings
import com.example.domain.model.BirthdayProfile
import com.example.domain.model.EventCategory
import com.example.domain.model.FontScaleOption
import com.example.domain.model.HistoricalEvent
import com.example.domain.model.PersonalNote
import com.example.domain.model.ThemeMode
import com.example.utils.PersianCalendarEngine
import com.example.utils.PersianNumberUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class BackupRestoreSummary(
    val restoredNotesCount: Int,
    val restoredBirthday: Boolean
)

class CalendarRepository(
    private val database: HavadethDatabase,
    private val settingsDataStore: SettingsDataStore
) {
    private val eventDao: HistoricalEventDao = database.historicalEventDao()
    private val noteDao: PersonalNoteDao = database.personalNoteDao()
    private val birthdayDao: BirthdayProfileDao = database.birthdayProfileDao()

    val settings: Flow<AppSettings> = settingsDataStore.settingsFlow

    fun observeAllEvents(): Flow<List<HistoricalEvent>> =
        eventDao.getAllEvents().map { list -> list.map { it.toDomain() } }

    fun observeEventsForMonthDay(month: Int, day: Int): Flow<List<HistoricalEvent>> =
        eventDao.getEventsForMonthDay(month, day).map { list -> list.map { it.toDomain() } }

    fun observeEventsForMonth(month: Int): Flow<List<HistoricalEvent>> =
        eventDao.getEventsForMonth(month).map { list -> list.map { it.toDomain() } }

    fun searchEvents(
        query: String,
        month: Int?,
        day: Int?,
        category: EventCategory?
    ): Flow<List<HistoricalEvent>> {
        val normalizedQuery = PersianNumberUtils.normalizePersianText(query)
        return eventDao.searchEvents(
            query = normalizedQuery,
            month = month,
            day = day,
            category = category?.key
        ).map { list -> list.map { it.toDomain() } }
    }

    fun observeAllNotes(): Flow<List<PersonalNote>> =
        noteDao.getAllNotes().map { list -> list.map { it.toDomain() } }

    fun observeNotesForDate(year: Int, month: Int, day: Int): Flow<List<PersonalNote>> =
        noteDao.getNotesForDate(year, month, day).map { list -> list.map { it.toDomain() } }

    fun observeNotesForMonth(year: Int, month: Int): Flow<List<PersonalNote>> =
        noteDao.getNotesForMonth(year, month).map { list -> list.map { it.toDomain() } }

    fun observeBirthdayProfile(): Flow<BirthdayProfile?> =
        birthdayDao.observeProfile().map { it?.toDomain() }

    suspend fun getBirthdayProfileSnapshot(): BirthdayProfile? =
        birthdayDao.getProfileSnapshot()?.toDomain()

    suspend fun getNotesSnapshot(): List<PersonalNote> =
        noteDao.getAllNotesSnapshot().map { it.toDomain() }

    suspend fun saveNote(note: PersonalNote): Long {
        val now = System.currentTimeMillis()
        val sanitized = note.copy(
            title = note.title.trim(),
            description = note.description.trim(),
            updatedAt = now,
            createdAt = if (note.id == 0L) now else note.createdAt
        )
        return noteDao.insertNote(sanitized.toEntity())
    }

    suspend fun deleteNote(note: PersonalNote) {
        noteDao.deleteNote(note.toEntity())
    }

    suspend fun deleteAllNotes() {
        noteDao.deleteAllNotes()
    }

    suspend fun saveBirthdayProfile(profile: BirthdayProfile) {
        birthdayDao.upsertProfile(
            profile.copy(
                id = 1,
                name = profile.name.trim(),
                updatedAt = System.currentTimeMillis()
            ).toEntity()
        )
    }

    suspend fun deleteBirthdayProfile() {
        birthdayDao.deleteProfile()
    }

    suspend fun setThemeMode(mode: ThemeMode) = settingsDataStore.setThemeMode(mode)
    suspend fun setUsePersianDigits(enabled: Boolean) = settingsDataStore.setUsePersianDigits(enabled)
    suspend fun setFontScale(option: FontScaleOption) = settingsDataStore.setFontScale(option)
    suspend fun setBirthdayReminderEnabled(enabled: Boolean) = settingsDataStore.setBirthdayReminderEnabled(enabled)
    suspend fun setReminderTime(hour: Int, minute: Int) = settingsDataStore.setReminderTime(hour, minute)
    suspend fun setNotesReminderEnabled(enabled: Boolean) = settingsDataStore.setNotesReminderEnabled(enabled)

    suspend fun exportUserBackupJson(): String {
        val profile = birthdayDao.getProfileSnapshot()?.toDomain()
        val notes = noteDao.getAllNotesSnapshot().map { it.toDomain() }
        val currentSettings = settings.first()

        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("app", "HavadethTavalod")
        root.put("exportedAt", System.currentTimeMillis())

        if (profile != null) {
            val profileJson = JSONObject().apply {
                put("name", profile.name)
                put("birthYear", profile.birthYear)
                put("birthMonth", profile.birthMonth)
                put("birthDay", profile.birthDay)
            }
            root.put("birthdayProfile", profileJson)
        }

        val notesArray = JSONArray()
        notes.forEach { note ->
            notesArray.put(
                JSONObject().apply {
                    put("title", note.title)
                    put("description", note.description)
                    put("persianYear", note.persianYear)
                    put("persianMonth", note.persianMonth)
                    put("persianDay", note.persianDay)
                    put("createdAt", note.createdAt)
                    put("updatedAt", note.updatedAt)
                    put("reminderEnabled", note.reminderEnabled)
                }
            )
        }
        root.put("personalNotes", notesArray)

        root.put(
            "settings",
            JSONObject().apply {
                put("themeMode", currentSettings.themeMode.key)
                put("usePersianDigits", currentSettings.usePersianDigits)
                put("fontScale", currentSettings.fontScale.key)
            }
        )

        return root.toString(2)
    }

    suspend fun importUserBackupJson(jsonText: String): BackupRestoreSummary {
        val root = JSONObject(jsonText)

        var restoredBirthday = false
        val parsedProfile: BirthdayProfile? = if (root.has("birthdayProfile") && !root.isNull("birthdayProfile")) {
            val p = root.getJSONObject("birthdayProfile")
            val name = p.optString("name", "").trim()
            val y = p.optInt("birthYear", 0)
            val m = p.optInt("birthMonth", 0)
            val d = p.optInt("birthDay", 0)
            if (name.isNotEmpty() && PersianCalendarEngine.isValidPersianDate(y, m, d)) {
                BirthdayProfile(name = name, birthYear = y, birthMonth = m, birthDay = d)
            } else null
        } else null

        val parsedNotes = mutableListOf<PersonalNote>()
        if (root.has("personalNotes")) {
            val arr = root.getJSONArray("personalNotes")
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val title = obj.optString("title", "").trim()
                val desc = obj.optString("description", "").trim()
                val y = obj.optInt("persianYear", 0)
                val m = obj.optInt("persianMonth", 0)
                val d = obj.optInt("persianDay", 0)
                if (title.isNotEmpty() && PersianCalendarEngine.isValidPersianDate(y, m, d)) {
                    parsedNotes.add(
                        PersonalNote(
                            title = title,
                            description = desc,
                            persianYear = y,
                            persianMonth = m,
                            persianDay = d,
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                            reminderEnabled = obj.optBoolean("reminderEnabled", false)
                        )
                    )
                }
            }
        }

        if (parsedProfile != null) {
            saveBirthdayProfile(parsedProfile)
            restoredBirthday = true
        }

        parsedNotes.forEach { note ->
            noteDao.insertNote(note.toEntity())
        }

        if (root.has("settings") && !root.isNull("settings")) {
            val s = root.getJSONObject("settings")
            s.optString("themeMode").takeIf { it.isNotEmpty() }?.let {
                setThemeMode(ThemeMode.fromKey(it))
            }
            if (s.has("usePersianDigits")) {
                setUsePersianDigits(s.optBoolean("usePersianDigits", true))
            }
            s.optString("fontScale").takeIf { it.isNotEmpty() }?.let {
                setFontScale(FontScaleOption.fromKey(it))
            }
        }

        return BackupRestoreSummary(
            restoredNotesCount = parsedNotes.size,
            restoredBirthday = restoredBirthday
        )
    }

    suspend fun importHistoricalEventsJson(jsonText: String): Int {
        val trimmed = jsonText.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            val obj = JSONObject(trimmed)
            obj.getJSONArray("events")
        }

        val parsed = mutableListOf<HistoricalEventEntity>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val month = item.optInt("persianMonth", item.optInt("month", 0))
            val day = item.optInt("persianDay", item.optInt("day", 0))
            val title = item.optString("title", "").trim()
            val description = item.optString("description", "").trim()
            if (month in 1..12 && day in 1..31 && title.isNotEmpty()) {
                val categoryKey = item.optString("category", EventCategory.HISTORICAL_ANNIVERSARIES.key)
                val resolvedCategory = EventCategory.fromKey(categoryKey)
                val pYear = if (item.has("persianYear") && !item.isNull("persianYear")) item.optInt("persianYear") else null
                val gYear = if (item.has("gregorianYear") && !item.isNull("gregorianYear")) item.optInt("gregorianYear") else null
                val yearLabel = item.optString("yearLabel", pYear?.let { "$it هـ.ش" } ?: "تاریخی")
                val source = item.optString("source", "فایل واردشده توسط کاربر")
                val isVerified = item.optBoolean("isVerified", false)
                parsed.add(
                    HistoricalEventEntity(
                        persianMonth = month,
                        persianDay = day,
                        yearLabel = yearLabel,
                        persianYear = pYear,
                        gregorianYear = gYear,
                        title = title,
                        normalizedTitle = PersianNumberUtils.normalizePersianText(title),
                        description = description,
                        normalizedDescription = PersianNumberUtils.normalizePersianText(description),
                        category = resolvedCategory.key,
                        source = source,
                        isVerified = isVerified
                    )
                )
            }
        }

        if (parsed.isNotEmpty()) {
            eventDao.insertAll(parsed)
        }
        return parsed.size
    }

    suspend fun resetHistoricalEventsToVerifiedSeed() {
        eventDao.clearAll()
        eventDao.insertAll(VerifiedHistoricalEventsSeed.initialEvents)
    }
}
