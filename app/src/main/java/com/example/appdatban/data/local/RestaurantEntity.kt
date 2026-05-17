package com.example.appdatban.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.appdatban.data.model.Restaurant

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val address: String,
    val district: String,
    val imageUrl: String,
    val rating: Double,
    @ColumnInfo(name = "tables_count") val tablesCount: Int,
    val description: String?,
    val phone: String?,
    val openTime: String?,
    val closeTime: String?
)

fun Restaurant.toEntity(): RestaurantEntity = RestaurantEntity(
    id = id,
    name = name,
    address = address,
    district = district,
    imageUrl = imageUrl,
    rating = rating,
    tablesCount = tablesCount,
    description = description,
    phone = phone,
    openTime = openTime,
    closeTime = closeTime
)

fun RestaurantEntity.toModel(): Restaurant = Restaurant(
    id = id,
    name = name,
    address = address,
    district = district,
    imageUrl = imageUrl,
    rating = rating,
    tablesCount = tablesCount,
    description = description,
    phone = phone,
    openTime = openTime,
    closeTime = closeTime
)
