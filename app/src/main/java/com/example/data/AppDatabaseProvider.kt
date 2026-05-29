package com.example.data

import android.content.Context
import androidx.room.Room

object AppDatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "mercedes_affiliate_db"
            ).fallbackToDestructiveMigration()
             .build()
            INSTANCE = instance
            instance
        }
    }
}
