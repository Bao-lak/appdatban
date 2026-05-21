package com.example.appdatban.presentation.admin

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.appdatban.data.model.AdminAddRestaurantRequest
import com.example.appdatban.data.model.SeatTable
import com.example.appdatban.data.model.generateSeatTables
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddRestaurantScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: AdminAddRestaurantViewModel = hiltViewModel()
) {
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf(state.selectedImageUrl ?: "") }
    var phone by remember { mutableStateOf("") }
    var openTime by remember { mutableStateOf("") }
    var closeTime by remember { mutableStateOf("") }
    var tablesCount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val file = uriToCacheFile(it, context)
            if (file != null) {
                viewModel.uploadImage(file.absolutePath)
            } else {
                scope.launch { snackbar.showSnackbar("Không thể đọc ảnh đã chọn") }
            }
        }
    }

    LaunchedEffect(state.selectedImageUrl) {
        state.selectedImageUrl?.let {
            imageUrl = it
        }
    }

    LaunchedEffect(state.success) {
        if (state.success) {
            snackbar.showSnackbar("Đã thêm nhà hàng")
            viewModel.reset()
            onSuccess()
        }
    }
    LaunchedEffect(state.error) {
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thêm nhà hàng") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Field("Tên nhà hàng", name) { name = it }
            Field("Địa chỉ", address) { address = it }
            Field("Quận/Khu vực", district) { district = it }
            // Image picker section
            Text("Ảnh nhà hàng", style = MaterialTheme.typography.titleSmall)

            if (imageUrl.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    colors = CardDefaults.cardColors()
                ) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Ảnh nhà hàng",
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                enabled = !state.isUploadingImage,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.Collections, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                if (state.isUploadingImage) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                } else {
                    Text(if (imageUrl.isBlank()) "Chọn ảnh từ máy" else "Chọn ảnh khác")
                }
            }

            if (imageUrl.isBlank()) {
                Text("Vui lòng chọn ảnh", color = MaterialTheme.colorScheme.error)
            }

            Field("Số điện thoại", phone, KeyboardType.Phone) { phone = it }
            Field("Giờ mở cửa (vd 10:00)", openTime) { openTime = it }
            Field("Giờ đóng cửa (vd 22:00)", closeTime) { closeTime = it }
            Field("Số lượng bàn (1..30)", tablesCount, KeyboardType.Number) { tablesCount = it }

            val previewTables = tablesCount.trim().toIntOrNull()?.takeIf { it > 0 }?.let(::generateSeatTables)
            previewTables?.let {
                SeatLayoutPreview(it)
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    viewModel.submit(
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
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(2.dp))
                } else {
                    Text("Lưu nhà hàng")
                }
            }
        }
    }
}

private fun uriToCacheFile(uri: Uri, context: Context): File? {
    return runCatching {
        // Luôn chuẩn hoá ảnh người dùng chọn thành JPEG để backend dễ chấp nhận.
        val tempFile = File.createTempFile("restaurant_upload_", ".jpg", context.cacheDir)
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input)
            }
        } ?: return null

        FileOutputStream(tempFile).use { output ->
            if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, output)) {
                return null
            }
        }
        tempFile
    }.getOrNull()
}

@Composable
private fun SeatLayoutPreview(tables: List<SeatTable>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Sơ đồ bàn dự kiến", style = MaterialTheme.typography.titleSmall)
        Text(
            "Bàn được sinh luân phiên theo mẫu 2 • 4 • 6 • 8 chỗ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().height(220.dp)
        ) {
            items(tables) { table ->
                Card(
                    modifier = Modifier.height(72.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(table.label, style = MaterialTheme.typography.labelMedium)
                        Text("${table.capacity} chỗ", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun Field(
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
        modifier = Modifier.fillMaxWidth()
    )
}
