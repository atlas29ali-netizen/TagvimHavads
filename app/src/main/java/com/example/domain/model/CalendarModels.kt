package com.example.domain.model

data class PersianDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<PersianDate> {
    override fun compareTo(other: PersianDate): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }
}

data class GregorianDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<GregorianDate> {
    override fun compareTo(other: GregorianDate): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }
}

data class IslamicDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<IslamicDate> {
    override fun compareTo(other: IslamicDate): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }
}

enum class CalendarType(val persianTitle: String) {
    PERSIAN("هجری شمسی"),
    GREGORIAN("میلادی"),
    ISLAMIC("هجری قمری")
}

enum class EventCategory(
    val key: String,
    val persianTitle: String
) {
    IRANIAN_HISTORY("iranian_history", "تاریخ ایران"),
    WORLD_HISTORY("world_history", "تاریخ جهان"),
    SCIENCE_AND_SPACE("science_and_space", "علم و فضا"),
    INVENTIONS_AND_TECH("inventions_and_tech", "اختراعات و فناوری"),
    LITERATURE_AND_CULTURE("literature_and_culture", "ادبیات و فرهنگ"),
    FAMOUS_BIRTHDAYS("famous_birthdays", "زادروز مشاهیر"),
    HISTORICAL_ANNIVERSARIES("historical_anniversaries", "سالگردهای تاریخی"),
    CONTEMPORARY_HISTORY("contemporary_history", "تاریخ معاصر");

    companion object {
        fun fromKey(key: String): EventCategory {
            return entries.firstOrNull { it.key == key } ?: HISTORICAL_ANNIVERSARIES
        }
    }
}

data class HistoricalEvent(
    val id: Long = 0,
    val persianMonth: Int,
    val persianDay: Int,
    val yearLabel: String,
    val persianYear: Int?,
    val gregorianYear: Int?,
    val title: String,
    val description: String,
    val category: EventCategory,
    val source: String,
    val isVerified: Boolean = true
)

data class PersonalNote(
    val id: Long = 0,
    val title: String,
    val description: String,
    val persianYear: Int,
    val persianMonth: Int,
    val persianDay: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val reminderEnabled: Boolean = false
)

data class BirthdayProfile(
    val id: Long = 1,
    val name: String,
    val birthYear: Int,
    val birthMonth: Int,
    val birthDay: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

data class BirthdayCalculation(
    val ageYears: Int,
    val ageMonths: Int,
    val ageDays: Int,
    val birthWeekdayName: String,
    val nextBirthday: PersianDate,
    val daysUntilNextBirthday: Int,
    val totalDaysLived: Long,
    val yearProgressFraction: Float,
    val isBirthdayToday: Boolean,
    val adjustedFromLeapDay: Boolean
)

enum class ThemeMode(val key: String, val persianTitle: String) {
    DARK("dark", "تیره (پیش‌فرض)"),
    LIGHT("light", "روشن"),
    SYSTEM("system", "هماهنگ با سیستم");

    companion object {
        fun fromKey(key: String): ThemeMode = entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class FontScaleOption(val key: String, val persianTitle: String, val scale: Float) {
    COMPACT("compact", "کوچک", 0.92f),
    NORMAL("normal", "استاندارد", 1.0f),
    LARGE("large", "بزرگ", 1.12f);

    companion object {
        fun fromKey(key: String): FontScaleOption = entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val usePersianDigits: Boolean = true,
    val fontScale: FontScaleOption = FontScaleOption.NORMAL,
    val birthdayReminderEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val notesReminderEnabled: Boolean = false
)
