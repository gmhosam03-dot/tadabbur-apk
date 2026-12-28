package com.example.domain

object ArabicNormalizer {
    private val tashkeelRegex = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06DC\u06DF-\u06E8\u06EA-\u06ED\uFEFF\u0640]")
    private val whitespaceRegex = Regex("\\s+")

    fun normalize(input: String): String {
        val stripped = tashkeelRegex.replace(input, "")
        val normalized = buildString(stripped.length) {
            for (ch in stripped) {
                when (ch) {
                    '\u0671', 'أ', 'إ', 'آ' -> append('ا')
                    'ى' -> append('ي')
                    'ة' -> append('ه')
                    'ؤ' -> append('و')
                    'ئ' -> append('ي')
                    else -> append(ch)
                }
            }
        }
        return whitespaceRegex.replace(normalized.trim(), " ")
    }

    fun toArabicDigits(value: Int): String = toArabicDigits(value.toString())

    fun toArabicDigits(text: String): String {
        val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return buildString(text.length) {
            for (ch in text) {
                if (ch in '0'..'9') append(eastern[ch - '0']) else append(ch)
            }
        }
    }
}
