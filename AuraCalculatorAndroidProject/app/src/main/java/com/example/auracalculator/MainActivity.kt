package com.example.auracalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AuraCalculator() }
    }
}

private val bgTop = Color(0xFF171B2A)
private val bgBottom = Color(0xFF10121B)
private val button = Color(0xFF222638)
private val soft = Color(0xFF303448)
private val purple = Color(0xFF9278F7)
private val pale = Color(0xFFC5B7FF)
private val white = Color(0xFFF6F5FF)

@Composable
fun AuraCalculator() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var justEvaluated by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    fun input(key: String) {
        when (key) {
            "AC" -> { expression = ""; result = ""; error = false; justEvaluated = false }
            "DEL" -> { expression = expression.dropLast(1); result = ""; error = false; justEvaluated = false }
            "=" -> {
                if (expression.isNotBlank()) {
                    try {
                        result = CalculatorEngine.evaluate(expression).let {
                            if (it.isWhole() && it in -9e15..9e15) it.toLong().toString()
                            else it.toString()
                        }
                        justEvaluated = true
                        error = false
                    } catch (_: Exception) { result = "Error"; error = true }
                }
            }
            "±" -> {
                val current = if (justEvaluated && !error) result else expression
                if (current.isNotBlank()) {
                    expression = if (current.startsWith("-")) current.drop(1) else "-$current"
                    result = ""; justEvaluated = false; error = false
                }
            }
            else -> {
                if (justEvaluated && key !in listOf("+", "−", "×", "÷", "%")) {
                    expression = ""
                }
                if (justEvaluated && key in listOf("+", "−", "×", "÷")) expression = result
                if (error) expression = ""
                val ops = listOf("+", "−", "×", "÷")
                if (key in ops && expression.lastOrNull()?.toString() in ops) {
                    expression = expression.dropLast(1)
                }
                if (key == "." && expression.substringAfterLastAny(ops).contains(".")) return
                expression += key
                result = ""; justEvaluated = false; error = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("A U R A", color = Color(0xFFB6B9CA), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("◉  Calculator", color = Color(0xFFB6B9CA), fontSize = 12.sp)
        }

        Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.End) {
            Text(if (justEvaluated && !error) "$expression =" else "", color = Color(0xFF777F9B), fontSize = 18.sp, textAlign = TextAlign.End)
            Spacer(Modifier.height(12.dp))
            Text(
                if (error) "Error" else if (justEvaluated) result else expression.ifBlank { "0" },
                color = white, fontSize = 48.sp, fontWeight = FontWeight.Light,
                textAlign = TextAlign.End, lineHeight = 56.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Text("SIMPLE  ·  SMART  ·  BEAUTIFUL", color = Color(0xFF7B819E), fontSize = 11.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(24.dp))
        }

        val keys = listOf(
            listOf("AC", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("DEL", "0", ".", "=")
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            keys.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { key ->
                        val isOperator = key in listOf("÷", "×", "−", "+")
                        val isSpecial = key in listOf("AC", "±", "%", "DEL")
                        val isEqual = key == "="
                        Button(
                            onClick = { input(key) },
                            modifier = Modifier.weight(1f).height(66.dp),
                            shape = RoundedCornerShape(21.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isEqual -> purple
                                    isOperator -> Color(0xFF343047)
                                    isSpecial -> soft
                                    else -> button
                                },
                                contentColor = when {
                                    isEqual -> Color.White
                                    isOperator -> pale
                                    isSpecial -> Color(0xFFBFC4D8)
                                    else -> white
                                }
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(key, fontSize = if (isSpecial) 18.sp else 24.sp, fontWeight = FontWeight.Normal)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("MADE FOR EVERYDAY", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Color(0xFF5C627B), fontSize = 10.sp, letterSpacing = 2.sp)
    }
}

private fun String.substringAfterLastAny(chars: List<String>): String {
    val index = chars.map { lastIndexOf(it) }.maxOrNull() ?: -1
    return substring(index + 1)
}

private fun Double.isWhole() = this % 1.0 == 0.0

private object CalculatorEngine {
    fun evaluate(source: String): Double {
        val s = source.replace("−", "-").replace("×", "*").replace("÷", "/")
        var i = 0
        fun parseExpression(): Double {
            var value = parseTerm()
            while (i < s.length && (s[i] == '+' || s[i] == '-')) {
                val op = s[i++]
                val rhs = parseTerm()
                value = if (op == '+') value + rhs else value - rhs
            }
            return value
        }
        fun parseTerm(): Double {
            var value = parseFactor()
            while (i < s.length && (s[i] == '*' || s[i] == '/')) {
                val op = s[i++]
                val rhs = parseFactor()
                value = if (op == '*') value * rhs else value / rhs
            }
            return value
        }
        fun parseFactor(): Double {
            if (i >= s.length) throw IllegalArgumentException()
            if (s[i] == '-') { i++; return -parseFactor() }
            if (s[i] == '+') { i++; return parseFactor() }
            var value: Double
            if (s[i] == '(') {
                i++; value = parseExpression()
                if (i >= s.length || s[i] != ')') throw IllegalArgumentException()
                i++
            } else {
                val start = i
                while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                if (start == i) throw IllegalArgumentException()
                value = s.substring(start, i).toDouble()
            }
            if (i < s.length && s[i] == '%') { value /= 100.0; i++ }
            return value
        }
        val value = parseExpression()
        if (i != s.length || !value.isFinite()) throw IllegalArgumentException()
        return value
    }
}
