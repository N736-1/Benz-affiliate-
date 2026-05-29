package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.data.model.AffiliateProfile
import com.example.data.model.CartItem
import com.example.data.model.MercedesProduct
import com.example.data.model.Order
import com.example.ui.AppViewModel
import com.example.ui.theme.AMGRed
import com.example.ui.theme.CharcoalCarbon
import com.example.ui.theme.GoldCommission
import com.example.ui.theme.MercedesSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftGreyText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(viewModel: AppViewModel) {
    var currentTab by remember { mutableStateOf(0) } // 0: Showroom, 1: Ambassador Suite, 2: Cart, 3: Order History
    val products by viewModel.filteredProducts.collectAsStateWithLifecycle(initialValue = emptyList())
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle(initialValue = emptyList())
    val orders by viewModel.allOrders.collectAsStateWithLifecycle(initialValue = emptyList())
    val profile by viewModel.affiliateProfile.collectAsStateWithLifecycle(initialValue = null)
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle(initialValue = "")
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle(initialValue = "ALL")
    val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle(initialValue = null)

    var showCheckoutDialog by remember { mutableStateOf(false) }

    // Aggregate products in cart
    val allProductList by viewModel.allProducts.collectAsStateWithLifecycle(initialValue = emptyList())
    val cartDetails = cartItems.mapNotNull { item ->
        val prod = allProductList.find { it.id == item.productId }
        if (prod != null) Pair(prod, item.quantity) else null
    }

    val cartTotal = cartDetails.sumOf { it.first.price * it.second }
    val cartCommission = cartDetails.sumOf { it.first.estimatedCommission * it.second }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MercedesStarLogo(
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "MERCEDES-BENZ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "Affiliate Ambassador",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                },
                actions = {
                    if (profile != null) {
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ID: ${profile?.referralCode}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .navigationBarsPadding()
                    .drawBehind {
                        // Soft elegant top border
                        drawLine(
                            color = Color(0xFFE6E1E5),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 2f
                        )
                    }
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = "Showroom") },
                    label = { Text("Showroom") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_showroom")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.MonetizationOn, contentDescription = "Ambassador") },
                    label = { Text("Partner") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_partner")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cartItems.isNotEmpty()) {
                                    Badge { Text("${cartItems.sumOf { it.quantity }}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        }
                    },
                    label = { Text("Cart") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_cart")
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("Orders") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.secondary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_orders")
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (currentTab) {
                0 -> ShowroomScreen(
                    products = products,
                    searchQuery = searchQuery,
                    selectedCat = selectedCategory,
                    onSearch = { viewModel.updateSearchQuery(it) },
                    onSelectCat = { viewModel.setCategoryFilter(it) },
                    onSelectProduct = { viewModel.selectProduct(it) },
                    onShareLink = { prod ->
                        val code = profile?.referralCode ?: "GUEST-AMB"
                        val refUrl = "${prod.referralUrl}?ref=$code&prod=${prod.id}"
                        clipboardManager.setText(AnnotatedString(refUrl))
                        Toast.makeText(context, "Affiliate Link Copied Successfully!", Toast.LENGTH_SHORT).show()
                    },
                    onAddToCart = { prod ->
                        viewModel.addToCart(prod)
                        Toast.makeText(context, "Added ${prod.name} to Cart!", Toast.LENGTH_SHORT).show()
                    }
                )
                1 -> AmbassadorScreen(
                    profile = profile,
                    onSubmitProfile = { name, email, payType, payoutDetails ->
                        viewModel.createOrUpdateAffiliateProfile(name, email, payType, payoutDetails)
                        Toast.makeText(context, "Affiliate Profile Locked!", Toast.LENGTH_SHORT).show()
                    },
                    orders = orders
                )
                2 -> CartScreen(
                    cartDetails = cartDetails,
                    totalPrice = cartTotal,
                    totalCommission = cartCommission,
                    onUpdateQuantity = { id, q -> viewModel.updateCartQuantity(id, q) },
                    onRemove = { id -> viewModel.removeCartItem(id) },
                    onClear = { viewModel.clearCart() },
                    onCheckout = {
                        if (profile == null) {
                            Toast.makeText(context, "Please set up your Creator Account first in the Partner Tab!", Toast.LENGTH_LONG).show()
                            currentTab = 1
                        } else {
                            showCheckoutDialog = true
                        }
                    }
                )
                3 -> OrdersScreen(orders = orders)
            }

            // Product Detail overlay
            selectedProduct?.let { prod ->
                ProductDetailDialog(
                    product = prod,
                    partnerCode = profile?.referralCode,
                    onDismiss = { viewModel.selectProduct(null) },
                    onCopyLink = {
                        val ref = profile?.referralCode ?: "GUEST"
                        val refUrl = "${prod.referralUrl}?ref=$ref&prod=${prod.id}"
                        clipboardManager.setText(AnnotatedString(refUrl))
                        Toast.makeText(context, "Copied tracked url!", Toast.LENGTH_SHORT).show()
                    },
                    onAddToCart = {
                        viewModel.addToCart(prod)
                        Toast.makeText(context, "Added to cart!", Toast.LENGTH_SHORT).show()
                        viewModel.selectProduct(null)
                    }
                )
            }

            // Checkout Overlay Dialog
            if (showCheckoutDialog) {
                CheckoutDialog(
                    totalPrice = cartTotal,
                    totalCommission = cartCommission,
                    cartDetails = cartDetails,
                    partnerProfile = profile,
                    onDismiss = { showCheckoutDialog = false },
                    onPlaceOrder = { name, email, phone, payMethod, payDetails ->
                        viewModel.checkoutAndPlaceOrder(
                            customerName = name,
                            customerEmail = email,
                            customerPhone = phone,
                            paymentMethod = payMethod,
                            paymentDetails = payDetails,
                            cartProductList = cartDetails,
                            totalPrice = cartTotal,
                            totalCommission = cartCommission,
                            onSuccess = { orderId ->
                                showCheckoutDialog = false
                                Toast.makeText(context, "Order Placed! ID: $orderId", Toast.LENGTH_LONG).show()
                                currentTab = 3
                            }
                        )
                    }
                )
            }
        }
    }
}

// Custom canvas Mercedes logo
@Composable
fun MercedesStarLogo(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = size.width.coerceAtMost(size.height) / 2f * 0.9f

        // Draw chrome rim
        drawCircle(
            color = color,
            radius = radius,
            style = Stroke(width = radius * 0.12f)
        )

        // Draw dynamic star beams
        val strokeWidth = radius * 0.08f
        val angleOffset = -Math.PI / 2.0 // Top
        val points = listOf(
            angleOffset,
            angleOffset + (2.0 * Math.PI / 3.0),
            angleOffset + (4.0 * Math.PI / 3.0)
        )

        for (angle in points) {
            val endX = centerX + radius * 0.85f * kotlin.math.cos(angle).toFloat()
            val endY = centerY + radius * 0.85f * kotlin.math.sin(angle).toFloat()
            drawLine(
                color = color,
                start = Offset(centerX, centerY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth
            )
        }
    }
}

// For standard local currency conversions
fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    return format.format(amount)
}

// ----------------------------------------------------
// Tab 0: Showroom Screen
// ----------------------------------------------------
@Composable
fun ShowroomScreen(
    products: List<MercedesProduct>,
    searchQuery: String,
    selectedCat: String,
    onSearch: (String) -> Unit,
    onSelectCat: (String) -> Unit,
    onSelectProduct: (MercedesProduct) -> Unit,
    onShareLink: (MercedesProduct) -> Unit,
    onAddToCart: (MercedesProduct) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("showroom_container")
    ) {
        // Featured Inventory Card (from Design HTML)
        val featuredProduct = products.firstOrNull()
        val featuredName = featuredProduct?.name ?: "Mercedes-Benz C300"
        val featuredPrice = featuredProduct?.let { formatCurrency(it.price) } ?: "$46,000"
        val featuredComm = featuredProduct?.let { formatCurrency(it.estimatedCommission) } ?: "$1,380"

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(176.dp)
                .clip(RoundedCornerShape(28.dp))
                .clickable {
                    featuredProduct?.let { onSelectProduct(it) }
                }
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF1E1E24), Color(0xFF0F0F12))
                        )
                    )
                }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "NEW ARRIVAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable {
                            featuredProduct?.let { onShareLink(it) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = featuredName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MSRP: $featuredPrice • ",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "$featuredComm Comm.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4ADE80)
                    )
                }
            }
        }

        // Search and Filter controls (Minimalist Style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearch,
                placeholder = { Text("Search Model C300, AMG SL...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("showroom_search"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Category Filter Row
        val categories = listOf("ALL", "NEW CAR", "USED CAR", "CLASSIC CAR", "PARTS")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCat == cat
                Button(
                    onClick = { onSelectCat(cat) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("filter_btn_$cat")
                ) {
                    Text(
                        text = cat,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Listings Screen Content
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.MoodBad,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = SoftGreyText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No Mercedes items match your filters.", color = SoftGreyText)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(products.size) { index ->
                    val prod = products[index]
                    MercedesItemCard(
                        product = prod,
                        onPressCard = { onSelectProduct(prod) },
                        onShare = { onShareLink(prod) },
                        onAddToCart = { onAddToCart(prod) }
                    )
                }
            }
        }
    }
}

