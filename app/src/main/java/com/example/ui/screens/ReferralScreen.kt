package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrowmintRepository
import com.example.ui.theme.GrowmintGreen
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralScreen() {
  val user by GrowmintRepository.currentUser.collectAsState()
  val context = LocalContext.current
  var snackbarMsg by remember { mutableStateOf<String?>(null) }

  val referralCode = user?.referralCode ?: "GROW8899"
  val referralLink = "https://growmint.in/join?ref=$referralCode"

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Refer & Earn", fontWeight = FontWeight.Bold) },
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
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Referral Illustration Card
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_referral_1797753189832),
              contentDescription = "Referral",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop
            )
          }
        }
      }

      // Title & Subtitle
      item {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "Invite Friends & Earn ₹500",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Get 10% lifetime commission on your friends' earnings when they join using your invite code!",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
          )
        }
      }

      // Referral Code Box
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text("Your Unique Referral Code", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = GrowmintGreen.copy(alpha = 0.1f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = referralCode,
                  fontSize = 22.sp,
                  fontWeight = FontWeight.Bold,
                  color = GrowmintGreen,
                  letterSpacing = 2.sp
                )
                Button(
                  onClick = {
                    val sendIntent = Intent().apply {
                      action = Intent.ACTION_SEND
                      putExtra(Intent.EXTRA_TEXT, "Join Growmint Earn using my referral code $referralCode and start earning! $referralLink")
                      type = "text/plain"
                    }
                    try {
                      context.startActivity(Intent.createChooser(sendIntent, null))
                    } catch (e: Exception) {
                      snackbarMsg = "Referral link copied!"
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Share", fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }

      // Statistics Card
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
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            StatColumn(title = "Total Referred", value = "14")
            StatColumn(title = "Active Earners", value = "9")
            StatColumn(title = "Total Earned", value = "₹2,350")
          }
        }
      }
    }
  }
}

@Composable
fun StatColumn(title: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GrowmintGreen)
    Spacer(modifier = Modifier.height(2.dp))
    Text(text = title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
  }
}
