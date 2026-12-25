package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
fun ShopCatalogScreen(
  initialCategory: String? = null,
  onSelectProduct: (ShoppingProduct) -> Unit
) {
  val products by GrowmintRepository.products.collectAsState()
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(initialCategory ?: "All") }
  var sortBy by remember { mutableStateOf("Popularity") }
  var showSortMenu by remember { mutableStateOf(false) }

  val categories = listOf("All", "Fashion", "Home & Kitchen", "Beauty", "Electronics", "Mobiles", "Accessories")

  val filtered = products.filter { product ->
    val matchesSearch = product.title.contains(searchQuery, ignoreCase = true) ||
        product.provider.contains(searchQuery, ignoreCase = true) ||
        product.description.contains(searchQuery, ignoreCase = true)
    val matchesCategory = selectedCategory == "All" ||
        product.category.equals(selectedCategory, ignoreCase = true) ||
        (selectedCategory == "Beauty" && product.category.contains("Beauty")) ||
        (selectedCategory == "Mobiles" && product.category.contains("Mobiles"))
    matchesSearch && matchesCategory
  }

  val sortedProducts = when (sortBy) {
    "Price: Low to High" -> filtered.sortedBy { it.price }
    "Price: High to Low" -> filtered.sortedByDescending { it.price }
    else -> filtered.sortedByDescending { it.rating }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Product Catalog", fontWeight = FontWeight.Bold) },
        actions = {
          Box {
            IconButton(onClick = { showSortMenu = true }) {
              Icon(Icons.Default.Sort, contentDescription = "Sort")
            }
            DropdownMenu(
              expanded = showSortMenu,
              onDismissRequest = { showSortMenu = false }
            ) {
              DropdownMenuItem(
                text = { Text("Sort by Popularity") },
                onClick = { sortBy = "Popularity"; showSortMenu = false }
              )
              DropdownMenuItem(
                text = { Text("Price: Low to High") },
                onClick = { sortBy = "Price: Low to High"; showSortMenu = false }
              )
              DropdownMenuItem(
                text = { Text("Price: High to Low") },
                onClick = { sortBy = "Price: High to Low"; showSortMenu = false }
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background)
    ) {
      // Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search products, mobiles, fashion...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Default.Clear, contentDescription = null)
            }
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(14.dp),
        singleLine = true
      )

      // Category Chips
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(categories) { category ->
          FilterChip(
            selected = selectedCategory == category,
            onClick = { selectedCategory = category },
            label = { Text(category) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = GrowmintGreen,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Products List
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        if (sortedProducts.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.SentimentDissatisfied, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                Text("No products found matching your filter.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
              }
            }
          }
        } else {
          items(sortedProducts) { product ->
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
}
