package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.model.CartItem
import com.example.ui.theme.GrowmintGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(onBrowseShop: () -> Unit) {
  val cartItems by GrowmintRepository.cartItems.collectAsState()
  val context = LocalContext.current
  var snackbarMsg by remember { mutableStateOf<String?>(null) }

  val totalPrice = cartItems.sumOf { it.product.price * it.quantity }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("My Cart & Affiliate Checkout", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
    },
    bottomBar = {
      if (cartItems.isNotEmpty()) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 8.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text("Total Amount", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
              Text("₹${totalPrice.toInt()}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
            }
            Button(
              onClick = {
                val firstProduct = cartItems.firstOrNull()?.product
                val url = firstProduct?.affiliateUrl ?: "https://www.amazon.in"
                try {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                  context.startActivity(intent)
                } catch (e: Exception) {
                  snackbarMsg = "Opening affiliate store checkout..."
                }
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen),
              modifier = Modifier.height(48.dp)
            ) {
              Text("Proceed to Partner Store", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    },
    snackbarHost = {
      if (snackbarMsg != null) {
        Snackbar(action = { TextButton(onClick = { snackbarMsg = null }) { Text("OK") } }) {
          Text(snackbarMsg!!)
        }
      }
    }
  ) { padding ->
    if (cartItems.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
          Text("Your cart is empty", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
          Button(
            onClick = onBrowseShop,
            colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Browse Products")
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(cartItems) { item ->
          CartItemCard(item = item)
        }
      }
    }
  }
}

@Composable
fun CartItemCard(item: CartItem) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Surface(
          shape = RoundedCornerShape(4.dp),
          color = GrowmintGreen.copy(alpha = 0.1f)
        ) {
          Text(
            text = "DEMO PRODUCT",
            color = GrowmintGreen,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = item.product.title,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "₹${item.product.price.toInt()} • Qty: ${item.quantity}",
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
      }
      IconButton(
        onClick = { GrowmintRepository.removeFromCart(item.product.id) }
      ) {
        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFEF4444))
      }
    }
  }
}
