package com.example.littlesportsappli.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.littlesportsappli.R
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.RoundCap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(viewModel: MapViewModel, navController: NavController) {
    val permissionGranted = rememberLocationPermissionState()   // 位置情報権限
    val location by viewModel.currentLocation.collectAsState()  // 現在地
    val routePoints by viewModel.walkingRoute.collectAsState()  // ルートのポイント
    val direction by viewModel.direction.collectAsState()
    val distance by viewModel.distance.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val trainingType by viewModel.type.collectAsState()
    val cameraPositionState = rememberCameraPositionState()

    val isLoading by viewModel.isLoading.collectAsState()
    var isDistance by remember { mutableStateOf(true) }
    var targetValue by remember { mutableFloatStateOf(1000f) } // 距離(m) または 時間(分)

    // 権限が得られたら位置取得
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            viewModel.fetchLocation()
        }
    }

    // 現在地を取得語カメラを移動
    LaunchedEffect(location) {
        if (location != null) {
            cameraPositionState.animate(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.fromLatLngZoom(location!!, 17f)
                )
            )
        }
    }

    // ルート全体が収まるようにズーム調整
    LaunchedEffect(routePoints) {
        if (!routePoints.isNullOrEmpty()) {
            val boundsBuilder = LatLngBounds.builder()
            routePoints?.forEach { boundsBuilder.include(it) }
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 100)
            )
        }
    }

    val options = listOf("walk", "jog", "run")
    val typeDetails = mapOf(
        "walk" to Pair("徒歩\n(70m/分)", R.drawable.walk),
        "jog" to Pair("ジョギング\n(120m/分)", R.drawable.jog),
        "run" to Pair("走る\n(150m/分)", R.drawable.run)
    )

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 8.dp)) {
        // 距離・時間指定
        Surface(
            tonalElevation = 2.dp,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                // 運動種類選択ボタン
                SingleChoiceSegmentedButtonRow(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)) {
                    options.forEachIndexed { index, label ->
                        val (displayText, icon) = typeDetails[label] ?: Pair(label, R.drawable.walk)

                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                            onClick = { viewModel.updateType(label) },
                            selected = trainingType == label,
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = androidx.compose.ui.res.painterResource(id = icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = displayText, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        )
                    }
                }

                // 距離・時間の選択
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = isDistance,
                        onClick = { isDistance = true; targetValue = 1000f },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("距離", style = MaterialTheme.typography.labelMedium) }
                    SegmentedButton(
                        selected = !isDistance,
                        onClick = { isDistance = false; targetValue = 20f },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("時間", style = MaterialTheme.typography.labelMedium) }
                }

                // 距離・時間値の表示
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isDistance) "${targetValue.toInt()} m" else "${targetValue.toInt()} 分",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                // スライダー
                Slider(
                    value = targetValue,
                    onValueChange = { targetValue = it },
                    valueRange = if (isDistance) 500f..5000f else 5f..120f,
                    steps = if (isDistance) 8 else 22,
                    modifier = Modifier.height(32.dp)
                )
            }
        }

        // ルート検索ボタン
        Button(
            onClick = {
                if (isDistance) viewModel.createRoute(targetValue.toDouble())
                else viewModel.createRoute(targetValue.toInt())
            },
            enabled = !isLoading,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 4.dp)
        ) {
            Text(if (isLoading) "検索中..." else "ルートを検索")
        }

        // 距離・時間表示
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(text = "合計距離: ${distance.toInt()} m", modifier = Modifier.weight(1f))
            Text(text = "予想時間: ${duration / 60} 分 ${duration % 60} 秒", modifier = Modifier.weight(1f))
        }

        // Googleマップ
        Box(
            modifier = Modifier
                .fillMaxWidth()
                //.aspectRatio(3f / 2f) // 3:2の比率
                .weight(1f)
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
                        Polyline(points = points, color = Color(0xFF4285F4), width = 16f, jointType = JointType.ROUND, startCap = RoundCap(), endCap = RoundCap())
                        // スタートとゴールにピンを表示
                        if (points.isNotEmpty()) {
                            Marker(state = MarkerState(position = points.first()), title = "スタート地点", icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
                            // 周回ルートでない場合はゴールも表示
                            if (points.first() != points.last()) {
                                Marker(state = MarkerState(position = points.last()), title = "ゴール地点")
                            }
                        }
                    }
                }
            } else {
                Text("読み込み中...", modifier = Modifier.align(Alignment.Center))
            }
        }

        // ルート作成ボタン
        Button(
            onClick = {
                viewModel.startTrainingService()
                navController.navigate("training")
            },
            enabled = routePoints != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            Text(if (routePoints != null) "このルートで運動開始" else "ルートを指定してください")
        }
    }
}