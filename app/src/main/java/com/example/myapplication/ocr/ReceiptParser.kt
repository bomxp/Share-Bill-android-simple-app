package com.example.myapplication.ocr

import android.graphics.Rect
import com.example.myapplication.model.BillItem
import com.example.myapplication.model.ParsedBill
import com.google.mlkit.vision.text.Text
import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.max

/**
 * Parses ML Kit [Text] recognition results into a structured [ParsedBill].
 *
 * Handles Vietnamese receipt formats including:
 * - Comma and dot thousand separators (55,000 / 55.000)
 * - "K" shorthand (55K = 55,000)
 * - Vietnamese total, tax, discount, service charge keywords
 * - Diacritics normalization for robust keyword matching
 * - Metadata, payment, and void line exclusion
 */
class ReceiptParser {

    // ===== REGEX PATTERNS =====

    /** Primary VND price: 55,000 | 55.000 | 1,200,000 | 1.200.000 | 55000 with optional currency suffix */
    private val REGEX_VND_PRICE = Regex(
        """(\d{1,3}(?:[.,]\d{3})+|\d{4,})\s*(?:d(?:ong)?|vn[d])?""",
        RegexOption.IGNORE_CASE
    )

    /** K shorthand: 55K, 55k, 550K, 1.5K — but not product codes like "AB55K" */
    private val REGEX_K_SHORTHAND = Regex("""(?<!\w)(\d+(?:\.\d+)?)\s*[kK]\b""")

    /** Total keywords (Vietnamese diacritics-stripped + English) */
    private val REGEX_TOTAL_KEYWORD = Regex(
        """(tong\s*cong|thanh\s*tien|thanh\s*toan|tong\s*thanh\s*toan|""" +
                """tien\s*phai\s*tra|can\s*tra|tong\s*tien|tong\s*hoa\s*don|""" +
                """so\s*tien\s*thanh\s*toan|total|grand\s*total|amount\s*due|""" +
                """tong|cong)""",
        RegexOption.IGNORE_CASE
    )

    /** Subtotal keywords */
    private val REGEX_SUBTOTAL_KEYWORD = Regex(
        """(tam\s*tinh|tien\s*hang|cong\s*tien\s*hang|tong\s*tien\s*hang|subtotal|sub\s*-?\s*total)""",
        RegexOption.IGNORE_CASE
    )

    /** Tax keywords */
    private val REGEX_TAX_KEYWORD = Regex(
        """(thue\s*(?:gtgt|vat|suat)?|tien\s*thue|vat|tax|gst)""",
        RegexOption.IGNORE_CASE
    )

    /** Discount keywords */
    private val REGEX_DISCOUNT_KEYWORD = Regex(
        """(giam\s*gia|khuyen\s*ma[il]|chiet\s*khau|uu\s*dai|""" +
                """voucher|ma\s*giam|discount|promo|km\b|mien\s*phi|tang\b|free)""",
        RegexOption.IGNORE_CASE
    )

    /** Service charge keywords */
    private val REGEX_SERVICE_CHARGE_KEYWORD = Regex(
        """(phi\s*(?:dich\s*vu|phuc\s*vu|dv|pv)|service\s*(?:charge|fee))""",
        RegexOption.IGNORE_CASE
    )

    /** Payment-related keywords — lines to exclude from item parsing */
    private val REGEX_PAYMENT_KEYWORD = Regex(
        """(tien\s*mat|tien\s*thua|tra\s*lai|khach\s*dua|chuyen\s*khoan|""" +
                """the\s*(?:tin\s*dung|ghi\s*no)?|vi\s*dien\s*tu|momo|zalopay|vnpay|""" +
                """cash|card|visa|master|change|amount\s*tendered)""",
        RegexOption.IGNORE_CASE
    )

    /** Metadata keywords — lines to exclude from item parsing */
    private val REGEX_METADATA_KEYWORD = Regex(
        """(ban\s*(?:so)?|so\s*ban|nhan\s*vien|thu\s*ngan|""" +
                """ngay|gio\s*(?:vao|ra)?|hoa\s*don\s*so|so\s*(?:hd|phieu)|""" +
                """table|order|cashier|date|time|receipt|check\s*#|""" +
                """cam\s*on|hen\s*gap|thank|wifi|wi-fi|www\.|@|tel|dt\s*:|fax|mst\s*:)""",
        RegexOption.IGNORE_CASE
    )

