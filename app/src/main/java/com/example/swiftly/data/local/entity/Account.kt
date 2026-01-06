package com.example.swiftly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val id: String,
    val name: String,
    val balance: Double,
    val currency: String,
    val type: String, // e.g., "Checking", "Savings"
    val threshold: Double
)
