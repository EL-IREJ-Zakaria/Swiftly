package com.example.swiftly.data.repository

import com.example.swiftly.data.local.dao.AccountDao
import com.example.swiftly.data.local.dao.TransactionDao
import com.example.swiftly.data.local.entity.Account
import com.example.swiftly.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow

class MainRepository(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao
) {
    val allAccounts: Flow<List<Account>> = accountDao.getAllAccounts()
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    fun getTransactionsByType(type: String): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByType(type)
    }

    suspend fun refreshData() {
        // Mocking API call and saving to Room
        val mockAccounts = listOf(
            Account("1", "Main Savings", 12500.50, "USD", "Checking", 15000.0),
            Account("2", "Travel Fund", 4200.00, "USD", "Savings", 5000.0)
        )
        val mockTransactions = listOf(
            Transaction("t1", "Starbucks", 5.50, "Expense", "Food", System.currentTimeMillis()),
            Transaction("t2", "Salary", 3000.00, "Income", "Transfer", System.currentTimeMillis() - 86400000),
            Transaction("t3", "Rent", 1200.00, "Expense", "Rent", System.currentTimeMillis() - 172800000)
        )
        
        accountDao.clearAll()
        accountDao.insertAccounts(mockAccounts)
        
        transactionDao.clearAll()
        transactionDao.insertTransactions(mockTransactions)
    }

    suspend fun clearCache() {
        accountDao.clearAll()
        transactionDao.clearAll()
    }
}
