package com.example.wellnessapp

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class HydrationActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var progressLabel: TextView
    private lateinit var btnLogWater: Button

    private val maxGlasses = 8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_hydration)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize views
        progressBar = findViewById(R.id.progressHydration)
        progressLabel = findViewById(R.id.tvProgressLabel)
        btnLogWater = findViewById(R.id.btnLogWater)

        // Use Glide to load the hydration image safely
        val imgHydration = findViewById<ImageView>(R.id.imgHydration)
        Glide.with(this).load(R.drawable.drink_more_water).into(imgHydration)

        val prefs = getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)

        // Get saved data
        var current = prefs.getInt("water_count", 0)
        val lastTime = prefs.getLong("last_time", 0L)

        val now = System.currentTimeMillis()

        // ✅ Reset if 24 hours passed
        if (now - lastTime >= 24 * 60 * 60 * 1000) {
            current = 0
            prefs.edit()
                .putInt("water_count", current)
                .putLong("last_time", now)
                .apply()
        }

        updateUI(current)

        btnLogWater.setOnClickListener {
            if (current < maxGlasses) {
                current++

                prefs.edit()
                    .putInt("water_count", current)
                    .putLong("last_time", now)
                    .apply()

                updateUI(current)
            }
        }
    }

    private fun updateUI(count: Int) {
        progressBar.progress = count
        progressLabel.text = "$count of $maxGlasses glasses consumed"
    }
}