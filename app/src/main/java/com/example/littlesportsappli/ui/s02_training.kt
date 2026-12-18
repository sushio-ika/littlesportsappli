package com.example.littlesportsappli.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.littlesportsappli.R
import com.example.littlesportsappli.viewmodel.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(viewModel: MapViewModel, navController: NavController) {
    val context = LocalContext.current

    // 通知権限のリクエスト
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                // 許可されたらサービスを開始（すでに開始している場合はそのままでOK）
                viewModel.startTrainingService()
            }
        }
    )

    val permissionGranted = rememberLocationPermissionState()   // 位置情報権限
    val location by viewModel.currentLocation.collectAsState()  // 現在地
    val routePoints by viewModel.walkingRoute.collectAsState()  // ルートのポイント
    val cameraPositionState = rememberCameraPositionState()
    val navigation by viewModel.navigation.collectAsState()
    val direction by viewModel.direction.collectAsState()
    val instruction by viewModel.currentInstruction.collectAsState()
    val distance by viewModel.distance.collectAsState()
    val duration by viewModel.duration.collectAsState()

    val trainingDistance by viewModel.trainingDistance.collectAsState()
    val trainingDuration by viewModel.trainingDuration.collectAsState()
    val isArrived by viewModel.isArrived.collectAsState()

    var showDialog by remember { mutableStateOf(false) }

    // ルート全体が収まるようにズーム調整
    LaunchedEffect(location) {
        location?.let {
            cameraPositionState.animate(
                update = CameraUpdateFactory.newCameraPosition(
                    CameraPosition.builder()
                        .target(it)
                        .zoom(17f)      // ズームレベル
                        .bearing(direction) // 進行方向に合わせる
                        .tilt(45f)      // 少し斜めにする（ナビ感が出る）
                        .build()
                ),
                durationMs = 1000
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.startLocationUpdates()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // 到着フラグが立ったら結果画面へ
    LaunchedEffect(isArrived) {
        if (isArrived) {
            viewModel.stopTrainingService()
            navController.navigate("result") {
                // スタックをクリア（戻るボタンで戻れなくする）
                popUpTo("training") { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 距離・時間表示
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            val meter = distance.toInt()
            val min = duration / 60
            val sec = duration % 60
            Text(text = "合計距離: $meter m", modifier = Modifier.weight(1f))
            Text(text = "予想時間: $min 分 $sec 秒", modifier = Modifier.weight(1f))
        }

        Text(text = "歩いた距離: ${trainingDistance.toInt()} m", modifier = Modifier.padding(bottom = 8.dp))
        Text(text = "経過時間: ${trainingDuration} 秒", modifier = Modifier.padding(bottom = 8.dp))

        // 次の案内を表示
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "次のアクション:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = instruction ?: "案内を開始してください",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp)) // 角を丸くする
                .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
        ) {
            if (permissionGranted && location != null) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true),
                    uiSettings = MapUiSettings(zoomControlsEnabled = false)
                ) {
                    // ルートが見つかった場合に線を描く
                    routePoints?.let { points ->
                        Polyline(
                            points = points,
                            color = Color(0xFF4285F4), // Google Blue
                            width = 16f,
                            jointType = JointType.ROUND,
                            startCap = RoundCap(),
                            endCap = RoundCap()
                        )

                        val cycle = navigation.size / 5 // 1ルートで5回分ボーナス
                        navigation.forEachIndexed { index, step ->
                            // 次の曲がり角を小さな円（ドット）で表示する
                            Circle(
                                center = step.location,
                                radius = 2.0, // 半径5メートル
                                fillColor = Color(0xFFFFFFFF),
                                strokeColor = Color(0xFF1A73E8),
                                strokeWidth = 2f
                            )

                            // ルート中5回ほどボーナスゾーン設置
                            if (index % cycle == 0 && index != 0) {
                                Marker(
                                    state = MarkerState(position = step.location),
                                    title = "10ポイント",
                                    icon = bitmapDescriptorFromVector(
                                        context,
                                        R.drawable.star
                                    ) // XMLアイコンを指定
                                )
                            }
                        }

                        // スタートとゴールにピンを表示
                        if (points.isNotEmpty()) {
                            Marker(
                                state = MarkerState(position = points.first()),
                                title = "スタート地点",
                                icon = BitmapDescriptorFactory
                                    .defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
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

        // すべての案内を表示
        Text(text = "この先のルート", style = MaterialTheme.typography.titleMedium)
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp) // リストの高さを固定
                .weight(1f)
                .padding(top = 8.dp)
        ) {
            items(navigation) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(text = step.instructions, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                }
            }
        }

        // 運動終了ボタン
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = {
                showDialog = true
            }) {
                Text("運動終了")
            }
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false }, // 枠外をタップしたとき
                    title = { Text(text = "確認") },
                    text = { Text(text = "本当に運動を終了しますか？") },
                    confirmButton = {
                        TextButton(onClick = {
                            // OK時の処理
                            showDialog = false
                            viewModel.changeArrived(true)
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("キャンセル")
                        }
                    }
                )
            }
        }
    }
}

fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor? {
    val drawable = ContextCompat.getDrawable(context, vectorResId) ?: return null
    drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
    val bitmap = Bitmap.createBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    drawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}