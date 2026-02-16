package com.example.myapplication.ui.group

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.ExpenseRepository
import com.example.myapplication.data.repository.GroupRepository
import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseSplit
import com.example.myapplication.model.GroupWithMembers
import com.example.myapplication.model.Member
import com.example.myapplication.model.Transaction
import com.example.myapplication.settlement.SettlementCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface GroupDetailUiState {
    data object Loading : GroupDetailUiState
    data class Success(
        val group: GroupWithMembers,
        val expenses: List<Expense>,
        val balances: Map<Member, Long>,
        val settlements: List<Transaction>,
    ) : GroupDetailUiState
}

@HiltViewModel
class GroupDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val expenseRepository: ExpenseRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    val groupId: Long = savedStateHandle.get<Long>("groupId") ?: 0L

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<GroupDetailUiState> = combine(
        groupRepository.getGroupWithMembers(groupId),
        expenseRepository.getExpensesForGroup(groupId),
    ) { groupWithMembers, expenses ->
        Pair(groupWithMembers, expenses)
    }.flatMapLatest { (groupWithMembers, expenses) ->
        if (groupWithMembers == null) {
            flowOf(GroupDetailUiState.Loading)
        } else {
            // Collect splits for all expenses
            val splitsFlows = expenses.map { expense ->
                expenseRepository.getExpenseWithSplits(expense.id).map { ews ->
                    expense.id to (ews?.splits ?: emptyList())
                }
            }

            if (splitsFlows.isEmpty()) {
                flowOf(
                    GroupDetailUiState.Success(
                        group = groupWithMembers,
                        expenses = expenses,
                        balances = groupWithMembers.members.associateWith { 0L },
                        settlements = emptyList(),
                    )
                )
            } else {
                combine(splitsFlows) { splitsArray ->
                    val allSplits: Map<Long, List<ExpenseSplit>> = splitsArray.toMap()
                    val balances = SettlementCalculator.calculateBalances(
                        expenses = expenses,
                        allSplits = allSplits,
                        members = groupWithMembers.members,
                    )
                    val settlements = SettlementCalculator.calculateSettlements(balances)
                    val roundedSettlements = SettlementCalculator.roundSettlements(settlements)

                    GroupDetailUiState.Success(
                        group = groupWithMembers,
                        expenses = expenses,
                        balances = balances,
                        settlements = roundedSettlements,
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroupDetailUiState.Loading,
    )

    fun deleteExpense(expenseId: Long) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expenseId)
        }
    }

    fun markSettled(splitId: Long) {
        viewModelScope.launch {
            expenseRepository.markSplitSettled(splitId)
        }
    }
}
