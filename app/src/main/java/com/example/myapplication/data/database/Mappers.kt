package com.example.myapplication.data.database

import com.example.myapplication.data.database.entity.ExpenseEntity
import com.example.myapplication.data.database.entity.ExpenseSplitEntity
import com.example.myapplication.data.database.entity.GroupEntity
import com.example.myapplication.data.database.entity.UserEntity
import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseSplit
import com.example.myapplication.model.Group
import com.example.myapplication.model.Member
import com.example.myapplication.model.SplitMethod

fun UserEntity.toMember(): Member = Member(id = id, name = name)

fun GroupEntity.toGroup(): Group = Group(id = id, name = name, createdAt = createdAt)

fun Group.toEntity(): GroupEntity = GroupEntity(id = id, name = name, createdAt = createdAt)

fun ExpenseEntity.toExpense(payerName: String = ""): Expense = Expense(
    id = id,
    groupId = groupId,
    payerId = payerId,
    payerName = payerName,
    title = title,
    totalAmount = totalAmount,
    splitMethod = try {
        SplitMethod.valueOf(splitMethod)
    } catch (_: Exception) {
        SplitMethod.EQUAL
    },
    imageUri = imageUri,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Expense.toEntity(): ExpenseEntity = ExpenseEntity(
    id = id,
    groupId = groupId,
    payerId = payerId,
    title = title,
    totalAmount = totalAmount,
    splitMethod = splitMethod.name,
    imageUri = imageUri,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ExpenseSplitEntity.toExpenseSplit(userName: String = ""): ExpenseSplit = ExpenseSplit(
    id = id,
    expenseId = expenseId,
    userId = userId,
    userName = userName,
    amount = amount,
    isSettled = isSettled,
    settledAt = settledAt,
)

fun ExpenseSplit.toEntity(overrideExpenseId: Long? = null): ExpenseSplitEntity = ExpenseSplitEntity(
    id = id,
    expenseId = overrideExpenseId ?: expenseId,
    userId = userId,
    amount = amount,
    isSettled = isSettled,
    settledAt = settledAt,
)
