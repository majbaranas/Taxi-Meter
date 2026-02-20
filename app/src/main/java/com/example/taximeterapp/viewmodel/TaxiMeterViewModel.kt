package com.example.taximeterapp.viewmodel

import android.app.Application
import android.content.Context
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.taximeterapp.SettingsActivity
import com.example.taximeterapp.model.TripData
import com.example.taximeterapp.repository.LocationRepository
import com.example.taximeterapp.utils.DistanceCalculator
import com.example.taximeterapp.utils.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class TaxiMeterViewModel(application: Application) : AndroidViewModel(application) {

    private val locationRepository = LocationRepository(application)

    // Fare constants (loaded from settings)
    private var BASE_FARE = 2.5
    private var PRICE_PER_KM = 1.5
    private var PRICE_PER_MINUTE = 0.5

    // LiveData
    private val _distance = MutableLiveData(0.0)
    val distance: LiveData<Double> = _distance

    private val _elapsedTime = MutableLiveData(0L)
    val elapsedTime: LiveData<Long> = _elapsedTime

    private val _totalFare = MutableLiveData(BASE_FARE)
    val totalFare: LiveData<Double> = _totalFare

    private val _currentLocation = MutableLiveData<Location>()
    val currentLocation: LiveData<Location> = _currentLocation

    private val _currentSpeed = MutableLiveData(0)
    val currentSpeed: LiveData<Int> = _currentSpeed

    // Trip data
    private var tripStartTime: Long = 0
    private var lastLocation: Location? = null
    private var timerJob: Job? = null

    init {
        observeLocationUpdates()
    }

    fun loadSettings(context: Context) {
        val fareSettings = SettingsActivity.getFareSettings(context)
        BASE_FARE = fareSettings["baseFare"]?.toDouble() ?: 2.5
        PRICE_PER_KM = fareSettings["pricePerKm"]?.toDouble() ?: 1.5
        PRICE_PER_MINUTE = fareSettings["pricePerMin"]?.toDouble() ?: 0.5

        if (tripStartTime == 0L) {
            _totalFare.value = BASE_FARE
        }
    }

    private fun observeLocationUpdates() {
        viewModelScope.launch {
            locationRepository.getLocationUpdates().collect { location ->
                _currentLocation.value = location

                // Calculate speed in km/h
                if (location.hasSpeed()) {
                    val speedKmh = (location.speed * 3.6).roundToInt() // m/s to km/h
                    _currentSpeed.value = speedKmh
                }

                if (tripStartTime > 0) {
                    updateDistance(location)
                }
            }
        }
    }

    fun startTrip() {
        tripStartTime = System.currentTimeMillis()
        _distance.value = 0.0
        _elapsedTime.value = 0L
        _totalFare.value = BASE_FARE
        lastLocation = null

        startTimer()
        locationRepository.startLocationUpdates()
    }

    fun stopTrip(context: Context) {
        val tripData = TripData(
            distance = _distance.value ?: 0.0,
            time = _elapsedTime.value ?: 0L,
            fare = _totalFare.value ?: BASE_FARE
        )

        NotificationHelper.sendTripEndNotification(context, tripData)

        stopTimer()
        locationRepository.stopLocationUpdates()
        tripStartTime = 0
        lastLocation = null
        _currentSpeed.value = 0
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L) // Update every second
                if (tripStartTime > 0) {
                    val elapsed = (System.currentTimeMillis() - tripStartTime) / 1000 / 60 // minutes
                    _elapsedTime.value = elapsed
                    calculateFare()
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun updateDistance(newLocation: Location) {
        lastLocation?.let { last ->
            val distanceInMeters = DistanceCalculator.calculateDistance(
                last.latitude, last.longitude,
                newLocation.latitude, newLocation.longitude
            )
            val distanceInKm = distanceInMeters / 1000.0

            // Only add distance if it's reasonable (not a GPS jump)
            if (distanceInKm < 1.0) { // Max 1km per update
                _distance.value = (_distance.value ?: 0.0) + distanceInKm
                calculateFare()
            }
        }
        lastLocation = newLocation
    }

    private fun calculateFare() {
        val distanceFare = (_distance.value ?: 0.0) * PRICE_PER_KM
        val timeFare = (_elapsedTime.value ?: 0L) * PRICE_PER_MINUTE
        _totalFare.value = BASE_FARE + distanceFare + timeFare
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        locationRepository.stopLocationUpdates()
    }
}