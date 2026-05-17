package com.example.appdatban.data.model

import com.google.gson.annotations.SerializedName

data class SeatTable(
    @SerializedName("table_number") val tableNumber: Int,
    @SerializedName("label") val label: String,
    @SerializedName("capacity") val capacity: Int,
    @SerializedName("available") val available: Boolean = true
)

@Suppress("unused")
data class RestaurantAvailabilityResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("restaurant_id") val restaurantId: Int,
    @SerializedName("restaurant_name") val restaurantName: String? = null,
    @SerializedName("tables_count") val tablesCount: Int,
    @SerializedName("booking_date") val bookingDate: String,
    @SerializedName("booking_time") val bookingTime: String,
    @SerializedName("party_size") val partySize: Int,
    @SerializedName("tables") val tables: List<SeatTable> = emptyList(),
    @SerializedName("available_table_numbers") val availableTableNumbers: List<Int> = emptyList(),
    @SerializedName("recommended_table_number") val recommendedTableNumber: Int? = null,
    @SerializedName("recommended_capacity") val recommendedCapacity: Int? = null,
    @SerializedName("message") val message: String? = null
)

@Suppress("unused")
fun generateSeatTables(tablesCount: Int): List<SeatTable> {
    val pattern = listOf(2, 4, 6, 8)
    if (tablesCount <= 0) return emptyList()

    return (1..tablesCount).map { tableNumber ->
        val capacity = pattern[(tableNumber - 1) % pattern.size]
        SeatTable(
            tableNumber = tableNumber,
            label = "Bàn $tableNumber",
            capacity = capacity
        )
    }
}

