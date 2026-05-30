package com.example.ui

import android.util.Log

object FormulaEvaluator {
    fun evaluate(rawExpression: String, cells: Map<String, String>): String {
        if (!rawExpression.startsWith("=")) {
            return rawExpression
        }
        val clean = rawExpression.substring(1).trim()
        
        return try {
            when {
                clean.startsWith("SUM", ignoreCase = true) -> {
                    val range = extractRange(clean) ?: return "0"
                    val sum = sumRange(range, cells)
                    if (sum == sum.toInt().toDouble()) sum.toInt().toString() else String.format("%.2f", sum)
                }
                clean.startsWith("AVERAGE", ignoreCase = true) -> {
                    val range = extractRange(clean) ?: return "0"
                    val avg = averageRange(range, cells)
                    if (avg == avg.toInt().toDouble()) avg.toInt().toString() else String.format("%.2f", avg)
                }
                clean.contains("-") -> {
                    val parts = clean.split("-")
                    if (parts.size == 2) {
                        val val1 = getNumericValue(parts[0].trim(), cells)
                        val val2 = getNumericValue(parts[1].trim(), cells)
                        val diff = val1 - val2
                        if (diff == diff.toInt().toDouble()) diff.toInt().toString() else String.format("%.2f", diff)
                    } else "ERR!"
                }
                clean.contains("+") -> {
                    val parts = clean.split("+")
                    if (parts.size == 2) {
                        val val1 = getNumericValue(parts[0].trim(), cells)
                        val val2 = getNumericValue(parts[1].trim(), cells)
                        val sum = val1 + val2
                        if (sum == sum.toInt().toDouble()) sum.toInt().toString() else String.format("%.2f", sum)
                    } else "ERR!"
                }
                clean.contains("*") -> {
                    val parts = clean.split("*")
                    if (parts.size == 2) {
                        val val1 = getNumericValue(parts[0].trim(), cells)
                        val val2 = getNumericValue(parts[1].trim(), cells)
                        val prod = val1 * val2
                        if (prod == prod.toInt().toDouble()) prod.toInt().toString() else String.format("%.2f", prod)
                    } else "ERR!"
                }
                clean.contains("/") -> {
                    val parts = clean.split("/")
                    if (parts.size == 2) {
                        val val1 = getNumericValue(parts[0].trim(), cells)
                        val val2 = getNumericValue(parts[1].trim(), cells)
                        if (val2 == 0.0) "DIV_0!" else {
                            val div = val1 / val2
                            if (div == div.toInt().toDouble()) div.toInt().toString() else String.format("%.2f", div)
                        }
                    } else "ERR!"
                }
                else -> {
                    // Just look up target cell if it's a simple pointer (e.g., =A1)
                    val value = cells[clean] ?: ""
                    if (value.startsWith("=")) evaluate(value, cells) else value
                }
            }
        } catch (e: Exception) {
            Log.e("FormulaEvaluator", "Error computing formula '$rawExpression'", e)
            "#ERR!"
        }
    }

    private fun extractRange(expression: String): String? {
        val openParen = expression.indexOf("(")
        val closeParen = expression.indexOf(")")
        if (openParen != -1 && closeParen != -1 && closeParen > openParen) {
            return expression.substring(openParen + 1, closeParen).trim()
        }
        return null
    }

    private fun sumRange(range: String, cells: Map<String, String>): Double {
        val expandedCellRefs = expandRange(range)
        var sum = 0.0
        for (ref in expandedCellRefs) {
            sum += getNumericValue(ref, cells)
        }
        return sum
    }

    private fun averageRange(range: String, cells: Map<String, String>): Double {
        val expandedCellRefs = expandRange(range)
        if (expandedCellRefs.isEmpty()) return 0.0
        var sum = 0.0
        var count = 0
        for (ref in expandedCellRefs) {
            sum += getNumericValue(ref, cells)
            count++
        }
        return if (count == 0) 0.0 else sum / count
    }

    private fun expandRange(range: String): List<String> {
        val parts = range.split(":")
        if (parts.size != 2) return listOf(range)
        val start = parts[0].trim()
        val end = parts[1].trim()

        val startCol = start[0]
        val startRow = start.substring(1).toIntOrNull() ?: return emptyList()
        val endCol = end[0]
        val endRow = end.substring(1).toIntOrNull() ?: return emptyList()

        val list = mutableListOf<String>()
        for (col in startCol..endCol) {
            for (row in startRow..endRow) {
                list.add("$col$row")
            }
        }
        return list
    }

    private fun getNumericValue(refOrVal: String, cells: Map<String, String>): Double {
        // Check if ref is a raw numeric value first
        val rawNum = refOrVal.toDoubleOrNull()
        if (rawNum != null) return rawNum

        // Otherwise look up in cell map
        val cellVal = cells[refOrVal] ?: ""
        if (cellVal.startsWith("=")) {
            // Evaluated child formula (simple recursion)
            return evaluate(cellVal, cells).toDoubleOrNull() ?: 0.0
        }
        return cellVal.toDoubleOrNull() ?: 0.0
    }
}
