package com.example.taximeterapp

import android.Manifest
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.BounceInterpolator
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.example.taximeterapp.model.RideHistory
import com.example.taximeterapp.service.LocationTrackingService
import com.example.taximeterapp.utils.RideHistoryManager
import com.example.taximeterapp.viewmodel.TaxiMeterViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.card.MaterialCardView
import pub.devrel.easypermissions.EasyPermissions

class MainActivity : BaseActivity(), OnMapReadyCallback, EasyPermissions.PermissionCallbacks {

    private lateinit var viewModel: TaxiMeterViewModel
    private lateinit var googleMap: GoogleMap
    private lateinit var btnStartStop: Button
    private lateinit var btnProfile: Button
    private lateinit var btnSettings: ImageButton
    private lateinit var btnHistory2: Button
    private lateinit var tvDistance: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvFare: TextView
    private lateinit var tvSpeed: TextView
    private lateinit var tvStatus: TextView
    private lateinit var metricsCard: MaterialCardView
    private lateinit var controlCard: MaterialCardView
    private lateinit var scanningLine: ImageView

    private var isRideActive = false
    private var serviceIntent: Intent? = null
    private var scanningAnimator: ValueAnimator? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

        if (fineLocationGranted && coarseLocationGranted) {
            enableMyLocation()
        } else {
            Toast.makeText(this, R.string.location_permission_required, Toast.LENGTH_SHORT).show()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, R.string.notification_permission_required, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        applyTheme()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportActionBar?.hide()

        viewModel = ViewModelProvider(this)[TaxiMeterViewModel::class.java]
        initializeViews()

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        requestLocationPermissions()
        requestNotificationPermission()
        setupObservers()
        setupListeners()
        playEntranceAnimation()
    }

