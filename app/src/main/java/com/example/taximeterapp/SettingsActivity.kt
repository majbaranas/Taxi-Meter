package com.example.taximeterapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import com.example.taximeterapp.utils.LocaleHelper
import com.google.android.material.textfield.TextInputEditText
import java.io.ByteArrayOutputStream
import java.io.InputStream

class SettingsActivity : BaseActivity() {

    private lateinit var sharedPreferences: SharedPreferences

    private lateinit var ivProfilePic: ImageView
    private lateinit var btnChangePhoto: Button
    private lateinit var etFirstName: TextInputEditText
    private lateinit var etLastName: TextInputEditText
    private lateinit var etAge: TextInputEditText
    private lateinit var etLicenseType: TextInputEditText
    private lateinit var etDriverId: TextInputEditText

    private lateinit var etBaseFare: TextInputEditText
    private lateinit var etPricePerKm: TextInputEditText
    private lateinit var etPricePerMin: TextInputEditText

    private lateinit var rgLanguage: RadioGroup
    private lateinit var rbEnglish: RadioButton
    private lateinit var rbFrench: RadioButton
    private lateinit var rbArabic: RadioButton

    private lateinit var rgTheme: RadioGroup
    private lateinit var rbLight: RadioButton
    private lateinit var rbDark: RadioButton
    private lateinit var rbSystem: RadioButton

    private lateinit var btnSave: Button
    private lateinit var btnLogout: Button
    private var profileImageBase64: String? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                loadImageFromUri(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedPreferences = getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
        applySavedTheme()
        setContentView(R.layout.activity_settings)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings)

