package com.example.utils

object PersianNumberUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toPersianDigits(input: String, enabled: Boolean = true): String {
        if (!enabled) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(persianDigits[ch - '0'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Number, usePersianDigits: Boolean = true): String {
        return toPersianDigits(value.toString(), usePersianDigits)
    }

    fun toLatinDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val pIndex = persianDigits.indexOf(ch)
            val aIndex = arabicDigits.indexOf(ch)
            when {
                pIndex >= 0 -> sb.append(('0'.code + pIndex).toChar())
                aIndex >= 0 -> sb.append(('0'.code + aIndex).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizePersianText(input: String): String {
        return toLatinDigits(input)
            .trim()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('ة', 'ه')
            .replace('ۀ', 'ه')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace("\u200C", " ")
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace(Regex("\\s+"), " ")
            .lowercase()
    }
}
