package com.example.myapplication.export

import com.example.myapplication.model.Expense
import com.example.myapplication.model.Transaction
import com.example.myapplication.split.formatVnd
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    private fun String.csvEscape(): String {
        return if (contains(",") || contains("\"") || contains("\n")) {
            "\"${replace("\"", "\"\"")}\""
        } else {
            this
        }
    }

    fun exportGroupToCsv(
        groupName: String,
        expenses: List<Expense>,
        settlements: List<Transaction>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Group: ${groupName.csvEscape()}")
        sb.appendLine()
        sb.appendLine("Date,Title,Payer,Total,Split Method")
        for (expense in expenses) {
            sb.appendLine(
                "${formatDate(expense.createdAt)},${expense.title.csvEscape()}," +
                    "${expense.payerName.csvEscape()},${expense.totalAmount},${expense.splitMethod}"
            )
        }
        sb.appendLine()
        sb.appendLine("Settlement Suggestions")
        sb.appendLine("From,To,Amount")
        for (tx in settlements) {
            sb.appendLine("${tx.from.name.csvEscape()},${tx.to.name.csvEscape()},${tx.amount}")
        }
        return sb.toString()
    }
}
