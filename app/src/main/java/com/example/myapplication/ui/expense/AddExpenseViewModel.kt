package com.example.myapplication.ui.expense

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.ExpenseRepository
import com.example.myapplication.data.repository.GroupRepository
import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseSplit
import com.example.myapplication.model.Member
import com.example.myapplication.model.SplitMethod
import com.example.myapplication.ocr.ReviewedBillHolder
import com.example.myapplication.split.SplitCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddExpenseUiState(
    val title: String = "",
    val amountText: String = "",
    val members: List<Member> = emptyList(),
    val selectedPayerId: Long? = null,
    val splitMethod: SplitMethod = SplitMethod.EQUAL,
    val selectedMemberIds: Set<Long> = emptySet(),
    val percentages: Map<Long, Int> = emptyMap(),
    val weights: Map<Long, Int> = emptyMap(),
    val error: String? = null,
    val saved: Boolean = false,
    val showSplitSheet: Boolean = false,
    // For editing existing expense
    val editingExpenseId: Long? = null,
)

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val expenseRepository: ExpenseRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    val groupId: Long = savedStateHandle.get<Long>("groupId") ?: 0L
    private val expenseId: Long? = savedStateHandle.get<Long>("expenseId")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(AddExpenseUiState(editingExpenseId = expenseId))
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            groupRepository.getMembers(groupId).collect { members ->
                val state = _uiState.value
                _uiState.value = state.copy(
                    members = members,
                    selectedPayerId = state.selectedPayerId ?: members.firstOrNull()?.id,
                    selectedMemberIds = if (state.selectedMemberIds.isEmpty()) {
                        members.map { it.id }.toSet()
                    } else {
                        state.selectedMemberIds
                    },
                    percentages = if (state.percentages.isEmpty() && members.isNotEmpty()) {
                        val pct = 100 / members.size
                        val remainder = 100 % members.size
                        members.mapIndexed { i, m ->
                            m.id to (pct + if (i < remainder) 1 else 0)
                        }.toMap()
                    } else {
                        state.percentages
                    },
                    weights = if (state.weights.isEmpty()) {
                        members.associate { it.id to 1 }
                    } else {
                        state.weights
                    },
                )
            }
        }

        // Pre-fill from OCR review if available
        val (ocrTitle, ocrAmount) = ReviewedBillHolder.consume()
        if (ocrTitle != null || ocrAmount != null) {
            _uiState.value = _uiState.value.copy(
                title = ocrTitle ?: _uiState.value.title,
                amountText = ocrAmount?.toString() ?: _uiState.value.amountText,
            )
        }

        // Load existing expense for editing
        if (expenseId != null) {
            viewModelScope.launch {
                expenseRepository.getExpenseWithSplits(expenseId).collect { ews ->
                    if (ews != null) {
                        _uiState.value = _uiState.value.copy(
                            title = ews.expense.title,
                            amountText = ews.expense.totalAmount.toString(),
                            selectedPayerId = ews.expense.payerId,
                            splitMethod = ews.expense.splitMethod,
                            selectedMemberIds = ews.splits.map { it.userId }.toSet(),
                        )
                    }
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title, error = null)
    }

    fun updateAmount(amount: String) {
        // Only accept digits
        val cleaned = amount.filter { it.isDigit() }
        _uiState.value = _uiState.value.copy(amountText = cleaned, error = null)
    }

    fun selectPayer(payerId: Long) {
        _uiState.value = _uiState.value.copy(selectedPayerId = payerId, error = null)
    }

    fun selectSplitMethod(method: SplitMethod) {
        _uiState.value = _uiState.value.copy(splitMethod = method, error = null)
    }

    fun toggleMemberSelection(memberId: Long) {
        val current = _uiState.value.selectedMemberIds.toMutableSet()
        if (current.contains(memberId)) {
            current.remove(memberId)
        } else {
            current.add(memberId)
        }
        _uiState.value = _uiState.value.copy(selectedMemberIds = current, error = null)
    }

    fun updatePercentage(memberId: Long, pct: Int) {
        val updated = _uiState.value.percentages.toMutableMap()
        updated[memberId] = pct.coerceIn(0, 100)
        _uiState.value = _uiState.value.copy(percentages = updated, error = null)
    }

    fun updateWeight(memberId: Long, weight: Int) {
        val updated = _uiState.value.weights.toMutableMap()
        updated[memberId] = weight.coerceAtLeast(1)
        _uiState.value = _uiState.value.copy(weights = updated, error = null)
    }

    fun toggleSplitSheet() {
        _uiState.value = _uiState.value.copy(showSplitSheet = !_uiState.value.showSplitSheet)
    }

    fun saveExpense() {
        val state = _uiState.value
        val title = state.title.trim()
        if (title.isEmpty()) {
            _uiState.value = state.copy(error = "Title is required")
            return
        }
        if (title.length > 200) {
            _uiState.value = state.copy(error = "Title must be at most 200 characters")
            return
        }
        val amount = state.amountText.toLongOrNull()
        if (amount == null || amount <= 0) {
            _uiState.value = state.copy(error = "Amount must be a positive number")
            return
        }
        val payerId = state.selectedPayerId
        if (payerId == null) {
            _uiState.value = state.copy(error = "Please select a payer")
            return
        }

        // Calculate splits
        val splits = calculateSplits(state, amount)
        if (splits == null) {
            return // Error already set
        }

        viewModelScope.launch {
            val expense = Expense(
                id = state.editingExpenseId ?: 0L,
                groupId = groupId,
                payerId = payerId,
                title = title,
                totalAmount = amount,
                splitMethod = state.splitMethod,
                createdAt = if (state.editingExpenseId != null) {
                    System.currentTimeMillis()
                } else {
                    System.currentTimeMillis()
                },
                updatedAt = System.currentTimeMillis(),
            )
            val expenseSplits = splits.map { (memberId, splitAmount) ->
                ExpenseSplit(
                    userId = memberId,
                    amount = splitAmount,
                )
            }

            if (state.editingExpenseId != null) {
                expenseRepository.updateExpense(expense, expenseSplits)
            } else {
                expenseRepository.createExpense(expense, expenseSplits)
            }
            _uiState.value = state.copy(saved = true)
        }
    }

    private fun calculateSplits(state: AddExpenseUiState, amount: Long): Map<Long, Long>? {
        return when (state.splitMethod) {
            SplitMethod.EQUAL -> {
                SplitCalculator.equalSplit(amount, state.members)
            }
            SplitMethod.SELECTED -> {
                val selected = state.members.filter { it.id in state.selectedMemberIds }
                if (selected.isEmpty()) {
                    _uiState.value = state.copy(error = "Select at least one member")
                    return null
                }
                SplitCalculator.selectedMembersSplit(amount, selected)
            }
            SplitMethod.PERCENTAGE -> {
                if (state.percentages.values.sum() != 100) {
                    _uiState.value = state.copy(error = "Percentages must sum to 100%")
                    return null
                }
                SplitCalculator.percentageSplit(amount, state.percentages)
            }
            SplitMethod.WEIGHT -> {
                SplitCalculator.weightSplit(amount, state.weights)
            }
            SplitMethod.ITEM -> {
                // Item-based uses equal split as fallback when no OCR items
                SplitCalculator.equalSplit(amount, state.members)
            }
        }
    }
}