    private fun applyTheme() {
        val prefs = getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
        when (prefs.getString("theme", "system")) {
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "dark" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    private fun initializeViews() {
        btnStartStop = findViewById(R.id.btnStartStop)
        btnProfile = findViewById(R.id.btnProfile)
        btnSettings = findViewById(R.id.btnSettings)
        btnHistory2 = findViewById(R.id.btnHistory2)
        tvDistance = findViewById(R.id.tvDistance)
        tvTime = findViewById(R.id.tvTime)
        tvFare = findViewById(R.id.tvFare)
        tvSpeed = findViewById(R.id.tvSpeed)
        tvStatus = findViewById(R.id.tvStatus)
        metricsCard = findViewById(R.id.metricsCard)
        controlCard = findViewById(R.id.controlCard)
        scanningLine = findViewById(R.id.scanningLine)

        // Set 7-segment style font
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tvFare.typeface = resources.getFont(R.font.digital_7)
        }

        tvStatus.text = getString(R.string.ready_to_start)
    }

    private fun setupListeners() {
        btnStartStop.setOnClickListener {
            animatePremiumButtonPress(it)
            toggleRide()
        }

        btnProfile.setOnClickListener {
            animatePremiumButtonPress(it)
            try {
                startActivity(Intent(this, DriverProfileActivity::class.java))
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.error_opening_profile), Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }

        btnSettings.setOnClickListener {
            animatePremiumButtonPress(it)
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnHistory2.setOnClickListener {
            animatePremiumButtonPress(it)
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun setupObservers() {
        viewModel.distance.observe(this) { distance ->
            animatePremiumTextChange(tvDistance, String.format("%.2f", distance))
            updateNotification()
        }

        viewModel.elapsedTime.observe(this) { time ->
            animatePremiumTextChange(tvTime, time.toString())
            updateNotification()
        }

        viewModel.totalFare.observe(this) { fare ->
            animateSevenSegmentFareChange(tvFare, String.format("%.2f", fare))
            updateNotification()
        }

        viewModel.currentSpeed.observe(this) { speed ->
            animatePremiumTextChange(tvSpeed, speed.toString())
        }

        viewModel.currentLocation.observe(this) { location ->
            if (::googleMap.isInitialized) {
                val latLng = LatLng(location.latitude, location.longitude)
                googleMap.clear()
                googleMap.addMarker(MarkerOptions().position(latLng).title("🚕"))
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
            }
        }
    }

    private fun updateNotification() {
        if (isRideActive && serviceIntent != null) {
            serviceIntent?.apply {
                putExtra("distance", viewModel.distance.value ?: 0.0)
                putExtra("time", viewModel.elapsedTime.value ?: 0L)
                putExtra("fare", viewModel.totalFare.value ?: 0.0)
                startService(this)
            }
        }
    }

    private fun toggleRide() {
        if (!hasLocationPermissions()) {
            requestLocationPermissions()
            return
        }
        if (isRideActive) stopRide() else startRide()
    }

    private fun startRide() {
        isRideActive = true

        // Premium status animation
        animateStatusTransition(getString(R.string.trip_in_progress))

        // Enhanced button transition
        animateButtonToStop()

        // Start scanning line animation
        startScanningAnimation()

        // Enhanced card pulse
        premiumPulseAnimation(metricsCard)

        viewModel.startTrip()

        serviceIntent = Intent(this, LocationTrackingService::class.java).apply {
            putExtra("distance", 0.0)
            putExtra("time", 0L)
            putExtra("fare", viewModel.totalFare.value ?: 2.5)
        }
        ContextCompat.startForegroundService(this, serviceIntent!!)

        // Enhanced toast with animation

    }

    private fun stopRide() {
        isRideActive = false

        // Premium status animation
        animateStatusTransition(getString(R.string.ready_to_start))

        // Enhanced button transition
        animateButtonToStart()

        // Stop scanning line animation
        stopScanningAnimation()

        val ride = RideHistory(
            distance = viewModel.distance.value ?: 0.0,
            time = viewModel.elapsedTime.value ?: 0L,
            fare = viewModel.totalFare.value ?: 0.0
        )
        RideHistoryManager.saveRide(this, ride)
        viewModel.stopTrip(this)

        serviceIntent?.let { stopService(it) }
        serviceIntent = null

        // Enhanced toast with animation

    }

    // ========== SCANNING LINE ANIMATION ==========

    private fun startScanningAnimation() {
        scanningLine.isVisible = true

        val screenWidth = resources.displayMetrics.widthPixels.toFloat()
        val lineWidth = scanningLine.width.toFloat()

        // Left to right animation
        val translateAnim = ObjectAnimator.ofFloat(scanningLine, "translationX", -screenWidth/2, screenWidth/2)
        translateAnim.duration = 1500
        translateAnim.repeatCount = ObjectAnimator.INFINITE
        translateAnim.repeatMode = ObjectAnimator.REVERSE
        translateAnim.interpolator = AccelerateDecelerateInterpolator()

        // Fade in/out effect
        val alphaAnim = ObjectAnimator.ofFloat(scanningLine, "alpha", 0.3f, 0.9f, 0.3f)
        alphaAnim.duration = 1000
        alphaAnim.repeatCount = ObjectAnimator.INFINITE
        alphaAnim.repeatMode = ObjectAnimator.REVERSE

        // Start both animations
        translateAnim.start()
        alphaAnim.start()

        scanningAnimator = translateAnim as ValueAnimator
    }

    private fun stopScanningAnimation() {
        scanningLine.isVisible = false
        scanningAnimator?.cancel()
        scanningLine.animate().cancel()
        scanningLine.alpha = 0f
        scanningLine.translationX = 0f
    }

    // ========== PREMIUM ANIMATIONS ==========

    private fun animateStatusTransition(toText: String) {
        val fadeOut = ObjectAnimator.ofFloat(tvStatus, "alpha", 1f, 0f).setDuration(200)
        val fadeIn = ObjectAnimator.ofFloat(tvStatus, "alpha", 0f, 1f).setDuration(200)

        fadeOut.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationEnd(animation: android.animation.Animator) {
                tvStatus.text = toText
                tvStatus.setTextColor(
                    ContextCompat.getColor(
                        this@MainActivity,
                        if (isRideActive) R.color.green else R.color.light_gray
                    )
                )
                fadeIn.start()
            }
            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })

        fadeOut.start()
    }

    private fun animateButtonToStop() {
        val scaleX = ObjectAnimator.ofFloat(btnStartStop, "scaleX", 1f, 0.9f, 1.1f, 1f)
        val scaleY = ObjectAnimator.ofFloat(btnStartStop, "scaleY", 1f, 0.9f, 1.1f, 1f)
        val colorAnim = ObjectAnimator.ofArgb(
            btnStartStop,
            "backgroundColor",
            ContextCompat.getColor(this, R.color.green),
            ContextCompat.getColor(this, R.color.red)
        )

        val animSet = AnimatorSet().apply {
            playTogether(scaleX, scaleY, colorAnim)
            duration = 400
            interpolator = BounceInterpolator()
        }

        animSet.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationEnd(animation: android.animation.Animator) {
                btnStartStop.text = getString(R.string.stop_ride)
                btnStartStop.setCompoundDrawablesWithIntrinsicBounds(
                    ContextCompat.getDrawable(this@MainActivity, android.R.drawable.ic_media_pause),
                    null, null, null
                )
            }
            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })

        animSet.start()
    }

