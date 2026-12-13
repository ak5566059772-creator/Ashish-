package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HisabDatabase
import com.example.data.TransactionEntity
import com.example.data.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HisabViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository

    val transactions: StateFlow<List<TransactionEntity>>

    init {
        val transactionDao = HisabDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)
        transactions = repository.allTransactions
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // Calculator state
    private val _calculatorInput = MutableStateFlow("0")
    val calculatorInput: StateFlow<String> = _calculatorInput

    private val _calculatorResult = MutableStateFlow("")
    val calculatorResult: StateFlow<String> = _calculatorResult

    fun appendInput(char: String) {
        val current = _calculatorInput.value
        if (current == "0" && char != ".") {
            _calculatorInput.value = char
        } else {
            _calculatorInput.value = current + char
        }
        tryCalculate(_calculatorInput.value)
    }

    fun clearCalculator() {
        _calculatorInput.value = "0"
        _calculatorResult.value = ""
    }

    fun deleteLastChar() {
        val current = _calculatorInput.value
        if (current.length > 1) {
            _calculatorInput.value = current.substring(0, current.length - 1)
        } else {
            _calculatorInput.value = "0"
        }
        tryCalculate(_calculatorInput.value)
    }

    private fun tryCalculate(expr: String) {
        try {
            val eval = evaluateExpression(expr)
            if (eval != null) {
                _calculatorResult.value = formatNumber(eval)
            } else {
                _calculatorResult.value = ""
            }
        } catch (e: Exception) {
            _calculatorResult.value = ""
        }
    }

    fun calculateFinal() {
        val res = _calculatorResult.value
        if (res.isNotEmpty() && res != "Error") {
            _calculatorInput.value = res
            _calculatorResult.value = ""
        }
    }

    fun evaluateExpression(s: String): Double? {
        return try {
            val sanitized = s.replace("×", "*").replace("÷", "/")
            val result = object : Any() {
                var pos = -1
                var ch = 0

                fun nextChar() {
                    ch = if (++pos < sanitized.length) sanitized[pos].code else -1
                }

                fun eat(charToEat: Int): Boolean {
                    while (ch == ' '.code) nextChar()
                    if (ch == charToEat) {
                        nextChar()
                        return true
                    }
                    return false
                }

                fun parse(): Double {
                    nextChar()
                    val x = parseExpression()
                    if (pos < sanitized.length) throw RuntimeException("Unexpected: " + ch.toChar())
                    return x
                }

                fun parseExpression(): Double {
                    var x = parseTerm()
                    while (true) {
                        if (eat('+'.code)) x += parseTerm()
                        else if (eat('-'.code)) x -= parseTerm()
                        else return x
                    }
                }

                fun parseTerm(): Double {
                    var x = parseFactor()
                    while (true) {
                        if (eat('*'.code)) x *= parseFactor()
                        else if (eat('/'.code)) {
                            val denominator = parseFactor()
                            if (denominator == 0.0) throw RuntimeException("Division by zero")
                            x /= denominator
                        }
                        else return x
                    }
                }

                fun parseFactor(): Double {
                    if (eat('+'.code)) return parseFactor()
                    if (eat('-'.code)) return -parseFactor()
                    var x: Double
                    val startPos = pos
                    if (eat('('.code)) {
                        x = parseExpression()
                        eat(')'.code)
                    } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
                        while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                        x = sanitized.substring(startPos, pos).toDouble()
                    } else {
                        throw RuntimeException("Unexpected: " + ch.toChar())
                    }
                    return x
                }
            }.parse()
            result
        } catch (e: Exception) {
            null
        }
    }

    private fun formatNumber(d: Double): String {
        return if (d == d.toLong().toDouble()) {
            d.toLong().toString()
        } else {
            String.format("%.2f", d)
        }
    }

    fun addTransaction(title: String, amount: Double, type: String, category: String) {
        viewModelScope.launch {
            repository.insert(
                TransactionEntity(
                    title = title.ifBlank { "Hisab Entry" },
                    amount = amount,
                    type = type,
                    category = category
                )
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun clearAllTransactions() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}
