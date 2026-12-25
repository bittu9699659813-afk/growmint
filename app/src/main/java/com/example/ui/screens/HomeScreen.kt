package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GrowmintRepository
import com.example.model.ShoppingProduct
import com.example.ui.theme.GrowmintGreen
import com.example.ui.theme.GrowmintGold

@Composable
fun HomeScreen(
  onNavigateToShop: (String?) -> Unit,
  onNavigateToWallet: () -> Unit,
  onNavigateToReferral: () -> Unit,
  onNavigateToOrders: () -> Unit,
  onSelectProduct: (ShoppingProduct) -> Unit
) {
  val user by GrowmintRepository.currentUser.collectAsState()
  val products by GrowmintRepository.products.collectAsState()

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Top Bar Welcome
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Hello, 👋",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
          )
          Text(
            text = user?.name ?: "Shopper",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          IconButton(onClick = onNavigateToOrders) {
            Icon(imageVector = Icons.Default.LocalShipping, contentDescription = "Orders", tint = GrowmintGreen)
          }
          Surface(
            shape = CircleShape,
            color = GrowmintGreen.copy(alpha = 0.15f),
            modifier = Modifier.size(40.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = GrowmintGreen,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    }

    // Search Bar stub
    item {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
        onClick = { onNavigateToShop(null) }
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Search fashion, mobiles, electronics & more...",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            fontSize = 14.sp
          )
        }
      }
    }

    // Wallet Balance Card
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GrowmintGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Verified Commission Balance",
              color = Color.White.copy(alpha = 0.9f),
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium
            )
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color.White.copy(alpha = 0.2f)
            ) {
              Text(
                text = "Instant UPI Payout",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "₹${String.format("%.2f", user?.walletBalance ?: 0.0)}",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Button(
              onClick = onNavigateToWallet,
              colors = ButtonDefaults.buttonColors(containerColor = Color.White),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = GrowmintGreen, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Withdraw", color = GrowmintGreen, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = onNavigateToReferral,
              border = BorderStroke(1.dp, Color.White),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Refer & Earn", color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // Hero Promotional Banner
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_shopping_banner_1797753830181),
            contentDescription = "Shopping Banner",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
          )
        }
      }
    }

    // Categories Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Shopping Categories",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(onClick = { onNavigateToShop(null) }) {
          Text("View All", color = GrowmintGreen, fontWeight = FontWeight.SemiBold)
        }
      }
    }

    // Categories Row (Fashion, Home & Kitchen, Beauty, Electronics, Mobiles, Accessories)
    item {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        val cats = listOf("Fashion", "Home & Kitchen", "Beauty", "Electronics", "Mobiles", "Accessories")
        items(cats) { cat ->
          CategoryTile(title = cat, onClick = { onNavigateToShop(cat) })
        }
      }
    }

    // Best Deals Header
    item {
      Text(
        text = "🔥 Best Deals & High Commissions",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    // Products List
    items(products.filter { it.isBestDeal }) { product ->
      ShoppingProductCard(product = product, onClick = { onSelectProduct(product) }, onShare = { onSelectProduct(product) })
    }
  }
}

@Composable
fun CategoryTile(title: String, onClick: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 1.dp,
    onClick = onClick,
    modifier = Modifier.width(100.dp)
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Surface(
        shape = CircleShape,
        color = GrowmintGreen.copy(alpha = 0.12f),
        modifier = Modifier.size(48.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = when (title) {
              "Fashion" -> Icons.Default.Checkroom
              "Home & Kitchen" -> Icons.Default.Home
              "Beauty" -> Icons.Default.Face
              "Electronics" -> Icons.Default.Tv
              "Mobiles" -> Icons.Default.Smartphone
              "Accessories" -> Icons.Default.Watch
              else -> Icons.Default.LocalFireDepartment
            },
            contentDescription = title,
            tint = GrowmintGreen,
            modifier = Modifier.size(24.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1
      )
    }
  }
}

@Composable
fun ShoppingProductCard(
  product: ShoppingProduct,
  onClick: () -> Unit,
  onShare: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    onClick = onClick
  ) {
    Column(
      modifier = Modifier.padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = GrowmintGreen.copy(alpha = 0.12f)
        ) {
          Text(
            text = product.provider,
            color = GrowmintGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = GrowmintGold.copy(alpha = 0.2f)
        ) {
          Text(
            text = "${product.discountPercent}% OFF",
            color = Color(0xFFB45309),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = product.title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = product.description,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        maxLines = 2
      )

      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "₹${product.price.toInt()}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            text = "₹${product.originalPrice.toInt()}",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            textDecoration = TextDecoration.LineThrough
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = GrowmintGreen.copy(alpha = 0.1f)
        ) {
          Text(
            text = "Commission: ${product.commission}",
            color = GrowmintGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }
    }
  }
}
