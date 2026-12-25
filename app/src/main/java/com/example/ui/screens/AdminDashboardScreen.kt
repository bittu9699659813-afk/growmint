package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.model.ShoppingProduct
import com.example.ui.theme.GrowmintGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(onBack: () -> Unit) {
  val isAdmin by GrowmintRepository.isAdmin.collectAsState()
  val products by GrowmintRepository.products.collectAsState()
  val scope = rememberCoroutineScope()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Dashboard, 1: Add Product, 2: Manage Products, 3: Categories, 4: Users, 5: Clicks, 6: Withdrawals, 7: Reports
  var userCount by remember { mutableStateOf(1) }
  var productClicksCount by remember { mutableStateOf(0) }
  var firestoreUsers by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
  var firestoreClicks by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
  var firestoreWithdrawals by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
  var isLoadingStats by remember { mutableStateOf(true) }

  var editingProduct by remember { mutableStateOf<ShoppingProduct?>(null) }
  var snackbarMsg by remember { mutableStateOf<String?>(null) }

  // Add/Edit Form Fields
  var title by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Fashion") }
  var price by remember { mutableStateOf("") }
  var originalPrice by remember { mutableStateOf("") }
  var commission by remember { mutableStateOf("") }
  var affiliateUrl by remember { mutableStateOf("") }
  var trackingParams by remember { mutableStateOf("?tag=growmint-21") }
  var description by remember { mutableStateOf("") }
  var provider by remember { mutableStateOf("") }
  var formError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(key1 = true) {
    val stats = GrowmintRepository.fetchAdminStats()
    userCount = stats.first
    productClicksCount = stats.third
    firestoreUsers = GrowmintRepository.fetchFirestoreUsers()
    firestoreClicks = GrowmintRepository.fetchFirestoreClicks()
    firestoreWithdrawals = GrowmintRepository.fetchFirestoreWithdrawals()
    isLoadingStats = false
  }

  if (!isAdmin) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("Owner Access Required", fontWeight = FontWeight.Bold) },
          navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
          }
        )
      }
    ) { padding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(24.dp)
        ) {
          Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color(0xFFEF4444))
          Text("Restricted Owner Control Panel", fontSize = 18.sp, fontWeight = FontWeight.Bold)
          Text("Aapka account Owner / Admin role ke roop mein configure nahi hai. Firestore mein apne user document par 'role: admin' set karein.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
          Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen)) {
            Text("Go Back to App")
          }
        }
      }
    }
    return
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("👑 Owner Control Panel (Admin)", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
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
    ) {
      // Horizontal Nav Tabs for Admin Sections
      ScrollableTabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = GrowmintGreen,
        edgePadding = 16.dp
      ) {
        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Dashboard") })
        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("+ Add Product") })
        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Products (${products.size})") })
        Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Categories") })
        Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text("Users ($userCount)") })
        Tab(selected = selectedTab == 5, onClick = { selectedTab = 5 }, text = { Text("Clicks ($productClicksCount)") })
        Tab(selected = selectedTab == 6, onClick = { selectedTab = 6 }, text = { Text("Withdrawals") })
        Tab(selected = selectedTab == 7, onClick = { selectedTab = 7 }, text = { Text("Reports") })
      }

      when (selectedTab) {
        0 -> AdminDashboardHomeView(
          userCount = userCount,
          productCount = products.size,
          clickCount = productClicksCount,
          onNavigate = { tab -> selectedTab = tab }
        )
        1 -> AdminAddProductView(
          title = title, onTitleChange = { title = it },
          category = category, onCategoryChange = { category = it },
          price = price, onPriceChange = { price = it },
          originalPrice = originalPrice, onOriginalPriceChange = { originalPrice = it },
          commission = commission, onCommissionChange = { commission = it },
          affiliateUrl = affiliateUrl, onAffiliateUrlChange = { affiliateUrl = it },
          trackingParams = trackingParams, onTrackingParamsChange = { trackingParams = it },
          description = description, onDescriptionChange = { description = it },
          provider = provider, onProviderChange = { provider = it },
          errorMsg = formError,
          onSubmit = {
            if (title.isBlank() || price.isBlank() || affiliateUrl.isBlank()) {
              formError = "Kripya Title, Selling Price aur Affiliate URL bharein."
              return@AdminAddProductView
            }
            val p = price.toDoubleOrNull() ?: 0.0
            val op = originalPrice.toDoubleOrNull() ?: p
            scope.launch {
              val res = GrowmintRepository.addAdminProduct(
                title = title,
                category = category,
                price = p,
                originalPrice = op,
                commission = commission.ifBlank { "₹100 per sale" },
                affiliateUrl = affiliateUrl,
                trackingParams = trackingParams,
                description = description,
                provider = provider
              )
              if (res.isSuccess) {
                snackbarMsg = "✅ Product successfully publish ho gaya!"
                formError = null
                title = ""
                price = ""
                originalPrice = ""
                commission = ""
                affiliateUrl = ""
                description = ""
                provider = ""
                selectedTab = 2
              } else {
                formError = res.exceptionOrNull()?.localizedMessage ?: "Failed to publish product."
              }
            }
          }
        )
        2 -> AdminManageProductsView(
          products = products,
          onEdit = { prod ->
            editingProduct = prod
            title = prod.title
            category = prod.category
            price = prod.price.toString()
            originalPrice = prod.originalPrice.toString()
            commission = prod.commission
            affiliateUrl = prod.affiliateUrl
            trackingParams = prod.trackingParams
            description = prod.description
            provider = prod.provider
            selectedTab = 1
          },
          onDelete = { prodId ->
            scope.launch {
              val res = GrowmintRepository.deleteAdminProduct(prodId)
              if (res.isSuccess) snackbarMsg = "Product delete ho gaya." else snackbarMsg = "Delete fail ho gaya."
            }
          }
        )
        3 -> AdminCategoriesView()
        4 -> AdminUsersView(users = firestoreUsers)
        5 -> AdminClicksView(clicks = firestoreClicks)
        6 -> AdminWithdrawalsView(withdrawals = firestoreWithdrawals)
        7 -> AdminReportsView(userCount = userCount, productCount = products.size, clickCount = productClicksCount)
      }
    }
  }
}

