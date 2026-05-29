package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabaseProvider
import com.example.data.AppRepository
import com.example.data.model.AffiliateProfile
import com.example.data.model.CartItem
import com.example.data.model.MercedesProduct
import com.example.data.model.Order
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val database = AppDatabaseProvider.getDatabase(application)
        repository = AppRepository(database.appDao())

        viewModelScope.launch {
            repository.prepopulateProductsIfNeeded()
        }
    }

    // Data streams
    val allProducts = repository.allProducts
    val cartItems = repository.cartItems
    val allOrders = repository.allOrders
    val affiliateProfile = repository.affiliateProfile

    // UI state streams
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory = _selectedCategory.asStateFlow()

    val filteredProducts = combine(allProducts, searchQuery, selectedCategory) { products, query, cat ->
        products.filter { product ->
            val matchesQuery = product.name.contains(query, ignoreCase = true) ||
                    product.modelCode.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            val matchesCategory = when (cat) {
                "ALL" -> true
                "NEW CAR" -> product.category == "NEW CAR"
                "USED CAR" -> product.category == "USED CAR"
                "CLASSIC CAR" -> product.category == "CLASSIC CAR"
                "PARTS" -> product.category == "PART"
                else -> true
            }
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedProduct = MutableStateFlow<MercedesProduct?>(null)
    val selectedProduct = _selectedProduct.asStateFlow()

    fun selectProduct(product: MercedesProduct?) {
        _selectedProduct.value = product
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    // Cart Operations
    fun addToCart(product: MercedesProduct) {
        viewModelScope.launch {
            repository.addToCart(product.id, 1)
        }
    }

    fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItemId, quantity)
        }
    }

    fun removeCartItem(cartItemId: Int) {
        viewModelScope.launch {
            repository.removeCartItem(cartItemId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    // Affiliate Setup
    fun createOrUpdateAffiliateProfile(name: String, email: String, paymentType: String, payoutDetails: String) {
        viewModelScope.launch {
            val randomSuffix = (1000..9999).random()
            val cleanCode = "MB-AMB-$randomSuffix"
            val currentProfile = repository.getAffiliateProfileDirect()
            val codeToUse = currentProfile?.referralCode ?: cleanCode
            val newProfile = AffiliateProfile(
                fullName = name,
                email = email,
                referralCode = codeToUse,
                preferredPaymentType = paymentType,
                payoutDetails = payoutDetails
            )
            repository.updateAffiliateProfile(newProfile)
        }
    }

    // Checkout Order Placement
    fun checkoutAndPlaceOrder(
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        paymentMethod: String,
        paymentDetails: String,
        cartProductList: List<Pair<MercedesProduct, Int>>,
        totalPrice: Double,
        totalCommission: Double,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            val orderId = "MB-${UUID.randomUUID().toString().take(8).uppercase()}"
            val itemsSummary = cartProductList.joinToString { "${it.first.name} (x${it.second})" }
            val activeProfile = repository.getAffiliateProfileDirect()

            val order = Order(
                orderId = orderId,
                customerName = customerName,
                customerEmail = customerEmail,
                customerPhone = customerPhone,
                paymentMethod = paymentMethod,
                paymentDetails = paymentDetails,
                itemsDetails = itemsSummary,
                totalAmount = totalPrice,
                totalCommissionEarned = totalCommission,
                status = "Completed & Paid",
                trackingUrl = "https://www.mercedesbenzgreenwich.com/penske-terms-of-use/?order=$orderId",
                affiliateIdRef = activeProfile?.referralCode
            )

            repository.placeOrder(order)
            repository.clearCart()
            onSuccess(orderId)
        }
    }
}
