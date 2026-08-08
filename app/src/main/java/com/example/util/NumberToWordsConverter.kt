package com.example.util

import com.example.model.Language
import java.math.BigDecimal
import java.math.RoundingMode

object NumberToWordsConverter {

    fun convert(valueString: String, language: Language): String {
        val trimmed = valueString.trim()
        if (trimmed.isEmpty() || trimmed.equals("Error", ignoreCase = true) ||
            trimmed.equals("NaN", ignoreCase = true) || trimmed.contains("Infinity", ignoreCase = true)
        ) {
            return language.errorString
        }

        // Try parsing to Double / BigDecimal
        val number: Double = try {
            trimmed.toDouble()
        } catch (e: Exception) {
            return language.errorString
        }

        if (number.isNaN() || number.isInfinite()) {
            return language.errorString
        }

        // Handle negative
        val isNegative = number < 0
        val absNumber = Math.abs(number)

        // Split into integer and fraction parts
        // Use BigDecimal string representation to prevent scientific notation truncation
        val bd = try {
            BigDecimal(absNumber.toString()).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros()
        } catch (e: Exception) {
            BigDecimal(absNumber)
        }

        val plainStr = bd.toPlainString()
        val parts = plainStr.split(".")
        val intPartStr = parts[0]
        val fracPartStr = if (parts.size > 1) parts[1] else ""

        val intVal = try {
            intPartStr.toLong()
        } catch (e: Exception) {
            // Number exceeds Long capacity
            return language.errorString
        }

        val intWords = when (language) {
            Language.ENGLISH -> convertEnglish(intVal)
            Language.URDU -> convertUrdu(intVal)
            Language.HINDI -> convertHindi(intVal)
        }

        // Convert fraction part (digit by digit)
        val fracWords = if (fracPartStr.isNotEmpty()) {
            val digitsInWords = fracPartStr.map { charDigit ->
                val digitInt = charDigit.toString().toLongOrNull() ?: 0L
                when (language) {
                    Language.ENGLISH -> englishUnits[digitInt.toInt()]
                    Language.URDU -> urduDigits[digitInt.toInt()]
                    Language.HINDI -> hindiDigits[digitInt.toInt()]
                }
            }.joinToString(" ")

            "${language.decimalString} $digitsInWords"
        } else ""

        val combined = if (fracWords.isNotEmpty()) {
            "$intWords $fracWords"
        } else {
            intWords
        }

        val finalWords = if (isNegative && intVal != 0L) {
            "${language.minusString} $combined"
        } else {
            combined
        }

        return finalWords.trim()
    }

