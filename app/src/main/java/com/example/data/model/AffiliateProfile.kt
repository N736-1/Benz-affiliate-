package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "affiliate_profiles")
data class AffiliateProfile(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val email: String,
    val referralCode: String,
    val preferredPaymentType: String, // "JazzCash", "EasyPaisa", "Bank Transfer", "PayPal", "Payoneer", "Crypto"
    val payoutDetails: String,
    val joinedAt: Long = System.currentTimeMillis()
)
