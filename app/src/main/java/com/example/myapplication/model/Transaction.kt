package com.example.myapplication.model

data class Transaction(
    val from: Member,
    val to: Member,
    val amount: Long,
)