@Composable
fun AdminDashboardHomeView(userCount: Int, productCount: Int, clickCount: Int, onNavigate: (Int) -> Unit) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GrowmintGreen)
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text("👑 Welcome Owner", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(4.dp))
          Text("Aap apne Android phone se bina coding ke poora store control kar sakte hain.", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        StatCard(title = "Total Users", value = "$userCount", modifier = Modifier.weight(1f))
        StatCard(title = "Products", value = "$productCount", modifier = Modifier.weight(1f))
        StatCard(title = "Affiliate Clicks", value = "$clickCount", modifier = Modifier.weight(1f))
      }
    }

    item {
      Text("Quick Control Actions", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AdminMenuButton(icon = Icons.Default.AddCircle, title = "1. Add New Product (Naya Product Jodein)", onClick = { onNavigate(1) })
        AdminMenuButton(icon = Icons.Default.Inventory, title = "2. Manage Products (Products Edit/Delete)", onClick = { onNavigate(2) })
        AdminMenuButton(icon = Icons.Default.Category, title = "3. Manage Categories (Fashion, Mobiles, etc.)", onClick = { onNavigate(3) })
        AdminMenuButton(icon = Icons.Default.People, title = "4. View Registered Users", onClick = { onNavigate(4) })
        AdminMenuButton(icon = Icons.Default.AdsClick, title = "5. Affiliate Clicks Analytics", onClick = { onNavigate(5) })
        AdminMenuButton(icon = Icons.Default.AccountBalanceWallet, title = "6. Withdrawal Payout Requests", onClick = { onNavigate(6) })
        AdminMenuButton(icon = Icons.Default.Assessment, title = "7. Reports & Analytics", onClick = { onNavigate(7) })
      }
    }
  }
}

@Composable
fun AdminMenuButton(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, onClick: () -> Unit) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = GrowmintGreen, modifier = Modifier.size(24.dp))
      Spacer(modifier = Modifier.width(16.dp))
      Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
      Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
    }
  }
}

