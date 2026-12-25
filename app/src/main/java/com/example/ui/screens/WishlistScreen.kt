package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.model.ShoppingProduct
import com.example.ui.theme.GrowmintGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
  onBrowseShop: () -> Unit,
  onSelectProduct: (ShoppingProduct) -> Unit
) {
  val products by GrowmintRepository.products.collectAsState()
  val wishlistIds by GrowmintRepository.wishlistIds.collectAsState()

  val wishlistedProducts = products.filter { wishlistIds.contains(it.id) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("My Wishlist", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
    }
  ) { padding ->
    if (wishlistedProducts.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
          Text("Your wishlist is empty", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
          Button(
            onClick = onBrowseShop,
            colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Explore Products")
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding)
          .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        items(wishlistedProducts) { product ->
          ShoppingProductCard(
            product = product,
            onClick = { onSelectProduct(product) },
            onShare = { onSelectProduct(product) }
          )
        }
      }
    }
  }
}
