package com.example.appdatban.presentation.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AdminSettingsScreen(
	onLogout: () -> Unit
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(AdminBackgroundGradient)
			.padding(16.dp)
	) {
		Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
			Card(
				modifier = Modifier.fillMaxWidth(),
				colors = CardDefaults.cardColors(containerColor = AdminSurface),
				shape = RoundedCornerShape(22.dp),
				elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
			) {
				Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
					Text(
						"Cài đặt",
						style = MaterialTheme.typography.headlineSmall,
						fontWeight = FontWeight.Bold,
						color = AdminDarkGreen
					)
					SettingRow(Icons.Filled.Person, "Tài khoản quản trị")
					SettingRow(Icons.Filled.Notifications, "Thông báo hệ thống")
				}
			}

			Button(
				onClick = onLogout,
				modifier = Modifier.fillMaxWidth().height(54.dp),
				colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB85B2A)),
				shape = RoundedCornerShape(16.dp)
			) {
				Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
				Spacer(Modifier.height(0.dp))
				Text("Đăng xuất", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold)
			}
		}
	}
}

@Composable
private fun SettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
	Row(verticalAlignment = Alignment.CenterVertically) {
		Icon(icon, contentDescription = null, tint = AdminDarkGreen)
		Spacer(Modifier.padding(start = 8.dp))
		Text(label)
	}
}

