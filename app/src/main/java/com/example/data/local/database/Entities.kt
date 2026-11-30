package com.example.data.local.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.BirthdayProfile
import com.example.domain.model.EventCategory
import com.example.domain.model.HistoricalEvent
import com.example.domain.model.PersonalNote

@Entity(
    tableName = "historical_events",
    indices = [
        Index(value = ["persianMonth", "persianDay"]),
        Index(value = ["category"])
    ]
)
data class HistoricalEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val persianMonth: Int,
    val persianDay: Int,
    val yearLabel: String,
    val persianYear: Int?,
    val gregorianYear: Int?,
    val title: String,
    val normalizedTitle: String,
    val description: String,
    val normalizedDescription: String,
    val category: String,
    val source: String,
    val isVerified: Boolean = true
)

@Entity(
    tableName = "personal_notes",
    indices = [Index(value = ["persianYear", "persianMonth", "persianDay"])]
)
data class PersonalNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val persianYear: Int,
    val persianMonth: Int,
    val persianDay: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val reminderEnabled: Boolean = false
)

@Entity(tableName = "birthday_profile")
data class BirthdayProfileEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val birthYear: Int,
    val birthMonth: Int,
    val birthDay: Int,
    val updatedAt: Long
)

fun HistoricalEventEntity.toDomain(): HistoricalEvent = HistoricalEvent(
    id = id,
    persianMonth = persianMonth,
    persianDay = persianDay,
    yearLabel = yearLabel,
    persianYear = persianYear,
    gregorianYear = gregorianYear,
    title = title,
    description = description,
    category = EventCategory.fromKey(category),
    source = source,
    isVerified = isVerified
)

fun PersonalNoteEntity.toDomain(): PersonalNote = PersonalNote(
    id = id,
    title = title,
    description = description,
    persianYear = persianYear,
    persianMonth = persianMonth,
    persianDay = persianDay,
    createdAt = createdAt,
    updatedAt = updatedAt,
    reminderEnabled = reminderEnabled
)

fun PersonalNote.toEntity(): PersonalNoteEntity = PersonalNoteEntity(
    id = id,
    title = title,
    description = description,
    persianYear = persianYear,
    persianMonth = persianMonth,
    persianDay = persianDay,
    createdAt = createdAt,
    updatedAt = updatedAt,
    reminderEnabled = reminderEnabled
)

fun BirthdayProfileEntity.toDomain(): BirthdayProfile = BirthdayProfile(
    id = id,
    name = name,
    birthYear = birthYear,
    birthMonth = birthMonth,
    birthDay = birthDay,
    updatedAt = updatedAt
)

fun BirthdayProfile.toEntity(): BirthdayProfileEntity = BirthdayProfileEntity(
    id = id,
    name = name,
    birthYear = birthYear,
    birthMonth = birthMonth,
    birthDay = birthDay,
    updatedAt = updatedAt
)
