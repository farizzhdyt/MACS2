package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.repository.CommissioningRepository
import com.example.data.repository.ThemePreferencesRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.SisFleetTheme
import com.example.ui.viewmodel.CommissioningViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val themeRepo = ThemePreferencesRepository(applicationContext)
    setContent {
      val isDarkTheme by themeRepo.isDarkTheme.collectAsStateWithLifecycle(initialValue = false)
      val scope = rememberCoroutineScope()
      SisFleetTheme(darkTheme = isDarkTheme) {
        AppNavigation(
          isDarkTheme = isDarkTheme,
          onToggleTheme = { scope.launch { themeRepo.setDarkTheme(!isDarkTheme) } },
        )
      }
    }
  }
}

@Composable
fun AppNavigation(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  auth: FirebaseAuth = Firebase.auth,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    val uid = user.uid
    val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: user.email ?: "Petugas SIS"
    val photoUrl = user.photoUrl?.toString()
    key(uid) {
      val viewModel: CommissioningViewModel =
        viewModel(
          key = uid,
          factory =
            viewModelFactory {
              initializer {
                val app =
                  checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                  }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CommissioningViewModel(
                  repository = CommissioningRepository(db, auth),
                  currentUserId = uid,
                )
              }
            },
        )
      DashboardScreen(
        viewModel = viewModel,
        userName = displayName,
        userPhotoUrl = photoUrl,
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        onSignOut = {
          signOutUser(credentialManager = credentialManager, scope = scope)
        },
      )
    }
  }
}
