package com.example

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class HistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val expression: String,
    val result: String
)

data class CalcTheme(
    val name: String,
    val background: Color,
    val displayBg: Color,
    val displayText: Color,
    val displayPreviewText: Color,
    val btnNumberBg: Color,
    val btnNumberText: Color,
    val btnOperatorBg: Color,
    val btnOperatorText: Color,
    val btnActionBg: Color,
    val btnActionText: Color,
    val btnEqualBg: Color,
    val btnEqualText: Color,
    val accentTint: Color
)

sealed interface CalculatorUiState {
    data class Active(
        val equation: String = "",
        val result: String = "",
        val livePreview: String = "",
        val isDeg: Boolean = true,
        val isScientificOpen: Boolean = false,
        val historyList: List<HistoryItem> = emptyList(),
        val currentThemeIndex: Int = 0,
        val isHistoryOpen: Boolean = false
    ) : CalculatorUiState
}

class CalculatorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorUiState.Active())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val parser = CalculatorParser()

    val themes = listOf(
        // Theme 0: Bento Light
        CalcTheme(
            name = "Bento Light",
            background = Color(0xFFF3F4F9), // Beautiful soft light background
            displayBg = Color(0xFFFFFFFF), // Slate screen Card Background / Sheet
            displayText = Color(0xFF0F172A), // Slate 900
            displayPreviewText = Color(0xFF64748B), // Slate 500
            btnNumberBg = Color(0xFFF8F9FE), // Accent light white keys
            btnNumberText = Color(0xFF1E293B), // Slate 800
            btnOperatorBg = Color(0xFF6366F1), // Indigo 500 operator background
            btnOperatorText = Color(0xFFFFFFFF),
            btnActionBg = Color(0xFFEEF2FF), // Indigo 50 action keys
            btnActionText = Color(0xFF4F46E5), // Indigo 600
            btnEqualBg = Color(0xFF4F46E5), // Indigo 600 equal key
            btnEqualText = Color(0xFFFFFFFF),
            accentTint = Color(0xFF4F46E5)
        ),
        // Theme 1: Bento Dark
        CalcTheme(
            name = "Bento Dark",
            background = Color(0xFF0F172A), // Midnight Dark background
            displayBg = Color(0xFF1E293B), // Slate 800 container
            displayText = Color(0xFFF8FAFC), // Slate 50
            displayPreviewText = Color(0xFF94A3B8), // Slate 400
            btnNumberBg = Color(0xFF1E293B), // Slate 800 keys
            btnNumberText = Color(0xFFF1F5F9), // Slate 100
            btnOperatorBg = Color(0xFF6366F1), // Indigo 500 operator background
            btnOperatorText = Color(0xFFFFFFFF),
            btnActionBg = Color(0xFF312E81), // Indigo 900 action keys
            btnActionText = Color(0xFFC7D2FE), // Indigo 200
            btnEqualBg = Color(0xFF4F46E5), // Indigo 600 equal key
            btnEqualText = Color(0xFFFFFFFF),
            accentTint = Color(0xFF818CF8)
        ),
        // Theme 2: Sunset Glow
        CalcTheme(
            name = "Sunset Glow",
            background = Color(0xFFFFF7ED), // Orange 50
            displayBg = Color(0xFFFFEDD5), // Orange 100
            displayText = Color(0xFF431407), // Deep Brown/Orange
            displayPreviewText = Color(0xFFEA580C), // Orange 600
            btnNumberBg = Color(0xFFFFFFFF),
            btnNumberText = Color(0xFF431407),
            btnOperatorBg = Color(0xFFFFE4E6), // Rose 100
            btnOperatorText = Color(0xFFE11D48), // Rose 600
            btnActionBg = Color(0xFFFFD8A8),
            btnActionText = Color(0xFFD97706),
            btnEqualBg = Color(0xFFEA580C), // Orange 600
            btnEqualText = Color(0xFFFFFFFF),
            accentTint = Color(0xFFEA580C)
        ),
        // Theme 3: Forest Moss
        CalcTheme(
            name = "Forest Moss",
            background = Color(0xFF0B1410), // Deep Pine dark
            displayBg = Color(0xFF14241E), // Sage background
            displayText = Color(0xFFE6F4EA), // Pale Mint
            displayPreviewText = Color(0xFF059669), // Emerald 600
            btnNumberBg = Color(0xFF1C352D),
            btnNumberText = Color(0xFF34D399), // Emerald 400
            btnOperatorBg = Color(0xFF064E3B), // Deep Emerald
            btnOperatorText = Color(0xFFA7F3D0), // Cream Mint
            btnActionBg = Color(0xFF234438),
            btnActionText = Color(0xFF86EFAC),
            btnEqualBg = Color(0xFF059669), // Emerald 600
            btnEqualText = Color(0xFFFFFFFF),
            accentTint = Color(0xFF34D399)
        )
    )

    fun onAction(action: CalculatorAction) {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        when (action) {
            is CalculatorAction.Digit -> appendToEquation(action.char)
            is CalculatorAction.Decimal -> appendDecimal()
            is CalculatorAction.Percentage -> appendPostFix("%")
            is CalculatorAction.Factorial -> appendPostFix("!")
            is CalculatorAction.Operator -> appendOperator(action.op)
            is CalculatorAction.Function -> appendFunction(action.func)
            CalculatorAction.ParenthesisOpen -> appendToEquation("(")
            CalculatorAction.ParenthesisClose -> appendToEquation(")")
            CalculatorAction.ConstantPi -> appendToEquation("π")
            CalculatorAction.ConstantE -> appendToEquation("e")
            CalculatorAction.Power -> appendToEquation("^")
            CalculatorAction.Clear -> clear()
            CalculatorAction.Delete -> deleteLast()
            CalculatorAction.Calculate -> evaluateResult()
            CalculatorAction.ToggleDegRad -> {
                _uiState.update { currentState.copy(isDeg = !currentState.isDeg) }
                updateLivePreview()
            }
            CalculatorAction.ToggleScientific -> {
                _uiState.update { currentState.copy(isScientificOpen = !currentState.isScientificOpen) }
            }
            CalculatorAction.CycleTheme -> {
                val nextTheme = (currentState.currentThemeIndex + 1) % themes.size
                _uiState.update { currentState.copy(currentThemeIndex = nextTheme) }
            }
            CalculatorAction.ToggleHistory -> {
                _uiState.update { currentState.copy(isHistoryOpen = !currentState.isHistoryOpen) }
            }
            CalculatorAction.ClearHistory -> {
                _uiState.update { currentState.copy(historyList = emptyList()) }
            }
            is CalculatorAction.SelectHistoryExpression -> {
                _uiState.update { 
                    currentState.copy(
                        equation = action.item.expression,
                        result = "",
                        isHistoryOpen = false
                    ) 
                }
                updateLivePreview()
            }
            is CalculatorAction.SelectHistoryResult -> {
                _uiState.update { 
                    currentState.copy(
                        equation = currentState.equation + action.item.result,
                        isHistoryOpen = false
                    ) 
                }
                updateLivePreview()
            }
        }
    }

    private fun appendToEquation(str: String) {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        // If there's an active error or result, carrying it forward or clearing first
        if (currentState.result.isNotEmpty()) {
            if (currentState.result == "Error" || currentState.result == "Format Error") {
                _uiState.update { currentState.copy(equation = str, result = "") }
            } else {
                // If it's a number, check if we are typing a digit or starting a calculation
                if (str in "0123456789.πe(") {
                    _uiState.update { currentState.copy(equation = str, result = "") }
                } else {
                    _uiState.update { currentState.copy(equation = currentState.result + str, result = "") }
                }
            }
        } else {
            _uiState.update { currentState.copy(equation = currentState.equation + str) }
        }
        updateLivePreview()
    }

    private fun appendDecimal() {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        if (currentState.result.isNotEmpty()) {
            _uiState.update { currentState.copy(equation = "0.", result = "") }
            updateLivePreview()
            return
        }
        val currentEq = currentState.equation
        if (currentEq.isEmpty()) {
            appendToEquation("0.")
            return
        }
        // Don't duplicate decimal points in a single number sequence
        val lastWord = currentEq.split(" ", "(", ")", "+", "-", "×", "÷", "^", "%", "!").lastOrNull() ?: ""
        if (!lastWord.contains(".")) {
            appendToEquation(".")
        }
    }

    private fun appendPostFix(postfix: String) {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        val currentEq = currentState.equation
        if (currentEq.isNotEmpty() && (currentEq.last() in '0'..'9' || currentEq.last() == ')' || currentEq.last() == 'e' || currentEq.last() == 'π')) {
            appendToEquation(postfix)
        }
    }

    private fun appendOperator(op: String) {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        var currentEq = currentState.equation
        
        // If standard result exists, bridge calculation
        if (currentState.result.isNotEmpty() && currentState.result != "Error" && currentState.result != "Format Error") {
            currentEq = currentState.result
            _uiState.update { currentState.copy(equation = currentEq, result = "") }
        }

        if (currentEq.isNotEmpty()) {
            val lastChar = currentEq.trim().lastOrNull()
            if (lastChar == '+' || lastChar == '-' || lastChar == '×' || lastChar == '÷') {
                // Replace the last operator instead of appending
                val updated = currentEq.trim().dropLast(1).trim() + " " + op + " "
                _uiState.update { currentState.copy(equation = updated) }
            } else {
                _uiState.update { currentState.copy(equation = currentEq + " " + op + " ") }
            }
        } else {
            // Support starting expression with unary operator like `-`
            if (op == "-") {
                _uiState.update { currentState.copy(equation = "-") }
            }
        }
        updateLivePreview()
    }

    private fun appendFunction(func: String) {
        appendToEquation("$func(")
    }

    private fun clear() {
        _uiState.update { 
            (it as? CalculatorUiState.Active)?.copy(
                equation = "",
                result = "",
                livePreview = ""
            ) ?: it
        }
    }

    private fun deleteLast() {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        val currentEq = currentState.equation
        if (currentState.result.isNotEmpty()) {
            _uiState.update { currentState.copy(result = "") }
            updateLivePreview()
            return
        }
        if (currentEq.isEmpty()) return

        // Smart deletion for multi-character functions at the end of the equation
        // (such as "arcsin(", "arccos(", "arctan(", "sin(", "cos(", "tan(", "sqrt(", "log(", "ln(")
        val funcs = listOf("arcsin(", "arccos(", "arctan(", "sin(", "cos(", "tan(", "sqrt(", "log(", "ln(")
        var deleted = false
        for (func in funcs) {
            if (currentEq.endsWith(func)) {
                val updated = currentEq.substring(0, currentEq.length - func.length)
                _uiState.update { currentState.copy(equation = updated) }
                deleted = true
                break
            }
        }

        if (!deleted) {
            // Trim whitespace on deletion to keep expression parsing clean
            val updated = if (currentEq.endsWith(" ")) {
                currentEq.trim().dropLast(1)
            } else {
                currentEq.dropLast(1)
            }
            _uiState.update { currentState.copy(equation = updated) }
        }
        updateLivePreview()
    }

    private fun evaluateResult() {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        val formula = currentState.equation.trim()
        if (formula.isEmpty()) return

        try {
            val value = parser.parse(formula, currentState.isDeg)
            val formatted = formatResult(value)
            
            // Add to history list (max 50 items)
            val newHistoryItem = HistoryItem(
                expression = formula,
                result = formatted
            )
            val updatedHistoryList = (listOf(newHistoryItem) + currentState.historyList).take(50)

            _uiState.update { 
                currentState.copy(
                    result = formatted,
                    livePreview = "",
                    historyList = updatedHistoryList
                ) 
            }
        } catch (e: Exception) {
            _uiState.update { currentState.copy(result = "Error") }
        }
    }

    private fun updateLivePreview() {
        val currentState = _uiState.value as? CalculatorUiState.Active ?: return
        val formula = currentState.equation.trim()
        
        // Don't show live preview for empty, single raw numbers, or equations ending in operators
        val isNumberOnly = formula.toDoubleOrNull() != null || formula.all { it.isDigit() || it == '.' }
        val endsWithOp = formula.endsWith("+") || formula.endsWith("-") || formula.endsWith("×") || formula.endsWith("÷") || formula.endsWith("^")
        
        if (formula.isEmpty() || isNumberOnly || endsWithOp) {
            _uiState.update { currentState.copy(livePreview = "") }
            return
        }

        try {
            // To evaluate intermediate results cleanly, balance unclosed parentheses
            val balancedFormula = balanceParentheses(formula)
            val value = parser.parse(balancedFormula, currentState.isDeg)
            if (value.isInfinite() || value.isNaN()) {
                _uiState.update { currentState.copy(livePreview = "") }
            } else {
                _uiState.update { currentState.copy(livePreview = "= " + formatResult(value)) }
            }
        } catch (e: Exception) {
            // Silent error during active typing to avoid flashing red lights
            _uiState.update { currentState.copy(livePreview = "") }
        }
    }

    private fun balanceParentheses(formula: String): String {
        val openCount = formula.count { it == '(' }
        val closeCount = formula.count { it == ')' }
        val diff = openCount - closeCount
        return if (diff > 0) {
            formula + ")".repeat(diff)
        } else {
            formula
        }
    }

    private fun formatResult(value: Double): String {
        if (value.isInfinite()) return "Infinity"
        if (value.isNaN()) return "Error"
        if (value == 0.0 || value == -0.0) return "0"
        
        val absVal = kotlin.math.abs(value)
        // If extremely large or extremely small, use scientific formatting
        if (absVal >= 1e15 || (absVal < 1e-9 && absVal > 0.0)) {
            return String.format("%.8e", value).replace("e+", "e")
        }
        
        // Check if value is integer
        if (value % 1.0 == 0.0 && absVal < 9e15) {
            return value.toLong().toString()
        }
        
        // Truncate to maximum of 12 decimals to avoid floating point binary errors
        val precision = 1e10
        val rounded = Math.round(value * precision) / precision
        val str = rounded.toString()
        return if (str.endsWith(".0")) {
            str.substring(0, str.length - 2)
        } else {
            str
        }
    }
}

sealed interface CalculatorAction {
    data class Digit(val char: String) : CalculatorAction
    data class Operator(val op: String) : CalculatorAction
    data class Function(val func: String) : CalculatorAction
    object Decimal : CalculatorAction
    object Percentage : CalculatorAction
    object Factorial : CalculatorAction
    object ParenthesisOpen : CalculatorAction
    object ParenthesisClose : CalculatorAction
    object ConstantPi : CalculatorAction
    object ConstantE : CalculatorAction
    object Power : CalculatorAction
    object Clear : CalculatorAction
    object Delete : CalculatorAction
    object Calculate : CalculatorAction
    object ToggleDegRad : CalculatorAction
    object ToggleScientific : CalculatorAction
    object CycleTheme : CalculatorAction
    object ToggleHistory : CalculatorAction
    object ClearHistory : CalculatorAction
    data class SelectHistoryExpression(val item: HistoryItem) : CalculatorAction
    data class SelectHistoryResult(val item: HistoryItem) : CalculatorAction
}
