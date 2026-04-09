package com.example.wellnessapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val detailText = findViewById<TextView>(R.id.detailText)

        // Receive data from MotivationActivity
        val message = intent.getStringExtra("DETAIL_TEXT")

        detailText.text = message
    }
}