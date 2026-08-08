package com.example.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.CalculationHistory
import com.example.model.Language
import com.example.util.NumberToWordsConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalculatorViewModel : ViewModel() {

    private val _expression = MutableStateFlow("0")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _displayResult = MutableStateFlow("0")
    val displayResult: StateFlow<String> = _displayResult.asStateFlow()

    private val _wordResult = MutableStateFlow(NumberToWordsConverter.convert("0", Language.ENGLISH))
    val wordResult: StateFlow<String> = _wordResult.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(Language.ENGLISH)
    val selectedLanguage: StateFlow<Language> = _selectedLanguage.asStateFlow()

    private val _historyList = MutableStateFlow<List<CalculationHistory>>(emptyList())
    val historyList: StateFlow<List<CalculationHistory>> = _historyList.asStateFlow()

    private val _isEvaluated = MutableStateFlow(false)

    init {
        updateWordResult()
    }

    fun selectLanguage(language: Language) {
        _selectedLanguage.value = language
        updateWordResult()
    }

    fun onDigitClick(digit: String) {
        if (_isEvaluated.value) {
            _expression.value = digit
            _isEvaluated.value = false
        } else {
            if (_expression.value == "0") {
                _expression.value = digit
            } else {
                _expression.value += digit
            }
        }
        calculateLiveResult()
    }

    fun onOperatorClick(operator: String) {
        _isEvaluated.value = false
        val expr = _expression.value
        if (expr.isEmpty()) {
            _expression.value = "0 $operator "
            return
        }

        val trimmed = expr.trim()
        val lastChar = trimmed.lastOrNull()

        if (lastChar != null && isOperatorChar(lastChar)) {
            // Replace trailing operator
            val parts = trimmed.split(" ").filter { it.isNotEmpty() }
            if (parts.isNotEmpty()) {
                val dropLast = parts.dropLast(1).joinToString(" ")
                _expression.value = if (dropLast.isEmpty()) "$operator " else "$dropLast $operator "
            }
        } else {
            _expression.value = "$trimmed $operator "
        }
        calculateLiveResult()
    }

    fun onDecimalClick() {
        if (_isEvaluated.value) {
            _expression.value = "0."
            _isEvaluated.value = false
            calculateLiveResult()
            return
        }

        val expr = _expression.value
        val lastNumber = expr.split(" ").lastOrNull() ?: ""
        if (!lastNumber.contains(".")) {
            if (lastNumber.isEmpty()) {
                _expression.value += "0."
            } else {
                _expression.value += "."
            }
        }
        calculateLiveResult()
    }

    fun onClearClick() {
        _expression.value = "0"
        _displayResult.value = "0"
        _isEvaluated.value = false
        updateWordResult()
    }

    fun onBackspaceClick() {
        if (_isEvaluated.value) {
            onClearClick()
            return
        }

        var expr = _expression.value
        if (expr.endsWith(" ")) {
            expr = expr.dropLast(1)
        }
        if (expr.isNotEmpty()) {
            expr = expr.dropLast(1)
        }
        if (expr.trim().isEmpty()) {
            expr = "0"
        }
        _expression.value = expr
        calculateLiveResult()
    }

    fun onNegationClick() {
        var expr = _expression.value.trim()
        val parts = expr.split(" ").toMutableList()
        if (parts.isNotEmpty()) {
            val lastToken = parts.last()
            if (lastToken.isNotEmpty() && !isOperatorChar(lastToken.last())) {
                val num = lastToken.toDoubleOrNull()
                if (num != null) {
                    val negated = if (lastToken.startsWith("-")) {
                        lastToken.substring(1)
                    } else {
                        "-$lastToken"
                    }
                    parts[parts.size - 1] = negated
                    _expression.value = parts.joinToString(" ")
                    calculateLiveResult()
                }
            }
        }
    }

    fun onPercentClick() {
        var expr = _expression.value.trim()
        val parts = expr.split(" ").toMutableList()
        if (parts.isNotEmpty()) {
            val lastToken = parts.last()
            val num = lastToken.toDoubleOrNull()
            if (num != null) {
                val pct = num / 100.0
                val pctStr = if (pct == pct.toLong().toDouble()) pct.toLong().toString() else pct.toString()
                parts[parts.size - 1] = pctStr
                _expression.value = parts.joinToString(" ")
                calculateLiveResult()
            }
        }
    }

    fun onEqualsClick() {
        val expr = _expression.value
        val res = CalculatorEngine.evaluate(expr)
        _displayResult.value = res
        _isEvaluated.value = true
        updateWordResult()

        // Store in history
        val currentWords = _wordResult.value
        val newHistoryItem = CalculationHistory(
            expression = expr,
            result = res,
            wordResult = currentWords,
            language = _selectedLanguage.value
        )

        val updatedHistory = (listOf(newHistoryItem) + _historyList.value).take(5)
        _historyList.value = updatedHistory
    }

    fun restoreHistoryItem(item: CalculationHistory) {
        _expression.value = item.result
        _displayResult.value = item.result
        _isEvaluated.value = true
        updateWordResult()
    }

    fun clearHistory() {
        _historyList.value = emptyList()
    }

    private fun calculateLiveResult() {
        val expr = _expression.value
        val res = CalculatorEngine.evaluate(expr)
        _displayResult.value = res
        updateWordResult()
    }

    private fun updateWordResult() {
        val currentRes = _displayResult.value
        _wordResult.value = NumberToWordsConverter.convert(currentRes, _selectedLanguage.value)
    }

    private fun isOperatorChar(c: Char): Boolean {
        return c == '+' || c == '−' || c == '×' || c == '÷' || c == '-' || c == '*' || c == '/'
    }
}
