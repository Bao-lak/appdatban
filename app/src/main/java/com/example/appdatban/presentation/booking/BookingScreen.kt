package com.example.appdatban.presentation.booking

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appdatban.data.model.SeatTable
import com.example.appdatban.data.model.generateSeatTables
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun BookingScreen(
    restaurantId: Int,
    onBack: () -> Unit,
    onBookingSuccess: () -> Unit,
    onGoHome: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateFavorites: () -> Unit = {},
    onNavigateHistory: () -> Unit = {},
    onNavigateProfile: () -> Unit = {},
    viewModel: BookingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BookingScreenContent(
        state = state,
        onUpdate = { transform -> viewModel.update(transform) },
        onCreateSeatMap = { viewModel.loadSeatMap(restaurantId) },
        onSubmit = { viewModel.submit(restaurantId) },
        onBack = onBack,
        onSuccessDismiss = onBookingSuccess,
        onGoHome = onGoHome,
        onNavigateHome = onNavigateHome,
        onNavigateFavorites = onNavigateFavorites,
        onNavigateHistory = onNavigateHistory,
        onNavigateProfile = onNavigateProfile
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreenContent(
    state: BookingUiState,
    onUpdate: ((BookingFormState) -> BookingFormState) -> Unit = {},
    onCreateSeatMap: () -> Unit = {},
    onSubmit: () -> Unit = {},
    onBack: () -> Unit = {},
    onSuccessDismiss: () -> Unit = {},
    onGoHome: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateFavorites: () -> Unit = {},
    onNavigateHistory: () -> Unit = {},
    onNavigateProfile: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đặt bàn", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFFFF6A00)
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
        ,
        bottomBar = {
            if (state.successId == null) {
                NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateHome,
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Trang chủ") },
                        label = { Text("Trang chủ") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFF6A00),
                            selectedTextColor = Color(0xFFFF6A00),
                            indicatorColor = Color(0xFFFFE7D6)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateFavorites,
                        icon = { Icon(Icons.Filled.Favorite, contentDescription = "Yêu thích") },
                        label = { Text("Yêu thích") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFF6A00),
                            selectedTextColor = Color(0xFFFF6A00),
                            indicatorColor = Color(0xFFFFE7D6)
                        )
                    )
                    NavigationBarItem(
                        selected = true,
                        onClick = { },
                        icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = "Đặt bàn") },
                        label = { Text("Đặt bàn") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFF6A00),
                            selectedTextColor = Color(0xFFFF6A00),
                            indicatorColor = Color(0xFFFFE7D6)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onNavigateProfile,
                        icon = { Icon(Icons.Filled.Person, contentDescription = "Cá nhân") },
                        label = { Text("Cá nhân") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFFFF6A00),
                            selectedTextColor = Color(0xFFFF6A00),
                            indicatorColor = Color(0xFFFFE7D6)
                        )
                    )
                }
            }
        }
    ) { padding ->
        if (state.successId != null) {
            BookingSuccessContent(
                state = state,
                onViewHistory = onSuccessDismiss,
                onGoHome = onGoHome,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF9F6F2)).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val f = state.form

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Chi tiết đặt bàn", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        state.seatMap?.restaurantName ?: "Vui lòng điền thông tin để hệ thống gợi ý bàn phù hợp",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
                    )
                }
            }
            
            // Customer name
            OutlinedTextField(
                value = f.customerName,
                onValueChange = { v -> onUpdate { it.copy(customerName = v) } },
                label = { Text("Họ tên") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFFFF6A00)) },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Phone
            OutlinedTextField(
                value = f.customerPhone,
                onValueChange = { v -> onUpdate { it.copy(customerPhone = v) } },
                label = { Text("Số điện thoại") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = Color(0xFFFF6A00)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            
            // Email
            OutlinedTextField(
                value = f.customerEmail,
                onValueChange = { v -> onUpdate { it.copy(customerEmail = v) } },
                label = { Text("Email (tuỳ chọn)") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = Color(0xFFFF6A00)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            
            // Date & Time pickers
            var showDatePicker by remember { mutableStateOf(false) }
            var showTimePicker by remember { mutableStateOf(false) }

            // Date
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = f.bookingDate,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Ngày (yyyy-MM-dd)") },
                    leadingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Color(0xFFFF6A00)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier.fillMaxSize()
                        .clickable { showDatePicker = true }
                )
            }
            
            // Time
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = f.bookingTime,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Giờ (HH:mm)") },
                    leadingIcon = { Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Color(0xFFFF6A00)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier.fillMaxSize()
                        .clickable { showTimePicker = true }
                )
            }

            if (showDatePicker) {
                val initMillis = parseDateMillis(f.bookingDate)
                val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initMillis)
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let { ms ->
                                val date = Instant.ofEpochMilli(ms)
                                    .atZone(ZoneId.of("UTC")).toLocalDate()
                                val str = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                                onUpdate { it.copy(bookingDate = str) }
                            }
                            showDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Huỷ") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            if (showTimePicker) {
                val initTime = parseTime(f.bookingTime)
                val timePickerState = rememberTimePickerState(
                    initialHour = initTime.first,
                    initialMinute = initTime.second,
                    is24Hour = true
                )
                AlertDialog(
                    onDismissRequest = { showTimePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            val str = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                            onUpdate { it.copy(bookingTime = str) }
                            showTimePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showTimePicker = false }) { Text("Huỷ") }
                    },
                    title = { Text("Chọn giờ") },
                    text = { TimePicker(state = timePickerState) }
                )
            }
            
            // Party size
            OutlinedTextField(
                value = f.partySize,
                onValueChange = { v -> onUpdate { it.copy(partySize = v.filter { c -> c.isDigit() }) } },
                label = { Text("Số người") },
                leadingIcon = { Icon(Icons.Filled.People, contentDescription = null, tint = Color(0xFFFF6A00)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            val partySize = f.partySize.toIntOrNull()
            val canCreateSeatMap = partySize != null && partySize > 0

            Button(
                onClick = onCreateSeatMap,
                enabled = canCreateSeatMap && !state.isLoadingSeatMap,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6A00)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoadingSeatMap) "Đang tạo sơ đồ..." else "Tạo sơ đồ chỗ ngồi")
            }

            if (!canCreateSeatMap) {
                Text("Hãy nhập số lượng khách trước để tạo sơ đồ bàn.", color = Color(0xFFFF6A00), style = MaterialTheme.typography.bodySmall)
            }

            state.seatMap?.let { layout ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5EC)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SeatMapSection(
                            tables = layout.tables.ifEmpty { generateSeatTables(layout.tablesCount) },
                            availableTableNumbers = layout.availableTableNumbers,
                            recommendedTableNumber = layout.recommendedTableNumber,
                            partySize = layout.partySize
                        )
                    }
                }
            }

            OutlinedTextField(
                value = f.note,
                onValueChange = { v -> onUpdate { it.copy(note = v) } },
                label = { Text("Ghi chú") },
                modifier = Modifier.fillMaxWidth()
            )

            state.error?.let {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE7D6)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(it, color = Color(0xFFB23C17), modifier = Modifier.padding(12.dp))
                }
            }

            Button(
                onClick = onSubmit,
                enabled = !state.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6A00)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(if (state.isSubmitting) "Đang gửi..." else "Xác nhận đặt bàn", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            
            Spacer(Modifier.height(8.dp))
        }

        
    }
}

