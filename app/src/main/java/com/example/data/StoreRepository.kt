package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow

class StoreRepository(context: Context) {
    private val db = Room.databaseBuilder(
        context.applicationContext,
        StoreDatabase::class.java,
        "dwivedi_store_db"
    ).fallbackToDestructiveMigration()
     .build()

    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()

    val products: Flow<List<Product>> = productDao.getAllProducts()
    val cartItems: Flow<List<CartItem>> = cartDao.getCartItems()
    val orders: Flow<List<Order>> = orderDao.getAllOrders()

    suspend fun checkAndPrepopulateProducts() {
        if (productDao.getCount() == 0) {
            val defaultProducts = listOf(
                Product(
                    name = "Aadhar card Mobile Update",
                    description = "अपना मोबाइल नंबर आधार कार्ड से लिंक करें जिससे आप सभी सरकारी योजनाओं और ओटीपी सेवाओं का सुरक्षित लाभ उठा सकें।",
                    price = 50.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1620712943543-bcc4688e7485?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "New PAN Card Application",
                    description = "नया पैन कार्ड बनवाएं। केवल 15 दिनों में डाक द्वारा आपके घर पहुँच जाएगा। (Aadhar E-KYC आवश्यक)",
                    price = 150.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1554774853-aae0a22c8aa4?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Income Certificate",
                    description = "छात्रवृत्ति, सरकारी सब्सिडी और अन्य कार्यों के लिए आधिकारिक आय प्रमाण पत्र (Income Certificate) का आवेदन करें।",
                    price = 80.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1450133064473-71024230f91b?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Caste Certificate",
                    description = "ओबीसी (OBC), एससी (SC), एसटी (ST) वर्ग के लिए प्रामाणिक जाति प्रमाण पत्र ऑनलाइन आवेदन।",
                    price = 80.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1543269865-cbf427effbad?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Domicile Certificate",
                    description = "राज्य सरकार के नियमों के अनुसार उत्तर प्रदेश या संबंधित राज्य का सामान्य निवास प्रमाण पत्र आवेदन।",
                    price = 80.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1560518883-ce09059eeffa?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Ration Card Member Add",
                    description = "राशन कार्ड में नए सदस्य का नाम जोड़ें, नाम सुधारें या नए राशन कार्ड के लिए आवेदन करें।",
                    price = 100.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Electricity Bill Payment Service",
                    description = "घर बैठे बिजली का बिल जमा करें। CSC की तरफ से आधिकारिक जमा रसीद डाउनलोड करें।",
                    price = 20.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1473341304170-971dccb5ac1e?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Passport Application Slot Booking",
                    description = "नया पासपोर्ट अप्लाई करें। अपॉइंटमेंट स्लॉट बुक करें और संबंधित दस्तावेजों की पूरी लिस्ट प्राप्त करें।",
                    price = 500.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Driving License Application",
                    description = "लर्निंग या परमानेंट ड्राइविंग लाइसेंस आवेदन, आरटीओ अपॉइंटमेंट और टेस्ट की तैयारी के लिए मार्गदर्शन।",
                    price = 250.0,
                    category = "CSC Services",
                    imageUrl = "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Premium Basmati Rice",
                    description = "Aromatic, long-grain basmati rice perfect for daily delicious meals. (5 KG Pack)",
                    price = 450.0,
                    category = "Groceries",
                    imageUrl = "https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Gold Sunflower Oil",
                    description = "Refined, healthy, and low-absorbent cooking oil. Light and cholesterol-free. (1 Litre)",
                    price = 145.0,
                    category = "Groceries",
                    imageUrl = "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Special Masala Chai Leaves",
                    description = "Strong black tea leaves blended with traditional crushed cardamom, ginger, and cloves. (250g Pack)",
                    price = 95.0,
                    category = "Groceries",
                    imageUrl = "https://images.unsplash.com/photo-1576092768241-dec231879fc3?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Amul Butter Blocks",
                    description = "Salted pasteurized butter, perfect for spreading on morning breads and hot parathas. (100g Block)",
                    price = 56.0,
                    category = "Groceries",
                    imageUrl = "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Salted Tasty Cashews",
                    description = "Rich, crunchy, high-quality premium whole cashew nuts packed with nourishment. (200g Pack)",
                    price = 240.0,
                    category = "Groceries",
                    imageUrl = "https://images.unsplash.com/photo-1508061253366-f7da158b6cd9?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Wireless Neckband Pro",
                    description = "High-fidelity audio with 30 hours non-stop play, heavy bass drivers, and IPX5 splashproof rating.",
                    price = 899.0,
                    category = "Electronics",
                    imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "33W Fast Charger Wall Plug",
                    description = "Dual port output supporting Quick Charge 3.0 and advanced Power Delivery technology.",
                    price = 349.0,
                    category = "Electronics",
                    imageUrl = "https://images.unsplash.com/photo-1583863788434-e58a36330cf0?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Slim 10000mAh Power Bank",
                    description = "Elegant power bank with dual USB charging ports, smart IC protection, and battery status indicator.",
                    price = 999.0,
                    category = "Electronics",
                    imageUrl = "https://images.unsplash.com/photo-1609592424109-dd9892f1b17c?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Steel Sports Water Bottle",
                    description = "Strong leak-proof single wall steel bottle with an ergonomic handle. BPA-free. (1 Litre)",
                    price = 299.0,
                    category = "Household",
                    imageUrl = "https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Lemon Spray Handwash Liquid",
                    description = "Deep cleansing hand wash formula infused with refreshingly strong lemon oils. (250ml Refill)",
                    price = 85.0,
                    category = "Household",
                    imageUrl = "https://images.unsplash.com/photo-1620251137611-2e6efb8450f3?auto=format&fit=crop&w=400&q=80"
                )
            )
            productDao.insertProducts(defaultProducts)
        }
    }

