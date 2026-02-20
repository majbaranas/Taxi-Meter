package com.example.taximeterapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : BaseActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        applyTheme()
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
        if (prefs.getBoolean("isLoggedIn", false)) {
            navigateToMain()
            return
        }

        setContentView(R.layout.activity_login)
        supportActionBar?.hide()

        initializeViews()
        setupListeners()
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
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener {
            performLogin()
        }
    }

    private fun performLogin() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = getString(R.string.name_required)
            etName.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = getString(R.string.email_required)
            etEmail.requestFocus()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.email_invalid)
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty() || password.length < 4) {
            etPassword.error = getString(R.string.password_required)
            etPassword.requestFocus()
            return
        }

        val prefs = getSharedPreferences("TaxiMeterSettings", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("isLoggedIn", true)
            putString("driverName", name)
            putString("driverEmail", email)

            val nameParts = name.split(" ", limit = 2)
            putString("firstName", nameParts.getOrNull(0) ?: name)
            putString("lastName", nameParts.getOrNull(1) ?: "")
            apply()
        }

        Toast.makeText(this, getString(R.string.welcome, name), Toast.LENGTH_SHORT).show()
        navigateToMain()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}