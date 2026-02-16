package com.example.myapplication.export

import com.example.myapplication.data.database.BillSplitDatabase
import com.example.myapplication.data.database.entity.ExpenseEntity
import com.example.myapplication.data.database.entity.ExpenseSplitEntity
import com.example.myapplication.data.database.entity.GroupEntity
import com.example.myapplication.data.database.entity.GroupMemberEntity
import com.example.myapplication.data.database.entity.UserEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupData(
    val users: List<UserBackup>,
    val groups: List<GroupBackup>,
    val members: List<MemberBackup>,
    val expenses: List<ExpenseBackup>,
    val splits: List<SplitBackup>,
    val exportedAt: Long,
)

@Serializable
data class UserBackup(val id: Long, val name: String, val createdAt: Long)

@Serializable
data class GroupBackup(val id: Long, val name: String, val createdAt: Long)

@Serializable
data class MemberBackup(val groupId: Long, val userId: Long, val joinedAt: Long)

@Serializable
data class ExpenseBackup(
    val id: Long,
    val groupId: Long,
    val payerId: Long,
    val title: String,
    val totalAmount: Long,
    val splitMethod: String,
    val imageUri: String?,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
data class SplitBackup(
    val id: Long,
    val expenseId: Long,
    val userId: Long,
    val amount: Long,
    val isSettled: Boolean,
    val settledAt: Long?,
)

private val jsonFormat = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
}

suspend fun exportDatabaseToJson(db: BillSplitDatabase): String {
    val data = BackupData(
        users = db.userDao().getAllSync().map { UserBackup(it.id, it.name, it.createdAt) },
        groups = db.groupDao().getAllSync().map { GroupBackup(it.id, it.name, it.createdAt) },
        members = db.groupDao().getAllMembersSync().map { MemberBackup(it.groupId, it.userId, it.joinedAt) },
        expenses = db.expenseDao().getAllSync().map {
            ExpenseBackup(it.id, it.groupId, it.payerId, it.title, it.totalAmount, it.splitMethod, it.imageUri, it.createdAt, it.updatedAt)
        },
        splits = db.expenseSplitDao().getAllSync().map {
            SplitBackup(it.id, it.expenseId, it.userId, it.amount, it.isSettled, it.settledAt)
        },
        exportedAt = System.currentTimeMillis(),
    )
    return jsonFormat.encodeToString(data)
}

suspend fun importDatabaseFromJson(json: String, db: BillSplitDatabase): Result<Unit> {
    return try {
        val data = jsonFormat.decodeFromString<BackupData>(json)
        db.clearAllTables()
        db.userDao().insertAll(data.users.map { UserEntity(it.id, it.name, it.createdAt) })
        db.groupDao().insertAll(data.groups.map { GroupEntity(it.id, it.name, it.createdAt) })
        db.groupDao().insertMembers(data.members.map { GroupMemberEntity(it.groupId, it.userId, it.joinedAt) })
        db.expenseDao().insertAll(data.expenses.map {
            ExpenseEntity(it.id, it.groupId, it.payerId, it.title, it.totalAmount, it.splitMethod, it.imageUri, it.createdAt, it.updatedAt)
        })
        db.expenseSplitDao().insertAll(data.splits.map {
            ExpenseSplitEntity(it.id, it.expenseId, it.userId, it.amount, it.isSettled, it.settledAt)
        })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
