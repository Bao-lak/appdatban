package com.example.appdatban.presentation.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appdatban.data.model.AdminBooking
import com.example.appdatban.presentation.common.EmptyState
import com.example.appdatban.presentation.common.ErrorState
import com.example.appdatban.presentation.common.LoadingState

private val FILTERS = listOf(
    null to "Tất cả",
    "pending" to "Chờ duyệt",
    "approved" to "Đã duyệt",
    "rejected" to "Từ chối",
    "cancelled" to "Đã huỷ"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBookingsScreen(
    onBack: () -> Unit,
    viewModel: AdminBookingsViewModel = hiltViewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeAction()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đơn đặt bàn") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FILTERS.forEach { (key, label) ->
                    FilterChip(
                        selected = state.statusFilter == key,
                        onClick = { viewModel.load(key) },
                        label = { Text(label) }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> LoadingState(modifier = Modifier.align(Alignment.Center))
                    state.error != null -> ErrorState(
                        message = state.error ?: "",
                        onRetry = { viewModel.load(state.statusFilter) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                    state.bookings.isEmpty() -> EmptyState(
                        message = "Không có đơn đặt bàn",
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.bookings, key = { it.id }) { b ->
                            BookingCard(b, onAction = { viewModel.act(b.id, it) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(b: AdminBooking, onAction: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(b.restaurantName, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                AssistChip(onClick = {}, label = { Text(b.status) })
            }
            Text("${b.bookingDate}  ${b.bookingTime}  •  ${b.partySize} người",
                style = MaterialTheme.typography.bodyMedium)
            Text("Khách: ${b.customerName}  •  ${b.customerPhone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            b.note?.let { Text("Ghi chú: $it", style = MaterialTheme.typography.bodySmall) }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (b.status != "approved") {
                    Button(onClick = { onAction("approve") }) { Text("Duyệt") }
                }
                if (b.status != "rejected") {
                    OutlinedButton(onClick = { onAction("reject") }) { Text("Từ chối") }
                }
                if (b.status != "cancelled") {
                    OutlinedButton(onClick = { onAction("cancel") }) { Text("Huỷ") }
                }
            }
        }
    }
}
