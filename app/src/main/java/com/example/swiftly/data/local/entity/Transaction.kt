package com.example.swiftly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val type: String, // "Income" or "Expense"
    val category: String, // "Food", "Rent", "Transfer", etc.
    val date: Long,
    val description: String? = null
)
