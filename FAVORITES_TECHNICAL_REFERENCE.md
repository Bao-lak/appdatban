# Favorites Feature - Technical Reference

## Architecture Overview

```
User Preferences (DataStore)
         ↓
    favoritesFlow: Flow<Set<Int>>
         ↓
   ┌─────┴─────┐
   ↓           ↓
DetailVM    FavoritesVM
   ↓           ↓
Detail Screen  Favorites Screen
```

---

## Data Flow

### Adding/Removing Favorite

```
User clicks ❤️ icon
    ↓
DetailViewModel.toggleFavorite()
    ↓
UserPreferences.toggleFavorite(restaurantId)
    ↓
DataStore.edit { set.add/remove(id) }
    ↓
favoritesFlow emits new Set<Int>
    ↓
DetailVM/FavoritesVM collect() update state
    ↓
UI recomposes - shows updated icon
```

---

## State Management

### DetailViewModel State
```kotlin
data class DetailUiState(
    val isLoading: Boolean = false,
    val restaurant: Restaurant? = null,
    val error: String? = null,
    val isFavorite: Boolean = false
)
```

**Update Triggers**:
1. `load(id)` - loads restaurant data
2. `init` block - syncs isFavorite from favoritesFlow
3. `toggleFavorite()` - updates isFavorite after toggle

---

### FavoritesViewModel State
```kotlin
data class FavoritesUiState(
    val isLoading: Boolean = false,
    val restaurants: List<Restaurant> = emptyList(),
    val error: String? = null
)
```

**Update Triggers**:
1. `init` block - watches favoritesFlow
2. When favorites change:
   - If empty → clear state
   - If non-empty → load all restaurants from API/cache
   - Filter to only favorited ones
   - Update state

---

## Key Implementation Details

### 1. DetailViewModel - Favorite Syncing

```kotlin
init {
    viewModelScope.launch {
        // Watch favorites and update state whenever they change
        userPreferences.favoritesFlow.collectLatest { favorites ->
            _uiState.value = _uiState.value.copy(
                isFavorite = favorites.contains(_uiState.value.restaurant?.id ?: -1)
            )
        }
    }
}
```

**Why this approach?**
- Detects when another screen toggles this restaurant
- Syncs state across multiple screens in real-time
- No need to reload restaurant data on toggle

---

### 2. FavoritesViewModel - Loading Restaurants

```kotlin
init {
    viewModelScope.launch {
        prefs.favoritesFlow.collectLatest { favoriteIds ->
            if (favoriteIds.isNotEmpty()) {
                loadFavorites(favoriteIds)
            } else {
                _uiState.value = FavoritesUiState()
            }
        }
    }
}

private fun loadFavorites(favoriteIds: Set<Int>) {
    // Load all restaurants from API/cache
    val allRestaurants = repository.getRestaurants()
    // Filter to only favorited ones
    val favorites = allRestaurants.filter { it.id in favoriteIds }
    _uiState.value = FavoritesUiState(restaurants = favorites)
}
```

**Why this approach?**
- Restaurant data already cached from API
- Filter locally to avoid network calls
- Automatic updates when favorites change

---

### 3. RestaurantDetailScreen - Heart Icon Toggle

```kotlin
// TopAppBar actions
actions = {
    IconButton(onClick = { viewModel.toggleFavorite() }) {
        Icon(
            imageVector = if (state.isFavorite) 
                Icons.Filled.Favorite 
            else 
                Icons.Filled.FavoriteBorder,
            tint = if (state.isFavorite) 
                Color(0xFFFF4D6D) 
            else 
                Color(0xFF999999)
        )
    }
}
```

**Features**:
- Filled when favorite
- Outline when not favorite
- Pink color (0xFFFF4D6D) when favorite
- Gray color (0xFF999999) when not
- Instant click response

---

### 4. FavoritesScreen - Restaurant List

```kotlin
// Card with favorite toggle
FavoriteCard(
    restaurant = restaurant,
    isFavorite = favorites.contains(restaurant.id),
    onClick = { onRestaurantClick(restaurant) },
    onToggleFavorite = { viewModel.toggle(it) }
)

// Heart button on card image
IconButton(
    onClick = onToggleFavorite,
    modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(8.dp)
        .background(Color.White.copy(alpha = 0.8f))
)
```

**Features**:
- Heart on card image corner
- White semi-transparent background
- Toggle without navigation
- Card click navigates to detail

---

## Error Handling

### RestaurantDetailScreen
```kotlin
when {
    state.isLoading -> LoadingState()
    state.error != null -> ErrorState(
        message = state.error,
        onRetry = { viewModel.load(restaurantId) }
    )
    state.restaurant != null -> DetailContent(...)
}
```

### FavoritesScreen
```kotlin
when {
    state.isLoading -> LoadingState()
    state.error != null -> ErrorState(
        message = state.error
    )
    state.restaurants.isEmpty() -> EmptyFavoritesState()
    else -> FavoritesListContent()
}
```

---