    suspend fun checkAndPrepopulateLoanServices() {
        if (productDao.getLoanCount() == 0) {
            val loanServices = listOf(
                Product(
                    name = "Home Loan Apply 🏠",
                    description = "अपना खुद का घर बनाने या खरीदने के लिए आवास ऋण (Home Loan) का आवेदन करें। आकर्षक ब्याज दरें व आसान दस्तावेज़ प्रक्रिया।",
                    price = 100.0,
                    category = "Loan Services",
                    imageUrl = "https://images.unsplash.com/photo-1560518883-ce09059eeffa?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Business Loan Service 💼",
                    description = "अपने व्यवसाय (छोटे या बड़े उद्योग) को बढ़ाने के लिए मुद्रा योजना या एमएसएमई बिजनेस लोन के तहत ऑनलाइन आवेदन करें।",
                    price = 250.0,
                    category = "Loan Services",
                    imageUrl = "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Instant Gold Loan 🪙",
                    description = "मर्चेंट बैंक के माध्यम से सोने के आभूषणों के बदले कम ब्याज दर पर तात्कालिक गोल्ड लोन की आसान सुविधा।",
                    price = 150.0,
                    category = "Loan Services",
                    imageUrl = "https://images.unsplash.com/photo-1610375461246-83df859d849d?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Personal Loan Application 💸",
                    description = "शादी, शिक्षा, चिकित्सा या अन्य निजी जरूरतों के लिए पर्सनल लोन हेतु पात्रता जांचें और ऑनलाइन अप्लाई करवाएं।",
                    price = 120.0,
                    category = "Loan Services",
                    imageUrl = "https://images.unsplash.com/photo-1554415707-6e8cfc93fe23?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "KCC Kisan Loan 🌾",
                    description = "किसान भाइयों के लिए किसान क्रेडिट कार्ड सर्विस - खेती व कृषि यंत्रों की जरूरतों के लिए न्यूनतम ब्याज दर पर लोन प्रक्रिया।",
                    price = 80.0,
                    category = "Loan Services",
                    imageUrl = "https://images.unsplash.com/photo-1592982537447-7440770cbfc9?auto=format&fit=crop&w=400&q=80"
                )
            )
            productDao.insertProducts(loanServices)
        }
    }

