package com.example.myapplication.data.repository

import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseSplit
import com.example.myapplication.model.ExpenseWithSplits
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun getExpensesForGroup(groupId: Long): Flow<List<Expense>>
    fun getExpenseWithSplits(expenseId: Long): Flow<ExpenseWithSplits?>
    suspend fun createExpense(expense: Expense, splits: List<ExpenseSplit>)
    suspend fun updateExpense(expense: Expense, splits: List<ExpenseSplit>)
    suspend fun deleteExpense(expenseId: Long)
    suspend fun markSplitSettled(splitId: Long)
}
