package com.example.wellnessapp

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class MeditationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_meditation)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Use Glide to load meditation images safely to avoid Canvas memory issues
        findViewById<ImageView>(R.id.ivMeditation1)?.let {
            Glide.with(this).load(R.drawable.meditation).into(it)
        }
        findViewById<ImageView>(R.id.ivMeditation2)?.let {
            Glide.with(this).load(R.drawable.breathing).into(it)
        }
        findViewById<ImageView>(R.id.ivMeditation3)?.let {
            Glide.with(this).load(R.drawable.mindfulness).into(it)
        }
        findViewById<ImageView>(R.id.ivMeditation4)?.let {
            Glide.with(this).load(R.drawable.relaxation).into(it)
        }
    }
}