    /** Void/cancelled item keywords */
    private val REGEX_VOID_KEYWORD = Regex(
        """(huy|xoa|void|cancel)""",
        RegexOption.IGNORE_CASE
    )

    /** Sub-line indicator (detail line under a parent item — skip) */
    private val REGEX_SUBLINE_INDICATOR = Regex(
        """^\s*(?:\d+(?:\.\d+)?\s*(?:kg|g|ml|l)\s*x|(?:\d+)\s*x\s*\d)""",
        RegexOption.IGNORE_CASE
    )

    /** Quantity patterns: x3, x 3, 3x, SL:3, so luong: 3, qty: 3 */
    private val REGEX_QUANTITY = Regex(
        """(?:x\s*(\d+)|(\d+)\s*x|sl\s*:?\s*(\d+)|so\s*luong\s*:?\s*(\d+)|qty\s*:?\s*(\d+))""",
        RegexOption.IGNORE_CASE
    )

    /** Separator lines (--- === *** etc.) */
    private val REGEX_SEPARATOR = Regex("""^[\s\-=*_.]{4,}$""")

    // ===== PUBLIC API =====

    /**
     * Parses an ML Kit [Text] result into a [ParsedBill].
     * Never throws — returns an empty/low-confidence result on bad input.
     */
    fun parse(text: Text, imageUri: String = ""): ParsedBill {
        return try {
            parseInternal(text, imageUri)
        } catch (_: Exception) {
            ParsedBill(
                items = emptyList(),
                detectedTotal = null,
                detectedTax = null,
                rawText = text.text,
                confidence = 0f,
                imageUri = imageUri,
            )
        }
    }

    // ===== INTERNAL =====

    /** Max reasonable VND price for a single line item or total (1 billion VND). Filters barcodes. */
    private val MAX_VND_PRICE = 1_000_000_000L

