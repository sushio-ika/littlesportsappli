package com.example.littlesportsappli

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.littlesportsappli.ui.LoginScreen
import com.example.littlesportsappli.ui.HomeScreen
import com.example.littlesportsappli.ui.MapScreen
import com.example.littlesportsappli.ui.ResultScreen
import com.example.littlesportsappli.ui.TrainingScreen
import com.example.littlesportsappli.ui.theme.LittlesportsappliTheme
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.example.littlesportsappli.ui.BottomNavigationBar
import com.example.littlesportsappli.ui.TopBar
import com.example.littlesportsappli.viewmodel.LoginViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

data class UserInfo(
    val email: String?,
    val name: String?,
    val profilePicture: String?
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LittlesportsappliTheme {
                val context = LocalContext.current
                val navController = rememberNavController()
                val mapViewModel: MapViewModel = viewModel()
                val loginViewModel: LoginViewModel = viewModel()

                // ログイン処理の呼び出し
                suspend fun handleSignIn() {
                    loginViewModel.setLoading(true)
                    val userInfo = performGoogleSignIn(context)
                    loginViewModel.updateUserInfo(userInfo)
                }

                LaunchedEffect(Unit) { handleSignIn() }

                val currentUser = loginViewModel.currentUser
                if (currentUser != null) {
                    MainAppContent(navController, mapViewModel, currentUser)
                } else {
                    LoginScreen(
                        isChecking = loginViewModel.isChecking,
                        onLoginClick = { handleSignIn() }
                    )
                }
            }
        }
    }

    suspend fun performGoogleSignIn(context: Context): UserInfo? {
        val credentialManager = CredentialManager.create(context)

        // Googleログインのリクエスト設定
        val serverClientId = "443030871669-v9udsms2u86450j8nj918q6tqove41aq.apps.googleusercontent.com"
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false) // 全アカウント表示
            .setServerClientId(serverClientId)  // サーバークライアントIDを指定
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val result = credentialManager.getCredential(request = request, context = context)
            val credential = result.credential

            // Google IDトークンからユーザー情報を抽出
            val tokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            UserInfo(
                email = tokenCredential.id,
                name = tokenCredential.displayName,
                profilePicture = tokenCredential.profilePictureUri?.toString()
            )
        } catch (e: GetCredentialException) {
            // 失敗の場合はnullを返す
            null
        }
    }
}

@Composable
fun MainAppContent(
    navController: NavHostController,
    mapViewModel: MapViewModel,
    user: UserInfo
) {
    // 現在の画面ルートを取得
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // バナーを表示する画面
    val showTopBarRoutes = listOf("home", "course", "reward", "settings", "friend")

    Scaffold(
        // 指定画面のみ上下バナーを表示
        topBar = {
            if (currentRoute in showTopBarRoutes) {
                TopBar(user = user)
            }
        },
        bottomBar = {
            if (currentRoute in showTopBarRoutes) {
                BottomNavigationBar(navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { HomeScreen() }
            composable("course") { MapScreen(mapViewModel, navController) }
            composable("reward") { /* RewardScreen() */ }
            composable("settings") { /* SettingsScreen() */ }
            composable("friend") { /* FriendScreen() */ }

            // 運動中や結果画面は Scaffold の外側または padding 無視で全画面表示される
            composable("training") { TrainingScreen(mapViewModel, navController) }
            composable("result") { ResultScreen(mapViewModel, navController) }
        }
    }
}