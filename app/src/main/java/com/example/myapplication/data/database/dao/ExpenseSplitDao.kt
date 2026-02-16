package com.example.myapplication.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.database.entity.ExpenseSplitEntity
import kotlinx.coroutines.flow.Flow

data class UserBalance(
    val userId: Long,
    val totalOwed: Long,
)

@Dao
interface ExpenseSplitDao {
    @Query("SELECT * FROM expense_splits WHERE expenseId = :expenseId")
    fun getByExpense(expenseId: Long): Flow<List<ExpenseSplitEntity>>

    @Query("SELECT * FROM expense_splits WHERE expenseId = :expenseId")
    suspend fun getByExpenseSync(expenseId: Long): List<ExpenseSplitEntity>

    @Query("SELECT * FROM expense_splits")
    suspend fun getAllSync(): List<ExpenseSplitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(splits: List<ExpenseSplitEntity>)

    @Query("DELETE FROM expense_splits WHERE expenseId = :expenseId")
    suspend fun deleteByExpense(expenseId: Long)

    @Query(
        """
        SELECT userId, SUM(amount) as totalOwed
        FROM expense_splits
        WHERE expenseId IN (SELECT id FROM expenses WHERE groupId = :groupId)
        AND isSettled = 0
        GROUP BY userId
        """
    )
    fun getUnsettledByGroup(groupId: Long): Flow<List<UserBalance>>

    @Query("UPDATE expense_splits SET isSettled = 1, settledAt = :timestamp WHERE id = :splitId")
    suspend fun markSettled(splitId: Long, timestamp: Long = System.currentTimeMillis())
}
