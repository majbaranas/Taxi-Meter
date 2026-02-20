package com.example.taximeterapp

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.taximeterapp.utils.LocaleHelper

/**
 * Base Activity that applies language to all screens
 * All activities should extend this instead of AppCompatActivity
 */
open class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Apply language on every activity creation
        LocaleHelper.onAttach(this)
    }
}