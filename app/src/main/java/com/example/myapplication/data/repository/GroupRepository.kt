package com.example.myapplication.data.repository

import com.example.myapplication.model.Group
import com.example.myapplication.model.GroupWithMembers
import com.example.myapplication.model.Member
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    fun getAllGroups(): Flow<List<Group>>
    fun getGroupWithMembers(groupId: Long): Flow<GroupWithMembers?>
    fun getMembers(groupId: Long): Flow<List<Member>>
    suspend fun createGroup(name: String, memberNames: List<String>): Long
    suspend fun addMember(groupId: Long, memberName: String): Long
    suspend fun deleteGroup(groupId: Long)
    suspend fun getSelfUser(): Member?
    suspend fun createSelfUser(name: String): Long
    suspend fun hasAnyUser(): Boolean
    suspend fun getMemberCount(groupId: Long): Int
}
