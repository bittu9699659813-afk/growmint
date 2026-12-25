package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.ui.theme.GrowmintGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductAddScreen(onProductAdded: () -> Unit) {
  var title by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Fashion") }
  var price by remember { mutableStateOf("") }
  var originalPrice by remember { mutableStateOf("") }
  var commission by remember { mutableStateOf("") }
  var affiliateUrl by remember { mutableStateOf("") }
  var trackingParams by remember { mutableStateOf("?tag=growmint-21") }
  var description by remember { mutableStateOf("") }
  var provider by remember { mutableStateOf("") }
  var successMsg by remember { mutableStateOf<String?>(null) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Admin Product Management", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onBackground
        )
      )
    },
    snackbarHost = {
      if (successMsg != null) {
        Snackbar(action = { TextButton(onClick = { successMsg = null }) { Text("OK") } }) {
          Text(successMsg!!)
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
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text("Add New Affiliate Product", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
          Text("Configure product details, external affiliate URL, and tracking parameters.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))

          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Product Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category (Fashion, Home & Kitchen, Beauty, Electronics, Mobiles, Accessories)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            OutlinedTextField(
              value = price,
              onValueChange = { price = it },
              label = { Text("Selling Price (₹)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
              value = originalPrice,
              onValueChange = { originalPrice = it },
              label = { Text("Actual Price (₹)") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp)
            )
          }

          OutlinedTextField(
            value = commission,
            onValueChange = { commission = it },
            label = { Text("Commission Rate (e.g. ₹150 per sale)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = affiliateUrl,
            onValueChange = { affiliateUrl = it },
            label = { Text("External Affiliate URL (https://...)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = trackingParams,
            onValueChange = { trackingParams = it },
            label = { Text("Affiliate Tracking Parameters (?tag=...)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = provider,
            onValueChange = { provider = it },
            label = { Text("Partner Provider (e.g. Amazon, Myntra)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Product Description") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            minLines = 3
          )

          if (errorMsg != null) {
            Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
          }

          val scope = rememberCoroutineScope()
          Button(
            onClick = {
              if (title.isBlank() || price.isBlank()) {
                errorMsg = "Please fill in title and price."
                return@Button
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
                  affiliateUrl = affiliateUrl.ifBlank { "https://www.amazon.in" },
                  trackingParams = trackingParams.ifBlank { "?tag=growmint-21" },
                  description = description,
                  provider = provider
                )
                if (res.isSuccess) {
                  successMsg = "Product published successfully to Firestore!"
                  errorMsg = null
                  title = ""
                  price = ""
                  originalPrice = ""
                  commission = ""
                  affiliateUrl = ""
                  trackingParams = "?tag=growmint-21"
                  description = ""
                  provider = ""
                  onProductAdded()
                } else {
                  val err = res.exceptionOrNull()?.localizedMessage ?: "Unknown error"
                  errorMsg = "Failed to publish: $err"
                  successMsg = null
                }
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen)
          ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publish Product to Catalog", fontWeight = FontWeight.Bold, fontSize = 16.sp)
          }
        }
      }
    }
  }
}
