package com.example.taximeterapp

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.taximeterapp.model.DriverInfo
import com.example.taximeterapp.utils.QRCodeGenerator

class DriverProfileActivity : AppCompatActivity() {

    private lateinit var ivProfilePic: ImageView
    private lateinit var tvDriverName: TextView
    private lateinit var tvDriverAge: TextView
    private lateinit var tvDriverLicense: TextView
    private lateinit var btnShowQR: Button
    private lateinit var ivQRCode: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driver_profile)

        // Setup action bar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.driver_profile)

        // Initialize views
        ivProfilePic = findViewById(R.id.ivProfilePic)
        tvDriverName = findViewById(R.id.tvDriverName)
        tvDriverAge = findViewById(R.id.tvDriverAge)
        tvDriverLicense = findViewById(R.id.tvDriverLicense)
        btnShowQR = findViewById(R.id.btnShowQR)
        ivQRCode = findViewById(R.id.ivQRCode)

        // Load driver information from settings
        loadDriverInfo()

        // Setup QR code button
        btnShowQR.setOnClickListener {
            if (ivQRCode.visibility == View.GONE) {
                showQRCode()
            } else {
                hideQRCode()
            }
        }
    }

    private fun loadDriverInfo() {
        val driverData = SettingsActivity.getDriverInfo(this)

        // Set driver information
        tvDriverName.text = "${driverData["firstName"]} ${driverData["lastName"]}"

        tvDriverName.text = "${driverData["firstName"]} ${driverData["lastName"]}"
        tvDriverAge.text = driverData["age"]
        tvDriverLicense.text = driverData["licenseType"]

        // Load profile picture if exists
        val profileImageBase64 = driverData["profileImage"]
        if (!profileImageBase64.isNullOrEmpty()) {
            try {
                val bitmap = decodeBase64ToBitmap(profileImageBase64)
                ivProfilePic.setImageBitmap(bitmap)
            } catch (e: Exception) {
                // Keep default image
            }
        }
    }

    private fun showQRCode() {
        val driverData = SettingsActivity.getDriverInfo(this)

        val driverInfo = DriverInfo(
            name = driverData["firstName"] ?: "Mohamed",
            surname = driverData["lastName"] ?: "Alaoui",
            age = driverData["age"]?.toIntOrNull() ?: 35,
            licenseType = driverData["licenseType"] ?: "Professional B",
            id = driverData["driverId"] ?: "T12345678"
        )

        val qrContent = driverInfo.toQRString()
        val qrBitmap = QRCodeGenerator.generateQRCode(qrContent, 500, 500)

        qrBitmap?.let {
            ivQRCode.setImageBitmap(it)
            ivQRCode.visibility = View.VISIBLE
            btnShowQR.text = getString(R.string.hide_qr)
        }
    }

    private fun hideQRCode() {
        ivQRCode.visibility = View.GONE
        btnShowQR.text = getString(R.string.show_qr)
    }

    private fun decodeBase64ToBitmap(base64String: String): Bitmap {
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}