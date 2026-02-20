package com.example.taximeterapp.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class RideHistory(
    val id: String = UUID.randomUUID().toString(),
    val date: Long = System.currentTimeMillis(),
    val distance: Double,
    val time: Long,
    val fare: Double,
    val startLocation: String = "",
    val endLocation: String = ""
) {
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(date))
    }

    fun getFormattedDistance(): String {
        return String.format("%.2f km", distance)
    }

    fun getFormattedTime(): String {
        return "$time min"
    }

    fun getFormattedFare(): String {
        return String.format("%.2f DH", fare)
    }
}