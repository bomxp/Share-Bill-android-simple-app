package com.example.myapplication.split

import com.example.myapplication.model.ParsedBill
import com.example.myapplication.model.SplitMethod

/**
 * Rule-based split method suggestion (no ML).
 */
object SmartSplitSuggestion {

    fun suggest(
        parsedBill: ParsedBill?,
        groupHistory: List<SplitMethod>,
        memberCount: Int,
    ): SplitMethod {
        // Rule 1: If OCR parsed multiple distinct items >= memberCount -> suggest ITEM-based
        if (parsedBill != null && parsedBill.items.size >= memberCount) {
            return SplitMethod.ITEM
        }

        // Rule 2: If group historically uses one method >60% of the time -> suggest that
        if (groupHistory.size >= 3) {
            val methodCounts = groupHistory.groupingBy { it }.eachCount()
            val dominant = methodCounts.maxByOrNull { it.value }
            if (dominant != null) {
                val ratio = dominant.value.toFloat() / groupHistory.size
                if (ratio > 0.6f) return dominant.key
            }
        }

        // Rule 3: If all recent expenses (last 5) used same method -> suggest that
        val recent = groupHistory.takeLast(5)
        if (recent.size >= 3 && recent.all { it == recent.first() }) {
            return recent.first()
        }

        // Rule 4: Small group (<= 3) -> EQUAL
        if (memberCount <= 3) return SplitMethod.EQUAL

        // Default
        return SplitMethod.EQUAL
    }
}
