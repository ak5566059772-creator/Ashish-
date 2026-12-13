package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: String, // "CREDIT" (Jama / Income) or "DEBIT" (Kharcha / Expense)
    val category: String, // "General", "Food", "Bills", "Shopping", "Salary", etc.
    val timestamp: Long = System.currentTimeMillis()
)
