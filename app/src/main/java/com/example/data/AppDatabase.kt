package com.example.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.model.AffiliateProfile
import com.example.data.model.CartItem
import com.example.data.model.MercedesProduct
import com.example.data.model.Order

@Database(
    entities = [
        MercedesProduct::class,
        CartItem::class,
        Order::class,
        AffiliateProfile::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}
