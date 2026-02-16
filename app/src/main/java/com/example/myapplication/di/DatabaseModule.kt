package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.database.BillSplitDatabase
import com.example.myapplication.data.database.dao.ExpenseDao
import com.example.myapplication.data.database.dao.ExpenseSplitDao
import com.example.myapplication.data.database.dao.GroupDao
import com.example.myapplication.data.database.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providesDatabase(@ApplicationContext context: Context): BillSplitDatabase =
        Room.databaseBuilder(context, BillSplitDatabase::class.java, "billsplit.db")
            .build()

    @Provides
    fun providesUserDao(db: BillSplitDatabase): UserDao = db.userDao()

    @Provides
    fun providesGroupDao(db: BillSplitDatabase): GroupDao = db.groupDao()

    @Provides
    fun providesExpenseDao(db: BillSplitDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun providesExpenseSplitDao(db: BillSplitDatabase): ExpenseSplitDao = db.expenseSplitDao()
}
