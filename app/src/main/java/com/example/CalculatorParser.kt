package com.example

import kotlin.math.*

class CalculatorParser {
    fun parse(str: String, isDeg: Boolean): Double {
        // Sanitize string to standard characters
        val processed = str
            .replace(" ", "")
            .replace("×", "*")
            .replace("÷", "/")
        
        return object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < processed.length) processed[pos].code else -1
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
                if (pos < processed.length) {
                    throw RuntimeException("Unexpected character: " + ch.toChar() + " at index " + pos)
                }
                return x
            }

            // Grammar:
            // expression = term | expression `+` term | expression `-` term
            // term = factor | term `*` factor | term `/` factor
            // factor = `+` factor | `-` factor | `(` expression `)` | number | functionName factor | factor `^` factor

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm() // addition
                    else if (eat('-'.code)) x -= parseTerm() // subtraction
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor() // multiplication
                    else if (eat('/'.code)) {
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        x /= divisor // division
                    } else return x
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return +parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = this.pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    if (!eat(')'.code)) throw RuntimeException("Missing closing parenthesis")
                    x = parsePostfix(x)
                } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                    while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                    val numStr = processed.substring(startPos, this.pos)
                    x = if (numStr == ".") 0.0 else numStr.toDouble()
                    x = parsePostfix(x)
                } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = processed.substring(startPos, this.pos)
                    if (eat('('.code)) {
                        val arg = parseExpression()
                        if (!eat(')'.code)) throw RuntimeException("Missing closing parenthesis after $func")
                        
                        val argInRad = if (isDeg && (func == "sin" || func == "cos" || func == "tan")) {
                            java.lang.Math.toRadians(arg)
                        } else {
                            arg
                        }

                        x = when (func) {
                            "sin" -> sin(argInRad)
                            "cos" -> cos(argInRad)
                            "tan" -> tan(argInRad)
                            "asin" -> {
                                val r = asin(arg)
                                if (isDeg) java.lang.Math.toDegrees(r) else r
                            }
                            "acos" -> {
                                val r = acos(arg)
                                if (isDeg) java.lang.Math.toDegrees(r) else r
                            }
                            "atan" -> {
                                val r = atan(arg)
                                if (isDeg) java.lang.Math.toDegrees(r) else r
                            }
                            "sqrt" -> sqrt(arg)
                            "log" -> log10(arg)
                            "ln" -> ln(arg)
                            else -> throw RuntimeException("Unknown function: $func")
                        }
                    } else {
                        throw RuntimeException("Missing argument parentheses for function: $func")
                    }
                    x = parsePostfix(x)
                } else if (ch == 'π'.code || ch == 'p'.code) { // pi
                    nextChar()
                    x = PI
                    x = parsePostfix(x)
                } else if (ch == 'e'.code) { // e
                    nextChar()
                    x = E
                    x = parsePostfix(x)
                } else {
                    throw RuntimeException("Unexpected character: " + ch.toChar() + " at index " + pos)
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation

                return x
            }

            fun parsePostfix(base: Double): Double {
                var result = base
                while (true) {
                    if (eat('%'.code)) {
                        result /= 100.0
                    } else if (eat('!'.code)) {
                        result = factorial(result)
                    } else {
                        break
                    }
                }
                return result
            }

            fun factorial(n: Double): Double {
                if (n < 0.0) throw ArithmeticException("Factorial of negative value")
                if (n > 170.0) return Double.POSITIVE_INFINITY
                // Convert to long for standard integer factorial
                val arg = n.toLong()
                var result = 1.0
                for (i in 1..arg) {
                    result *= i
                }
                return result
            }
        }.parse()
    }
}
