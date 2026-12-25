package com.example.ui.screens

import android.app.Activity
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GrowmintRepository
import com.example.ui.theme.GrowmintGreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
  var isLoginTab by remember { mutableStateOf(true) }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var name by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }

  var errorMessage by remember { mutableStateOf<String?>(null) }
  var successMessage by remember { mutableStateOf<String?>(null) }
  var isLoading by remember { mutableStateOf(false) }
  var showForgotDialog by remember { mutableStateOf(false) }
  var forgotEmail by remember { mutableStateOf("") }

  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      // Logo Header
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = GrowmintGreen,
        modifier = Modifier.size(72.dp),
        shadowElevation = 4.dp
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.TrendingUp,
            contentDescription = "Logo",
            tint = Color.White,
            modifier = Modifier.size(40.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "GROWMINT EARN",
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        text = "Share Karo, Earn Karo",
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium
      )
      Spacer(modifier = Modifier.height(24.dp))

      // Tabs
      TabRow(
        selectedTabIndex = if (isLoginTab) 0 else 1,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = GrowmintGreen,
        modifier = Modifier.clip(RoundedCornerShape(12.dp))
      ) {
        Tab(
          selected = isLoginTab,
          onClick = { isLoginTab = true; errorMessage = null; successMessage = null },
          text = { Text("Login", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = !isLoginTab,
          onClick = { isLoginTab = false; errorMessage = null; successMessage = null },
          text = { Text("Sign Up", fontWeight = FontWeight.Bold) }
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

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
          if (!isLoginTab) {
            OutlinedTextField(
              value = name,
              onValueChange = { name = it },
              label = { Text("Full Name") },
              leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
              value = phone,
              onValueChange = { phone = it },
              label = { Text("Mobile Number") },
              leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp)
            )
          }

          OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          if (isLoginTab) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
              TextButton(onClick = { showForgotDialog = true }) {
                Text("Forgot Password?", color = GrowmintGreen, fontSize = 12.sp)
              }
            }
          }

          if (errorMessage != null) {
            Text(
              text = errorMessage!!,
              color = MaterialTheme.colorScheme.error,
              fontSize = 12.sp,
              modifier = Modifier.padding(start = 4.dp)
            )
          }

          if (successMessage != null) {
            Text(
              text = successMessage!!,
              color = GrowmintGreen,
              fontSize = 12.sp,
              modifier = Modifier.padding(start = 4.dp)
            )
          }

          Button(
            onClick = {
              if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() || password.isBlank()) {
                errorMessage = "Please enter a valid email address and password."
                return@Button
              }
              if (!isLoginTab && (name.isBlank() || phone.isBlank())) {
                errorMessage = "Please enter your name and mobile number."
                return@Button
              }
              isLoading = true
              errorMessage = null
              scope.launch {
                try {
                  if (isLoginTab) {
                    val res = GrowmintRepository.loginWithEmail(email.trim(), password)
                    if (res.isSuccess) {
                      onLoginSuccess()
                    } else {
                      val err = res.exceptionOrNull()?.localizedMessage ?: ""
                      errorMessage = if (err.contains("badly formatted") || err.contains("invalid-email")) {
                        "Please enter a valid email address."
                      } else if (err.contains("credential") || err.contains("password") || err.contains("user") || err.contains("expired") || err.contains("no user record")) {
                        "Invalid email or password. If you haven't signed up yet, please tap 'Sign Up' above."
                      } else {
                        "Login failed: $err. Please check credentials or sign up."
                      }
                    }
                  } else {
                    val res = GrowmintRepository.signupWithEmail(email.trim(), password, name.trim(), phone.trim())
                    if (res.isSuccess) {
                      onLoginSuccess()
                    } else {
                      val err = res.exceptionOrNull()?.localizedMessage ?: ""
                      errorMessage = if (err.contains("already in use") || err.contains("email-already-in-use")) {
                        "This email is already registered. Please switch to the Login tab above."
                      } else {
                        "Signup failed: $err. Try a stronger password."
                      }
                    }
                  }
                } catch (e: Exception) {
                  errorMessage = e.localizedMessage ?: "An unexpected error occurred."
                } finally {
                  isLoading = false
                }
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen)
          ) {
            if (isLoading) {
              CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
              Text(
                text = if (isLoginTab) "Login" else "Create Account",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }

          // Google Sign-In Button via Credential Manager
          OutlinedButton(
            onClick = {
              val activity = context as? Activity
              if (activity == null) {
                errorMessage = "Activity context required for Google Sign-In."
                return@OutlinedButton
              }
              isLoading = true
              errorMessage = null
              scope.launch {
                try {
                  val credentialManager = CredentialManager.create(context)
                  val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(context.getString(R.string.default_web_client_id))
                    .setAutoSelectEnabled(false)
                    .build()

                  val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                  val result = credentialManager.getCredential(activity, request)
                  val credential = result.credential
                  if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val idToken = googleIdTokenCredential.idToken
                    val res = GrowmintRepository.handleGoogleFirebaseSignIn(idToken)
                    if (res.isSuccess) {
                      onLoginSuccess()
                    } else {
                      errorMessage = res.exceptionOrNull()?.localizedMessage ?: "Google sign-in failed."
                    }
                  } else {
                    errorMessage = "Unexpected credential type received."
                  }
                } catch (e: GetCredentialCancellationException) {
                  Log.w("Auth", "Google sign-in cancelled by user")
                } catch (e: CancellationException) {
                  throw e
                } catch (e: Exception) {
                  errorMessage = e.localizedMessage ?: "Google sign-in failed. Ensure SHA-1/SHA-256 fingerprints are added in Firebase Console."
                } finally {
                  isLoading = false
                }
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Sign in with Google", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
          }
        }
      }
    }
  }

  // Forgot Password Dialog
  if (showForgotDialog) {
    AlertDialog(
      onDismissRequest = { showForgotDialog = false },
      title = { Text("Reset Password", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Enter your account email to receive a password reset link.")
          OutlinedTextField(
            value = forgotEmail,
            onValueChange = { forgotEmail = it },
            label = { Text("Email Address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (forgotEmail.isBlank()) return@Button
            scope.launch {
              val res = GrowmintRepository.sendPasswordReset(forgotEmail.trim())
              if (res.isSuccess) {
                successMessage = "Password reset email sent!"
                showForgotDialog = false
              } else {
                errorMessage = res.exceptionOrNull()?.localizedMessage ?: "Failed to send reset email."
                showForgotDialog = false
              }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = GrowmintGreen)
        ) {
          Text("Send Reset Link")
        }
      },
      dismissButton = {
        TextButton(onClick = { showForgotDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}
