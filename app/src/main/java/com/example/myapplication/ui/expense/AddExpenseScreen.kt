package com.example.myapplication.ui.expense

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.model.Member
import com.example.myapplication.model.SplitMethod
import com.example.myapplication.split.formatVnd
import com.example.myapplication.ui.theme.MyApplicationTheme

@Composable
fun AddExpenseRoute(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddExpenseViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onSaved()
    }

    AddExpenseScreen(
        uiState = uiState,
        onTitleChange = viewModel::updateTitle,
        onAmountChange = viewModel::updateAmount,
        onPayerSelect = viewModel::selectPayer,
        onSplitMethodSelect = viewModel::selectSplitMethod,
        onToggleMember = viewModel::toggleMemberSelection,
        onPercentageChange = viewModel::updatePercentage,
        onWeightChange = viewModel::updateWeight,
        onToggleSplitSheet = viewModel::toggleSplitSheet,
        onSave = viewModel::saveExpense,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddExpenseScreen(
    uiState: AddExpenseUiState,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onPayerSelect: (Long) -> Unit,
    onSplitMethodSelect: (SplitMethod) -> Unit,
    onToggleMember: (Long) -> Unit,
    onPercentageChange: (Long, Int) -> Unit,
    onWeightChange: (Long, Int) -> Unit,
    onToggleSplitSheet: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (uiState.showSplitSheet) {
        ModalBottomSheet(
            onDismissRequest = onToggleSplitSheet,
            sheetState = sheetState,
        ) {
            SplitMethodSheetContent(
                uiState = uiState,
                onSplitMethodSelect = onSplitMethodSelect,
                onToggleMember = onToggleMember,
                onPercentageChange = onPercentageChange,
                onWeightChange = onWeightChange,
                onConfirm = onToggleSplitSheet,
            )
        }
    }

    val screenTitle = if (uiState.editingExpenseId != null) "Edit Expense" else "Add Expense"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChange,
                label = { Text("Expense Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.amountText,
                onValueChange = onAmountChange,
                label = { Text("Amount (VND)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                suffix = {
                    val amount = uiState.amountText.toLongOrNull()
                    if (amount != null && amount > 0) {
                        Text(formatVnd(amount))
                    }
                },
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Who paid?", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.members.forEach { member ->
                    FilterChip(
                        selected = uiState.selectedPayerId == member.id,
                        onClick = { onPayerSelect(member.id) },
                        label = { Text(member.name) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Split Method", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SplitMethod.entries.forEach { method ->
                    FilterChip(
                        selected = uiState.splitMethod == method,
                        onClick = { onSplitMethodSelect(method) },
                        label = { Text(method.name) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onToggleSplitSheet,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Configure Split Details")
            }

            uiState.error?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (uiState.editingExpenseId != null) "Update Expense" else "Save Expense")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplitMethodSheetContent(
    uiState: AddExpenseUiState,
    onSplitMethodSelect: (SplitMethod) -> Unit,
    onToggleMember: (Long) -> Unit,
    onPercentageChange: (Long, Int) -> Unit,
    onWeightChange: (Long, Int) -> Unit,
    onConfirm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
    ) {
        Text("Split Method", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SplitMethod.entries.forEach { method ->
                FilterChip(
                    selected = uiState.splitMethod == method,
                    onClick = { onSplitMethodSelect(method) },
                    label = { Text(method.name) },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (uiState.splitMethod) {
            SplitMethod.EQUAL -> {
                val amount = uiState.amountText.toLongOrNull() ?: 0L
                val count = uiState.members.size
                if (count > 0 && amount > 0) {
                    val perPerson = amount / count
                    Text(
                        text = "Each pays: ${formatVnd(perPerson)}",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            SplitMethod.SELECTED -> {
                Text("Select members to include:", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                uiState.members.forEach { member ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Checkbox(
                            checked = member.id in uiState.selectedMemberIds,
                            onCheckedChange = { onToggleMember(member.id) },
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(member.name)
                    }
                }
            }
            SplitMethod.PERCENTAGE -> {
                Text(
                    "Percentages (must sum to 100%):",
                    style = MaterialTheme.typography.bodyMedium,
                )
                val totalPct = uiState.percentages.values.sum()
                Text(
                    "Current total: $totalPct%",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (totalPct == 100) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                )
                Spacer(modifier = Modifier.height(4.dp))
                uiState.members.forEach { member ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                    ) {
                        Text(member.name, modifier = Modifier.weight(1f))
                        OutlinedTextField(
                            value = (uiState.percentages[member.id] ?: 0).toString(),
                            onValueChange = { text ->
                                val value = text.filter { it.isDigit() }.toIntOrNull() ?: 0
                                onPercentageChange(member.id, value)
                            },
                            suffix = { Text("%") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(100.dp),
                        )
                    }
                }
            }
            SplitMethod.WEIGHT -> {
                Text("Weights per member:", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                uiState.members.forEach { member ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                    ) {
                        Text(member.name, modifier = Modifier.weight(1f))
                        OutlinedTextField(
                            value = (uiState.weights[member.id] ?: 1).toString(),
                            onValueChange = { text ->
                                val value = text.filter { it.isDigit() }.toIntOrNull() ?: 1
                                onWeightChange(member.id, value)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(80.dp),
                        )
                    }
                }
            }
            SplitMethod.ITEM -> {
                Text(
                    "Item-based split.\nCapture a bill to assign items, or save for equal split.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Done")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// --- Previews ---

private val mockMembers = listOf(
    Member(1, "Linh"),
    Member(2, "Minh"),
    Member(3, "Hoa"),
)

@Preview(showBackground = true, name = "AddExpense - Light")
@Composable
private fun AddExpenseScreenPreviewLight() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        AddExpenseScreen(
            uiState = AddExpenseUiState(
                title = "Team Lunch",
                amountText = "330000",
                members = mockMembers,
                selectedPayerId = 1L,
                splitMethod = SplitMethod.EQUAL,
                selectedMemberIds = setOf(1L, 2L, 3L),
            ),
            onTitleChange = {},
            onAmountChange = {},
            onPayerSelect = {},
            onSplitMethodSelect = {},
            onToggleMember = {},
            onPercentageChange = { _, _ -> },
            onWeightChange = { _, _ -> },
            onToggleSplitSheet = {},
            onSave = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "AddExpense - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddExpenseScreenPreviewDark() {
    MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        AddExpenseScreen(
            uiState = AddExpenseUiState(
                title = "Coffee",
                amountText = "120000",
                members = mockMembers,
                selectedPayerId = 2L,
                splitMethod = SplitMethod.SELECTED,
                selectedMemberIds = setOf(1L, 2L),
            ),
            onTitleChange = {},
            onAmountChange = {},
            onPayerSelect = {},
            onSplitMethodSelect = {},
            onToggleMember = {},
            onPercentageChange = { _, _ -> },
            onWeightChange = { _, _ -> },
            onToggleSplitSheet = {},
            onSave = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "AddExpense - FontScale 1.5", fontScale = 1.5f)
@Composable
private fun AddExpenseScreenPreviewLargeFont() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        AddExpenseScreen(
            uiState = AddExpenseUiState(
                title = "",
                amountText = "",
                members = mockMembers,
                selectedPayerId = 1L,
                error = "Title is required",
            ),
            onTitleChange = {},
            onAmountChange = {},
            onPayerSelect = {},
            onSplitMethodSelect = {},
            onToggleMember = {},
            onPercentageChange = { _, _ -> },
            onWeightChange = { _, _ -> },
            onToggleSplitSheet = {},
            onSave = {},
            onBack = {},
        )
    }
}
