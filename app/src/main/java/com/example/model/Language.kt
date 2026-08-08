package com.example.model

enum class Language(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isRtl: Boolean,
    val errorString: String,
    val minusString: String,
    val decimalString: String,
    val copyToast: String
) {
    ENGLISH(
        code = "en",
        displayName = "English",
        nativeName = "English",
        isRtl = false,
        errorString = "Error",
        minusString = "Minus",
        decimalString = "Point",
        copyToast = "Words copied to clipboard!"
    ),
    URDU(
        code = "ur",
        displayName = "Urdu",
        nativeName = "اردو",
        isRtl = true,
        errorString = "خرابی",
        minusString = "منفی",
        decimalString = "اعشاریہ",
        copyToast = "الفاظ کلپ بورڈ پر کاپی ہو گئے!"
    ),
    HINDI(
        code = "hi",
        displayName = "Hindi",
        nativeName = "हिंदी",
        isRtl = false,
        errorString = "त्रुटि",
        minusString = "ऋण",
        decimalString = "दशमलव",
        copyToast = "शब्द क्लिपबोर्ड पर कॉपी हो गए!"
    )
}
