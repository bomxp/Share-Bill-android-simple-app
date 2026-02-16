package com.example.myapplication.model

data class Group(
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class GroupWithMembers(
    val group: Group,
    val members: List<Member>,
)
