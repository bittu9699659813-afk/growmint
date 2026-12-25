package com.example.model

data class User(
  val email: String = "",
  val name: String = "",
  val phone: String = "",
  val referralCode: String = "GROW8899",
  val walletBalance: Double = 0.00,
  val totalEarnings: Double = 0.00,
  val role: String = "user"
)

data class ShoppingProduct(
  val id: String = "",
  val title: String = "",
  val category: String = "", // Fashion, Home & Kitchen, Beauty, Electronics, Mobiles, Accessories
  val price: Double = 0.0,
  val originalPrice: Double = 0.0,
  val discountPercent: Int = 0,
  val commission: String = "",
  val description: String = "",
  val provider: String = "",
  val rating: Float = 0f,
  val affiliateUrl: String = "https://www.amazon.in",
  val trackingParams: String = "?tag=growmint-21",
  val isTrending: Boolean = false,
  val isBestDeal: Boolean = false,
  val isDemo: Boolean = true
)

data class CartItem(
  val productId: String = "",
  val product: ShoppingProduct = ShoppingProduct(),
  var quantity: Int = 1
)

data class ClickEvent(
  val clickId: String = "",
  val userId: String = "",
  val productId: String = "",
  val timestamp: Long = System.currentTimeMillis()
)

data class EarningRecord(
  val id: String = "",
  val title: String = "",
  val date: String = "",
  val amount: Double = 0.0,
  val status: String = "Pending" // "Confirmed", "Pending", "Rejected"
)

data class Transaction(
  val id: String = "",
  val type: String = "",
  val date: String = "",
  val amount: Double = 0.0,
  val status: String = "",
  val reference: String = ""
)

data class OrderTrackingItem(
  val id: String = "",
  val productName: String = "",
  val date: String = "",
  val status: String = "",
  val commissionAmount: Double = 0.0
)
