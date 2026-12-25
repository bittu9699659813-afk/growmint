package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.ShoppingProduct
import com.example.ui.theme.GrowmintGreen

sealed class Screen(val route: String, val title: String, val iconSelected: ImageVector, val iconUnselected: ImageVector) {
  object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
  object Shop : Screen("shop", "Catalog", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag)
  object Earnings : Screen("earnings", "Earnings", Icons.Filled.MonetizationOn, Icons.Outlined.MonetizationOn)
  object Wallet : Screen("wallet", "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
  object Profile : Screen("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun MainScaffold(onLogout: () -> Unit) {
  var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
  var subScreen by remember { mutableStateOf<String?>(null) } // "referral", "orders", "wishlist", "cart", "admin"
  var selectedProductForDetail by remember { mutableStateOf<ShoppingProduct?>(null) }
  var initialShopCategory by remember { mutableStateOf<String?>(null) }

  val screens = listOf(
    Screen.Home,
    Screen.Shop,
    Screen.Earnings,
    Screen.Wallet,
    Screen.Profile
  )

  Scaffold(
    bottomBar = {
      if (subScreen == null && selectedProductForDetail == null) {
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = GrowmintGreen
        ) {
          screens.forEach { screen ->
            val selected = currentScreen == screen
            NavigationBarItem(
              selected = selected,
              onClick = {
                currentScreen = screen
                subScreen = null
                selectedProductForDetail = null
                initialShopCategory = null
              },
              icon = {
                Icon(
                  imageVector = if (selected) screen.iconSelected else screen.iconUnselected,
                  contentDescription = screen.title
                )
              },
              label = { Text(screen.title) },
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = GrowmintGreen,
                selectedTextColor = GrowmintGreen,
                indicatorColor = GrowmintGreen.copy(alpha = 0.15f)
              )
            )
          }
        }
      }
    }
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      when {
        selectedProductForDetail != null -> {
          ProductDetailScreen(
            product = selectedProductForDetail!!,
            onBack = { selectedProductForDetail = null }
          )
        }
        subScreen == "referral" -> {
          ReferralScreen()
        }
        subScreen == "orders" -> {
          OrderTrackingScreen(
            onBack = { subScreen = null }
          )
        }
        subScreen == "wishlist" -> {
          WishlistScreen(
            onBrowseShop = { subScreen = null; currentScreen = Screen.Shop },
            onSelectProduct = { prod -> selectedProductForDetail = prod }
          )
        }
        subScreen == "cart" -> {
          CartScreen(
            onBrowseShop = { subScreen = null; currentScreen = Screen.Shop }
          )
        }
        subScreen == "admin" -> {
          AdminDashboardScreen(
            onBack = { subScreen = null }
          )
        }
        else -> {
          when (currentScreen) {
            Screen.Home -> HomeScreen(
              onNavigateToShop = { category ->
                initialShopCategory = category
                currentScreen = Screen.Shop
              },
              onNavigateToWallet = { currentScreen = Screen.Wallet },
              onNavigateToReferral = { subScreen = "referral" },
              onNavigateToOrders = { subScreen = "orders" },
              onSelectProduct = { product -> selectedProductForDetail = product }
            )
            Screen.Shop -> ShopCatalogScreen(
              initialCategory = initialShopCategory,
              onSelectProduct = { product -> selectedProductForDetail = product }
            )
            Screen.Earnings -> EarningsScreen()
            Screen.Wallet -> WalletScreen()
            Screen.Profile -> ProfileScreen(
              onNavigateToOrders = { subScreen = "orders" },
              onNavigateToWishlist = { subScreen = "wishlist" },
              onNavigateToCart = { subScreen = "cart" },
              onNavigateToAdmin = { subScreen = "admin" },
              onLogout = onLogout
            )
          }
        }
      }
    }
  }
}
