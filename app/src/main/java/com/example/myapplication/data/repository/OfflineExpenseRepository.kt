package com.example.myapplication.data.repository

import androidx.room.withTransaction
import com.example.myapplication.data.database.BillSplitDatabase
import com.example.myapplication.data.database.dao.ExpenseDao
import com.example.myapplication.data.database.dao.ExpenseSplitDao
import com.example.myapplication.data.database.dao.UserDao
import com.example.myapplication.data.database.toEntity
import com.example.myapplication.data.database.toExpense
import com.example.myapplication.data.database.toExpenseSplit
import com.example.myapplication.model.Expense
import com.example.myapplication.model.ExpenseSplit
import com.example.myapplication.model.ExpenseWithSplits
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val splitDao: ExpenseSplitDao,
    private val userDao: UserDao,
    private val db: BillSplitDatabase,
) : ExpenseRepository {

    override fun getExpensesForGroup(groupId: Long): Flow<List<Expense>> =
        expenseDao.getByGroup(groupId).map { entities ->
            entities.map { entity ->
                val payerName = userDao.getByIdSync(entity.payerId)?.name ?: ""
                entity.toExpense(payerName)
            }
        }

    override fun getExpenseWithSplits(expenseId: Long): Flow<ExpenseWithSplits?> =
        combine(
            expenseDao.getById(expenseId),
            splitDao.getByExpense(expenseId),
        ) { expenseEntity, splitEntities ->
            expenseEntity?.let { e ->
                val payerName = userDao.getByIdSync(e.payerId)?.name ?: ""
                ExpenseWithSplits(
                    expense = e.toExpense(payerName),
                    splits = splitEntities.map { s ->
                        val userName = userDao.getByIdSync(s.userId)?.name ?: ""
                        s.toExpenseSplit(userName)
                    },
                )
            }
        }

    override suspend fun createExpense(expense: Expense, splits: List<ExpenseSplit>) {
        db.withTransaction {
            val expenseId = expenseDao.insert(expense.toEntity())
            splitDao.insertAll(splits.map { it.toEntity(overrideExpenseId = expenseId) })
        }
    }

    override suspend fun updateExpense(expense: Expense, splits: List<ExpenseSplit>) {
        db.withTransaction {
            expenseDao.update(expense.toEntity())
            splitDao.deleteByExpense(expense.id)
            splitDao.insertAll(splits.map { it.toEntity(overrideExpenseId = expense.id) })
        }
    }

    override suspend fun deleteExpense(expenseId: Long) {
        expenseDao.deleteById(expenseId)
    }

    override suspend fun markSplitSettled(splitId: Long) {
        splitDao.markSettled(splitId)
    }
}
