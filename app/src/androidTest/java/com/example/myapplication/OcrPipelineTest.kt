package com.example.myapplication

import android.graphics.BitmapFactory
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.ocr.OcrManager
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Instrumented test that runs OcrManager on Vietnamese receipt images
 * pushed to the app's external files directory and outputs results via logcat.
 *
 * Push images to: /sdcard/Android/data/com.example.myapplication/files/ocr_test/
 * Results: parsed from logcat tag "OCR_RESULT_JSON" (one JSON line per image)
 */
@RunWith(AndroidJUnit4::class)
class OcrPipelineTest {

    @Test
    fun testOcrOnReceiptImages() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val ocrManager = OcrManager()

        // Use app-private external storage (no permissions needed)
        val testDir = File(context.getExternalFilesDir(null), "ocr_test")
        if (!testDir.exists() || !testDir.isDirectory) {
            Log.e(TAG, "Test directory not found: ${testDir.absolutePath}")
            Log.e(TAG, "Push images to: adb push <images> /sdcard/Android/data/${context.packageName}/files/ocr_test/")
            return@runBlocking
        }

        val imageFiles = testDir.listFiles { file ->
            file.isFile && file.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp")
        }?.sortedBy { it.name } ?: emptyList()

        Log.i(TAG, "Found ${imageFiles.size} images to test")

        val results = StringBuilder()
        results.appendLine("[")

        for ((index, imageFile) in imageFiles.withIndex()) {
            Log.i(TAG, "Processing [${index + 1}/${imageFiles.size}]: ${imageFile.name}")

            val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
            if (bitmap == null) {
                Log.w(TAG, "  Could not decode: ${imageFile.name}")
                appendResult(results, imageFile.name, 0, null, null, "", index < imageFiles.size - 1)
                continue
            }

            val startTime = System.currentTimeMillis()
            val parsedBill = ocrManager.recognizeAndParse(bitmap, imageFile.absolutePath)
            val elapsed = System.currentTimeMillis() - startTime

            val itemsJson = parsedBill.items.joinToString(",\n        ") { item ->
                """{"name": "${escapeJson(item.name)}", "amount": ${item.amount}, "qty": ${item.quantity}, "conf": ${item.confidence}}"""
            }

            Log.i(TAG, "  Items: ${parsedBill.items.size}, Total: ${parsedBill.detectedTotal}, " +
                "Tax: ${parsedBill.detectedTax}, Confidence: ${parsedBill.confidence}, Time: ${elapsed}ms")
            for (item in parsedBill.items) {
                Log.i(TAG, "    - ${item.name}: ${item.amount} x${item.quantity}")
            }
            if (parsedBill.rawText.isNotEmpty()) {
                Log.i(TAG, "  Raw text (first 200 chars): ${parsedBill.rawText.take(200)}")
            }

            // Output compact result via logcat (no items array — avoids logcat line length limit)
            val compactJson = """{"img_id":"${imageFile.name}","items_count":${parsedBill.items.size},"detected_total":${parsedBill.detectedTotal ?: "null"},"detected_tax":${parsedBill.detectedTax ?: "null"},"confidence":${parsedBill.confidence},"elapsed_ms":$elapsed,"raw_text_length":${parsedBill.rawText.length}}"""
            Log.i(RESULT_TAG, compactJson)

            // Dump raw text lines for debugging (split into chunks to avoid logcat limits)
            val rawLines = parsedBill.rawText.split("\n")
            for ((lineIdx, rawLine) in rawLines.withIndex()) {
                if (rawLine.isNotBlank()) {
                    Log.d(RAW_TAG, "${imageFile.name}|$lineIdx|$rawLine")
                }
            }

            if (index > 0) results.appendLine(",")
            results.appendLine("""  {
    "img_id": "${imageFile.name}",
    "items_count": ${parsedBill.items.size},
    "items": [$itemsJson],
    "detected_total": ${parsedBill.detectedTotal ?: "null"},
    "detected_tax": ${parsedBill.detectedTax ?: "null"},
    "confidence": ${parsedBill.confidence},
    "elapsed_ms": $elapsed,
    "raw_text_length": ${parsedBill.rawText.length}
  }""")

            bitmap.recycle()
        }

        results.appendLine("\n]")

        // Write results to file
        val outputFile = File(testDir, "results.json")
        outputFile.writeText(results.toString())
        Log.i(TAG, "Results written to: ${outputFile.absolutePath}")
    }

    private fun appendResult(
        sb: StringBuilder,
        imgId: String,
        itemsCount: Int,
        detectedTotal: Long?,
        confidence: Float?,
        rawText: String,
        hasMore: Boolean,
    ) {
        sb.appendLine("""  {
    "img_id": "$imgId",
    "items_count": $itemsCount,
    "items": [],
    "detected_total": ${detectedTotal ?: "null"},
    "detected_tax": null,
    "confidence": ${confidence ?: 0},
    "elapsed_ms": 0,
    "raw_text_length": ${rawText.length}
  }${if (hasMore) "," else ""}""")
    }

    private fun escapeJson(s: String): String {
        return s.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    companion object {
        private const val TAG = "OcrPipelineTest"
        private const val RESULT_TAG = "OCR_RESULT_JSON"
        private const val RAW_TAG = "OCR_RAW_TEXT"
    }
}
