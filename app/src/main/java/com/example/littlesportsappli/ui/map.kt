package com.example.littlesportsappli.ui

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.data.position
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.RoundCap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(viewModel: MapViewModel = viewModel()) {
    val permissionGranted = rememberLocationPermissionState()
    val location by viewModel.currentLocation.collectAsState()
    val routePoints by viewModel.walkingRoute.collectAsState()
    val distance by viewModel.distance.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val navigation by viewModel.navigation.collectAsState()
    val selectedType by viewModel.type.collectAsState()
    val cameraPositionState = rememberCameraPositionState()

    // 権限が得られたら位置取得
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) viewModel.fetchLocation()
    }

    LaunchedEffect(location) {
        location?.let {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(it, 15f)
        }
    }

    // ルート全体が収まるようにズーム調整
    LaunchedEffect(routePoints) {
        routePoints?.let { points ->
            if (points.isNotEmpty()) {
                val boundsBuilder = com.google.android.gms.maps.model.LatLngBounds.builder()
                points.forEach { boundsBuilder.include(it) }
                val bounds = boundsBuilder.build()

                // 100pxのパディングを持たせてルート全体を映す
                cameraPositionState.animate(
                    com.google.android.gms.maps.CameraUpdateFactory.newLatLngBounds(bounds, 100)
                )
            }
        }
    }

    val options = listOf("walk", "jog", "run")
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 8.dp)) {
            listOf("距離", "時間", "経由地").forEach { label ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Button(onClick = { /* 各処理 */ }) { Text(label) }
                }
            }
        }

        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 8.dp)
        ){
            Text(text = "距離: $distance m")
            Text(text = "時間: $duration")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 2f) // 3:2の比率
                .clip(RoundedCornerShape(16.dp)) // 角を丸くする
                .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
        ) {
            if (permissionGranted && location != null) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true),
                    uiSettings = MapUiSettings(zoomControlsEnabled = false) // シンプルにするため
                ) {
                    // ルートが見つかった場合に線を描く
                    routePoints?.let { points ->
                        Polyline(
                            points = points,
                            color = Color(0xFF4285F4), // Google Blue
                            width = 12f,
                            jointType = JointType.ROUND,
                            startCap = RoundCap(),
                            endCap = RoundCap()
                        )
                        if (points.isNotEmpty()) {
                            Marker(
                                state = MarkerState(position = points.first()),
                                title = "スタート地点",
                                icon = com.google.android.gms.maps.model.BitmapDescriptorFactory
                                    .defaultMarker(com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN)
                            )

                            // 周回ルートでない場合はゴールも表示
                            if (points.first() != points.last()) {
                                Marker(
                                    state = MarkerState(position = points.last()),
                                    title = "ゴール地点"
                                )
                            }
                        }
                    }
                }
            } else {
                Text("読み込み中...", modifier = Modifier.align(Alignment.Center))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ルート作成ボタン
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = { viewModel.createRoute(1000.0) }) { Text("1kmルート") }
            Button(onClick = { viewModel.createRoute(2000.0) }) { Text("2kmルート") }
        }

        // セレクトボックス全体のコンテナ
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            // 現在の選択値を表示するテキストフィールド
            TextField(
                modifier = Modifier.menuAnchor(), // メニューの位置固定に必要
                readOnly = true,                  // キーボード入力を無効化
                value = viewModel.type.collectAsState().value,
                onValueChange = {},
                label = { Text("運動種別") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 運動種別の選択
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    readOnly = true,
                    value = selectedType, // ViewModelから値を取得
                    onValueChange = {},
                    label = { Text("運動種別") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                // ViewModelの種別を更新する関数を呼び出す（もし未実装ならViewModelに追加してください）
                                // viewModel.updateType(selectionOption)
                                expanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }
        }

        val navigationSteps by viewModel.navigation.collectAsState() // List<NavStep> と想定
        LazyColumn {
            items(navigationSteps) { step ->
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // 距離を強調して表示
                        Text(
                            text = "${step.distance}m",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF1A73E8),
                            modifier = Modifier.width(60.dp)
                        )
                        // 指示内容を表示
                        Text(
                            text = step.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(top = 8.dp),
                        color = Color.LightGray
                    )
                }
            }
        }
    }
}
