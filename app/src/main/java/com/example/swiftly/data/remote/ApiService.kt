package com.example.swiftly.data.remote

import com.example.swiftly.data.local.entity.Account
import com.example.swiftly.data.local.entity.Transaction
import retrofit2.http.GET

interface ApiService {
    @GET("accounts")
    suspend fun getAccounts(): List<Account>

    @GET("transactions")
    suspend fun getTransactions(): List<Transaction>
}
