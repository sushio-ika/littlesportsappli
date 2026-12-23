package com.example.littlesportsappli.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    isChecking: Boolean,
    onLoginClick: suspend () -> Unit
) {
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isChecking) {
            // ログイン試行中（ダイアログが出ている間）
            CircularProgressIndicator()
        } else {
            // ダイアログを閉じた、または失敗した時に表示される
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Day By Day",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        scope.launch { onLoginClick() }
                    }
                ) {
                    Text("Googleでログインして始める")
                }
            }
        }
    }
}