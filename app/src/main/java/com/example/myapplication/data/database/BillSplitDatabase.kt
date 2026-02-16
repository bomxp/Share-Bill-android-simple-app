package com.example.myapplication.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.data.database.dao.ExpenseDao
import com.example.myapplication.data.database.dao.ExpenseSplitDao
import com.example.myapplication.data.database.dao.GroupDao
import com.example.myapplication.data.database.dao.UserDao
import com.example.myapplication.data.database.entity.ExpenseEntity
import com.example.myapplication.data.database.entity.ExpenseSplitEntity
import com.example.myapplication.data.database.entity.GroupEntity
import com.example.myapplication.data.database.entity.GroupMemberEntity
import com.example.myapplication.data.database.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        GroupEntity::class,
        GroupMemberEntity::class,
        ExpenseEntity::class,
        ExpenseSplitEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BillSplitDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun groupDao(): GroupDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun expenseSplitDao(): ExpenseSplitDao
}
