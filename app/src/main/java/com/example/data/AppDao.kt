package com.example.data

import androidx.room.*
import com.example.data.model.AffiliateProfile
import com.example.data.model.CartItem
import com.example.data.model.MercedesProduct
import com.example.data.model.Order
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Products ---
    @Query("SELECT * FROM mercedes_products")
    fun getAllProducts(): Flow<List<MercedesProduct>>

    @Query("SELECT * FROM mercedes_products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: Int): MercedesProduct?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<MercedesProduct>)

    // --- Cart ---
    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun getCartItemsFlow(): Flow<List<CartItem>>

    @Query("SELECT * FROM cart_items")
    suspend fun getCartItems(): List<CartItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCart(cartItem: CartItem)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE cartItemId = :cartItemId")
    suspend fun updateCartQuantity(cartItemId: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE cartItemId = :cartItemId")
    suspend fun removeCartItem(cartItemId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // --- Orders ---
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE orderId = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): Order?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun placeOrder(order: Order)

    // --- Affiliate Profile ---
    @Query("SELECT * FROM affiliate_profiles WHERE id = 1 LIMIT 1")
    fun getAffiliateProfileFlow(): Flow<AffiliateProfile?>

    @Query("SELECT * FROM affiliate_profiles WHERE id = 1 LIMIT 1")
    suspend fun getAffiliateProfile(): AffiliateProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAffiliateProfile(profile: AffiliateProfile)
}
