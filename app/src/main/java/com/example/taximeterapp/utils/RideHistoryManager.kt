package com.example.taximeterapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.taximeterapp.model.RideHistory
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object RideHistoryManager {
    private const val PREF_NAME = "RideHistory"
    private const val KEY_RIDES = "rides"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveRide(context: Context, ride: RideHistory) {
        val rides = getAllRides(context).toMutableList()
        rides.add(0, ride) // Add to beginning (newest first)

        // Keep only last 50 rides
        if (rides.size > 50) {
            rides.removeAt(rides.size - 1)
        }

        val gson = Gson()
        val json = gson.toJson(rides)

        getPreferences(context).edit().putString(KEY_RIDES, json).apply()
    }

    fun getAllRides(context: Context): List<RideHistory> {
        val json = getPreferences(context).getString(KEY_RIDES, null) ?: return emptyList()

        val gson = Gson()
        val type = object : TypeToken<List<RideHistory>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun clearHistory(context: Context) {
        getPreferences(context).edit().clear().apply()
    }

    // ✅ New function to delete selected rides
    fun deleteRides(context: Context, ridesToDelete: List<RideHistory>) {
        val currentRides = getAllRides(context).toMutableList()
        currentRides.removeAll(ridesToDelete)
        val json = Gson().toJson(currentRides)
        getPreferences(context).edit().putString(KEY_RIDES, json).apply()
    }

    fun getTotalStats(context: Context): Map<String, String> {
        val rides = getAllRides(context)
        val totalRides = rides.size
        val totalDistance = rides.sumOf { it.distance }
        val totalTime = rides.sumOf { it.time }
        val totalFare = rides.sumOf { it.fare }

        return mapOf(
            "totalRides" to totalRides.toString(),
            "totalDistance" to String.format("%.2f km", totalDistance),
            "totalTime" to "$totalTime min",
            "totalFare" to String.format("%.2f DH", totalFare)
        )
    }
}
