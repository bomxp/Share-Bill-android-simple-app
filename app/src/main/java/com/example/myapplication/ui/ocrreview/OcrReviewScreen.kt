package com.example.myapplication.ui.ocrreview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.BillItem
import com.example.myapplication.model.ParsedBill
import com.example.myapplication.ocr.ParsedBillHolder
import com.example.myapplication.ocr.ReviewedBillHolder
import com.example.myapplication.split.formatVnd
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.math.abs

@Composable
fun OcrReviewRoute(
    onBack: () -> Unit,
    onProceedToSplit: (Long) -> Unit,
    groupId: Long = 0L,
) {
    val bill = remember {
        ParsedBillHolder.consume() ?: ParsedBill(
            items = emptyList(),
            detectedTotal = null,
            detectedTax = null,
            rawText = "",
            confidence = 0f,
            imageUri = "",
        )
    }

    OcrReviewScreen(
        parsedBill = bill,
        onBack = onBack,
        onProceedToSplit = { onProceedToSplit(groupId) },
    )
}

data class EditableBillItem(
    var name: String,
    var amount: Long,
    var quantity: Int,
    val confidence: Float,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OcrReviewScreen(
    parsedBill: ParsedBill,
    onBack: () -> Unit,
    onProceedToSplit: () -> Unit,
) {
    val items = remember {
        mutableStateListOf<EditableBillItem>().apply {
            addAll(parsedBill.items.map {
                EditableBillItem(it.name, it.amount, it.quantity, it.confidence)
            })
        }
    }
    var editableTotal by remember {
        mutableStateOf(parsedBill.detectedTotal?.toString() ?: "")
    }

    val itemSum = items.sumOf { it.amount * it.quantity }
    val detectedTotal = editableTotal.toLongOrNull()
    val hasMismatch = detectedTotal != null && abs(itemSum - detectedTotal) > detectedTotal * 0.05

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Review OCR Results") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            // Confidence
            Text(
                text = "Confidence: ${(parsedBill.confidence * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = if (parsedBill.confidence > 0.7f) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mismatch warning
            if (hasMismatch) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sum of items (${formatVnd(itemSum)}) differs from total (${formatVnd(detectedTotal ?: 0)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Items list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(items) { index, item ->
                    OcrItemRow(
                        item = item,
                        onNameChange = { items[index] = item.copy(name = it) },
                        onAmountChange = { newAmt ->
                            items[index] = item.copy(amount = newAmt.toLongOrNull() ?: 0L)
                        },
                        onDelete = { items.removeAt(index) },
                    )
                }

                item {
                    // Add item button
                    IconButton(
                        onClick = {
                            items.add(EditableBillItem("", 0, 1, 1.0f))
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = "Add item")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Item")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total:",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = editableTotal,
                    onValueChange = { editableTotal = it.filter { c -> c.isDigit() } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(160.dp),
                    suffix = { Text("\u20AB") },
                )
            }

            Text(
                text = "Items sum: ${formatVnd(itemSum)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    ReviewedBillHolder.title = "Scanned Bill"
                    ReviewedBillHolder.totalAmount = editableTotal.toLongOrNull()
                        ?: items.sumOf { it.amount * it.quantity }
                    onProceedToSplit()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Proceed to Split")
            }
        }
    }
}

@Composable
fun OcrItemRow(
    item: EditableBillItem,
    onNameChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val isLowConfidence = item.confidence < 0.5f

    Card(
        colors = if (isLowConfidence) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f))
        } else {
            CardDefaults.cardColors()
        },
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = item.name,
                onValueChange = onNameChange,
                label = { Text("Item") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = item.amount.toString(),
                onValueChange = onAmountChange,
                label = { Text("Price") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(120.dp),
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Remove item")
            }
        }
    }
}

// --- Previews ---

private val mockParsedBill = ParsedBill(
    items = listOf(
        BillItem("Pho bo dac biet", 75_000, 1, 0.95f),
        BillItem("Com suon nuong", 55_000, 2, 0.9f),
        BillItem("Tra da", 5_000, 3, 0.4f),
        BillItem("Bia Saigon", 20_000, 2, 0.85f),
    ),
    detectedTotal = 235_000,
    detectedTax = null,
    rawText = "",
    confidence = 0.82f,
    imageUri = "",
)

@Preview(showBackground = true, name = "OcrReview - Light")
@Composable
private fun OcrReviewScreenPreviewLight() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        OcrReviewScreen(
            parsedBill = mockParsedBill,
            onBack = {},
            onProceedToSplit = {},
        )
    }
}

@Preview(showBackground = true, name = "OcrReview - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OcrReviewScreenPreviewDark() {
    MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        OcrReviewScreen(
            parsedBill = mockParsedBill,
            onBack = {},
            onProceedToSplit = {},
        )
    }
}

@Preview(showBackground = true, name = "OcrReview - FontScale 1.5", fontScale = 1.5f)
@Composable
private fun OcrReviewScreenPreviewLargeFont() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        OcrReviewScreen(
            parsedBill = mockParsedBill,
            onBack = {},
            onProceedToSplit = {},
        )
    }
}
