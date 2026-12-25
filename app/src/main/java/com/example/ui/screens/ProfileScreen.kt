package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.ui.theme.GrowmintGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  onNavigateToOrders: () -> Unit,
  onNavigateToWishlist: () -> Unit,
  onNavigateToCart: () -> Unit,
  onNavigateToAdmin: () -> Unit,
  onLogout: () -> Unit
) {
  val user by GrowmintRepository.currentUser.collectAsState()
  val isAdmin by GrowmintRepository.isAdmin.collectAsState()

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("My Profile", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
    }
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // User Card
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = CircleShape,
              color = GrowmintGreen.copy(alpha = 0.15f),
              modifier = Modifier.size(60.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Person,
                  contentDescription = null,
                  tint = GrowmintGreen,
                  modifier = Modifier.size(32.dp)
                )
              }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
              Text(
                text = user?.name ?: "Shopper",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = user?.email ?: "",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = user?.phone ?: "",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
              )
              if (isAdmin) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                  shape = RoundedCornerShape(4.dp),
                  color = GrowmintGreen.copy(alpha = 0.2f)
                ) {
                  Text(
                    text = "👑 Owner Admin",
                    color = GrowmintGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
            }
          }
        }
      }

      // Settings & Features
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(8.dp)) {
            ProfileMenuItem(
              icon = Icons.Default.AdminPanelSettings,
              title = "Owner Admin Dashboard",
              onClick = onNavigateToAdmin
            )
            Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ProfileMenuItem(
              icon = Icons.Default.Favorite,
              title = "My Wishlist",
              onClick = onNavigateToWishlist
            )
            Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ProfileMenuItem(
              icon = Icons.Default.ShoppingCart,
              title = "Shopping Cart",
              onClick = onNavigateToCart
            )
            Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ProfileMenuItem(
              icon = Icons.Default.LocalShipping,
              title = "Order & Affiliate Tracking",
              onClick = onNavigateToOrders
            )
            Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
            ProfileMenuItem(
              icon = Icons.Default.SupportAgent,
              title = "Help & 24x7 Support",
              onClick = {}
            )
          }
        }
      }

      // Disclaimer Card
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "📌 Affiliate Platform Notice",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Growmint Earn is an Indian shopping and affiliate rewards platform. Admin management is securely restricted to authorized store owners.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
          }
        }
      }

      // Logout Button
      item {
        Button(
          onClick = {
            GrowmintRepository.logout()
            onLogout()
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
        ) {
          Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Logout", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
      }
    }
  }
}

@Composable
fun ProfileMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, onClick: () -> Unit = {}) {
  Surface(
    onClick = onClick,
    color = Color.Transparent
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = GrowmintGreen, modifier = Modifier.size(24.dp))
      Spacer(modifier = Modifier.width(16.dp))
      Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.weight(1f)
      )
      Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
    }
  }
}
