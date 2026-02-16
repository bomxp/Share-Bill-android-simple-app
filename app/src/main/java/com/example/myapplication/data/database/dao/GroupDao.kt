package com.example.myapplication.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.database.entity.GroupEntity
import com.example.myapplication.data.database.entity.GroupMemberEntity
import com.example.myapplication.data.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Query("SELECT * FROM `groups` ORDER BY createdAt DESC")
    fun getAll(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM `groups` ORDER BY createdAt DESC")
    suspend fun getAllSync(): List<GroupEntity>

    @Query("SELECT * FROM `groups` WHERE id = :id")
    fun getById(id: Long): Flow<GroupEntity?>

    @Query("SELECT * FROM `groups` WHERE id = :id")
    suspend fun getByIdSync(id: Long): GroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(group: GroupEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(groups: List<GroupEntity>)

    @Query("DELETE FROM `groups` WHERE id = :id")
    suspend fun deleteById(id: Long)

    // Group Members
    @Query(
        """
        SELECT u.* FROM users u
        INNER JOIN group_members gm ON gm.userId = u.id
        WHERE gm.groupId = :groupId
        ORDER BY u.name ASC
        """
    )
    fun getMembersForGroup(groupId: Long): Flow<List<UserEntity>>

    @Query(
        """
        SELECT u.* FROM users u
        INNER JOIN group_members gm ON gm.userId = u.id
        WHERE gm.groupId = :groupId
        ORDER BY u.name ASC
        """
    )
    suspend fun getMembersForGroupSync(groupId: Long): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: GroupMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<GroupMemberEntity>)

    @Query("SELECT * FROM group_members")
    suspend fun getAllMembersSync(): List<GroupMemberEntity>

    @Query("SELECT COUNT(*) FROM group_members WHERE groupId = :groupId")
    fun getMemberCount(groupId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM group_members WHERE groupId = :groupId")
    suspend fun getMemberCountSync(groupId: Long): Int
}
