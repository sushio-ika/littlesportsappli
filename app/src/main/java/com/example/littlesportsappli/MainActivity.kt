package com.example.littlesportsappli

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.littlesportsappli.ui.MapScreen
import com.example.littlesportsappli.ui.ResultScreen
import com.example.littlesportsappli.ui.TrainingScreen
import com.example.littlesportsappli.ui.theme.LittlesportsappliTheme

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

    NavHost(navController, startDestination = "map") {
        composable("map") { MapScreen(navController = navController) }
        composable("training") { TrainingScreen(navController = navController) }
        composable("result") { ResultScreen(navController = navController) }
    }
}