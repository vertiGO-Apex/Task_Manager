package com.hustlehub.search.data.model

/**
 * Represents a searchable service/provider item in Hustle Hub.
 * Contains all fields that can be filtered and sorted.
 */
data class SearchItem(
    val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val rating: Float,            // 1.0 – 5.0
    val price: Double,            // e.g. hourly rate or service price
    val availability: Availability,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Availability status for a service provider.
 */
enum class Availability(val label: String) {
    AVAILABLE("Available"),
    BUSY("Busy");

    companion object {
        fun fromLabel(label: String): Availability? =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) }
    }
}
