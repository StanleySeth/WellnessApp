package com.example.wellnessapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MotivationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_motivation)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔘 Initialize buttons
        val btnMotivation = findViewById<Button>(R.id.btnMotivation)
        val btnMindfulness = findViewById<Button>(R.id.btnMindfulness)
        val btnFitness = findViewById<Button>(R.id.btnFitness)
        val btnNutrition = findViewById<Button>(R.id.btnNutrition)
        val btnSleep = findViewById<Button>(R.id.btnSleep)

        // 🎯 Set click listeners
        btnMotivation.setOnClickListener {
            openDetail("Stay positive and believe in yourself. Every day is a new chance to grow and succeed.")
        }

        btnMindfulness.setOnClickListener {
            openDetail("Mindfulness helps reduce stress. Take time to breathe deeply and stay present in the moment.")
        }

        btnFitness.setOnClickListener {
            openDetail("Regular physical activity improves your health. Even 20 minutes a day can make a big difference.")
        }

        btnNutrition.setOnClickListener {
            openDetail("Healthy eating fuels your body. Focus on fruits, vegetables, and staying hydrated.")
        }

        btnSleep.setOnClickListener {
            openDetail("Good sleep is essential. Aim for 7–8 hours to restore your body and mind.")
        }
    }

    // 🚀 Function to open new screen
    private fun openDetail(message: String) {
        val intent = Intent(this, DetailActivity::class.java)
        intent.putExtra("DETAIL_TEXT", message)
        startActivity(intent)
    }
}