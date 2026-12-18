package com.example.littlesportsappli

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.littlesportsappli.ui.MapScreen
import com.example.littlesportsappli.ui.ResultScreen
import com.example.littlesportsappli.ui.TrainingScreen
import com.example.littlesportsappli.ui.theme.LittlesportsappliTheme
import com.example.littlesportsappli.viewmodel.MapViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LittlesportsappliTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val mapViewModel: MapViewModel = viewModel()

    NavHost(navController, startDestination = "map") {
        composable("map") { MapScreen(viewModel = mapViewModel, navController = navController) }
        composable("training") { TrainingScreen(viewModel = mapViewModel, navController = navController) }
        composable("result") { ResultScreen(viewModel = mapViewModel, navController = navController) }
    }
}