        initializeViews()
        loadSettings()
        setupListeners()
    }

    private fun applySavedTheme() {
        when (sharedPreferences.getString("theme", "system")) {
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "dark" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            "system" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    private fun initializeViews() {
        ivProfilePic = findViewById(R.id.ivProfilePic)
        btnChangePhoto = findViewById(R.id.btnChangePhoto)
        etFirstName = findViewById(R.id.etFirstName)
        etLastName = findViewById(R.id.etLastName)
        etAge = findViewById(R.id.etAge)
        etLicenseType = findViewById(R.id.etLicenseType)
        etDriverId = findViewById(R.id.etDriverId)

        etBaseFare = findViewById(R.id.etBaseFare)
        etPricePerKm = findViewById(R.id.etPricePerKm)
        etPricePerMin = findViewById(R.id.etPricePerMin)

        rgLanguage = findViewById(R.id.rgLanguage)
        rbEnglish = findViewById(R.id.rbEnglish)
        rbFrench = findViewById(R.id.rbFrench)
        rbArabic = findViewById(R.id.rbArabic)

        rgTheme = findViewById(R.id.rgTheme)
        rbLight = findViewById(R.id.rbLight)
        rbDark = findViewById(R.id.rbDark)
        rbSystem = findViewById(R.id.rbSystem)

        btnSave = findViewById(R.id.btnSave)
        btnLogout = findViewById(R.id.btnLogout)
    }

    private fun loadSettings() {
        val savedImage = sharedPreferences.getString("profileImage", null)
        if (savedImage != null) {
            profileImageBase64 = savedImage
            try {
                val bitmap = decodeBase64ToBitmap(savedImage)
                ivProfilePic.setImageBitmap(bitmap)
            } catch (e: Exception) { }
        }

        etFirstName.setText(sharedPreferences.getString("firstName", "Mohamed"))
        etLastName.setText(sharedPreferences.getString("lastName", "Alaoui"))
        etAge.setText(sharedPreferences.getInt("age", 35).toString())
        etLicenseType.setText(sharedPreferences.getString("licenseType", "Professional B"))
        etDriverId.setText(sharedPreferences.getString("driverId", "1TN34JH5678"))

        etBaseFare.setText(sharedPreferences.getFloat("baseFare", 2.5f).toString())
        etPricePerKm.setText(sharedPreferences.getFloat("pricePerKm", 1.5f).toString())
        etPricePerMin.setText(sharedPreferences.getFloat("pricePerMin", 0.5f).toString())

        when (sharedPreferences.getString("language", "en")) {
            "en" -> rbEnglish.isChecked = true
            "fr" -> rbFrench.isChecked = true
            "ar" -> rbArabic.isChecked = true
        }

        when (sharedPreferences.getString("theme", "system")) {
            "light" -> rbLight.isChecked = true
            "dark" -> rbDark.isChecked = true
            "system" -> rbSystem.isChecked = true
        }
    }

    private fun setupListeners() {
        btnChangePhoto.setOnClickListener {
            openImagePicker()
        }

        btnSave.setOnClickListener {
            saveSettings()
        }

        btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        rgLanguage.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbEnglish -> changeLanguage("en")
                R.id.rbFrench -> changeLanguage("fr")
                R.id.rbArabic -> changeLanguage("ar")
            }
        }

        rgTheme.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbLight -> changeTheme("light")
                R.id.rbDark -> changeTheme("dark")
                R.id.rbSystem -> changeTheme("system")
            }
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher.launch(intent)
    }

    private fun loadImageFromUri(uri: Uri) {
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val resizedBitmap = resizeBitmap(bitmap, 400, 400)
            profileImageBase64 = encodeBitmapToBase64(resizedBitmap)
            ivProfilePic.setImageBitmap(resizedBitmap)
            Toast.makeText(this, getString(R.string.photo_updated), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.error_loading_image), Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveSettings() {
        try {
            val editor = sharedPreferences.edit()

            if (profileImageBase64 != null) {
                editor.putString("profileImage", profileImageBase64)
            }

            editor.putString("firstName", etFirstName.text.toString())
            editor.putString("lastName", etLastName.text.toString())
            editor.putInt("age", etAge.text.toString().toIntOrNull() ?: 35)
            editor.putString("licenseType", etLicenseType.text.toString())
            editor.putString("driverId", etDriverId.text.toString())

            editor.putFloat("baseFare", etBaseFare.text.toString().toFloatOrNull() ?: 2.5f)
            editor.putFloat("pricePerKm", etPricePerKm.text.toString().toFloatOrNull() ?: 1.5f)
            editor.putFloat("pricePerMin", etPricePerMin.text.toString().toFloatOrNull() ?: 0.5f)

            editor.apply()

            Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.error_saving), Toast.LENGTH_SHORT).show()
        }
    }

    private fun changeLanguage(languageCode: String) {
        val prefs = getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
        prefs.edit().putString("language", languageCode).apply()

        // Apply language using LocaleHelper
        LocaleHelper.setLanguage(this, languageCode)

        // Restart app to apply language everywhere
        Toast.makeText(this, getString(R.string.language_changed), Toast.LENGTH_SHORT).show()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        // Check if logged in, go to MainActivity instead
        if (prefs.getBoolean("isLoggedIn", false)) {
            intent.setClass(this, MainActivity::class.java)
        }
        startActivity(intent)
        finish()
    }

    private fun changeTheme(theme: String) {
        sharedPreferences.edit().putString("theme", theme).apply()
        when (theme) {
            "light" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            "dark" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            "system" -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.logout))
            .setMessage(getString(R.string.logout_confirm))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                performLogout()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun performLogout() {
        sharedPreferences.edit().putBoolean("isLoggedIn", false).apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val ratioBitmap = width.toFloat() / height.toFloat()
        val ratioMax = maxWidth.toFloat() / maxHeight.toFloat()
        var finalWidth = maxWidth
        var finalHeight = maxHeight
        if (ratioMax > ratioBitmap) {
            finalWidth = (maxHeight.toFloat() * ratioBitmap).toInt()
        } else {
            finalHeight = (maxWidth.toFloat() / ratioBitmap).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true)
    }

    private fun encodeBitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun decodeBase64ToBitmap(base64String: String): Bitmap {
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    companion object {
        fun getDriverInfo(context: Context): Map<String, String> {
            val prefs = context.getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
            return mapOf(
                "firstName" to (prefs.getString("firstName", "Mohamed") ?: "Mohamed"),
                "lastName" to (prefs.getString("lastName", "Alaoui") ?: "Alaoui"),
                "age" to prefs.getInt("age", 35).toString(),
                "licenseType" to (prefs.getString("licenseType", "Professional B") ?: "Professional B"),
                "driverId" to (prefs.getString("driverId", "1TN34JH5678") ?: "1TN34JH5678"),
                "profileImage" to (prefs.getString("profileImage", "") ?: "")
            )
        }

        fun getFareSettings(context: Context): Map<String, Float> {
            val prefs = context.getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
            return mapOf(
                "baseFare" to prefs.getFloat("baseFare", 2.5f),
                "pricePerKm" to prefs.getFloat("pricePerKm", 1.5f),
                "pricePerMin" to prefs.getFloat("pricePerMin", 0.5f)
            )
        }
    }
}