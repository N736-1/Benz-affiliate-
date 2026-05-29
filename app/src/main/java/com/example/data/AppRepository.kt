package com.example.data

import com.example.data.model.AffiliateProfile
import com.example.data.model.CartItem
import com.example.data.model.MercedesProduct
import com.example.data.model.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AppRepository(private val appDao: AppDao) {

    val allProducts: Flow<List<MercedesProduct>> = appDao.getAllProducts()
    val cartItems: Flow<List<CartItem>> = appDao.getCartItemsFlow()
    val allOrders: Flow<List<Order>> = appDao.getAllOrders()
    val affiliateProfile: Flow<AffiliateProfile?> = appDao.getAffiliateProfileFlow()

    suspend fun getProductById(id: Int): MercedesProduct? = appDao.getProductById(id)

    suspend fun addToCart(productId: Int, quantity: Int = 1) {
        val existing = appDao.getCartItems().find { it.productId == productId }
        if (existing != null) {
            appDao.updateCartQuantity(existing.cartItemId, existing.quantity + quantity)
        } else {
            appDao.addToCart(CartItem(productId = productId, quantity = quantity))
        }
    }

    suspend fun updateCartQuantity(cartItemId: Int, quantity: Int) {
        if (quantity <= 0) {
            appDao.removeCartItem(cartItemId)
        } else {
            appDao.updateCartQuantity(cartItemId, quantity)
        }
    }

    suspend fun removeCartItem(cartItemId: Int) {
        appDao.removeCartItem(cartItemId)
    }

    suspend fun clearCart() = appDao.clearCart()

    suspend fun updateAffiliateProfile(profile: AffiliateProfile) {
        appDao.updateAffiliateProfile(profile)
    }

    suspend fun getAffiliateProfileDirect(): AffiliateProfile? {
        return appDao.getAffiliateProfile()
    }

    suspend fun placeOrder(order: Order) {
        appDao.placeOrder(order)
    }

    suspend fun getCartItemsDirect(): List<CartItem> {
        return appDao.getCartItems()
    }

    suspend fun prepopulateProductsIfNeeded() {
        val current = appDao.getCartItems() // Safe simple check
        val currentProducts = appDao.getAllProducts().firstOrNull()
        if (currentProducts.isNullOrEmpty()) {
            val seed = listOf(
                MercedesProduct(
                    id = 1,
                    name = "Mercedes-Benz C 300 Sedan",
                    category = "NEW CAR",
                    modelCode = "C300",
                    year = 2026,
                    price = 48500.0,
                    imageResName = "c300",
                    specs = "Inline-4 Turbo with Mild Hybrid | 255 HP | Rear-Wheel Drive | 9G-TRONIC",
                    description = "A benchmark of athletic elegance. The 2026 C-Class combines pioneering hybrid assistance, dual widescreen displays, and a premium cabin layout.",
                    commissionPercent = 0.035
                ),
                MercedesProduct(
                    id = 2,
                    name = "Mercedes-AMG SL 63 Roadster",
                    category = "NEW CAR",
                    modelCode = "SL63",
                    year = 2026,
                    price = 183000.0,
                    imageResName = "sl63",
                    specs = "Handcrafted AMG 4.0L V8 Biturbo | 577 HP | AMG Performance 4MATIC+ AWD",
                    description = "An automotive legend returns to its roots. Combining elite motorsports engineering with a premium soft-top luxury convertible experience.",
                    commissionPercent = 0.04
                ),
                MercedesProduct(
                    id = 3,
                    name = "Mercedes-Benz S 580 Luxury Sedan",
                    category = "NEW CAR",
                    modelCode = "S580",
                    year = 2026,
                    price = 125800.0,
                    imageResName = "s580",
                    specs = "4.0L V8 Biturbo with Mild Hybrid | 496 HP | Executive Rear Seating Kit",
                    description = "The absolute standard of premium passenger vehicles. Unrivaled active safety, absolute sound isolation, and high-fidelity entertainment centers.",
                    commissionPercent = 0.038
                ),
                MercedesProduct(
                    id = 4,
                    name = "Mercedes-Benz E 350 Sedan",
                    category = "USED CAR",
                    modelCode = "E350",
                    year = 2022,
                    price = 39800.0,
                    imageResName = "e350",
                    specs = "2.0L Inline-4 Turbo | 255 HP | Mileage: 23,400 mi | Midnight Blue Metallic",
                    description = "Single-owner vehicle with complete service records. Pristine leather seating, Panoramic Roof, and Lane Tracking Assist installed.",
                    commissionPercent = 0.03
                ),
                MercedesProduct(
                    id = 5,
                    name = "Mercedes-AMG G 63 SUV",
                    category = "NEW CAR",
                    modelCode = "G63",
                    year = 2026,
                    price = 186100.0,
                    imageResName = "g63",
                    specs = "Handcrafted V8 AMG Biturbo | 577 HP | G-Manufaktur Matte Platinum Styling",
                    description = "The timeless G-Wagon silhouette fortified with extreme Mercedes-AMG racing performance, high clearance, and state-of-the-art telemetry panels.",
                    commissionPercent = 0.04
                ),
                MercedesProduct(
                    id = 6,
                    name = "Mercedes-Benz 300 SL Gullwing Classic",
                    category = "CLASSIC CAR",
                    modelCode = "300SL",
                    year = 1957,
                    price = 1450000.0,
                    imageResName = "sl300",
                    specs = "3.0L Inline-6 Engine | 215 HP | 4-Speed Manual | Mileage: 42,100 mi",
                    description = "An investment grade masterpiece. Exquisitely retained by heritage specialists, featuring pristine original paint and completely restored Gullwing mechanical parts.",
                    commissionPercent = 0.05
                ),
                MercedesProduct(
                    id = 7,
                    name = "Mercedes-Benz EQS 450+ Electric",
                    category = "NEW CAR",
                    modelCode = "EQS",
                    year = 2026,
                    price = 104400.0,
                    imageResName = "eqs",
                    specs = "Pure Electric Powertrain | 329 HP | RANGE: 352 mi | 56-inch Curved MBUX Hyperscreen",
                    description = "Aerodynamic peak-design zero-emissions luxury. Equipped with revolutionary ambient soundscapes, sound cancellation, and automated Level 3 Drive Pilot guidance.",
                    commissionPercent = 0.035
                ),
                MercedesProduct(
                    id = 8,
                    name = "Mercedes-AMG 21\" Monoblock Forged Rims Set",
                    category = "PART",
                    modelCode = "PART-RIMS-21",
                    year = 2025,
                    price = 3400.0,
                    imageResName = "rims",
                    specs = "Set of 4 Lightweight Forged Alloy | Gunmetal Diamond-Cut Finish",
                    description = "Incredible unsprung weight savings for Mercedes S-Class, E-Class, or AMG GT. Engineered to improve heat dissipation and braking response.",
                    commissionPercent = 0.08
                ),
                MercedesProduct(
                    id = 9,
                    name = "Mercedes C300 Carbon Fiber Rear Spoiler",
                    category = "PART",
                    modelCode = "PART-SPOILER-CF",
                    year = 2025,
                    price = 780.0,
                    imageResName = "spoiler",
                    specs = "Pre-preg 2x2 Weave Dry Carbon Fiber | High Gloss UV Resistant Finish",
                    description = "Genuine aerodynamically tested rear trunk deck spoiler. Complete with pre-applied professional hardware to enhance highway stability and high-end looks.",
                    commissionPercent = 0.10
                ),
                MercedesProduct(
                    id = 10,
                    name = "AMG Red Performance Multi-Piston Brake Kit",
                    category = "PART",
                    modelCode = "PART-BRAKES-AMG",
                    year = 2025,
                    price = 2450.0,
                    imageResName = "brakes",
                    specs = "6-Piston Front / 4-Piston Rear calipers | Cross-Drilled Ventilated Wave Rotors",
                    description = "Unwavering race track braking power for premium Mercedes vehicles. Kit includes steel braided brake hoses, extreme temp composite pads, and red calipers.",
                    commissionPercent = 0.09
                ),
                MercedesProduct(
                    id = 11,
                    name = "Mercedes Classic Wood & Chrome Steering Wheel",
                    category = "PART",
                    modelCode = "PART-SWHEEL-WOOD",
                    year = 1978,
                    price = 1150.0,
                    imageResName = "steering_wheel",
                    specs = "Genuine Walnut Wood Overlay | Hand-polished Stainless Steel Spokes",
                    description = "Exquisite replacement wheel for vintage SL models (R107, W113, W123). Complete with authentic horn button housing featuring the classic Benz laurel wreath star logo.",
                    commissionPercent = 0.12
                )
            )
            appDao.insertProducts(seed)
        }

        // Additional Used Car Showcase Models
        val budgetUsedExists = appDao.getProductById(12)
        if (budgetUsedExists == null) {
            val extraModels = listOf(
                MercedesProduct(
                    id = 12,
                    name = "Mercedes-Benz CLA 250 Coupe",
                    category = "USED CAR",
                    modelCode = "CLA250",
                    year = 2020,
                    price = 28500.0,
                    imageResName = "cla250",
                    specs = "2.0L Inline-4 Turbo | 221 HP | Mileage: 34,700 mi | Polar White",
                    description = "A sleek, entry-level luxury daily runner. Certified pre-owned with standard dynamic select modes, smart keyless start, and clean engine status.",
                    commissionPercent = 0.02
                ),
                MercedesProduct(
                    id = 13,
                    name = "Mercedes-Maybach S 580 Luxury (Pre-Owned)",
                    category = "USED CAR",
                    modelCode = "MAYBACH-S580",
                    year = 2023,
                    price = 158000.0,
                    imageResName = "maybach_used",
                    specs = "4.0L V8 Biturbo with EQ Boost | 496 HP | Mileage: 8,200 mi | Two-Tone Finish",
                    description = "Ultra-premium flagship luxury sedan. Fitted with refrigerator cabinet, first-class cabin seating, executive center foldout writing tables, and Burmester surround system.",
                    commissionPercent = 0.00
                )
            )
            appDao.insertProducts(extraModels)
        }
    }
}
