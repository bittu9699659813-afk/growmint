package com.example.data

import android.util.Log
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object GrowmintRepository {
  private val auth by lazy { Firebase.auth }
  private val db by lazy { Firebase.firestore("ai-studio-android-growmint-32e53bfe-36d0-4ca2-b1ec-367b3724b00e") }

  private val _currentUser = MutableStateFlow<User?>(null)
  val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

  private val _isLoggedIn by lazy { MutableStateFlow(try { auth.currentUser != null } catch (e: Exception) { false }) }
  val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

  private val _isAdmin = MutableStateFlow(false)
  val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

  init {
    val firebaseUser = auth.currentUser
    if (firebaseUser != null) {
      _currentUser.value = User(
        email = firebaseUser.email ?: "",
        name = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "Shopper",
        phone = firebaseUser.phoneNumber ?: ""
      )
      _isLoggedIn.value = true
      GlobalScope.launch(Dispatchers.IO) {
        ensureUserProfileExists(firebaseUser)
        checkAdminRole(firebaseUser.uid)
      }
    }
    GlobalScope.launch(Dispatchers.IO) {
      fetchProductsFromFirestore()
    }
  }

  // Ensure /users/{uid} document exists in Firestore for authenticated users
  private suspend fun ensureUserProfileExists(firebaseUser: com.google.firebase.auth.FirebaseUser) {
    try {
      val uid = firebaseUser.uid
      val userDocRef = db.collection("users").document(uid)
      val docSnap = userDocRef.get().await()

      val emailVal = firebaseUser.email ?: ""
      val nameVal = firebaseUser.displayName ?: emailVal.substringBefore("@").ifBlank { "Shopper" }
      val phoneVal = firebaseUser.phoneNumber ?: ""
      val currentTime = System.currentTimeMillis()

      if (!docSnap.exists()) {
        val userMap = mapOf(
          "email" to emailVal,
          "name" to nameVal,
          "phone" to phoneVal,
          "referralCode" to "GROW${(1000..9999).random()}",
          "walletBalance" to 0.00,
          "totalEarnings" to 0.00,
          "role" to "user",
          "createdAt" to currentTime,
          "updatedAt" to currentTime
        )
        userDocRef.set(userMap).await()
      } else {
        val updates = mutableMapOf<String, Any>(
          "updatedAt" to currentTime
        )
        if (emailVal.isNotBlank() && docSnap.getString("email").isNullOrBlank()) {
          updates["email"] = emailVal
        }
        if (nameVal.isNotBlank() && (docSnap.getString("name") == "Google User" || docSnap.getString("name").isNullOrBlank())) {
          updates["name"] = nameVal
        }
        if (phoneVal.isNotBlank() && docSnap.getString("phone").isNullOrBlank()) {
          updates["phone"] = phoneVal
        }
        userDocRef.update(updates).await()
      }
    } catch (e: Exception) {
      Log.e("GrowmintAuth", "CRITICAL Firestore user profile write/read failed for UID: ${firebaseUser.uid}", e)
      Log.e("GrowmintAuth", "Exact exception message: ${e.localizedMessage}, cause: ${e.cause}")
    }
  }

  // Secure server-side role check from Firestore /users/{uid} document 'role' field or owner email
  private suspend fun checkAdminRole(uid: String) {
    try {
      val currentUserEmail = auth.currentUser?.email
      if (currentUserEmail == "bittu9699650813@gmail.com") {
        _isAdmin.value = true
        return
      }
      val doc = db.collection("users").document(uid).get().await()
      val role = doc.getString("role") ?: "user"
      _isAdmin.value = (role == "admin")
    } catch (e: Exception) {
      _isAdmin.value = (auth.currentUser?.email == "bittu9699650813@gmail.com")
    }
  }

  suspend fun loginWithEmail(email: String, pass: String): Result<Unit> {
    return try {
      val result = auth.signInWithEmailAndPassword(email, pass).await()
      val firebaseUser = result.user
      if (firebaseUser != null) {
        ensureUserProfileExists(firebaseUser)
        _currentUser.value = User(
          email = firebaseUser.email ?: email,
          name = firebaseUser.displayName ?: email.substringBefore("@"),
          phone = firebaseUser.phoneNumber ?: ""
        )
        _isLoggedIn.value = true
        checkAdminRole(firebaseUser.uid)
      }
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun signupWithEmail(email: String, pass: String, name: String, phone: String): Result<Unit> {
    return try {
      val result = auth.createUserWithEmailAndPassword(email, pass).await()
      val firebaseUser = result.user
      if (firebaseUser != null) {
        val userMap = mapOf(
          "email" to email,
          "name" to name,
          "phone" to phone,
          "referralCode" to "GROW${(1000..9999).random()}",
          "walletBalance" to 0.00,
          "totalEarnings" to 0.00,
          "role" to "user",
          "createdAt" to System.currentTimeMillis(),
          "updatedAt" to System.currentTimeMillis()
        )
        db.collection("users").document(firebaseUser.uid).set(userMap).await()

        _currentUser.value = User(
          email = email,
          name = name,
          phone = phone,
          walletBalance = 0.00,
          totalEarnings = 0.00
        )
        _isLoggedIn.value = true
        checkAdminRole(firebaseUser.uid)
      }
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun sendPasswordReset(email: String): Result<Unit> {
    return try {
      auth.sendPasswordResetEmail(email).await()
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun handleGoogleFirebaseSignIn(idToken: String): Result<Unit> {
    return try {
      val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
      val result = auth.signInWithCredential(credential).await()
      val firebaseUser = result.user
      if (firebaseUser != null) {
        ensureUserProfileExists(firebaseUser)
        val emailVal = firebaseUser.email ?: ""
        val nameVal = firebaseUser.displayName ?: "Google User"
        val phoneVal = firebaseUser.phoneNumber ?: ""

        _currentUser.value = User(
          email = emailVal,
          name = nameVal,
          phone = phoneVal,
          walletBalance = 0.00,
          totalEarnings = 0.00
        )
        _isLoggedIn.value = true
        checkAdminRole(firebaseUser.uid)
      }
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  fun logout() {
    auth.signOut()
    _isLoggedIn.value = false
    _currentUser.value = null
    _isAdmin.value = false
  }

  suspend fun trackProductClick(product: ShoppingProduct) {
    val user = auth.currentUser ?: return
    try {
      val clickEvent = ClickEvent(
        clickId = "clk_${System.currentTimeMillis()}",
        userId = user.uid,
        productId = product.id
      )
      db.collection("clicks").document(clickEvent.clickId).set(clickEvent).await()
    } catch (e: Exception) {
      Log.e("Growmint", "Click track error", e)
    }
  }

  fun requestWithdrawal(amount: Double, upiId: String): Boolean {
    val current = _currentUser.value ?: return false
    if (current.walletBalance < amount || amount <= 0) return false
    
    _currentUser.value = current.copy(walletBalance = current.walletBalance - amount)
    
    val newTx = Transaction(
      id = "TXN${System.currentTimeMillis().toString().takeLast(6)}",
      type = "Withdrawal to UPI",
      date = "Today, 12:30 PM",
      amount = amount,
      status = "Success",
      reference = upiId
    )
    _transactions.value = listOf(newTx) + _transactions.value
    
    // Save withdrawal request in Firestore
    val user = auth.currentUser
    if (user != null) {
      db.collection("withdrawals").document(newTx.id).set(
        mapOf(
          "id" to newTx.id,
          "userId" to user.uid,
          "amount" to amount,
          "upiId" to upiId,
          "status" to "Pending",
          "timestamp" to System.currentTimeMillis()
        )
      )
    }
    return true
  }

  private val _wishlistIds = MutableStateFlow<Set<String>>(setOf("prod_1", "prod_4"))
  val wishlistIds: StateFlow<Set<String>> = _wishlistIds.asStateFlow()

  fun toggleWishlist(productId: String) {
    val current = _wishlistIds.value
    val updated = if (current.contains(productId)) current - productId else current + productId
    _wishlistIds.value = updated
    
    val user = auth.currentUser
    if (user != null) {
      db.collection("users").document(user.uid).collection("wishlist").document(productId)
        .set(mapOf("productId" to productId, "updatedAt" to System.currentTimeMillis()))
    }
  }

  private val _cartItems = MutableStateFlow<List<CartItem>>(
    listOf(CartItem(productId = sampleProducts[0].id, product = sampleProducts[0], quantity = 1))
  )
  val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

  fun addToCart(product: ShoppingProduct) {
    val current = _cartItems.value.toMutableList()
    val existing = current.find { it.productId == product.id }
    if (existing != null) {
      existing.quantity += 1
    } else {
      current.add(CartItem(productId = product.id, product = product, quantity = 1))
    }
    _cartItems.value = current

    val user = auth.currentUser
    if (user != null) {
      db.collection("users").document(user.uid).collection("cart").document(product.id)
        .set(mapOf("productId" to product.id, "quantity" to (existing?.quantity ?: 1)))
    }
  }

  fun removeFromCart(productId: String) {
    _cartItems.value = _cartItems.value.filter { it.productId != productId }

    val user = auth.currentUser
    if (user != null) {
      db.collection("users").document(user.uid).collection("cart").document(productId).delete()
    }
  }

  private val _products = MutableStateFlow(sampleProducts)
  val products: StateFlow<List<ShoppingProduct>> = _products.asStateFlow()

  private suspend fun fetchProductsFromFirestore() {
    try {
      val snap = db.collection("products").get().await()
      val firestoreProducts = snap.documents.mapNotNull { doc ->
        doc.toObject(ShoppingProduct::class.java)
      }
      if (firestoreProducts.isNotEmpty()) {
        val existingIds = firestoreProducts.map { it.id }.toSet()
        val remainingSamples = sampleProducts.filter { !existingIds.contains(it.id) }
        _products.value = firestoreProducts + remainingSamples
      }
    } catch (e: Exception) {
      Log.e("Growmint", "Error fetching products from Firestore", e)
    }
  }

  // Admin Product Management
  suspend fun addAdminProduct(
    title: String,
    category: String,
    price: Double,
    originalPrice: Double,
    commission: String,
    affiliateUrl: String,
    trackingParams: String,
    description: String,
    provider: String
  ): Result<Unit> {
    return try {
      val discount = if (originalPrice > price) (((originalPrice - price) / originalPrice) * 100).toInt() else 0
      val newProd = ShoppingProduct(
        id = "prod_${System.currentTimeMillis()}",
        title = title,
        category = category,
        price = price,
        originalPrice = originalPrice,
        discountPercent = discount,
        commission = commission,
        description = description,
        provider = provider.ifBlank { "Growmint Partner" },
        rating = 4.5f,
        affiliateUrl = affiliateUrl.ifBlank { "https://www.amazon.in" },
        trackingParams = trackingParams.ifBlank { "?tag=growmint-21" },
        isDemo = true,
        isTrending = true
      )
      db.collection("products").document(newProd.id).set(newProd).await()
      _products.value = listOf(newProd) + _products.value
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun deleteAdminProduct(productId: String): Result<Unit> {
    return try {
      db.collection("products").document(productId).delete().await()
      _products.value = _products.value.filter { it.id != productId }
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun updateAdminProduct(product: ShoppingProduct): Result<Unit> {
    return try {
      db.collection("products").document(product.id).set(product).await()
      _products.value = _products.value.map { if (it.id == product.id) product else it }
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  // Admin Dashboard stats fetchers from real Firestore collections
  suspend fun fetchAdminStats(): Triple<Int, Int, Int> {
    return try {
      val usersSnap = db.collection("users").get().await()
      val productsSnap = db.collection("products").get().await()
      val clicksSnap = db.collection("clicks").get().await()
      Triple(usersSnap.documents.size, maxOf(productsSnap.documents.size, _products.value.size), clicksSnap.documents.size)
    } catch (e: Exception) {
      Triple(1, _products.value.size, 0)
    }
  }

  suspend fun fetchFirestoreUsers(): List<Map<String, Any>> {
    return try {
      val snap = db.collection("users").get().await()
      snap.documents.map { doc ->
        mapOf(
          "id" to doc.id,
          "name" to (doc.getString("name") ?: "User"),
          "email" to (doc.getString("email") ?: ""),
          "role" to (doc.getString("role") ?: "user")
        )
      }
    } catch (e: Exception) {
      emptyList()
    }
  }

  suspend fun fetchFirestoreClicks(): List<Map<String, Any>> {
    return try {
      val snap = db.collection("clicks").get().await()
      snap.documents.map { doc ->
        mapOf(
          "clickId" to (doc.getString("clickId") ?: doc.id),
          "userId" to (doc.getString("userId") ?: "unknown"),
          "productId" to (doc.getString("productId") ?: "unknown"),
          "timestamp" to (doc.getLong("timestamp") ?: System.currentTimeMillis())
        )
      }
    } catch (e: Exception) {
      emptyList()
    }
  }

  suspend fun fetchFirestoreWithdrawals(): List<Map<String, Any>> {
    return try {
      val snap = db.collection("withdrawals").get().await()
      snap.documents.map { doc ->
        mapOf(
          "id" to (doc.getString("id") ?: doc.id),
          "userId" to (doc.getString("userId") ?: "unknown"),
          "amount" to (doc.getDouble("amount") ?: 0.0),
          "upiId" to (doc.getString("upiId") ?: ""),
          "status" to (doc.getString("status") ?: "Pending")
        )
      }
    } catch (e: Exception) {
      emptyList()
    }
  }

  private val _earnings = MutableStateFlow<List<EarningRecord>>(emptyList())
  val earnings: StateFlow<List<EarningRecord>> = _earnings.asStateFlow()

  private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
  val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

  private val _orderTracking = MutableStateFlow<List<OrderTrackingItem>>(emptyList())
  val orderTracking: StateFlow<List<OrderTrackingItem>> = _orderTracking.asStateFlow()
}

val sampleProducts = listOf(
  ShoppingProduct(
    id = "prod_1",
    title = "Ethnic Handloom Cotton Kurta Set",
    category = "Fashion",
    price = 899.0,
    originalPrice = 2499.0,
    discountPercent = 64,
    commission = "₹95 per sale",
    description = "DEMO PRODUCT: Premium breathable cotton kurta with elegant embroidery. Perfect for festive and casual wear.",
    provider = "Myntra Partner",
    rating = 4.8f,
    affiliateUrl = "https://www.myntra.com",
    trackingParams = "?tag=growmint-21",
    isTrending = true,
    isBestDeal = true
  ),
  ShoppingProduct(
    id = "prod_2",
    title = "Stainless Steel Multi-Cooker Kettle",
    category = "Home & Kitchen",
    price = 1299.0,
    originalPrice = 2999.0,
    discountPercent = 56,
    commission = "₹150 per sale",
    description = "DEMO PRODUCT: Versatile electric kettle for boiling, steaming, and cooking noodles or tea instantly.",
    provider = "Amazon Partner",
    rating = 4.6f,
    affiliateUrl = "https://www.amazon.in",
    trackingParams = "?tag=growmint-21",
    isBestDeal = true
  ),
  ShoppingProduct(
    id = "prod_3",
    title = "Herbal Ubtan Face Glow Kit",
    category = "Beauty",
    price = 599.0,
    originalPrice = 1199.0,
    discountPercent = 50,
    commission = "₹75 per sale",
    description = "DEMO PRODUCT: Natural turmeric and saffron formulation for radiant skin glow and tan removal.",
    provider = "Nykaa Partner",
    rating = 4.7f,
    affiliateUrl = "https://www.nykaa.com",
    trackingParams = "?tag=growmint-21",
    isTrending = true
  ),
  ShoppingProduct(
    id = "prod_4",
    title = "Wireless ANC Bluetooth Earbuds",
    category = "Electronics",
    price = 1499.0,
    originalPrice = 4999.0,
    discountPercent = 70,
    commission = "₹200 per sale",
    description = "DEMO PRODUCT: Deep bass, active noise cancellation, and 40-hour playback with fast charging case.",
    provider = "Flipkart Partner",
    rating = 4.9f,
    affiliateUrl = "https://www.flipkart.com",
    trackingParams = "?tag=growmint-21",
    isTrending = true,
    isBestDeal = true
  ),
  ShoppingProduct(
    id = "prod_5",
    title = "Latest 5G Smartphone with AI Triple Camera",
    category = "Mobiles",
    price = 14999.0,
    originalPrice = 19999.0,
    discountPercent = 25,
    commission = "₹450 per sale",
    description = "DEMO PRODUCT: Lightning fast 5G processor, 120Hz AMOLED display, and 5000mAh battery.",
    provider = "Amazon Partner",
    rating = 4.8f,
    affiliateUrl = "https://www.amazon.in",
    trackingParams = "?tag=growmint-21",
    isTrending = true,
    isBestDeal = true
  ),
  ShoppingProduct(
    id = "prod_6",
    title = "Minimalist Quartz Analog Watch",
    category = "Accessories",
    price = 799.0,
    originalPrice = 2299.0,
    discountPercent = 65,
    commission = "₹90 per sale",
    description = "DEMO PRODUCT: Water-resistant stainless steel mesh strap watch with premium minimalist dial.",
    provider = "Ajio Partner",
    rating = 4.5f,
    affiliateUrl = "https://www.ajio.com",
    trackingParams = "?tag=growmint-21"
  ),
  ShoppingProduct(
    id = "prod_7",
    title = "Smart Fitness Band & Heart Rate Tracker",
    category = "Electronics",
    price = 1199.0,
    originalPrice = 3499.0,
    discountPercent = 65,
    commission = "₹180 per sale",
    description = "DEMO PRODUCT: All-day activity tracking, SpO2 monitoring, sleep analysis, and smart notifications.",
    provider = "Amazon Partner",
    rating = 4.8f,
    affiliateUrl = "https://www.amazon.in",
    trackingParams = "?tag=growmint-21",
    isTrending = true
  ),
  ShoppingProduct(
    id = "prod_8",
    title = "Designer Silk Party Wear Saree",
    category = "Fashion",
    price = 1599.0,
    originalPrice = 4999.0,
    discountPercent = 68,
    commission = "₹220 per sale",
    description = "DEMO PRODUCT: Rich art silk saree with zari weaving and unstitched matching blouse piece.",
    provider = "Myntra Partner",
    rating = 4.7f,
    affiliateUrl = "https://www.myntra.com",
    trackingParams = "?tag=growmint-21",
    isBestDeal = true
  ),
  ShoppingProduct(
    id = "prod_9",
    title = "Flagship 5G Camera Phone 256GB",
    category = "Mobiles",
    price = 28999.0,
    originalPrice = 34999.0,
    discountPercent = 17,
    commission = "₹750 per sale",
    description = "DEMO PRODUCT: Pro-grade camera system with optical image stabilization and ultra-fast charging.",
    provider = "Flipkart Partner",
    rating = 4.9f,
    affiliateUrl = "https://www.flipkart.com",
    trackingParams = "?tag=growmint-21",
    isTrending = true,
    isBestDeal = true
  ),
  ShoppingProduct(
    id = "prod_10",
    title = "Anti-Theft Laptop Backpack",
    category = "Accessories",
    price = 999.0,
    originalPrice = 2799.0,
    discountPercent = 64,
    commission = "₹120 per sale",
    description = "DEMO PRODUCT: Water-resistant business backpack with USB charging port and 15.6 inch laptop compartment.",
    provider = "Ajio Partner",
    rating = 4.6f,
    affiliateUrl = "https://www.ajio.com",
    trackingParams = "?tag=growmint-21"
  )
)