@Composable
private fun BookingSuccessContent(
    state: BookingUiState,
    onViewHistory: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val restaurantName = state.seatMap?.restaurantName ?: "Nhà hàng đã chọn"

    Column(
        modifier = modifier
            .background(Color(0xFFF9F6F2))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(999.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Box(
                modifier = Modifier.padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color(0xFFFF6A00), fontWeight = FontWeight.Bold, fontSize = 32.sp)
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Đặt bàn thành công!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Cảm ơn bạn đã tin tưởng Đà Nẵng Dining. Nhà hàng đã nhận được yêu cầu của bạn.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF666666)
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5EC))
                    ) {
                        Box(modifier = Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                            Text(restaurantName.take(2).uppercase(), color = Color(0xFFFF6A00), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.size(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(restaurantName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            state.seatMap?.message ?: "Đã gửi yêu cầu đặt bàn tới nhà hàng",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB85B2A)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Color(0xFF666666))
                    Spacer(Modifier.size(10.dp))
                    Text("Ngày", modifier = Modifier.weight(1f), color = Color(0xFF666666))
                    Text(state.form.bookingDate, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Color(0xFF666666))
                    Spacer(Modifier.size(10.dp))
                    Text("Giờ", modifier = Modifier.weight(1f), color = Color(0xFF666666))
                    Text(state.form.bookingTime, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.People, contentDescription = null, tint = Color(0xFF666666))
                    Spacer(Modifier.size(10.dp))
                    Text("Số khách", modifier = Modifier.weight(1f), color = Color(0xFF666666))
                    Text("${state.form.partySize} người", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Chúng tôi sẽ gửi thông báo xác nhận chính thức qua SMS và Email trong vài phút.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF666666),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onViewHistory,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6A00)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Xem lịch sử đặt bàn", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(Modifier.height(8.dp))

        TextButton(onClick = onGoHome) {
            Text("Về Trang chủ", color = Color(0xFFB85B2A), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SeatMapSection(
    tables: List<SeatTable>,
    availableTableNumbers: List<Int>,
    recommendedTableNumber: Int?,
    partySize: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Sơ đồ chỗ ngồi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text("Số khách: $partySize người", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF6A00))
        tables.chunked(4).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp), 
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { table ->
                    val available = table.available && (table.tableNumber in availableTableNumbers || availableTableNumbers.isEmpty())
                    val isRecommended = recommendedTableNumber == table.tableNumber
                    TableTile(
                        table = table,
                        isAvailable = available,
                        isRecommended = isRecommended,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }
                repeat(4 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TableTile(
    table: SeatTable,
    isAvailable: Boolean,
    isRecommended: Boolean,
    modifier: Modifier = Modifier
) {
    val background = when {
        !isAvailable -> Color(0xFFFFE7D6)
        isRecommended -> Color(0xFFFFD8B6)
        else -> Color(0xFFFFF8F2)
    }
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(table.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text("${table.capacity} chỗ", style = MaterialTheme.typography.bodySmall)
            Text(
                if (isAvailable) "✓ Trống" else "✗ Đã đặt",
                style = MaterialTheme.typography.bodySmall,
                color = if (isAvailable) Color(0xFFFF6A00) else Color(0xFFB23C17)
            )
        }
    }
}

private fun parseDateMillis(value: String): Long? = runCatching {
    val date = LocalDate.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
}.getOrNull()

private fun parseTime(value: String): Pair<Int, Int> = runCatching {
    val t = LocalTime.parse(value, DateTimeFormatter.ofPattern("HH:mm"))
    t.hour to t.minute
}.getOrDefault(19 to 0)
