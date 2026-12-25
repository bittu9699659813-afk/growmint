package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.model.Transaction
import com.example.ui.theme.GrowmintGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen() {
  val user by GrowmintRepository.currentUser.collectAsState()
  val transactions by GrowmintRepository.transactions.collectAsState()

  var withdrawAmount by remember { mutableStateOf("") }
  var upiId by remember { mutableStateOf("") }
  var message by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("My Wallet & Payouts", fontWeight = FontWeight.Bold) },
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
      // Balance Card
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
            Text("Verified Commission Balance", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text("₹${String.format("%.2f", user?.walletBalance ?: 0.0)}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Text("₹0.00 • Balance updates upon verified affiliate purchase confirmation. Minimum withdrawal: ₹200.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
          }
        }
      }

      // Withdrawal Request Form Card
      item {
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
            Text(
              text = "Request Payout",
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
              value = withdrawAmount,
              onValueChange = { withdrawAmount = it },
              label = { Text("Amount (₹)") },
              leadingIcon = { Icon(Icons.Default.CurrencyRupee, contentDescription = null) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
              value = upiId,
              onValueChange = { upiId = it },
              label = { Text("UPI ID (e.g. name@okaxis)") },
              leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp)
            )

            if (message != null) {
              Text(
                text = message!!,
                color = if (isError) MaterialTheme.colorScheme.error else GrowmintGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
              )
            }

            Button(
              onClick = {
                val amt = withdrawAmount.toDoubleOrNull()
                if (amt == null || amt <= 0) {
                  message = "Please enter a valid amount."
                  isError = true
                  return@Button
                }
                if (upiId.isBlank()) {
                  message = "Please enter your UPI ID."
                  isError = true
                  return@Button
                }
                val success = GrowmintRepository.requestWithdrawal(amt, upiId)
                if (success) {
                  message = "Withdrawal request of ₹$amt submitted successfully!"
                  isError = false
                  withdrawAmount = ""
                  upiId = ""
                } else {
                  message = "Insufficient verified balance for withdrawal."
                  isError = true
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen)
            ) {
              Text("Withdraw to UPI", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
          }
        }
      }

      item {
        Text(
          text = "Transaction History",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
      }

      if (transactions.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("No transactions yet. Verified earnings will appear here.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), fontSize = 13.sp)
          }
        }
      } else {
        items(transactions) { tx ->
          TransactionItem(tx = tx)
        }
      }
    }
  }
}

@Composable
fun TransactionItem(tx: Transaction) {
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
        Text(
          text = tx.type,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "${tx.id} • ${tx.date} • ${tx.reference}",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "₹${tx.amount}",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = GrowmintGreen.copy(alpha = 0.12f)
        ) {
          Text(
            text = tx.status,
            color = GrowmintGreen,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
          )
        }
      }
    }
  }
}