    suspend fun checkAndPrepopulateInsuranceServices() {
        if (productDao.getInsuranceCount() == 0) {
            val insuranceServices = listOf(
                Product(
                    name = "Bike / Two-Wheeler Insurance 🏍️",
                    description = "अपने दोपहिया वाहन का बीमा (थर्ड पार्टी या कॉम्प्रिहेंसिव) तुरंत करवाएं। पेनल्टी और चालान से खुद को बचाएं।",
                    price = 100.0,
                    category = "Insurance Services",
                    imageUrl = "https://images.unsplash.com/photo-1558981806-ec527fa84c39?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Car / Four-Wheeler Insurance 🚗",
                    description = "चार पहिया वाहनों के लिए कैशलेस क्लेम, रोडसाइड असिस्टेंस और बेहतरीन सुरक्षा रीन्यूएबल प्लान ऑनलाइन आवेदन।",
                    price = 180.0,
                    category = "Insurance Services",
                    imageUrl = "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "LIC Life Insurance Premium 📑",
                    description = "अपनी एलआईसी (LIC) पॉलिसी की किस्त घर बैठे सुरक्षित रूप से जमा करें और आधिकारिक रसीद व्हाट्सएप या ईमेल पर तुरंत पाएं।",
                    price = 30.0,
                    category = "Insurance Services",
                    imageUrl = "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Ayushman Shramik Health Card 🏥",
                    description = "सरकारी अस्पतालों में रु 5 लाख तक के मुफ्त इलाज के लिए पात्रता अनुसार आयुष्मान गोल्डन कार्ड बनवाने हेतु ऑनलाइन आवेदन।",
                    price = 50.0,
                    category = "Insurance Services",
                    imageUrl = "https://images.unsplash.com/photo-1584515979956-d9f6e5d09982?auto=format&fit=crop&w=400&q=80"
                ),
                Product(
                    name = "Crop Insurance (PMFBY) 🌾",
                    description = "प्रधानमंत्री फसल बीमा योजना के अंतर्गत प्राकृतिक आपदा, बाढ़ या सूखा प्रभावित फसलों की क्षतिपूर्ति हेतु सुरक्षा कवर बीमा अप्लाई।",
                    price = 60.0,
                    category = "Insurance Services",
                    imageUrl = "https://images.unsplash.com/photo-1592982537447-7440770cbfc9?auto=format&fit=crop&w=400&q=80"
                )
            )
            productDao.insertProducts(insuranceServices)
        }
    }

    // Product CRUD for Merchant
    suspend fun addProduct(product: Product) = productDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)

    // Cart operations
    suspend fun addToCart(product: Product) {
        val existing = cartDao.getCartItemByProduct(product.id)
        if (existing != null) {
            cartDao.updateCartItem(existing.copy(quantity = existing.quantity + 1))
        } else {
            cartDao.addToCart(
                CartItem(
                    productId = product.id,
                    productName = product.name,
                    productPrice = product.price,
                    productCategory = product.category,
                    productImageUrl = product.imageUrl,
                    quantity = 1
                )
            )
        }
    }

    suspend fun updateCartQuantity(cartItem: CartItem, newQty: Int) {
        if (newQty <= 0) {
            cartDao.deleteCartItem(cartItem)
        } else {
            cartDao.updateCartItem(cartItem.copy(quantity = newQty))
        }
    }

    suspend fun removeFromCart(cartItem: CartItem) {
        cartDao.deleteCartItem(cartItem)
    }

    suspend fun clearCart() = cartDao.clearCart()

    // Order operations
    suspend fun placeOrder(order: Order): Long {
        return orderDao.placeOrder(order)
    }

    suspend fun updateOrder(order: Order) {
        orderDao.updateOrder(order)
    }

    suspend fun getOrderById(orderId: Int): Order? {
        return orderDao.getOrderById(orderId)
    }
}
