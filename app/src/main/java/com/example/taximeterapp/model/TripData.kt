package com.example.taximeterapp.model

data class TripData(
    val distance: Double,  // in kilometers
    val time: Long,        // in minutes
    val fare: Double       // in DH
)