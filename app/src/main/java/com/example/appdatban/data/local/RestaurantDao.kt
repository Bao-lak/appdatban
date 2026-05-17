package com.example.appdatban.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RestaurantDao {

    @Query("SELECT * FROM restaurants ORDER BY rating DESC")
    suspend fun getAll(): List<RestaurantEntity>

    @Query("SELECT * FROM restaurants WHERE district = :district ORDER BY rating DESC")
    suspend fun getByDistrict(district: String): List<RestaurantEntity>

    @Query(
        "SELECT * FROM restaurants WHERE " +
            "(:district IS NULL OR district = :district) AND " +
            "(:keyword IS NULL OR name LIKE '%' || :keyword || '%') " +
            "ORDER BY rating DESC"
    )
    suspend fun search(district: String?, keyword: String?): List<RestaurantEntity>

    @Query("SELECT * FROM restaurants WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): RestaurantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<RestaurantEntity>)

    @Query("DELETE FROM restaurants")
    suspend fun clear()
}