@Composable
fun MercedesItemCard(
    product: MercedesProduct,
    onPressCard: () -> Unit,
    onShare: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPressCard() }
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Image Placeholder / Gradient (Light Minimalist theme)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .drawBehind {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFF3F0EE), Color(0xFFE7E0D8)),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height)
                            )
                        )
                    }
                    .padding(16.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                // Large styled name / category
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when (product.category) {
                                        "NEW CAR" -> Color(0xFFDDE1FF)
                                        "USED CAR" -> Color(0xFFE7E0D8)
                                        "CLASSIC CAR" -> Color(0xFFFDFCFB)
                                        else -> Color(0xFFF3F0EE)
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = product.category,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = product.name,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = product.modelCode,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Specs and Referral Payout Section
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = product.specs,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("MSRP Price", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = formatCurrency(product.price),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Affiliate Payout (${product.commissionDisplayRate})", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "+${formatCurrency(product.estimatedCommission)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Actions Button Row (Clean minimalism buttons with outlines/pills)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_btn_${product.id}"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Refer & Earn", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onAddToCart,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_to_cart_${product.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Cart", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// Tab 1: Ambassador Suite / Affiliate Setup
// ----------------------------------------------------
@Composable
fun AmbassadorScreen(
    profile: AffiliateProfile?,
    onSubmitProfile: (String, String, String, String) -> Unit,
    orders: List<Order>
) {
    var nameField by remember { mutableStateOf(profile?.fullName ?: "") }
    var emailField by remember { mutableStateOf(profile?.email ?: "") }
    var payoutDetailsField by remember { mutableStateOf(profile?.payoutDetails ?: "") }

    val paymentOptions = listOf("JazzCash", "EasyPaisa", "Debit Card", "National Bank IBAN", "PayPal", "Payoneer", "Usdt Wallet")
    var selectedPayoutIndex by remember {
        mutableStateOf(
            paymentOptions.indexOf(profile?.preferredPaymentType).coerceAtLeast(0)
        )
    }

    var isEditing by remember { mutableStateOf(profile == null) }

    // Calc aggregated metrics
    val matchingOrders = orders.filter { it.affiliateIdRef == profile?.referralCode }
    val totalApprovedComm = matchingOrders.sumOf { it.totalCommissionEarned }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("ambassador_container"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Star Hero Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Circular branding element (as in design HTML)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    MercedesStarLogo(modifier = Modifier.size(24.dp), color = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Greenwich Affiliate",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = (-0.2).sp
                )
                Text(
                    text = "PARTNER DASHBOARD",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Quick Stats: Bento Style from design HTML
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats Block 1: Active Orders
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(112.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFE7E0D8))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Active Orders",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF334155)
                    )
                    Column {
                        Text(
                            text = "${matchingOrders.size}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B1E)
                        )
                        val pendingDelivery = matchingOrders.filter { it.status == "PENDING" }.size
                        Text(
                            text = "$pendingDelivery pending delivery",
                            fontSize = 10.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }

            // Stats Block 2: Earnings
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(112.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFDDE1FF))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Earnings",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF334155)
                    )
                    Column {
                        Text(
                            text = formatCurrency(totalApprovedComm),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B1E),
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = if (profile != null) profile.preferredPaymentType else "Payoneer / JazzCash",
                            fontSize = 10.sp,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        }

        // Payout Connectivity (Gateway element from Design HTML)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFDCFCE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Wallet",
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "CONNECTED GATEWAY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${profile?.preferredPaymentType ?: "JazzCash"} • IBN Enabled",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Setup Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (profile == null) "Register Ambassador Profile" else "Ambassador Credentials",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (profile != null) {
                        IconButton(onClick = { isEditing = !isEditing }) {
                            Icon(
                                imageVector = if (isEditing) Icons.Default.Close else Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (!isEditing && profile != null) {
                    // Read Only Display
                    DetailRow(label = "Full Name", value = profile.fullName)
                    DetailRow(label = "Primary Email", value = profile.email)
                    DetailRow(label = "Preferred Payment Type", value = profile.preferredPaymentType)
                    DetailRow(label = "Locked Recipient ID", value = profile.payoutDetails)
                } else {
                    // Registration Input form
                    OutlinedTextField(
                        value = nameField,
                        onValueChange = { nameField = it },
                        label = { Text("Ambassador Full Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_name"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = emailField,
                        onValueChange = { emailField = it },
                        label = { Text("Contract/Payout Email Address") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_email"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Commission Payout Destination System", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)

                    // Horizontal Payout Buttons Selector Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        paymentOptions.forEachIndexed { i, value ->
                            val active = selectedPayoutIndex == i
                            AssistChip(
                                onClick = { selectedPayoutIndex = i },
                                label = { Text(value) },
                                colors = AssistChipDefaults.assistChipColors(
                                    labelColor = if (active) Color.Black else MaterialTheme.colorScheme.primary,
                                    containerColor = if (active) MaterialTheme.colorScheme.secondary else Color.Transparent
                                ),
                                border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = payoutDetailsField,
                        onValueChange = { payoutDetailsField = it },
                        label = {
                            Text(
                                when (paymentOptions[selectedPayoutIndex]) {
                                    "JazzCash" -> "JazzCash Registered Number (11-digit)"
                                    "EasyPaisa" -> "EasyPaisa Registered Number (11-digit)"
                                    "Debit Card" -> "Debit Card IBAN or 16-digit Number"
                                    "National Bank IBAN" -> "Standard Bank Swift IBAN Number"
                                    "PayPal" -> "Primary PayPal Registered Email"
                                    "Payoneer" -> "Payoneer Payout Email Id"
                                    else -> "USDT Wallet Address (e.g., TRC20/ERC20)"
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_payout"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        ),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (nameField.isBlank() || emailField.isBlank() || payoutDetailsField.isBlank()) {
                                return@Button
                            }
                            onSubmitProfile(
                                nameField,
                                emailField,
                                paymentOptions[selectedPayoutIndex],
                                payoutDetailsField
                            )
                            isEditing = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("submit_partner_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (profile == null) "Authorize Ambassador Partnership" else "Update Credentials", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Affiliate Link Contract Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Official Affiliate Rules Accord", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "As part of the Mercedes-Benz Greenwich Program rules, your dynamic tracking URL utilizes resources fully compliant with national Penske terms of services:\n" +
                            "• Referral earnings range from 3.5% up to 12.0% for genuine parts.\n" +
                            "• Payments are settled within 14 working days of order placement to your registered account.\n" +
                            "• Learn more details under Greenwich Penske agreement Terms of Use.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Reference Contract URL: https://www.mercedesbenzgreenwich.com/penske-terms-of-use/",
                    fontSize = 11.sp,
                    color = Color(0xFF15803D),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(4.dp))
    }
}

// ----------------------------------------------------
// Tab 2: Shopping Cart
// ----------------------------------------------------
@Composable
fun CartScreen(
    cartDetails: List<Pair<MercedesProduct, Int>>,
    totalPrice: Double,
    totalCommission: Double,
    onUpdateQuantity: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit,
    onClear: () -> Unit,
    onCheckout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cart_container")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("AMBASSADOR SHOPPING SLIP", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
            if (cartDetails.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text("Clear All", color = Color(0xFFC2185B))
                }
            }
        }

        if (cartDetails.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Your referral list is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartDetails.size) { i ->
                    val (prod, qty) = cartDetails[i]
                    CartListItemCard(
                        prod = prod,
                        qty = qty,
                        onQtyChange = { onUpdateQuantity(prod.id, it) },
                        onRemove = { onRemove(prod.id) }
                    )
                }
            }

            // Summary Card (Clean Minimal design)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Combined Subtotal", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        Text(formatCurrency(totalPrice), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Accruable Partner Payout", color = Color(0xFF2E7D32), fontSize = 13.sp)
                        Text("+${formatCurrency(totalCommission)}", color = Color(0xFF2E7D32), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))

                    Button(
                        onClick = onCheckout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("checkout_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Proceed to Direct Order Payout", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CartListItemCard(
    prod: MercedesProduct,
    qty: Int,
    onQtyChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(prod.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                Text(prod.category, fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                Text(
                    "Primary MSRP: ${formatCurrency(prod.price)} each",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { onQtyChange(qty - 1) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = MaterialTheme.colorScheme.primary)
                }
                Text("$qty", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                IconButton(onClick = { onQtyChange(qty + 1) }) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFC2185B))
                }
            }
        }
    }
}

// ----------------------------------------------------
// Tab 3: Order History Page
// ----------------------------------------------------
@Composable
fun OrdersScreen(orders: List<Order>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("orders_container")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("ORDER HISTORY & TRACKING", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No local affiliate actions logged.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(orders.size) { i ->
                    OrderHistoryItemCard(order = orders[i])
                }
            }
        }
    }
}

@Composable
fun OrderHistoryItemCard(order: Order) {
    val formatter = remember { SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault()) }
    val formattedDate = formatter.format(Date(order.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TRACKING ID", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(order.orderId, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF2E7D32).copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(order.status, color = Color(0xFF2E7D32), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Text("Date Placed: $formattedDate", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Ordered items: ${order.itemsDetails}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, maxLines = 2, overflow = TextOverflow.Ellipsis)

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Customer", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(order.customerName, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Commission Earned", fontSize = 10.sp, color = Color(0xFF2E7D32))
                    Text("+${formatCurrency(order.totalCommissionEarned)}", color = Color(0xFF2E7D32), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF3F0EE))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Accepted Payout: ${order.paymentMethod}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val context = LocalContext.current
                val clipboardManager = LocalClipboardManager.current
                TextButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(order.trackingUrl))
                        Toast.makeText(context, "Track link copied!", Toast.LENGTH_SHORT).show()
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Copy Track URL", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ----------------------------------------------------
// Overlay Dialog 1: Product Details Sheet
// ----------------------------------------------------
@Composable
fun ProductDetailDialog(
    product: MercedesProduct,
    partnerCode: String?,
    onDismiss: () -> Unit,
    onCopyLink: () -> Unit,
    onAddToCart: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Detail Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.modelCode,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Text(
                    text = product.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Render Specs Detail
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF3F0EE))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("TECHNICAL SPECIFICATIONS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(product.specs, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                    }
                }

                // Description
                Text(
                    text = product.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                // Affiliate commission info card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFDDE1FF).copy(alpha = 0.2f))
                        .border(1.dp, Color(0xFFDDE1FF), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Affiliate Percentage", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${product.commissionDisplayRate} Net", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Payout allocation", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatCurrency(product.estimatedCommission), fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32), fontSize = 16.sp)
                    }
                }

                // URL Track view
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Dynamic Referrer URL Tracking Target:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${product.referralUrl}?ref=${partnerCode ?: "GUEST-ID"}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .background(Color(0xFFF3F0EE))
                            .padding(6.dp)
                            .fillMaxWidth()
                    )
                }

                // Button Control Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onCopyLink,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Refer Link", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onAddToCart,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Cart", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// Overlay Dialog 2: Checkout / Payment Gateway Form
// ----------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckoutDialog(
    totalPrice: Double,
    totalCommission: Double,
    cartDetails: List<Pair<MercedesProduct, Int>>,
    partnerProfile: AffiliateProfile?,
    onDismiss: () -> Unit,
    onPlaceOrder: (String, String, String, String, String) -> Unit
) {
    var customerName by remember { mutableStateOf(partnerProfile?.fullName ?: "") }
    var customerEmail by remember { mutableStateOf(partnerProfile?.email ?: "") }
    var customerPhone by remember { mutableStateOf("") }

    val paymentOptions = listOf("JazzCash", "EasyPaisa", "Debit Card", "National Bank IBAN", "PayPal", "Payoneer", "Usdt Wallet")
    var selectedPaymentIndex by remember { mutableStateOf(0) }

    // Dynamic state fields depending on system choice
    var mobNum by remember { mutableStateOf("") }
    var cHolder by remember { mutableStateOf("") }
    var cNum by remember { mutableStateOf("") }
    var cExpiry by remember { mutableStateOf("") }
    var cCVV by remember { mutableStateOf("") }
    var ibanNum by remember { mutableStateOf("") }
    var cryptoAddr by remember { mutableStateOf("") }
    var externalEmail by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("MULTI-SYSTEM SECURE DEPOSIT", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                // Summary Cost (Bento Box / Header Style)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE7E0D8))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("TOTAL ORDER TO DEPOSIT", fontSize = 10.sp, color = Color(0xFF334155))
                        Text(formatCurrency(totalPrice), color = Color(0xFF1D1B1E), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("AMBASSADOR PAYOUT", fontSize = 10.sp, color = Color(0xFF2E7D32))
                        Text("+${formatCurrency(totalCommission)}", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                // Basic Customer details
                Text("Primary Delivery Client Info", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Client Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = customerEmail,
                    onValueChange = { customerEmail = it },
                    label = { Text("Delivery Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                    ),
                    singleLine = true
                )

                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("Contact Mobile Number") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                    ),
                    singleLine = true
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                // Choose Payment system
                Text("Select Deposition System Gateway", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    paymentOptions.forEachIndexed { idx, opt ->
                        val isSel = selectedPaymentIndex == idx
                        AssistChip(
                            onClick = { selectedPaymentIndex = idx },
                            label = { Text(opt, fontSize = 11.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                labelColor = if (isSel) Color.Black else MaterialTheme.colorScheme.primary,
                                containerColor = if (isSel) MaterialTheme.colorScheme.secondary else Color.Transparent
                            ),
                            border = if (isSel) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        )
                    }
                }

                // Dynamic inputs based on choice
                when (paymentOptions[selectedPaymentIndex]) {
                    "JazzCash" -> {
                        OutlinedTextField(
                            value = mobNum,
                            onValueChange = { mobNum = it },
                            label = { Text("JazzCash Account Number (11-digit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                    "EasyPaisa" -> {
                        OutlinedTextField(
                            value = mobNum,
                            onValueChange = { mobNum = it },
                            label = { Text("EasyPaisa Account Number (11-digit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                    "Debit Card" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cHolder,
                                onValueChange = { cHolder = it },
                                label = { Text("Cardholder Name") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            OutlinedTextField(
                                value = cNum,
                                onValueChange = { cNum = it },
                                label = { Text("16-digit Card Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                )
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = cExpiry,
                                    onValueChange = { cExpiry = it },
                                    label = { Text("MM/YY") },
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                    )
                                )
                                OutlinedTextField(
                                    value = cCVV,
                                    onValueChange = { cCVV = it },
                                    label = { Text("CVV") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                                    )
                                )
                            }
                        }
                    }
                    "National Bank IBAN" -> {
                        OutlinedTextField(
                            value = ibanNum,
                            onValueChange = { ibanNum = it },
                            label = { Text("Recipient Native IBAN (24-char)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                    "PayPal" -> {
                        OutlinedTextField(
                            value = externalEmail,
                            onValueChange = { externalEmail = it },
                            label = { Text("PayPal Registered Account Email") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                    "Payoneer" -> {
                        OutlinedTextField(
                            value = externalEmail,
                            onValueChange = { externalEmail = it },
                            label = { Text("Payoneer Payout Account Email") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                    else -> { // Usdt Wallet
                        OutlinedTextField(
                            value = cryptoAddr,
                            onValueChange = { cryptoAddr = it },
                            label = { Text("Wallet Address (TRC20, ERC20 networks)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        val paymentMethodString = paymentOptions[selectedPaymentIndex]
                        val details = when (paymentMethodString) {
                            "JazzCash", "EasyPaisa" -> mobNum
                            "Debit Card" -> "Card: **** **** **** ${cNum.takeLast(4)}"
                            "National Bank IBAN" -> ibanNum
                            "PayPal", "Payoneer" -> externalEmail
                            else -> "Crypto: ${cryptoAddr.take(8)}...${cryptoAddr.takeLast(6)}"
                        }

                        if (customerName.isBlank() || customerEmail.isBlank() || details.isBlank()) {
                            return@Button
                        }

                        onPlaceOrder(
                            customerName,
                            customerEmail,
                            customerPhone,
                            paymentMethodString,
                            details
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("execute_deposit_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Secure Gateway Checkout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
