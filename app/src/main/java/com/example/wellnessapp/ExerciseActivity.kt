package com.example.wellnessapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ExerciseActivity : AppCompatActivity() {

    private lateinit var progressExercise: ProgressBar
    private lateinit var tvProgressLabel: TextView
    private lateinit var btnLogExercise: Button
    private lateinit var btnCheckProgress: Button
    private var currentProgress = 0
    private val maxProgress = 30

    private val resetHandler = Handler(Looper.getMainLooper())
    private val twentyFourHoursMillis = 24 * 60 * 60 * 1000L

    private val resetRunnable = Runnable {
        resetProgress()
        scheduleReset()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exercise)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Wire up views
        progressExercise  = findViewById(R.id.progressExercise)
        tvProgressLabel   = findViewById(R.id.tvProgressLabel)
        btnLogExercise    = findViewById(R.id.btnLogExercise)
        btnCheckProgress  = findViewById(R.id.btnCheckProgress) // new button in XML

        // Set initial state
        progressExercise.max      = maxProgress
        progressExercise.progress = currentProgress
        tvProgressLabel.text      = "$currentProgress of $maxProgress minutes completed"

        // Log exercise button
        btnLogExercise.setOnClickListener {
            if (currentProgress < maxProgress) {
                currentProgress += 5
                progressExercise.progress = currentProgress
                tvProgressLabel.text = "$currentProgress of $maxProgress minutes completed"

                if (currentProgress >= maxProgress) {
                    btnLogExercise.isEnabled = false
                    btnLogExercise.text      = "Goal Reached! 🎉"
                    tvProgressLabel.text     = "Daily goal completed!"
                }
            }
        }

        // Check Progress button — navigates to ProgressActivity with current data
        btnCheckProgress.setOnClickListener {
            val intent = Intent(this, ProgressActivity::class.java).apply {
                putExtra("CURRENT_PROGRESS", currentProgress)
                putExtra("MAX_PROGRESS", maxProgress)
                putExtra("GOAL_REACHED", currentProgress >= maxProgress)
            }
            startActivity(intent)
        }

        scheduleReset()
    }

    private fun scheduleReset() {
        resetHandler.postDelayed(resetRunnable, twentyFourHoursMillis)
    }

    private fun resetProgress() {
        currentProgress               = 0
        progressExercise.progress     = 0
        tvProgressLabel.text          = "$currentProgress of $maxProgress minutes completed"
        btnLogExercise.isEnabled      = true
        btnLogExercise.text           = "Log Exercise Session"
    }

//    onDestroy() Cleanup

    override fun onDestroy() {
        super.onDestroy()
        resetHandler.removeCallbacks(resetRunnable)
    }
}