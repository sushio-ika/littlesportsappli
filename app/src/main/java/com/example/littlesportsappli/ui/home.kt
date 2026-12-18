package com.example.littlesportsappli.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ===== 全体(下のタブ) =====
@Composable
fun AppRoot() {
    var selected by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selected == 0,
                    onClick = { selected = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("ホーム") }
                )
                NavigationBarItem(
                    selected = selected == 1,
                    onClick = { selected = 1 },
                    icon = { Icon(Icons.Default.Place, contentDescription = null) },
                    label = { Text("コース") }
                )
                NavigationBarItem(
                    selected = selected == 2,
                    onClick = { selected = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text("ごほうび") }
                )
                NavigationBarItem(
                    selected = selected == 3,
                    onClick = { selected = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("設定") }
                )
                NavigationBarItem(
                    selected = selected == 4,
                    onClick = { selected = 4 },
                    icon = { Icon(Icons.Default.DirectionsWalk, contentDescription = null) },
                    label = { Text("フレンド") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selected) {
                0 -> HomeScreen()
                1 -> CourseScreen()
                2 -> RewardScreen()
                3 -> SettingsScreen()
                else -> friendScreen()
            }
        }
    }
}

// ===== 共通の部品(カード1枚) =====
@Composable
fun RowCard(title: String, sub: String, right: String = "") {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title)
                Text(sub, fontSize = 12.sp)
            }
            Text(right, fontSize = 12.sp)
        }
    }
}

// ===== 1. ホーム画面 =====
@Composable
fun HomeScreen() {
    // 仮の数字
    val done = 3.9f
    val goal = 5.0f
    val progress = done / goal
    val percent = (progress * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("今日のノルマ", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(96.dp),
                    strokeWidth = 9.dp
                )
                Text("$percent%")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("$done / ${goal}km", fontSize = 24.sp)
                Text("あと " + "%.1f".format(goal - done) + "km")
                Text("5日連続")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("連続達成", fontSize = 12.sp)
                    Text("5日", fontSize = 24.sp)
                }
            }


            // 記録など
        }
    }
}

// ===== 2. コース画面 =====
@Composable
fun CourseScreen() {
    var selectedChip by remember { mutableStateOf("すべて") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("コース提案", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (name in listOf("ウォーキング", "ランニング", "遠回り")) {
                FilterChip(
                    selected = selectedChip == name,
                    onClick = { selectedChip = name },
                    label = { Text(name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 地図の仮の場所(あとで地図に差し替える)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("地図(現在地とコース)")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 選択コース詳細表示

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("このコースで開始")
        }
    }
}

// ===== 3. ごほうび画面 =====
@Composable
fun BadgeItem(name: String, icon: ImageVector, color: Color, unlocked: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(100.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .alpha(if (unlocked) 1f else 0.25f)   // 未獲得はうす暗く
                .background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(name, fontSize = 12.sp)
    }
}

@Composable
fun RewardScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("ごほうび", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))

        // ポイントと連続日数
        Row {
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("ポイント", fontSize = 12.sp)
                    Text("340", fontSize = 24.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("バッジ", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BadgeItem("階段マスター", Icons.Default.KeyboardArrowUp, Color(0xFFFF8F00), true)
            BadgeItem("3日連続", Icons.Default.Favorite, Color(0xFFE64A19), true)
            BadgeItem("7日連続", Icons.Default.Star, Color(0xFF8E24AA), false)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BadgeItem("遠回り", Icons.Default.Place, Color(0xFF388E3C), false)
            BadgeItem("ノルマ達成", Icons.Default.CheckCircle, Color(0xFF1976D2), true)
            BadgeItem("はじめの一歩", Icons.Default.PlayArrow, Color(0xFF00838F), true)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("交換できるもの", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        RowCard("アプリのテーマ変更", "300pt で交換", "交換")
        RowCard("サボり許可証", "400pt で交換", "あと60")
    }
}

// ===== 4. 設定画面 =====
@Composable
fun SettingsScreen() {
    var goal by remember { mutableFloatStateOf(5f) }
    var notify by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("設定", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Text("1日のノルマ(距離)")
        Text("%.1fkm".format(goal), fontSize = 24.sp)
        Slider(
            value = goal,
            onValueChange = { goal = it },
            valueRange = 1f..20f
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("帰り道に提案を通知する", modifier = Modifier.weight(1f))
            Switch(
                checked = notify,
                onCheckedChange = { notify = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ノルマを保存")
        }
    }
}

// ===== 5. フレンド =====
fun friendScreen() {

}

// ===== プレビュー(実行しなくても画面が見られる) =====
@Preview(showBackground = true)
@Composable
fun AppRootPreview() {
    AppRoot()
}
