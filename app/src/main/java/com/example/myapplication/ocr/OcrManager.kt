package com.example.myapplication.ocr

import android.graphics.Bitmap
import com.example.myapplication.model.ParsedBill
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.min

/**
 * Manages the full OCR pipeline: bitmap preprocessing -> ML Kit recognition -> parsing.
 *
 * Usage:
 * ```
 * val ocrManager = OcrManager()
 * val parsedBill = ocrManager.recognizeAndParse(bitmap)
 * ```
 */
class OcrManager {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.Builder().build())
    private val parser = ReceiptParser()

    /**
     * Preprocesses a bitmap, runs ML Kit text recognition, and parses the result.
     *
     * @param bitmap The input bitmap (e.g., from camera capture or gallery pick).
     * @param imageUri Optional URI string for tracking the source image.
     * @return A [ParsedBill] with parsed items, total, tax, and confidence.
     *
     * This function never throws. On any error, it returns an empty ParsedBill
     * with 0 confidence.
     */
    suspend fun recognizeAndParse(bitmap: Bitmap, imageUri: String = ""): ParsedBill {
        return try {
            val preprocessed = preprocessBitmap(bitmap)
            val inputImage = InputImage.fromBitmap(preprocessed, 0)
            val text = awaitTask(inputImage)
            parser.parse(text, imageUri)
        } catch (_: Exception) {
            ParsedBill(
                items = emptyList(),
                detectedTotal = null,
                detectedTax = null,
                rawText = "",
                confidence = 0f,
                imageUri = imageUri,
            )
        }
    }

    /**
     * Suspends and awaits the ML Kit text recognition task.
     */
    private suspend fun awaitTask(inputImage: InputImage): Text {
        return suspendCancellableCoroutine { continuation ->
            recognizer.process(inputImage)
                .addOnSuccessListener { text ->
                    if (continuation.isActive) {
                        continuation.resume(text)
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
        }
    }

    /**
     * Preprocesses a bitmap for OCR:
     * - Resizes to max 2048px on the longest side (memory safety)
     * - Preserves aspect ratio
     *
     * @param original The original bitmap.
     * @return A resized bitmap (or the original if already small enough).
     */
    private fun preprocessBitmap(original: Bitmap): Bitmap {
        val maxDimension = 2048f
        val longestSide = max(original.width, original.height).toFloat()
        if (longestSide <= maxDimension) return original

        val scale = min(maxDimension / longestSide, 1f)
        val newWidth = (original.width * scale).toInt()
        val newHeight = (original.height * scale).toInt()

        return Bitmap.createScaledBitmap(original, newWidth, newHeight, true)
    }
}
