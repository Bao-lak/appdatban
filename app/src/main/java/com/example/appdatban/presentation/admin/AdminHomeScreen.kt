package com.example.appdatban.presentation.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    onAddRestaurant: () -> Unit,
    onManageRestaurants: () -> Unit,
    onManageBookings: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản trị viên") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Đăng xuất")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Bảng điều khiển",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            AdminMenuCard(
                title = "Thêm nhà hàng",
                subtitle = "Tạo mới một nhà hàng",
                onClick = onAddRestaurant
            ) {
                Icon(Icons.Filled.Place, contentDescription = null)
            }
            AdminMenuCard(
                title = "Quản lý nhà hàng",
                subtitle = "Sửa, xoá và đổi trạng thái hoạt động",
                onClick = onManageRestaurants
            ) {
                Icon(Icons.Filled.Place, contentDescription = null)
            }
            AdminMenuCard(
                title = "Duyệt đơn đặt bàn",
                subtitle = "Phê duyệt / từ chối / huỷ",
                onClick = onManageBookings
            ) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
            }
        }
    }
}

@Composable
private fun AdminMenuCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        ListItem(
            headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
            supportingContent = { Text(subtitle) },
            leadingContent = leading,
            modifier = Modifier.padding(PaddingValues(4.dp))
        )
    }
}
