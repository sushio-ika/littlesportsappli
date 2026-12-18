package com.example.littlesportsappli.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.littlesportsappli.R
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun ResultScreen(viewModel: MapViewModel, navController: NavController) {
    val location by viewModel.currentLocation.collectAsState()
    val routePoints by viewModel.walkingRoute.collectAsState()
    val distance by viewModel.distance.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val trainingDistance by viewModel.trainingDistance.collectAsState()
    val trainingDuration by viewModel.trainingDuration.collectAsState()
    val points by viewModel.points.collectAsState()
    val walkingRouteHistory by viewModel.walkingRouteHistory.collectAsState()

    val traMeter = trainingDistance.toInt()
    val traMin = trainingDuration / 60
    val traSec = trainingDuration % 60

    val totalMeter = distance.toInt()
    val totalMin = duration / 60
    val totalSec = duration % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "お疲れ様でした！",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 1. ルート表示マップ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    1.dp, MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(16.dp)
                )
        ) {
            val startPos = routePoints?.firstOrNull() ?: LatLng(35.6812, 139.7671)
            val cameraPositionState = rememberCameraPositionState {
                val zoom = 17f // ズームレベル
                position = CameraPosition.fromLatLngZoom(startPos, zoom)
            }

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = false)
            ) {
                routePoints?.let {
                    Polyline(points = it, color = Color.Blue, width = 10f)
                }
                walkingRouteHistory.let {
                    Polyline(points = it, color = Color.Red, width = 10f)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. 結果統計カード
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                ResultItem(label = "歩いた距離", value = "$traMeter m", subValue = "目標: $totalMeter m")
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                ResultItem(label = "歩いた時間", value = "$traMin 分 $traSec 秒", subValue = "目標: $totalMin 分 $totalSec 秒")
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("獲得ポイント", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$points pt",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFD700) // ゴールド系
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // 3. アクションボタン
        OutlinedButton(
            onClick = { /* TODO: お気に入り登録ロジック */ },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.heart_line),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("このルートをお気に入りに保存")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.resetGoalFlag() // 到着フラグなどをリセット
                navController.navigate("map") {
                    popUpTo("map") { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ci__house_01),
                contentDescription = null,
                modifier = Modifier.size(24.dp) // 必要に応じてサイズ調整
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("ホームに戻る")
        }
    }
}

@Composable
fun ResultItem(label: String, value: String, subValue: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Text(text = subValue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}