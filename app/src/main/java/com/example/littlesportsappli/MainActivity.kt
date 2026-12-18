package com.example.littlesportsappli

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.littlesportsappli.ui.HomeScreen
import com.example.littlesportsappli.ui.MapScreen
import com.example.littlesportsappli.ui.ResultScreen
import com.example.littlesportsappli.ui.TrainingScreen
import com.example.littlesportsappli.ui.theme.LittlesportsappliTheme
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.example.littlesportsappli.ui.BottomNavigationBar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val mapViewModel: MapViewModel = viewModel()

            Scaffold(
                bottomBar = { BottomNavigationBar(navController) }
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.padding(padding)
                ) {
                    composable("home") { HomeScreen() }
                    composable("reward") { /*RewardScreen()*/ }
                    composable("course") { MapScreen(mapViewModel, navController) }
                    composable("settings") { /*SettingsScreen()*/ }
                    composable("friend") { /*FriendScreen()*/ }

                    // その他遷移が必要な画面
                    composable("training") { TrainingScreen(mapViewModel, navController) }
                    composable("result") { ResultScreen(mapViewModel, navController) }
                }
            }
        }
    }
}