package com.example.littlesportsappli

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.littlesportsappli.ui.MapScreen // 修正したUIをインポート
import com.example.littlesportsappli.ui.theme.LittlesportsappliTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LittlesportsappliTheme {
                // 整理した MapScreen を呼び出す
                MapScreen()
            }
        }
    }
}