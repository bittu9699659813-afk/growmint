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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.model.EarningRecord
import com.example.ui.theme.GrowmintGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarningsScreen() {
  val earnings by GrowmintRepository.earnings.collectAsState()

  val totalConfirmed = earnings.filter { it.status == "Confirmed" }.sumOf { it.amount }
  val totalPending = earnings.filter { it.status == "Pending" }.sumOf { it.amount }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("My Affiliate Earnings", fontWeight = FontWeight.Bold) },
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
      // Summary Card
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Confirmed Earnings", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
              Spacer(modifier = Modifier.height(4.dp))
              Text("₹$totalConfirmed", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
            }
            Divider(
              modifier = Modifier
                .width(1.dp)
                .height(40.dp)
                .align(Alignment.CenterVertically),
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
            )
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
              Text("Pending Verification", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
              Spacer(modifier = Modifier.height(4.dp))
              Text("₹$totalPending", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
            }
          }
        }
      }

      item {
        Text(
          text = "Commission History",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
      }

      items(earnings) { record ->
        EarningRecordItem(record = record)
      }
    }
  }
}

@Composable
fun EarningRecordItem(record: EarningRecord) {
  val statusColor = when (record.status) {
    "Confirmed" -> Color(0xFF16A34A)
    "Pending" -> Color(0xFFD97706)
    else -> Color(0xFFDC2626)
  }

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
          text = record.title,
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "${record.id} • ${record.date}",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "+₹${record.amount}",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = GrowmintGreen
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = statusColor.copy(alpha = 0.12f)
        ) {
          Text(
            text = record.status,
            color = statusColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
          )
        }
      }
    }
  }
}
