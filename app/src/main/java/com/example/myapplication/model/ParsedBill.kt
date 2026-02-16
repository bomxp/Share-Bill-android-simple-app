package com.example.myapplication.model

/**
 * Shared data model for OCR-parsed bill.
 * The parser itself is implemented by ocr_dev.
 * This model is consumed by the OCR Review screen.
 */
data class ParsedBill(
    val items: List<BillItem>,
    val detectedTotal: Long?,
    val detectedTax: Long?,
    val rawText: String,
    val confidence: Float,
    val imageUri: String,
)

data class BillItem(
    val name: String,
    val amount: Long,
    val quantity: Int = 1,
    val confidence: Float = 1.0f,
)
