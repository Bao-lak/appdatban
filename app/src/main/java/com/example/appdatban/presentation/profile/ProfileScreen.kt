package com.example.appdatban.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appdatban.data.local.UserSession
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appdatban.presentation.history.BookingHistoryViewModel

@Composable
fun ProfileScreen(
    session: UserSession? = null,
    onLogout: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    viewModel: BookingHistoryViewModel = hiltViewModel()
) {
    val historyState = viewModel.uiState.collectAsStateWithLifecycle().value
    val bookings = historyState.bookings
    val totalBookings = bookings.size
    val memberTier = when {
        totalBookings >= 10 -> "Gold"
        totalBookings >= 5 -> "Silver"
        else -> "Member"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6FBF6))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Cá nhân",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B5E20)
        )

        Spacer(Modifier.height(14.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
                Card(
                    shape = RoundedCornerShape(999.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5EC))
                ) {
                    BoxAvatar(session = session)
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    session?.fullName ?: "Người dùng",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202020)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    session?.email ?: "Chưa có email",
                    color = Color(0xFF666666)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Tổng lượt đặt",
                value = totalBookings.toString(),
                accent = Color(0xFFFFDCC8)
            )
            Spacer(Modifier.size(12.dp))
            StatCard(
                modifier = Modifier.weight(1f),
                title = "Hạng thành viên",
                value = memberTier,
                accent = Color(0xFFE9E9E9)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                "Lịch sử đặt bàn",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onOpenHistory) {
                Text("Xem tất cả", color = Color(0xFFB85B2A))
            }
        }

        when {
            historyState.isLoading -> Text("Đang tải lịch sử...", color = Color(0xFF666666))
            historyState.error != null -> Text(historyState.error ?: "Không tải được lịch sử", color = Color(0xFFD84315))
            bookings.isEmpty() -> Text(
                "Bạn chưa có booking nào.",
                color = Color(0xFF666666)
            )
            else -> {
                bookings.take(3).forEach { item ->
                    Spacer(Modifier.height(10.dp))
                    BookingItemCard(item = item)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF0F0F0),
                contentColor = Color(0xFF4A4A4A)
            )
        ) {
            Icon(Icons.Filled.PowerSettingsNew, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Đăng xuất")
        }

        Spacer(Modifier.height(12.dp))

        Text(
            "Phiên bản 2.4.0 • Đà Nẵng Dining",
            color = Color(0xFFAAAAAA),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun BoxAvatar(session: UserSession?) {
    Box(
        modifier = Modifier.size(92.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = Color(0xFFFF6A00),
            modifier = Modifier.size(56.dp)
        )
        if (session?.isAdmin == true) {
            Text(
                "A",
                color = Color(0xFFFF6A00),
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(Color.White, RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    accent: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = accent)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = Color(0xFF6A4A3A), fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BookingItemCard(item: com.example.appdatban.data.model.UserBooking) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5EC))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Color(0xFFFF6A00))
                }
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.restaurantName, fontWeight = FontWeight.Bold, color = Color(0xFF202020))
                Spacer(Modifier.height(3.dp))
                Text("${item.bookingDate} • ${item.bookingTime}", color = Color(0xFF666666))
                Spacer(Modifier.height(4.dp))
                Text(
                    when (item.status) {
                        "confirmed" -> "Hoàn thành"
                        "cancelled" -> "Đã huỷ"
                        else -> "Chờ xác nhận"
                    },
                    color = when (item.status) {
                        "confirmed" -> Color(0xFF2E7D32)
                        "cancelled" -> Color(0xFFD32F2F)
                        else -> Color(0xFFFF6A00)
                    }
                )
            }
            Text("${item.partySize} khách", color = Color(0xFF666666), fontWeight = FontWeight.Medium)
        }
    }
}

