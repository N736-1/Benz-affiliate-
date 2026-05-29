package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val cartItemId: Int = 0,
    val productId: Int,
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
)
