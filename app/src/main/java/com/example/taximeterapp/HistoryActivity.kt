package com.example.taximeterapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taximeterapp.adapter.RideHistoryAdapter
import com.example.taximeterapp.utils.RideHistoryManager

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvHistory: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var tvTotalRides: TextView
    private lateinit var tvTotalFare: TextView
    private lateinit var btnClearHistory: Button
    private lateinit var btnDeleteSelected: Button
    private lateinit var adapter: RideHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ride History"

        initializeViews()
        loadHistory()
        setupListeners()
    }

    private fun initializeViews() {
        rvHistory = findViewById(R.id.rvHistory)
        emptyState = findViewById(R.id.emptyState)
        tvTotalRides = findViewById(R.id.tvTotalRides)
        tvTotalFare = findViewById(R.id.tvTotalFare)
        btnClearHistory = findViewById(R.id.btnClearHistory)

        // Add a new delete button in your layout and link here
        btnDeleteSelected = findViewById(R.id.btnDeleteSelected)
        btnDeleteSelected.visibility = View.GONE

        rvHistory.layoutManager = LinearLayoutManager(this)
        adapter = RideHistoryAdapter(emptyList()) { selectedCount ->
            btnDeleteSelected.visibility = if (selectedCount > 0) View.VISIBLE else View.GONE
        }
        rvHistory.adapter = adapter
    }

    private fun loadHistory() {
        val rides = RideHistoryManager.getAllRides(this)
        val stats = RideHistoryManager.getTotalStats(this)

        if (rides.isEmpty()) {
            rvHistory.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
            btnClearHistory.isEnabled = false
            btnDeleteSelected.visibility = View.GONE
        } else {
            rvHistory.visibility = View.VISIBLE
            emptyState.visibility = View.GONE
            btnClearHistory.isEnabled = true
            adapter.updateRides(rides)
        }

        tvTotalRides.text = stats["totalRides"]
        tvTotalFare.text = stats["totalFare"]
    }

    private fun setupListeners() {
        btnClearHistory.setOnClickListener {
            showClearConfirmation()
        }

        btnDeleteSelected.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun showClearConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Clear History")
            .setMessage("Are you sure you want to delete all ride history?")
            .setPositiveButton("Yes") { _, _ ->
                RideHistoryManager.clearHistory(this)
                loadHistory()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Selected Rides")
            .setMessage("Are you sure you want to delete selected rides?")
            .setPositiveButton("Yes") { _, _ ->
                val selectedRides = adapter.getSelectedRides()
                RideHistoryManager.deleteRides(this, selectedRides)
                adapter.clearSelection()
                loadHistory()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
