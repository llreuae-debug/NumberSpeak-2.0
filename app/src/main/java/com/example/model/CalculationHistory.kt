package com.example.model

data class CalculationHistory(
    val id: Long = System.currentTimeMillis(),
    val expression: String,
    val result: String,
    val wordResult: String,
    val language: Language
)