    private fun parseInternal(text: Text, imageUri: String): ParsedBill {
        val lines = text.textBlocks.flatMap { block ->
            block.lines.map { line ->
                LineInfo(
                    text = line.text.trim(),
                    mlConfidence = line.confidence,
                    boundingBox = line.boundingBox,
                )
            }
        }

        val items = mutableListOf<BillItem>()
        var detectedTotal: Long? = null
        var detectedTax: Long? = null
        var detectedDiscount: Long? = null
        var detectedServiceCharge: Long? = null

        // Collect keyword lines without prices for spatial matching fallback
        val totalKeywordLines = mutableListOf<LineInfo>()
        val taxKeywordLines = mutableListOf<LineInfo>()
        // Collect all price-only lines for spatial matching
        val priceOnlyLines = mutableListOf<Pair<LineInfo, Long>>()

        for (lineInfo in lines) {
            val rawLine = lineInfo.text
            if (rawLine.isBlank()) continue

            // Skip separator lines
            if (REGEX_SEPARATOR.matches(rawLine)) continue

            // Normalize for keyword matching (strip Vietnamese diacritics)
            val normalized = normalizeVietnamese(rawLine).lowercase()

            // 1. Skip metadata lines
            if (REGEX_METADATA_KEYWORD.containsMatchIn(normalized)) continue

            // 2. Skip voided lines
            if (REGEX_VOID_KEYWORD.containsMatchIn(normalized)) continue

            // 3. Skip payment lines
            if (REGEX_PAYMENT_KEYWORD.containsMatchIn(normalized)) continue

            // 4. Skip sub-detail lines
            if (REGEX_SUBLINE_INDICATOR.containsMatchIn(rawLine)) continue

            // Check if this line has a total/tax keyword (even without a price)
            val hasTotalKeyword = REGEX_TOTAL_KEYWORD.containsMatchIn(normalized) &&
                !REGEX_SUBTOTAL_KEYWORD.containsMatchIn(normalized)
            val hasSubtotalKeyword = REGEX_SUBTOTAL_KEYWORD.containsMatchIn(normalized)
            val hasTaxKeyword = REGEX_TAX_KEYWORD.containsMatchIn(normalized)

            // Try to extract a price from this line
            val priceResult = extractPrice(rawLine)

            if (priceResult == null) {
                // No price on this line — remember keyword lines for spatial matching
                if (hasTotalKeyword || hasSubtotalKeyword) {
                    totalKeywordLines.add(lineInfo)
                }
                if (hasTaxKeyword) {
                    taxKeywordLines.add(lineInfo)
                }
                continue
            }

            val price = priceResult.amount

            // Filter unreasonable prices (barcodes)
            if (price > MAX_VND_PRICE) continue

            val itemName = rawLine.removeRange(priceResult.matchRange).trim()
                .trimEnd('.', ',', ':', '-', ' ')
            val normalizedName = normalizeVietnamese(itemName).lowercase()

            // Check if this is a price-only line (very short remaining text)
            val isStandalonePrice = itemName.length <= 3

            // 5. Check total keywords on this line
            if (REGEX_TOTAL_KEYWORD.containsMatchIn(normalizedName) &&
                !REGEX_SUBTOTAL_KEYWORD.containsMatchIn(normalizedName)
            ) {
                if (detectedTotal == null || price > detectedTotal) {
                    detectedTotal = price
                }
                continue
            }

            if (REGEX_SUBTOTAL_KEYWORD.containsMatchIn(normalizedName)) {
                if (detectedTotal == null) {
                    detectedTotal = price
                }
                continue
            }

            // 6. Check tax keywords
            if (REGEX_TAX_KEYWORD.containsMatchIn(normalizedName)) {
                detectedTax = price
                continue
            }

            // 7. Check service charge keywords
            if (REGEX_SERVICE_CHARGE_KEYWORD.containsMatchIn(normalizedName)) {
                detectedServiceCharge = price
                continue
            }

            // 8. Check discount keywords
            if (REGEX_DISCOUNT_KEYWORD.containsMatchIn(normalizedName)) {
                detectedDiscount = price
                continue
            }

            // Track standalone price lines for spatial matching
            if (isStandalonePrice) {
                priceOnlyLines.add(lineInfo to price)
            }

            // 9. This is a regular item line
            val quantity = extractQuantity(rawLine) ?: 1
            val cleanedName = removeQuantityPattern(itemName).trim()
                .trimStart('.', ',', ':', '-', ' ')
                .trimEnd('.', ',', ':', '-', ' ')

            if (cleanedName.isNotBlank() && price > 0) {
                items.add(
                    BillItem(
                        name = cleanedName,
                        amount = price,
                        quantity = quantity,
                        confidence = lineInfo.mlConfidence,
                    )
                )
            }
        }

        // ===== SPATIAL MATCHING FALLBACK =====
        // If no total found via same-line matching, use bounding boxes to match
        // total keyword lines with price-only lines at the same Y-coordinate
        if (detectedTotal == null && totalKeywordLines.isNotEmpty() && priceOnlyLines.isNotEmpty()) {
            detectedTotal = spatialMatchPrice(totalKeywordLines, priceOnlyLines)
        }

        if (detectedTax == null && taxKeywordLines.isNotEmpty() && priceOnlyLines.isNotEmpty()) {
            val spatialTax = spatialMatchPrice(taxKeywordLines, priceOnlyLines)
            if (spatialTax != null && spatialTax <= MAX_VND_PRICE) {
                detectedTax = spatialTax
            }
        }

        // Filter unreasonable tax values
        if (detectedTax != null && detectedTax > MAX_VND_PRICE) {
            detectedTax = null
        }

        // Calculate confidence
        val itemSum = items.sumOf { it.amount * it.quantity.toLong() }
        val confidence = when {
            detectedTotal != null && detectedTotal > 0 -> {
                val diff = abs(itemSum - detectedTotal).toFloat()
                val ratio = diff / max(detectedTotal.toFloat(), 1f)
                (1f - ratio).coerceIn(0f, 1f)
            }
            items.isNotEmpty() -> 0.5f
            else -> 0f
        }

        return ParsedBill(
            items = items,
            detectedTotal = detectedTotal,
            detectedTax = detectedTax,
            rawText = text.text,
            confidence = confidence,
            imageUri = imageUri,
        )
    }

