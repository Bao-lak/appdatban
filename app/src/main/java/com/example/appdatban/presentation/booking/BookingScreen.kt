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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    viewModel: BookingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.successId) {
        if (state.successId != null) onBookingSuccess()
    }

    BookingScreenContent(
        state = state,
        onUpdate = { transform -> viewModel.update(transform) },
        onCreateSeatMap = { viewModel.loadSeatMap(restaurantId) },
        onSubmit = { viewModel.submit(restaurantId) },
        onBack = onBack,
        onSuccessDismiss = onBookingSuccess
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
    onSuccessDismiss: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đặt bàn", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val f = state.form
            
            // Customer name
            OutlinedTextField(
                value = f.customerName,
                onValueChange = { v -> onUpdate { it.copy(customerName = v) } },
                label = { Text("Họ tên") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFF2E7D32)) },
                modifier = Modifier.fillMaxWidth()
            )
            
            // Phone
            OutlinedTextField(
                value = f.customerPhone,
                onValueChange = { v -> onUpdate { it.copy(customerPhone = v) } },
                label = { Text("Số điện thoại") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = Color(0xFF2E7D32)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            
            // Email
            OutlinedTextField(
                value = f.customerEmail,
                onValueChange = { v -> onUpdate { it.copy(customerEmail = v) } },
                label = { Text("Email (tuỳ chọn)") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = Color(0xFF2E7D32)) },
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
                    leadingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Color(0xFF2E7D32)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier.matchParentSize()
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
                    leadingIcon = { Icon(Icons.Filled.AccessTime, contentDescription = null, tint = Color(0xFF2E7D32)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier.matchParentSize()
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
                leadingIcon = { Icon(Icons.Filled.People, contentDescription = null, tint = Color(0xFF2E7D32)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            val partySize = f.partySize.toIntOrNull()
            val canCreateSeatMap = partySize != null && partySize > 0

            Button(
                onClick = onCreateSeatMap,
                enabled = canCreateSeatMap && !state.isLoadingSeatMap,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoadingSeatMap) "Đang tạo sơ đồ..." else "Tạo sơ đồ chỗ ngồi")
            }

            if (!canCreateSeatMap) {
                Text("Hãy nhập số lượng khách trước để tạo sơ đồ bàn.", color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodySmall)
            }

            state.seatMap?.let { layout ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5FFF7)),
                    shape = RoundedCornerShape(12.dp)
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp))
                }
            }

            Button(
                onClick = onSubmit,
                enabled = !state.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (state.isSubmitting) "Đang gửi..." else "Xác nhận đặt bàn", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            
            Spacer(Modifier.height(8.dp))
        }

        if (state.successId != null) {
            AlertDialog(
                onDismissRequest = onSuccessDismiss,
                confirmButton = {
                    TextButton(onClick = onSuccessDismiss) { Text("OK") }
                },
                title = { Text("Đặt bàn thành công", fontWeight = FontWeight.Bold) },
                text = { Text("Mã đặt bàn của bạn:\n#${state.successId}", style = MaterialTheme.typography.bodyLarge) }
            )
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
        Text("Số khách: $partySize người", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32))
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
        !isAvailable -> MaterialTheme.colorScheme.errorContainer
        isRecommended -> Color(0xFFBEF7D7)
        else -> MaterialTheme.colorScheme.surfaceVariant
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
                color = if (isAvailable) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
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
