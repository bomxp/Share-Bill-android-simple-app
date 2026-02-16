package com.example.myapplication.ocr

object ReviewedBillHolder {
    var title: String? = null
    var totalAmount: Long? = null

    fun consume(): Pair<String?, Long?> {
        val result = Pair(title, totalAmount)
        title = null
        totalAmount = null
        return result
    }
}