    private fun animateButtonToStart() {
        val scaleX = ObjectAnimator.ofFloat(btnStartStop, "scaleX", 1f, 0.9f, 1.1f, 1f)
        val scaleY = ObjectAnimator.ofFloat(btnStartStop, "scaleY", 1f, 0.9f, 1.1f, 1f)
        val colorAnim = ObjectAnimator.ofArgb(
            btnStartStop,
            "backgroundColor",
            ContextCompat.getColor(this, R.color.red),
            ContextCompat.getColor(this, R.color.green)
        )

        val animSet = AnimatorSet().apply {
            playTogether(scaleX, scaleY, colorAnim)
            duration = 400
            interpolator = BounceInterpolator()
        }

        animSet.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationEnd(animation: android.animation.Animator) {
                btnStartStop.text = getString(R.string.start_ride)
                btnStartStop.setCompoundDrawablesWithIntrinsicBounds(
                    ContextCompat.getDrawable(this@MainActivity, android.R.drawable.ic_media_play),
                    null, null, null
                )
            }
            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })

        animSet.start()
    }

    private fun animatePremiumButtonPress(view: View) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(100).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(150)
                .setInterpolator(BounceInterpolator()).start()
        }.start()
    }

    private fun animatePremiumTextChange(textView: TextView, newText: String) {
        val fadeOut = ObjectAnimator.ofFloat(textView, "alpha", 1f, 0.4f).setDuration(150)
        val fadeIn = ObjectAnimator.ofFloat(textView, "alpha", 0.4f, 1f).setDuration(150)
        val scaleUp = ObjectAnimator.ofFloat(textView, "scaleX", 1f, 1.1f).setDuration(150)
        val scaleDown = ObjectAnimator.ofFloat(textView, "scaleX", 1.1f, 1f).setDuration(150)

        fadeOut.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationEnd(animation: android.animation.Animator) {
                textView.text = newText
                AnimatorSet().apply {
                    playTogether(fadeIn, scaleUp)
                    start()
                }
                scaleDown.startDelay = 150
                scaleDown.start()
            }
            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })

        fadeOut.start()
    }

    private fun animateSevenSegmentFareChange(textView: TextView, newText: String) {
        // Special animation for 7-segment display
        val blinkAnim = ObjectAnimator.ofFloat(textView, "alpha", 1f, 0.3f, 1f, 0.3f, 1f).apply {
            duration = 300
        }

        blinkAnim.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {}
            override fun onAnimationEnd(animation: android.animation.Animator) {
                textView.text = newText
            }
            override fun onAnimationCancel(animation: android.animation.Animator) {}
            override fun onAnimationRepeat(animation: android.animation.Animator) {}
        })

        blinkAnim.start()
    }

    private fun premiumPulseAnimation(view: View) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.03f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.03f, 1f)
        val elevation = ObjectAnimator.ofFloat(view, "elevation", view.elevation, view.elevation + 8f, view.elevation)

        AnimatorSet().apply {
            playTogether(scaleX, scaleY, elevation)
            duration = 600
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun showAnimatedToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // ========== EXISTING FUNCTIONALITY (Preserved) ==========

    private fun requestLocationPermissions() {
        if (!hasLocationPermissions()) {
            locationPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun hasLocationPermissions() = EasyPermissions.hasPermissions(
        this, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION
    )

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        try {
            val isNightMode = (resources.configuration.uiMode and
                    android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                    android.content.res.Configuration.UI_MODE_NIGHT_YES

            if (isNightMode) {
                googleMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style))
            }
        } catch (e: Exception) { }

        googleMap.uiSettings.apply {
            isZoomControlsEnabled = false
            isCompassEnabled = true
            isMyLocationButtonEnabled = true
        }
        enableMyLocation()
    }

    private fun enableMyLocation() {
        if (hasLocationPermissions()) {
            try { googleMap.isMyLocationEnabled = true }
            catch (e: SecurityException) { e.printStackTrace() }
        }
    }

    private fun playEntranceAnimation() {
        metricsCard.alpha = 0f
        controlCard.alpha = 0f
        metricsCard.translationY = 100f
        controlCard.translationY = 100f

        metricsCard.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(800)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        controlCard.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(800)
            .setStartDelay(200)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        enableMyLocation()
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        Toast.makeText(this, R.string.location_permission_required, Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadSettings(this)
    }
}