## Persistence

### How Favorites Are Stored

1. **Location**: DataStore (typed preferences)
   - Key: `"favorites"` (stringPreferencesKey)
   - Value: Comma-separated IDs (e.g., "1,3,5,7")

2. **Load on App Start**
   - UserPreferences creates favoritesFlow
   - Reads from DataStore during init
   - Emits Set<Int> to collectors

3. **Save on Toggle**
   ```kotlin
   suspend fun toggleFavorite(restaurantId: Int): Boolean {
       context.dataStore.edit { prefs ->
           val raw = prefs[Keys.FAVORITES].orEmpty()
           val set = raw.split(',').mapNotNull { it.toIntOrNull() }.toMutableSet()
           if (set.contains(restaurantId)) {
               set.remove(restaurantId)
               return false
           } else {
               set.add(restaurantId)
               return true
           }
           prefs[Keys.FAVORITES] = set.joinToString(",")
       }
   }
   ```

---

## Testing Scenarios

### Test 1: Add Favorite from Detail Screen
```
1. Navigate to detail screen
2. Click heart icon (outline) in TopAppBar
3. Verify heart becomes filled (pink)
4. Verify isFavorite in state = true
5. Persist and app restart → Still favorite
```

### Test 2: Remove Favorite from Detail Screen
```
1. On detail screen of favorite restaurant
2. Click heart icon (filled) in TopAppBar
3. Verify heart becomes outline (gray)
4. Verify isFavorite in state = false
5. Persist and app restart → Not favorite
```

### Test 3: View Favorites List
```
1. Add 3-5 favorites from Home/Detail screens
2. Navigate to Favorites screen
3. Verify all favorited restaurants appear
4. Verify they have correct data (name, rating, etc.)
5. Verify empty state when no favorites
```

### Test 4: Remove Favorite from Favorites Screen
```
1. In Favorites screen, click heart on a card
2. Card should disappear from list
3. Verify detail screen also reflects change
4. Verify Home screen also reflects change
```

### Test 5: Cross-Screen Sync
```
1. Open Detail screen of restaurant A
2. Click heart (add to favorite)
3. Navigate back to Home/Favorites
4. Verify A appears in Favorites
5. In Favorites, remove A
6. Navigate back to Detail of A
7. Verify heart is no longer filled
```

---

## Debugging Tips

### If heart icon not updating in DetailScreen:

1. Check `DetailViewModel.init()` block is executing
   ```kotlin
   // Add log
   userPreferences.favoritesFlow.collectLatest { favorites ->
       Log.d("DetailVM", "Favorites updated: $favorites")
   }
   ```

2. Verify `toggleFavorite()` is being called
   ```kotlin
   fun toggleFavorite() {
       Log.d("DetailVM", "Toggle called, current isFav: ${_uiState.value.isFavorite}")
       viewModelScope.launch {
           val newState = userPreferences.toggleFavorite(restaurantId)
           Log.d("DetailVM", "New favorite state: $newState")
       }
   }
   ```

3. Check UserPreferences injection is working
   - Hilt should provide it automatically
   - If not, check @Singleton annotation

### If Favorites list is empty:

1. Verify favorites were actually saved
   ```kotlin
   // In FavoritesViewModel
   viewModelScope.launch {
       prefs.favoritesFlow.collect { favorites ->
           Log.d("FavVM", "Favorites IDs: $favorites")
       }
   }
   ```

2. Verify getRestaurants() API returns data
   - Check RestaurantRepository.getRestaurants()
   - Verify API endpoint is working
   - Check cache is being populated

3. Verify filter logic
   ```kotlin
   val allRestaurants = repository.getRestaurants()
   Log.d("FavVM", "All restaurants: ${allRestaurants.size}")
   val favorites = allRestaurants.filter { it.id in favoriteIds }
   Log.d("FavVM", "Filtered favorites: ${favorites.size}")
   ```

---

## Performance Considerations

1. **Flow Collection**: Uses `collectLatest` to cancel previous collection
   - Prevents duplicate work
   - Memory efficient

2. **Restaurant Loading**: Reuses cached data from API
   - Avoids network calls
   - Fast list filtering

3. **State Updates**: Only updates changed fields with `copy()`
   - Prevents unnecessary recompositions
   - Efficient state management

4. **Empty State**: Only loads restaurants when needed
   - No network call if no favorites
   - Quick empty state display

---

## Related Dependencies

```gradle
// Hilt
implementation "com.google.dagger:hilt-android:2.48"

// DataStore
implementation "androidx.datastore:datastore-preferences:1.0.0"

// Compose
implementation "androidx.lifecycle:lifecycle-runtime-compose:2.6.2"
implementation "androidx.compose.runtime:runtime-flow:1.5.4"

// Coroutines
implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1"
```

All already included in project! ✅

---

## Version Info

- **Created**: 2026-05-17
- **Kotlin**: 1.9.x
- **Android**: API 24+
- **Compose**: Material3
- **Architecture**: MVVM + Hilt


