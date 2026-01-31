package com.app.giftwish

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.app.giftwish.data.model.GoogleAuthUiClient
import com.app.giftwish.presentation.home.HomeScreen
import com.app.giftwish.presentation.home.HomeViewModel
import com.app.giftwish.presentation.sign_in.SignInScreen
import com.app.giftwish.presentation.sign_in.SignInViewModel
import com.app.giftwish.ui.theme.GiftWishTheme // Ganti sesuai tema Anda
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // PENTING: Gunakan 'this' (Activity Context)
    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(context = this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GiftWishTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val startDestination = if (googleAuthUiClient.getSignedInUser() != null) "home" else "sign_in"

                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("sign_in") {
                            val viewModel = viewModel<SignInViewModel>()
                            val state by viewModel.state.collectAsStateWithLifecycle()

                            LaunchedEffect(key1 = state.isSignInSuccessfull) {
                                if (state.isSignInSuccessfull) {
                                    Toast.makeText(applicationContext, "Login Sukses", Toast.LENGTH_LONG).show()
                                    navController.navigate("home") { popUpTo("sign_in") { inclusive = true } }
                                    viewModel.resetState()
                                }
                            }

                            SignInScreen(state = state, onSignInClick = {
                                lifecycleScope.launch {
                                    val result = googleAuthUiClient.signIn()
                                    viewModel.onSignInResult(result)
                                }
                            })
                        }
                        composable("home") {
                            val homeViewModel = viewModel<HomeViewModel>()
                            HomeScreen(
                                userData = googleAuthUiClient.getSignedInUser(),
                                onSignOut = {
                                    lifecycleScope.launch {
                                        googleAuthUiClient.signOut()
                                        navController.navigate("sign_in") { popUpTo("home") { inclusive = true } }
                                    }
                                },
                                viewModel = homeViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}