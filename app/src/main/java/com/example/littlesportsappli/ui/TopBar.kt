package com.example.littlesportsappli.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.littlesportsappli.UserInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(user: UserInfo) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = "ようこそ、${user.name ?: "ゲスト"}さん",
                style = MaterialTheme.typography.titleMedium
            )
        },
        actions = {
            // 右端にアイコンを表示
            if (user.profilePicture != null) {
                AsyncImage(
                    model = user.profilePicture,
                    contentDescription = "プロフィール画像",
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 16.dp).size(36.dp)
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}