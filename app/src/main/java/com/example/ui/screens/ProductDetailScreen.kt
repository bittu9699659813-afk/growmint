package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.model.ShoppingProduct
import com.example.ui.theme.GrowmintGreen
import com.example.ui.theme.GrowmintGold
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
  product: ShoppingProduct,
  onBack: () -> Unit
) {
  val user by GrowmintRepository.currentUser.collectAsState()
  val wishlistIds by GrowmintRepository.wishlistIds.collectAsState()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var snackbarMsg by remember { mutableStateOf<String?>(null) }

  val isWishlisted = wishlistIds.contains(product.id)
  val referralCode = user?.referralCode ?: "GROW8899"
  val fullAffiliateUrl = "${product.affiliateUrl}${product.trackingParams}&ref=$referralCode"

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(product.title, maxLines = 1, fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { GrowmintRepository.toggleWishlist(product.id) }) {
            Icon(
              imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Wishlist",
              tint = if (isWishlisted) Color(0xFFEF4444) else MaterialTheme.colorScheme.onBackground
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = {
              val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "🔥 Check out ${product.title} on Growmint!\nGet ${product.discountPercent}% OFF at ₹${product.price.toInt()}.\n🔗 Buy via affiliate link: $fullAffiliateUrl")
                type = "text/plain"
              }
              try {
                context.startActivity(Intent.createChooser(sendIntent, null))
              } catch (e: Exception) {
                snackbarMsg = "Affiliate link shared!"
              }
            },
            modifier = Modifier
              .weight(1f)
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GrowmintGreen)
          ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = GrowmintGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Share", color = GrowmintGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }

          OutlinedButton(
            onClick = {
              GrowmintRepository.addToCart(product)
              snackbarMsg = "Added to cart successfully!"
            },
            modifier = Modifier
              .weight(1f)
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GrowmintGreen)
          ) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = GrowmintGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Cart", color = GrowmintGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }

          Button(
            onClick = {
              scope.launch {
                // Track product click and associate with signed-in user's UID and product ID in Firestore
                GrowmintRepository.trackProductClick(product)
              }
              try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullAffiliateUrl))
                context.startActivity(intent)
              } catch (e: Exception) {
                snackbarMsg = "Opening partner store..."
              }
            },
            modifier = Modifier
              .weight(1f)
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen)
          ) {
            Text("Shop Now", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Large Product Image Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(260.dp)
      ) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(72.dp), tint = GrowmintGreen)
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = GrowmintGreen.copy(alpha = 0.12f)
            ) {
              Text(
                text = "DEMO PRODUCT • ${product.provider}",
                color = GrowmintGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
          }
        }
      }

      // Title & Rating
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
              text = product.category,
              color = GrowmintGreen,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = null, tint = GrowmintGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text(text = "${product.rating}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = product.title,
          fontSize = 20.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
      }

      // Price & Commission Card
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "₹${product.price.toInt()}",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = GrowmintGreen
              )
              Text(
                text = "₹${product.originalPrice.toInt()}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                textDecoration = TextDecoration.LineThrough
              )
            }
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = GrowmintGold.copy(alpha = 0.2f)
            ) {
              Text(
                text = "${product.discountPercent}% OFF",
                color = Color(0xFFB45309),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }

          Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Affiliate Commission:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            Text(product.commission, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Tracking Parameters:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            Text(product.trackingParams, fontSize = 12.sp, color = GrowmintGreen, maxLines = 1)
          }
        }
      }

      // Description Card
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Product Description", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onBackground)
          Text(product.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
        }
      }
    }
  }
}
