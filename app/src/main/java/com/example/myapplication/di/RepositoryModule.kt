package com.example.myapplication.di

import com.example.myapplication.data.repository.ExpenseRepository
import com.example.myapplication.data.repository.GroupRepository
import com.example.myapplication.data.repository.OfflineExpenseRepository
import com.example.myapplication.data.repository.OfflineGroupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindsGroupRepository(impl: OfflineGroupRepository): GroupRepository

    @Binds
    abstract fun bindsExpenseRepository(impl: OfflineExpenseRepository): ExpenseRepository
}
