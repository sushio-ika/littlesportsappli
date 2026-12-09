package com.example.littlesportsappli.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.littlesportsappli.viewmodel.MapViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ResultScreen(viewModel: MapViewModel = viewModel(), navController: NavController) {
    Text("結果画面")
}