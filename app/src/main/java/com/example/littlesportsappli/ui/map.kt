package com.example.littlesportsappli.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition

@Composable
fun MapScreen(viewModel: MapViewModel = viewModel()) {
    val permissionGranted = rememberLocationPermissionState()
    val location by viewModel.currentLocation.collectAsState()

    // 権限が得られたら位置取得
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) viewModel.fetchLocation()
    }

    // 練習用：お天気API
    /*LaunchedEffect(location) {
        location?.let {
            viewModel.loadWeather(it.latitude, it.longitude)
        }
    }*/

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
                val routePoints by viewModel.routePoints.collectAsState()
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true)
                ) {
                    // ルートが存在すれば線を描画する
                    if (routePoints.isNotEmpty()) {
                        Polyline(
                            points = routePoints,
                            color = androidx.compose.ui.graphics.Color.Blue,
                            width = 10f,
                            jointType = com.google.android.gms.maps.model.JointType.ROUND
                        )

                        // 経由地にマーカーを置くことも可能
                        routePoints.forEachIndexed { index, latLng ->
                            if (index != 0 && index != routePoints.lastIndex) {
                                Marker(
                                    state = MarkerState(position = latLng),
                                    title = "経由地 $index",
                                    alpha = 0.6f
                                )
                            }
                        }
                    }
                }
            } else {
                Text("読み込み中または権限なし...")
            }
        }
        Button(
            onClick = {
                viewModel.createWalkingRoute(2.0)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ルートを探す")
        }

        // 練習用：お天気API
        /*Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            val weather by viewModel.weatherData
            if (weather != null) {
                Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "場所: ${weather!!.cityName}")
                        Text(text = "温度: ${weather!!.main.temp}℃")
                        Text(text = "天気: ${weather!!.weather.firstOrNull()?.description ?: "不明"}")
                    }
                }
            } else if (location != null) {
                Text("天気を読み込み中...")
            }
        }*/
    }
}
