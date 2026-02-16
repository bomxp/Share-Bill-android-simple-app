package com.example.myapplication.ocr

import com.example.myapplication.model.ParsedBill

object ParsedBillHolder {
    var parsedBill: ParsedBill? = null

    fun consume(): ParsedBill? {
        val bill = parsedBill
        parsedBill = null
        return bill
    }
}