    /**
     * Spatial matching: find a price line at the same Y-coordinate as a keyword line.
     * Vietnamese receipts have tabular layouts where the label column and value column
     * are recognized as separate text blocks by ML Kit.
     */
    private fun spatialMatchPrice(
        keywordLines: List<LineInfo>,
        priceLines: List<Pair<LineInfo, Long>>,
    ): Long? {
        // Try bounding-box Y overlap first
        for (kwLine in keywordLines) {
            val kwBox = kwLine.boundingBox ?: continue
            val kwMidY = (kwBox.top + kwBox.bottom) / 2
            val kwHeight = kwBox.bottom - kwBox.top

            // Find price lines whose vertical center is within 1x line height of keyword center
            val tolerance = max(kwHeight, 30) // at least 30px tolerance
            var bestMatch: Long? = null
            var bestDistance = Int.MAX_VALUE

            for ((priceLine, price) in priceLines) {
                val priceBox = priceLine.boundingBox ?: continue
                val priceMidY = (priceBox.top + priceBox.bottom) / 2
                val distance = abs(kwMidY - priceMidY)

                if (distance < tolerance && distance < bestDistance) {
                    // Prefer price to the RIGHT of keyword
                    if (priceBox.left >= kwBox.left) {
                        bestMatch = price
                        bestDistance = distance
                    }
                }
            }

            if (bestMatch != null) return bestMatch
        }

        // Fallback: if no bounding box match, look for the largest price among
        // price-only lines (common total pattern at bottom of receipt)
        val validPrices = priceLines.map { it.second }.filter { it in 1000..MAX_VND_PRICE }
        return validPrices.maxOrNull()
    }

    // ===== PRICE EXTRACTION =====

    private data class PriceResult(val amount: Long, val matchRange: IntRange)

    /**
     * Extracts the rightmost price from a line, trying standard VND format first,
     * then K shorthand as fallback.
     */
    private fun extractPrice(line: String): PriceResult? {
        // Try standard VND price (rightmost match)
        val vndMatch = REGEX_VND_PRICE.findAll(line).lastOrNull()
        if (vndMatch != null) {
            val amount = parseVndAmount(vndMatch.groupValues[1])
            if (amount > 0) {
                return PriceResult(amount, vndMatch.range)
            }
        }

        // Fallback: try K shorthand
        val kMatch = REGEX_K_SHORTHAND.findAll(line).lastOrNull()
        if (kMatch != null) {
            val amount = parseKShorthand(kMatch.groupValues[1])
            if (amount > 0) {
                return PriceResult(amount, kMatch.range)
            }
        }

        return null
    }

    // ===== QUANTITY EXTRACTION =====

    /**
     * Extracts quantity from item text.
     * Returns null if no quantity pattern found (caller should default to 1).
     */
    fun extractQuantity(text: String): Int? {
        val normalizedText = normalizeVietnamese(text)
        val match = REGEX_QUANTITY.find(normalizedText) ?: return null
        // Groups: (1) x(\d+), (2) (\d+)x, (3) sl:(\d+), (4) so luong:(\d+), (5) qty:(\d+)
        for (i in 1..5) {
            val value = match.groupValues[i]
            if (value.isNotEmpty()) {
                return value.toIntOrNull()
            }
        }
        return null
    }

    /**
     * Removes quantity patterns from item name text.
     */
    private fun removeQuantityPattern(text: String): String {
        return REGEX_QUANTITY.replace(text, "").trim()
    }

    // ===== AMOUNT PARSING =====

    companion object {
        /**
         * Parses a VND amount string, removing comma/dot thousand separators.
         * Examples: "55,000" -> 55000, "55.000" -> 55000, "1,200,000" -> 1200000
         */
        fun parseVndAmount(raw: String): Long {
            return raw.replace(Regex("[.,]"), "").toLongOrNull() ?: 0L
        }

        /**
         * Parses K shorthand: "55" -> 55000, "1.5" -> 1500
         */
        fun parseKShorthand(numStr: String): Long {
            val num = numStr.toDoubleOrNull() ?: return 0L
            return (num * 1000).toLong()
        }

        /**
         * Strips all Vietnamese diacritics from text for keyword matching.
         * Examples:
         *   "Tong cong" -> "Tong cong" (unchanged)
         *   "Thanh tien" -> "Thanh tien" (unchanged)
         *   "Phi dich vu" -> "Phi dich vu" (unchanged)
         *   "Don gia" -> "Don gia" (unchanged)
         */
        fun normalizeVietnamese(text: String): String {
            val nfd = Normalizer.normalize(text, Normalizer.Form.NFD)
            val stripped = nfd.replace(Regex("[\\p{InCombiningDiacriticalMarks}]"), "")
            return stripped.replace('\u0111', 'd').replace('\u0110', 'D')
        }
    }

    private data class LineInfo(
        val text: String,
        val mlConfidence: Float,
        val boundingBox: Rect? = null,
    )
}
