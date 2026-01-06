package com.example.swiftly.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.swiftly.data.local.dao.AccountDao
import com.example.swiftly.data.local.dao.NotificationDao
import com.example.swiftly.data.local.dao.TransactionDao
import com.example.swiftly.data.local.entity.Account
import com.example.swiftly.data.local.entity.Notification
import com.example.swiftly.data.local.entity.Transaction

@Database(
    entities = [Account::class, Transaction::class, Notification::class],
    version = 1,
    exportSchema = false
)
abstract class SwiftlyDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: SwiftlyDatabase? = null

        fun getDatabase(context: Context): SwiftlyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SwiftlyDatabase::class.java,
                    "swiftly_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
