package com.example.taximeterapp.service

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.taximeterapp.MainActivity
import com.example.taximeterapp.R

class LocationTrackingService : Service() {

    private val CHANNEL_ID = "TaxiMeterChannel"
    private val NOTIFICATION_ID = 1

    companion object {
        var distance: Double = 0.0
        var time: Long = 0
        var fare: Double = 0.0
        var isRunning = false
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        isRunning = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        distance = intent?.getDoubleExtra("distance", 0.0) ?: 0.0
        time = intent?.getLongExtra("time", 0) ?: 0
        fare = intent?.getDoubleExtra("fare", 0.0) ?: 0.0

        val notification = createNotification(distance, time, fare)
        startForeground(NOTIFICATION_ID, notification)

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Taxi Meter Active Ride",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows active ride information"
                setShowBadge(false)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun updateNotification(distance: Double, time: Long, fare: Double) {
        LocationTrackingService.distance = distance
        LocationTrackingService.time = time
        LocationTrackingService.fare = fare

        if (isRunning) {
            val notification = createNotification(distance, time, fare)
            val manager = getSystemService(NotificationManager::class.java)
            manager.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotification(distance: Double, time: Long, fare: Double): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Create expanded view with custom layout
        val bigTextStyle = NotificationCompat.BigTextStyle()
            .bigText(
                "🚗 Trip in Progress\n\n" +
                        "📍 Distance: ${String.format("%.2f", distance)} km\n" +
                        "⏱️ Time: $time min\n" +
                        "💰 Fare: ${String.format("%.2f", fare)} DH"
            )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🚕 Taxi Meter - Active Ride")
            .setContentText("Distance: ${String.format("%.2f", distance)} km | Fare: ${String.format("%.2f", fare)} DH")
            .setSmallIcon(R.drawable.taxi)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setStyle(bigTextStyle)
            .setColor(0xFFD700)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        stopForeground(STOP_FOREGROUND_REMOVE)
    }
}