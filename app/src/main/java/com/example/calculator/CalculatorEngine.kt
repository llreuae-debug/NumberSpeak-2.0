package com.example.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CalculatorEngine {

    fun evaluate(expression: String): String {
        val sanitized = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .trim()

        if (sanitized.isEmpty()) return "0"

        return try {
            val result = parseAndEval(sanitized)
            if (result.isNaN() || result.isInfinite()) {
                "Error"
            } else {
                formatResult(result)
            }
        } catch (e: ArithmeticException) {
            "Error"
        } catch (e: Exception) {
            "Error"
        }
    }

    private fun formatResult(number: Double): String {
        if (Math.abs(number - Math.round(number)) < 1e-9) {
            return Math.round(number).toString()
        }
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("#.######", symbols)
        return df.format(number)
    }

    private fun parseAndEval(expr: String): Double {
        val tokens = tokenize(expr)
        if (tokens.isEmpty()) return 0.0

        // Evaluate multiplication and division first
        val values = mutableListOf<Double>()
        val ops = mutableListOf<Char>()

        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            when {
                token == "+" || token == "-" || token == "*" || token == "/" -> {
                    ops.add(token[0])
                }
                else -> {
                    var valNum = token.toDoubleOrNull() ?: 0.0
                    // Handle precedent multiplication/division
                    while (ops.isNotEmpty() && (ops.last() == '*' || ops.last() == '/')) {
                        val op = ops.removeAt(ops.size - 1)
                        val prevVal = values.removeAt(values.size - 1)
                        if (op == '/') {
                            if (valNum == 0.0) throw ArithmeticException("Division by zero")
                            valNum = prevVal / valNum
                        } else if (op == '*') {
                            valNum = prevVal * valNum
                        }
                    }
                    values.add(valNum)
                }
            }
            i++
        }

        if (values.isEmpty()) return 0.0

        var res = values[0]
        for (j in 0 until ops.size) {
            val op = ops[j]
            val nextVal = values.getOrNull(j + 1) ?: 0.0
            if (op == '+') {
                res += nextVal
            } else if (op == '-') {
                res -= nextVal
            }
        }

        return res
    }

    private fun tokenize(expr: String): List<String> {
        val result = mutableListOf<String>()
        var currentNumber = StringBuilder()

        var k = 0
        while (k < expr.length) {
            val c = expr[k]
            if (c.isDigit() || c == '.') {
                currentNumber.append(c)
            } else if (c == '+' || c == '*' || c == '/') {
                if (currentNumber.isNotEmpty()) {
                    result.add(currentNumber.toString())
                    currentNumber = StringBuilder()
                }
                result.add(c.toString())
            } else if (c == '-') {
                // Check if '-' is negative sign vs subtraction operator
                val isNegativeSign = result.isEmpty() && currentNumber.isEmpty() ||
                        (result.isNotEmpty() && isOperator(result.last()) && currentNumber.isEmpty())
                if (isNegativeSign) {
                    currentNumber.append('-')
                } else {
                    if (currentNumber.isNotEmpty()) {
                        result.add(currentNumber.toString())
                        currentNumber = StringBuilder()
                    }
                    result.add("-")
                }
            }
            k++
        }
        if (currentNumber.isNotEmpty()) {
            result.add(currentNumber.toString())
        }
        return result
    }

    private fun isOperator(s: String): Boolean {
        return s == "+" || s == "-" || s == "*" || s == "/"
    }
}
