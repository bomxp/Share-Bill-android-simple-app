package com.example.myapplication.model

data class Expense(
    val id: Long = 0,
    val groupId: Long,
    val payerId: Long,
    val payerName: String = "",
    val title: String,
    val totalAmount: Long,
    val splitMethod: SplitMethod,
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

data class ExpenseSplit(
    val id: Long = 0,
    val expenseId: Long = 0,
    val userId: Long,
    val userName: String = "",
    val amount: Long,
    val isSettled: Boolean = false,
    val settledAt: Long? = null,
)

data class ExpenseWithSplits(
    val expense: Expense,
    val splits: List<ExpenseSplit>,
)
