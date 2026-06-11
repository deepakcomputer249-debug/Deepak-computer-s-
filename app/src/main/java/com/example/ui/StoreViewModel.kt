package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.Order
import com.example.data.Product
import com.example.data.StoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StoreScreen {
    Catalog,
    Cart,
    Checkout,
    Payment,
    OrderHistory,
    MerchantDashboard
}

class StoreViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StoreRepository(application)

    // Data streams from DB
    val products: StateFlow<List<Product>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<Order>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Navigation State
    var currentScreen by mutableStateOf(StoreScreen.Catalog)
        private set

    // Active order during checkout and payment
    var activeOrder by mutableStateOf<Order?>(null)
        private set

    // Search and filtering values
    var searchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf("All")

    // Checkout forms
    var checkoutName by mutableStateOf("")
    var checkoutPhone by mutableStateOf("")
    var checkoutAddress by mutableStateOf("")

    // Merchant management fields for adding custom products
    var merchantProductName by mutableStateOf("")
    var merchantProductPrice by mutableStateOf("")
    var merchantProductCategory by mutableStateOf("Groceries")
    var merchantProductDescription by mutableStateOf("")
    var merchantProductImageUrl by mutableStateOf("")

    init {
        viewModelScope.launch {
            repository.checkAndPrepopulateProducts()
            repository.checkAndPrepopulateLoanServices()
            repository.checkAndPrepopulateInsuranceServices()
        }
    }

    fun navigateTo(screen: StoreScreen) {
        currentScreen = screen
    }

    // Cart Handlers
    fun addToCart(product: Product) {
        viewModelScope.launch {
            repository.addToCart(product)
            Toast.makeText(getApplication(), "${product.name} कार्ट में जोड़ा गया!", Toast.LENGTH_SHORT).show()
        }
    }

    fun increaseCartQty(cartItem: CartItem) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItem, cartItem.quantity + 1)
        }
    }

    fun decreaseCartQty(cartItem: CartItem) {
        viewModelScope.launch {
            repository.updateCartQuantity(cartItem, cartItem.quantity - 1)
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            repository.removeFromCart(cartItem)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun getCartTotal(items: List<CartItem>): Double {
        return items.sumOf { it.productPrice * it.quantity }
    }

    // Checkout and placing order
    fun startCheckout() {
        if (checkoutName.isEmpty() || checkoutPhone.isEmpty() || checkoutAddress.isEmpty()) {
            // Pre-fill with reasonable sample if entirely blank to help testing
            checkoutName = "Rahul Sharma"
            checkoutPhone = "9876543210"
            checkoutAddress = "12, Saket Nagar, Kanpur, UP"
        }
        navigateTo(StoreScreen.Checkout)
    }

    fun placeOrderAndPay(cartList: List<CartItem>) {
        if (checkoutName.isBlank() || checkoutPhone.isBlank() || checkoutAddress.isBlank()) {
            Toast.makeText(getApplication(), "कृपया पूरी जानकारी भरें!", Toast.LENGTH_LONG).show()
            return
        }

        val total = getCartTotal(cartList)
        if (total <= 0) return

        val itemsSummary = cartList.joinToString(separator = "\n") {
            "${it.productName} (${it.quantity} Pcs) - ₹${it.productPrice * it.quantity}"
        }

        val order = Order(
            customerName = checkoutName,
            customerPhone = checkoutPhone,
            customerAddress = checkoutAddress,
            itemsSummary = itemsSummary,
            totalAmount = total,
            upiIdUsed = "8795301670@amazonpay",
            paymentStatus = "Pending"
        )

        viewModelScope.launch {
            val orderId = repository.placeOrder(order)
            val insertedOrder = repository.getOrderById(orderId.toInt())
            activeOrder = insertedOrder
            repository.clearCart()
            navigateTo(StoreScreen.Payment)
        }
    }

    // Payment operations
    fun triggerUpiPayment(context: Context, amount: Double, orderId: Int) {
        // Build the classic India UPI Deep Link
        // pa: payee address (UPI ID)
        // pn: payee name
        // am: amount
        // cu: currency
        // tn: transaction note
        val payeeAddress = "8795301670@amazonpay"
        val payeeName = "Deepak Computers"
        val note = "Order No $orderId Payment"
        val upiUri = "upi://pay?pa=$payeeAddress&pn=${Uri.encode(payeeName)}&am=$amount&cu=INR&tn=${Uri.encode(note)}"

        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(upiUri)
        }
        
        try {
            val chooser = Intent.createChooser(intent, "UPI App से पेमेंट करें")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "कोई UPI App नहीं मिला! कृपया QR स्कैन करें या UPI ID कॉपी करें।", Toast.LENGTH_LONG).show()
        }
    }

    fun submitUtrAndConfirm(utr: String) {
        val currentOrder = activeOrder
        if (currentOrder == null) {
            Toast.makeText(getApplication(), "ऑर्डर उपलब्ध नहीं है!", Toast.LENGTH_SHORT).show()
            return
        }
        if (utr.length < 4) {
            Toast.makeText(getApplication(), "कृपया सही UTR / Transaction ID डालें!", Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            val updated = currentOrder.copy(
                utrNumber = utr,
                paymentStatus = "Submitted" // Means customer submitted the UTR, awaits merchant verification
            )
            repository.updateOrder(updated)
            activeOrder = updated
            Toast.makeText(getApplication(), "भुगतान जानकारी सबमिट हो गई! आपका ऑर्डर पक्का हो गया है।", Toast.LENGTH_LONG).show()
            navigateTo(StoreScreen.OrderHistory)
        }
    }

    // Merchant side actions
    fun addProductByMerchant() {
        val price = merchantProductPrice.toDoubleOrNull() ?: 0.0
        if (merchantProductName.isBlank() || price <= 0) {
            Toast.makeText(getApplication(), "कृपया सही नाम और कीमत डालें!", Toast.LENGTH_SHORT).show()
            return
        }

        val imageUrl = merchantProductImageUrl.ifBlank {
            when (merchantProductCategory) {
                "Groceries" -> "https://images.unsplash.com/photo-1542831371-29b0f74f9713?auto=format&fit=crop&w=400&q=80"
                "Electronics" -> "https://images.unsplash.com/photo-1546868871-7041f2a55e12?auto=format&fit=crop&w=400&q=80"
                else -> "https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=400&q=80"
            }
        }

        val prod = Product(
            name = merchantProductName,
            description = merchantProductDescription.ifBlank { "Deepak Computers का प्रीमियम उत्पाद।" },
            price = price,
            category = merchantProductCategory,
            imageUrl = imageUrl
        )

        viewModelScope.launch {
            repository.addProduct(prod)
            Toast.makeText(getApplication(), "उत्पाद सफलतापूर्वक जोड़ा गया!", Toast.LENGTH_SHORT).show()
            // Reset merchant fields
            merchantProductName = ""
            merchantProductPrice = ""
            merchantProductDescription = ""
            merchantProductImageUrl = ""
        }
    }

    fun updateOrderStatusByMerchant(order: Order, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrder(order.copy(paymentStatus = newStatus))
            Toast.makeText(getApplication(), "ऑर्डर स्टेटस '${newStatus}' किया गया!", Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteProductByMerchant(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            Toast.makeText(getApplication(), "उत्पाद हटा दिया गया!", Toast.LENGTH_SHORT).show()
        }
    }
}