    // --- ENGLISH LOGIC ---
    private val englishUnits = arrayOf(
        "Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    )

    private val englishTens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private fun convertEnglish(n: Long): String {
        if (n == 0L) return englishUnits[0]
        if (n < 20) return englishUnits[n.toInt()]
        if (n < 100) {
            val ten = (n / 10).toInt()
            val rem = (n % 10).toInt()
            return if (rem == 0) englishTens[ten] else "${englishTens[ten]} ${englishUnits[rem]}"
        }
        if (n < 1000) {
            val hundred = (n / 100).toInt()
            val rem = n % 100
            return if (rem == 0L) "${englishUnits[hundred]} Hundred" else "${englishUnits[hundred]} Hundred ${convertEnglish(rem)}"
        }
        if (n < 1_000_000) {
            val thousand = n / 1000
            val rem = n % 1000
            return if (rem == 0L) "${convertEnglish(thousand)} Thousand" else "${convertEnglish(thousand)} Thousand ${convertEnglish(rem)}"
        }
        if (n < 1_000_000_000) {
            val million = n / 1_000_000
            val rem = n % 1_000_000
            return if (rem == 0L) "${convertEnglish(million)} Million" else "${convertEnglish(million)} Million ${convertEnglish(rem)}"
        }
        if (n < 1_000_000_000_000L) {
            val billion = n / 1_000_000_000
            val rem = n % 1_000_000_000
            return if (rem == 0L) "${convertEnglish(billion)} Billion" else "${convertEnglish(billion)} Billion ${convertEnglish(rem)}"
        }
        val trillion = n / 1_000_000_000_000L
        val rem = n % 1_000_000_000_000L
        return if (rem == 0L) "${convertEnglish(trillion)} Trillion" else "${convertEnglish(trillion)} Trillion ${convertEnglish(rem)}"
    }

    // --- URDU LOGIC ---
    private val urduDigits = arrayOf(
        "صفر", "ایک", "دو", "تین", "چار", "پانچ", "چھ", "سات", "آٹھ", "نو", "دس",
        "گیارہ", "بارہ", "تیراہ", "چودہ", "پندرہ", "سولہ", "سترہ", "اٹھارہ", "انیس",
        "بیس", "اکیس", "بائیس", "تیئیس", "چوبیس", "پچیس", "چھبیس", "ستائیس", "اٹهایس", "انتیس",
        "تیس", "اکتیس", "بتیس", "تینتیس", "چوتیس", "پینتیس", "چھتیس", "سینتیس", "اڑتیس", "انچالیس",
        "چالیس", "اکتالیس", "بیالیس", "تینتالیس", "چوالیس", "پینتالیس", "چھیا لیس", "سینتالیس", "اڑتالیس", "انچاس",
        "پچاس", "اکیاون", "باوان", "ترپن", "چوون", "پچپن", "چھپن", "ستاون", "اتھاون", "انسٹھ",
        "ساٹھ", "ایکستھ", "باسٹھ", "ترسٹھ", "چونسٹھ", "پینسٹھ", "چھیاسٹھ", "سرسٹھ", "اڑسٹھ", "انھتر",
        "ستر", "اکہتر", "بہتر", "تہتر", "چوہر", "پچھتر", "چھہتر", "ستتر", "اٹهتر", "اناسی",
        "اسی", "اکیاسی", "بیاسی", "تراسی", "چوراسی", "پچاسی", "چھیاسی", "ستاسی", "اٹهاسی", "نواسی",
        "نوے", "اکیاانوے", "باانوے", "ترانوے", "چورانوے", "پچانوے", "چھیاانوے", "ستانوے", "اٹهانوے", "ننانوے"
    )

    private fun convertUrdu(n: Long): String {
        if (n < 100) return urduDigits[n.toInt()]
        if (n < 1000) {
            val hundred = n / 100
            val rem = n % 100
            return if (rem == 0L) "${convertUrdu(hundred)} سو" else "${convertUrdu(hundred)} سو ${convertUrdu(rem)}"
        }
        if (n < 100_000) { // Thousand (Hazar)
            val hazar = n / 1000
            val rem = n % 1000
            return if (rem == 0L) "${convertUrdu(hazar)} ہزار" else "${convertUrdu(hazar)} ہزار ${convertUrdu(rem)}"
        }
        if (n < 10_000_000) { // Lakh
            val lakh = n / 100_000
            val rem = n % 100_000
            return if (rem == 0L) "${convertUrdu(lakh)} لاکھ" else "${convertUrdu(lakh)} لاکھ ${convertUrdu(rem)}"
        }
        if (n < 1_000_000_000) { // Crore
            val crore = n / 10_000_000
            val rem = n % 10_000_000
            return if (rem == 0L) "${convertUrdu(crore)} کروڑ" else "${convertUrdu(crore)} کروڑ ${convertUrdu(rem)}"
        }
        if (n < 100_000_000_000L) { // Arab
            val arab = n / 1_000_000_000
            val rem = n % 1_000_000_000
            return if (rem == 0L) "${convertUrdu(arab)} ارب" else "${convertUrdu(arab)} ارب ${convertUrdu(rem)}"
        }
        // Kharab
        val kharab = n / 100_000_000_000L
        val rem = n % 100_000_000_000L
        return if (rem == 0L) "${convertUrdu(kharab)} کھرب" else "${convertUrdu(kharab)} کھرب ${convertUrdu(rem)}"
    }

    // --- HINDI LOGIC ---
    private val hindiDigits = arrayOf(
        "शून्य", "एक", "दो", "तीन", "चार", "पांच", "छह", "सात", "आठ", "नौ", "दस",
        "ग्यारह", "बारह", "तेरह", "चौदह", "पंद्रह", "सोलह", "सत्रह", "अठारह", "उन्नीस",
        "बीस", "इक्कीस", "बाईस", "तेईस", "चौबीस", "पच्चीस", "छब्बीस", "सत्ताईस", "अट्ठाईस", "उनतीस",
        "तीस", "इकतिस", "बत्तीस", "तैंतीस", "चौंतीस", "पैंतीस", "छत्तीस", "सैंतीस", "अड़तीस", "उनतालीस",
        "चालीस", "इकतालीस", "बयालीस", "तिंतालीस", "चवालीस", "पैंतालीस", "छियालीस", "सैंतालीस", "अड़तालीस", "उनचास",
        "पचास", "इक्यावन", "बावन", "तिर्पन", "चौवन", "पचपन", "छप्पन", "सत्तावन", "अट्टावन", "उनसठ",
        "साठ", "इकसठ", "बांसठ", "तिरसठ", "चौंसठ", "पैंसठ", "छियासठ", "सरसठ", "अड़सठ", "उनहत्तर",
        "सत्तर", "इकहत्तर", "बहत्तर", "तिहत्तर", "चौहत्तर", "पहत्तर", "छहत्तर", "सतहत्तर", "अठहत्तर", "उनासी",
        "अस्सी", "इक्यासी", "बयासी", "तिरासी", "चौरासी", "पचासी", "छियासी", "सत्तासी", "अट्ठासी", "नवासी",
        "नब्बे", "इक्यान्वे", "बान्वे", "तिरान्वे", "चौरान्वे", "पचान्वे", "छियान्वे", "सतान्वे", "अट्ठान्वे", "निन्न्यानवे"
    )

    private fun convertHindi(n: Long): String {
        if (n < 100) return hindiDigits[n.toInt()]
        if (n < 1000) {
            val hundred = n / 100
            val rem = n % 100
            return if (rem == 0L) "${convertHindi(hundred)} सौ" else "${convertHindi(hundred)} सौ ${convertHindi(rem)}"
        }
        if (n < 100_000) { // Hazar
            val hazar = n / 1000
            val rem = n % 1000
            return if (rem == 0L) "${convertHindi(hazar)} हज़ार" else "${convertHindi(hazar)} हज़ार ${convertHindi(rem)}"
        }
        if (n < 10_000_000) { // Lakh
            val lakh = n / 100_000
            val rem = n % 100_000
            return if (rem == 0L) "${convertHindi(lakh)} लाख" else "${convertHindi(lakh)} लाख ${convertHindi(rem)}"
        }
        if (n < 1_000_000_000) { // Crore
            val crore = n / 10_000_000
            val rem = n % 10_000_000
            return if (rem == 0L) "${convertHindi(crore)} करोड़" else "${convertHindi(crore)} करोड़ ${convertHindi(rem)}"
        }
        if (n < 100_000_000_000L) { // Arab
            val arab = n / 1_000_000_000
            val rem = n % 1_000_000_000
            return if (rem == 0L) "${convertHindi(arab)} अरब" else "${convertHindi(arab)} अरब ${convertHindi(rem)}"
        }
        // Kharab
        val kharab = n / 100_000_000_000L
        val rem = n % 100_000_000_000L
        return if (rem == 0L) "${convertHindi(kharab)} खरब" else "${convertHindi(kharab)} खरब ${convertHindi(rem)}"
    }
}
