package com.example.myapplication.split

import java.text.NumberFormat
import java.util.Locale

/**
 * Round an amount to the nearest 1000 VND.
 */
fun roundVnd(amount: Long): Long = ((amount + 500) / 1000) * 1000

/**
 * Format a VND amount for display: e.g. "1,234,000d"
 */
fun formatVnd(amount: Long): String {
    val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
    return "${formatter.format(amount)}\u20AB"
}

/**
 * Adjusts shares so they sum exactly to [expectedTotal].
 * Distributes remainder 1 VND at a time to members with largest shares.
 */
fun adjustRounding(shares: MutableMap<Long, Long>, expectedTotal: Long) {
    val diff = expectedTotal - shares.values.sum()
    if (diff == 0L) return
    val sorted = shares.entries.sortedByDescending { it.value }
    val step = if (diff > 0) 1L else -1L
    val absDiff = if (diff > 0) diff else -diff
    for (i in 0 until absDiff.toInt()) {
        val key = sorted[i % sorted.size].key
        shares[key] = shares[key]!! + step
    }
}
