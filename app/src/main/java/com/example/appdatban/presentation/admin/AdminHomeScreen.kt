package com.example.appdatban.presentation.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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
                title = { Text("Quản trị viên", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminDarkGreen,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Đăng xuất")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminBackgroundGradient)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AdminSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Bảng điều khiển",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = AdminDarkGreen
                        )
                        Text(
                            "Quản lý nhà hàng và đơn đặt bàn trong cùng một giao diện hiện đại, rõ ràng hơn.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                color = AdminMint,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "Tông xanh đồng bộ",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AdminDarkGreen
                                )
                            }
                        }
                    }
                }

                AdminMenuCard(
                    title = "Thêm nhà hàng",
                    subtitle = "Tạo mới một nhà hàng với ảnh, bàn và mô tả",
                    onClick = onAddRestaurant
                ) {
                    MenuIconBox {
                        Icon(Icons.Filled.Place, contentDescription = null, tint = AdminDarkGreen)
                    }
                }
                AdminMenuCard(
                    title = "Quản lý nhà hàng",
                    subtitle = "Sửa, xoá và đổi trạng thái hoạt động",
                    onClick = onManageRestaurants
                ) {
                    MenuIconBox {
                        Icon(Icons.Filled.Place, contentDescription = null, tint = AdminDarkGreen)
                    }
                }
                AdminMenuCard(
                    title = "Duyệt đơn đặt bàn",
                    subtitle = "Phê duyệt / từ chối / huỷ",
                    onClick = onManageBookings
                ) {
                    MenuIconBox {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = AdminDarkGreen)
                    }
                }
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = AdminSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        ListItem(
            headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
            supportingContent = { Text(subtitle) },
            leadingContent = leading,
            modifier = Modifier.padding(PaddingValues(6.dp))
        )
    }
}

@Composable
private fun MenuIconBox(content: @Composable () -> Unit) {
    Surface(
        color = AdminMint,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

