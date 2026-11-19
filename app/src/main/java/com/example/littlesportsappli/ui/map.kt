package com.example.littlesportsappli.ui

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.JointType

@Composable
fun MapScreen(viewModel: MapViewModel = viewModel()) {
    val permissionGranted = rememberLocationPermissionState()
    val location by viewModel.currentLocation.collectAsState()

    // 権限が得られたら位置取得
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) viewModel.fetchLocation()
    }

    // 縦向きに要素を並べる
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        // 横向きに要素を並べる
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 8.dp)
        ) {
            Box(
                modifier = Modifier.weight(1f), // weightをすべて1fにすることで均等に3等分する
                contentAlignment = Alignment.Center // 中央揃え
            ) {
                Button(onClick = { /*ボタンの押下処理*/ }) {
                    Text("距離")
                }
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Button(onClick = {}) {
                    Text("時間")
                }
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Button(onClick = {}) {
                    Text("経由地")
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 2f) // 3:2の比率
                .clip(RoundedCornerShape(16.dp)) // 角を丸くする
        ) {
            if (permissionGranted && location != null) {
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(location!!, 15f)
                }
                val routePoints by viewModel.walkingRoute.collectAsState()

                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true)
                ) {
                    // ルートが見つかった場合に線を描く
                    routePoints?.let { points ->
                        Polyline(
                            points = points,
                            color = Color(0xFF4285F4), // Google Blue
                            width = 12f,
                            jointType = JointType.ROUND
                        )
                    }
                }
                Text("")
            } else {
                Text("読み込み中または権限なし...")
            }
        }
        Button(onClick = { viewModel.createRoute(1000.0) }) {
            Text("1kmルート作成")
        }
    }
}
