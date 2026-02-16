package com.example.myapplication.data.repository

import com.example.myapplication.data.database.BillSplitDatabase
import com.example.myapplication.data.database.dao.GroupDao
import com.example.myapplication.data.database.dao.UserDao
import com.example.myapplication.data.database.entity.GroupEntity
import com.example.myapplication.data.database.entity.GroupMemberEntity
import com.example.myapplication.data.database.entity.UserEntity
import com.example.myapplication.data.database.toGroup
import com.example.myapplication.data.database.toMember
import com.example.myapplication.model.Group
import com.example.myapplication.model.GroupWithMembers
import com.example.myapplication.model.Member
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineGroupRepository @Inject constructor(
    private val groupDao: GroupDao,
    private val userDao: UserDao,
    private val db: BillSplitDatabase,
) : GroupRepository {

    override fun getAllGroups(): Flow<List<Group>> =
        groupDao.getAll().map { entities -> entities.map { it.toGroup() } }

    override fun getGroupWithMembers(groupId: Long): Flow<GroupWithMembers?> =
        combine(
            groupDao.getById(groupId),
            groupDao.getMembersForGroup(groupId),
        ) { groupEntity, memberEntities ->
            groupEntity?.let {
                GroupWithMembers(
                    group = it.toGroup(),
                    members = memberEntities.map { u -> u.toMember() },
                )
            }
        }

    override fun getMembers(groupId: Long): Flow<List<Member>> =
        groupDao.getMembersForGroup(groupId).map { entities ->
            entities.map { it.toMember() }
        }

    override suspend fun createGroup(name: String, memberNames: List<String>): Long {
        val groupId = groupDao.insert(GroupEntity(name = name))

        // Create users and add them as members
        for (memberName in memberNames) {
            val userId = userDao.insert(UserEntity(name = memberName))
            groupDao.insertMember(GroupMemberEntity(groupId = groupId, userId = userId))
        }
        return groupId
    }

    override suspend fun addMember(groupId: Long, memberName: String): Long {
        val userId = userDao.insert(UserEntity(name = memberName))
        groupDao.insertMember(GroupMemberEntity(groupId = groupId, userId = userId))
        return userId
    }

    override suspend fun deleteGroup(groupId: Long) {
        groupDao.deleteById(groupId)
    }

    override suspend fun getSelfUser(): Member? {
        return userDao.getFirstUser()?.toMember()
    }

    override suspend fun createSelfUser(name: String): Long {
        return userDao.insert(UserEntity(name = name))
    }

    override suspend fun hasAnyUser(): Boolean {
        return userDao.count() > 0
    }

    override suspend fun getMemberCount(groupId: Long): Int {
        return groupDao.getMemberCountSync(groupId)
    }
}
