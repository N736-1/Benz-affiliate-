package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "mercedes_products")
data class MercedesProduct(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String, // "NEW CAR", "USED CAR", "CLASSIC CAR", "PART"
    val modelCode: String,
    val year: Int,
    val price: Double,
    val imageResName: String,
    val specs: String,
    val description: String,
    val commissionPercent: Double, // e.g., 0.035 for 3.5%
    val referralUrl: String = "https://www.mercedesbenzgreenwich.com/penske-terms-of-use/",
    val sellerName: String = "Mercedes-Benz Greenwich"
) : Serializable {
    val estimatedCommission: Double
        get() {
            return when (category) {
                "NEW CAR" -> {
                    price * commissionPercent
                }
                "USED CAR" -> {
                    if (price >= 100000.0) {
                        3500.0 // Flat commission for luxury used car sales
                    } else {
                        val tieredRate = when {
                            price < 30000.0 -> 0.02
                            price <= 60000.0 -> 0.03
                            else -> 0.035
                        }
                        price * tieredRate
                    }
                }
                else -> {
                    price * commissionPercent
                }
            }
        }

    val commissionDisplayRate: String
        get() {
            return when (category) {
                "NEW CAR" -> "${(commissionPercent * 100).toInt()}%"
                "USED CAR" -> {
                    if (price >= 100000.0) {
                        "Flat $3,500"
                    } else {
                        val percentage = when {
                            price < 30000.0 -> "2.0%"
                            price <= 60000.0 -> "3.0%"
                            else -> "3.5%"
                        }
                        percentage
                    }
                }
                else -> "${(commissionPercent * 100).toInt()}%"
            }
        }
}
