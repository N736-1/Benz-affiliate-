package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val orderId: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val paymentMethod: String, // "JazzCash", "EasyPaisa", "Debit Card", "IBAN", "Payoneer", "PayPal", "Crypto"
    val paymentDetails: String,
    val itemsDetails: String,
    val totalAmount: Double,
    val totalCommissionEarned: Double,
    val status: String,
    val trackingUrl: String,
    val timestamp: Long = System.currentTimeMillis(),
    val affiliateIdRef: String? = null
)
