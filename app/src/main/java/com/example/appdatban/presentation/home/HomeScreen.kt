package com.example.appdatban.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.appdatban.data.model.Restaurant

private val DA_NANG_DISTRICTS = listOf("Hải Châu", "Sơn Trà", "Ngũ Hành Sơn", "Thanh Khê", "Liên Chiểu", "Cẩm Lệ")

@Composable
fun HomeScreen(
    onRestaurantClick: (Restaurant) -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    onToggleFavorite: (Int) -> Unit = {},
    favorites: Set<Int> = emptySet(),
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreenContent(
        state = state,
        onKeywordChange = viewModel::onKeywordChanged,
        onDistrictSelect = viewModel::onDistrictSelected,
        onRestaurantClick = onRestaurantClick,
        onHistoryClick = onHistoryClick,
        onLogout = onLogout,
        onToggleFavorite = onToggleFavorite,
        favorites = favorites,
        onRetry = { viewModel.loadRestaurants() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    onKeywordChange: (String) -> Unit = {},
    onDistrictSelect: (String?) -> Unit = {},
    onRestaurantClick: (Restaurant) -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    onToggleFavorite: (Int) -> Unit = {},
    favorites: Set<Int> = emptySet(),
    onRetry: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đặt bàn Đà Nẵng", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFFFF6A00)
                ),
                actions = {
                    IconButton(onClick = onHistoryClick) {
                        Icon(Icons.Filled.DateRange, contentDescription = "Lịch sử")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Đăng xuất")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF9F6F2))) {
            OutlinedTextField(
                value = state.keyword,
                onValueChange = onKeywordChange,
                placeholder = { Text("Tìm theo tên nhà hàng...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFFFF6A00)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            )
            DistrictFilter(
                selected = state.selectedDistrict,
                onSelect = onDistrictSelect
            )

            Text(
                text = "Nhà hàng gợi ý",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> com.example.appdatban.presentation.common.LoadingState(
                        modifier = Modifier.align(Alignment.Center)
                    )
                    state.error != null -> com.example.appdatban.presentation.common.ErrorState(
                        message = state.error ?: "",
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    state.restaurants.isEmpty() -> com.example.appdatban.presentation.common.EmptyState(
                        message = "Chưa có nhà hàng nào.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> LazyColumn(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.restaurants, key = { it.id }) { restaurant ->
                            RestaurantCard(
                                restaurant = restaurant,
                                onClick = onRestaurantClick,
                                isFavorite = favorites.contains(restaurant.id),
                                onToggleFavorite = { onToggleFavorite(restaurant.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DistrictFilter(
    selected: String?,
    onSelect: (String?) -> Unit
) {
    LazyRow(
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text("Tất cả") },
                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFFFE7D6),
                    selectedLabelColor = Color(0xFFFF6A00)
                )
            )
        }
        items(DA_NANG_DISTRICTS) { district ->
            FilterChip(
                selected = selected == district,
                onClick = { onSelect(district) },
                label = { Text(district) },
                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFFFE7D6),
                    selectedLabelColor = Color(0xFFFF6A00)
                )
            )
        }
    }
}

@Composable
private fun RestaurantCard(
    restaurant: Restaurant,
    onClick: (Restaurant) -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .border(2.dp, Color(0xFFFF6A00), RoundedCornerShape(12.dp))
            .clickable { onClick(restaurant) },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            AsyncImage(
                model = restaurant.imageUrl,
                contentDescription = restaurant.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(180.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Spacer(Modifier.height(0.dp))
                    }
                    IconButton(onClick = onToggleFavorite) {
                        val tint = if (isFavorite) Color(0xFFFF4D6D) else Color(0xFFFFA726)
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Favorite,
                            contentDescription = if (isFavorite) "Đã yêu thích" else "Thêm yêu thích",
                            tint = tint
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = "${restaurant.district} • ${restaurant.address}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, modifier = Modifier.size(16.dp), tint = Color(0xFFFFA000))
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = "%.1f".format(restaurant.rating),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
