package com.example.appdatban.presentation.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appdatban.data.model.AdminAddRestaurantRequest
import com.example.appdatban.data.model.AdminRestaurant
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults

private val restaurantFilters = listOf(
    null to "Tất cả",
    "active" to "Hoạt động",
    "inactive" to "Nghỉ"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRestaurantsScreen(
    onBack: (() -> Unit)? = null,
    onAddRestaurant: () -> Unit,
    viewModel: AdminRestaurantsViewModel = hiltViewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var editingRestaurant by remember { mutableStateOf<AdminRestaurant?>(null) }
    var deletingRestaurant by remember { mutableStateOf<AdminRestaurant?>(null) }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            snackbar.showSnackbar(it)
            editingRestaurant = null
            deletingRestaurant = null
            viewModel.consumeAction()
        }
    }
    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý nhà hàng", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminDarkGreen,
                    titleContentColor = androidx.compose.ui.graphics.Color.White,
                    actionIconContentColor = androidx.compose.ui.graphics.Color.White,
                    navigationIconContentColor = androidx.compose.ui.graphics.Color.White
                ),
                navigationIcon = {
                    if (onBack != null) {
                        TextButton(onClick = { onBack() }) { Text("Quay lại", color = androidx.compose.ui.graphics.Color.White) }
                    }
                },
                actions = {
                    TextButton(onClick = onAddRestaurant) { Text("Thêm", color = androidx.compose.ui.graphics.Color.White) }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AdminSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Danh sách nhà hàng",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AdminDarkGreen
                        )
                        Text(
                            text = "Lọc theo trạng thái, chỉnh sửa nhanh và quản lý hoạt động trong một nơi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    restaurantFilters.forEach { (value, label) ->
                        FilterChip(
                            selected = state.statusFilter == value,
                            onClick = { viewModel.load(value) },
                            label = { Text(label) }
                        )
                    }
                }

                when {
                    state.isLoading && state.restaurants.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = AdminDarkGreen)
                        }
                    }

                    state.error != null -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = AdminSurface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Lỗi tải dữ liệu",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    state.error ?: "Lỗi không xác định",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (state.error?.contains("token", ignoreCase = true) == true) {
                                    Text(
                                        "💡 Gợi ý: Hãy đăng xuất rồi đăng nhập lại",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                OutlinedButton(
                                    onClick = { viewModel.load(state.statusFilter) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Thử lại")
                                }
                            }
                        }
                    }

                    state.restaurants.isEmpty() -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = AdminSurface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                "Chưa có nhà hàng nào phù hợp.",
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    else -> {
                        androidx.compose.foundation.lazy.LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            items(state.restaurants.size) { index ->
                                val restaurant = state.restaurants[index]
                                RestaurantAdminCard(
                                    restaurant = restaurant,
                                    isMutating = state.isMutating,
                                    onEdit = { editingRestaurant = restaurant },
                                    onDelete = { deletingRestaurant = restaurant },
                                    onToggleStatus = { viewModel.toggleStatus(restaurant.id, restaurant.status) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingRestaurant?.let { restaurant ->
        RestaurantEditDialog(
            restaurant = restaurant,
            isSaving = state.isMutating,
            onDismiss = { editingRestaurant = null },
            onSave = { req -> viewModel.updateRestaurant(restaurant.id, req) }
        )
    }

    deletingRestaurant?.let { restaurant ->
        AlertDialog(
            onDismissRequest = { deletingRestaurant = null },
            title = { Text("Xoá nhà hàng") },
            text = { Text("Bạn chắc chắn muốn xoá \"${restaurant.name}\" không? Hành động này sẽ xoá cả các dữ liệu đặt bàn liên quan.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.deleteRestaurant(restaurant.id) },
                    enabled = !state.isMutating
                ) { Text("Xoá") }
            },
            dismissButton = {
                TextButton(onClick = { deletingRestaurant = null }) { Text("Huỷ") }
            }
        )
    }
}

@Composable
private fun RestaurantAdminCard(
    restaurant: AdminRestaurant,
    isMutating: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleStatus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AdminSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(restaurant.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${restaurant.district} • ${restaurant.address}", style = MaterialTheme.typography.bodyMedium)
                    Text("Bàn: ${restaurant.tablesCount} • Rating: ${restaurant.rating}", style = MaterialTheme.typography.bodySmall)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (restaurant.status == "active") "Đang hoạt động" else "Đang nghỉ",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (restaurant.status == "active") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }

            restaurant.description?.takeIf { it.isNotBlank() }?.let { desc ->
                Text(desc, style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onEdit,
                    enabled = !isMutating,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminDarkGreen)
                ) { Text("Sửa") }
                OutlinedButton(onClick = onToggleStatus, enabled = !isMutating) {
                    Text(if (restaurant.status == "active") "Đổi sang nghỉ" else "Đổi sang hoạt động")
                }
                TextButton(onClick = onDelete, enabled = !isMutating) { Text("Xoá") }
            }
        }
    }
}

@Composable
private fun RestaurantEditDialog(
    restaurant: AdminRestaurant,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (AdminAddRestaurantRequest) -> Unit
) {
    var name by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.name) }
    var address by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.address) }
    var district by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.district) }
    var imageUrl by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.imageUrl) }
    var phone by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.phone.orEmpty()) }
    var openTime by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.openTime.orEmpty()) }
    var closeTime by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.closeTime.orEmpty()) }
    var tablesCount by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.tablesCount.toString()) }
    var description by rememberSaveable(restaurant.id) { mutableStateOf(restaurant.description.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cập nhật nhà hàng") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditableField("Tên nhà hàng", name) { name = it }
                EditableField("Địa chỉ", address) { address = it }
                EditableField("Quận/Khu vực", district) { district = it }
                EditableField("URL ảnh", imageUrl) { imageUrl = it }
                EditableField("Số điện thoại", phone, KeyboardType.Phone) { phone = it }
                EditableField("Giờ mở cửa", openTime) { openTime = it }
                EditableField("Giờ đóng cửa", closeTime) { closeTime = it }
                EditableField("Số lượng bàn", tablesCount, KeyboardType.Number) { tablesCount = it }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Mô tả") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AdminDarkGreen,
                        focusedLabelColor = AdminDarkGreen,
                        cursorColor = AdminDarkGreen
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AdminAddRestaurantRequest(
                            name = name.trim(),
                            address = address.trim(),
                            district = district.trim(),
                            imageUrl = imageUrl.trim(),
                            tablesCount = tablesCount.trim().toIntOrNull() ?: 0,
                            description = description.trim().ifBlank { null },
                            phone = phone.trim().ifBlank { null },
                            openTime = openTime.trim().ifBlank { null },
                            closeTime = closeTime.trim().ifBlank { null }
                        )
                    )
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = AdminDarkGreen)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.height(18.dp))
                } else {
                    Text("Lưu")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Huỷ") }
        }
    )
}

@Composable
private fun EditableField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AdminDarkGreen,
            focusedLabelColor = AdminDarkGreen,
            cursorColor = AdminDarkGreen
        )
    )
}