@Composable
fun AdminAddProductView(
  title: String, onTitleChange: (String) -> Unit,
  category: String, onCategoryChange: (String) -> Unit,
  price: String, onPriceChange: (String) -> Unit,
  originalPrice: String, onOriginalPriceChange: (String) -> Unit,
  commission: String, onCommissionChange: (String) -> Unit,
  affiliateUrl: String, onAffiliateUrlChange: (String) -> Unit,
  trackingParams: String, onTrackingParamsChange: (String) -> Unit,
  description: String, onDescriptionChange: (String) -> Unit,
  provider: String, onProviderChange: (String) -> Unit,
  errorMsg: String?,
  onSubmit: () -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Text("Publish New Affiliate Product", fontSize = 18.sp, fontWeight = FontWeight.Bold)
      Text("Enter product details and genuine affiliate link.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
    }

    item {
      OutlinedTextField(
        value = title,
        onValueChange = onTitleChange,
        label = { Text("Product Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )
    }

    item {
      OutlinedTextField(
        value = category,
        onValueChange = onCategoryChange,
        label = { Text("Category (Fashion, Home & Kitchen, Beauty, Electronics, Mobiles, Accessories) *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = price,
          onValueChange = onPriceChange,
          label = { Text("Selling Price (₹) *") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp)
        )
        OutlinedTextField(
          value = originalPrice,
          onValueChange = onOriginalPriceChange,
          label = { Text("Actual Price (₹)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp)
        )
      }
    }

    item {
      OutlinedTextField(
        value = commission,
        onValueChange = onCommissionChange,
        label = { Text("Commission Rate (e.g. ₹150 per sale)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )
    }

    item {
      OutlinedTextField(
        value = affiliateUrl,
        onValueChange = onAffiliateUrlChange,
        label = { Text("Affiliate URL (https://...) *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )
    }

    item {
      OutlinedTextField(
        value = trackingParams,
        onValueChange = onTrackingParamsChange,
        label = { Text("Tracking Parameters (?tag=growmint-21)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )
    }

    item {
      OutlinedTextField(
        value = provider,
        onValueChange = onProviderChange,
        label = { Text("Partner Provider (Amazon, Flipkart, Myntra)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )
    }

    item {
      OutlinedTextField(
        value = description,
        onValueChange = onDescriptionChange,
        label = { Text("Product Description") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        minLines = 3
      )
    }

    if (errorMsg != null) {
      item {
        Text(text = errorMsg, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
      }
    }

    item {
      Button(
        onClick = onSubmit,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen)
      ) {
        Icon(Icons.Default.Publish, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Publish Product", fontWeight = FontWeight.Bold, fontSize = 16.sp)
      }
    }
  }
}

@Composable
fun AdminManageProductsView(
  products: List<ShoppingProduct>,
  onEdit: (ShoppingProduct) -> Unit,
  onDelete: (String) -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Text("Manage Catalog Products (${products.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
    items(products) { product ->
      AdminProductRow(product = product, onEdit = { onEdit(product) }, onDelete = { onDelete(product.id) })
    }
  }
}

@Composable
fun AdminCategoriesView() {
  val cats = listOf("Fashion", "Home & Kitchen", "Beauty", "Electronics", "Mobiles", "Accessories")
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item { Text("Active Store Categories", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    items(cats) { cat ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = cat, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
          Surface(shape = RoundedCornerShape(6.dp), color = GrowmintGreen.copy(alpha = 0.12f)) {
            Text("Active", color = GrowmintGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
          }
        }
      }
    }
  }
}

@Composable
fun AdminUsersView(users: List<Map<String, Any>>) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item { Text("Registered Users (${users.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    items(users) { u ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(text = u["name"].toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold)
          Text(text = u["email"].toString(), fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
          Text(text = "Role: ${u["role"]}", fontSize = 12.sp, color = GrowmintGreen, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
fun AdminClicksView(clicks: List<Map<String, Any>>) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item { Text("Affiliate Click Analytics (${clicks.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    items(clicks) { c ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(text = "Click ID: ${c["clickId"]}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
          Text(text = "Product ID: ${c["productId"]}", fontSize = 13.sp)
          Text(text = "User UID: ${c["userId"]}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        }
      }
    }
  }
}

@Composable
fun AdminWithdrawalsView(withdrawals: List<Map<String, Any>>) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item { Text("Withdrawal Payout Requests (${withdrawals.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    items(withdrawals) { w ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(text = "UPI: ${w["upiId"]}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = "ID: ${w["id"]}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
          }
          Column(horizontalAlignment = Alignment.End) {
            Text(text = "₹${w["amount"]}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
            Text(text = "${w["status"]}", fontSize = 12.sp, color = Color(0xFFD97706), fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun AdminReportsView(userCount: Int, productCount: Int, clickCount: Int) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item { Text("Store Performance Reports", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("📊 Real-Time Analytics", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GrowmintGreen)
          Divider()
          ReportRow(label = "Total Registered Users", value = "$userCount")
          ReportRow(label = "Active Catalog Products", value = "$productCount")
          ReportRow(label = "Total Affiliate Click Traffic", value = "$clickCount")
          ReportRow(label = "Verified Commission Payouts", value = "₹0.00")
        }
      }
    }
  }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
      Spacer(modifier = Modifier.height(2.dp))
      Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), maxLines = 1)
    }
  }
}

@Composable
fun AdminProductRow(product: ShoppingProduct, onEdit: () -> Unit, onDelete: () -> Unit) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(text = product.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = "${product.category} • ₹${product.price.toInt()} • ${product.commission}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = onEdit) {
          Icon(Icons.Default.Edit, contentDescription = "Edit", tint = GrowmintGreen, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onDelete) {
          Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
        }
      }
    }
  }
}

@Composable
fun ReportRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
    Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
  }
}
