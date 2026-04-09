package com.example.wellnessapp

import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProgressActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME       = "WellnessPrefs"
        private const val KEY_PROGRESS     = "saved_progress"
        private const val KEY_MAX          = "saved_max"
        private const val KEY_GOAL_REACHED = "saved_goal_reached"
        private const val KEY_TIMESTAMP    = "saved_timestamp"
        private const val TWENTY_FOUR_HOURS = 24 * 60 * 60 * 1000L  // ms
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_progress)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ── SharedPreferences ──────────────────────────────────────────────
        val prefs    = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val now      = System.currentTimeMillis()
        val lastSave = prefs.getLong(KEY_TIMESTAMP, 0L)
        val elapsed  = now - lastSave

        // Decide whether to use incoming intent data or saved data
        val currentProgress: Int
        val maxProgress: Int
        val goalReached: Boolean

        val incomingProgress = intent.getIntExtra("CURRENT_PROGRESS", -1)

        if (incomingProgress >= 0) {
            // Fresh data arriving from ExerciseActivity — save it
            currentProgress = incomingProgress
            maxProgress     = intent.getIntExtra("MAX_PROGRESS", 30)
            goalReached     = intent.getBooleanExtra("GOAL_REACHED", false)

            prefs.edit()
                .putInt(KEY_PROGRESS,     currentProgress)
                .putInt(KEY_MAX,          maxProgress)
                .putBoolean(KEY_GOAL_REACHED, goalReached)
                .putLong(KEY_TIMESTAMP,   now)
                .apply()

        } else if (elapsed < TWENTY_FOUR_HOURS && lastSave != 0L) {
            // Within 24 hrs — restore saved data
            currentProgress = prefs.getInt(KEY_PROGRESS, 0)
            maxProgress     = prefs.getInt(KEY_MAX, 30)
            goalReached     = prefs.getBoolean(KEY_GOAL_REACHED, false)

        } else {
            // 24 hrs have passed — reset everything
            currentProgress = 0
            maxProgress     = prefs.getInt(KEY_MAX, 30)   // keep the goal target
            goalReached     = false

            prefs.edit()
                .putInt(KEY_PROGRESS, 0)
                .putBoolean(KEY_GOAL_REACHED, false)
                .putLong(KEY_TIMESTAMP, now)
                .apply()
        }

        // ── Wire up views ──────────────────────────────────────────────────
        val progressBar   = findViewById<ProgressBar>(R.id.progressBarDetail)
        val tvStatus      = findViewById<TextView>(R.id.tvProgressStatus)
        val tvMinutes     = findViewById<TextView>(R.id.tvMinutesDetail)
        val tvGoalMessage = findViewById<TextView>(R.id.tvGoalMessage)
        val tvPercentage  = findViewById<TextView>(R.id.tvPercentage)
        val btnBack       = findViewById<Button>(R.id.btnBackToExercise)

        // ── Configure progress bar ─────────────────────────────────────────
        progressBar.max      = maxProgress
        progressBar.progress = 0   // start at 0 so animation is visible

        val percentage = if (maxProgress > 0)
            ((currentProgress.toFloat() / maxProgress) * 100).toInt() else 0

        // Colour the bar: green if done, blue if in progress, grey if empty
        val barColor = when {
            goalReached          -> ContextCompat.getColor(this, android.R.color.holo_green_dark)
            currentProgress == 0 -> ContextCompat.getColor(this, android.R.color.darker_gray)
            else                 -> 0xFF150AC8.toInt()
        }
        progressBar.progressTintList =
            android.content.res.ColorStateList.valueOf(barColor)

        // ── Animate the bar filling up over 1 second ───────────────────────
        Handler(Looper.getMainLooper()).postDelayed({
            ObjectAnimator.ofInt(progressBar, "progress", 0, currentProgress).apply {
                duration   = 1000          // 1 second fill animation
                interpolator = android.view.animation.DecelerateInterpolator()
                start()
            }
        }, 300) // slight delay so the user sees it move from 0

        // ── Populate text views ────────────────────────────────────────────
        tvMinutes.text    = "$currentProgress / $maxProgress minutes"
        tvPercentage.text = "$percentage% of daily goal"

        tvStatus.text = when {
            goalReached          -> "Status: ✅ Goal Completed!"
            currentProgress == 0 -> "Status: ⏳ Not started yet"
            else                 -> "Status: 🔥 In Progress"
        }

        tvGoalMessage.text = when {
            goalReached      -> "Amazing work! You've hit your daily exercise goal! 🎉"
            percentage >= 50 -> "Halfway there! Keep pushing! 💪"
            else             -> "Every minute counts — keep going! 🏃"
        }

        // ── Show time remaining until reset ───────────────────────────────
        if (lastSave != 0L && elapsed < TWENTY_FOUR_HOURS) {
            val remaining    = TWENTY_FOUR_HOURS - elapsed
            val hoursLeft    = (remaining / (1000 * 60 * 60)).toInt()
            val minutesLeft  = ((remaining % (1000 * 60 * 60)) / (1000 * 60)).toInt()
            tvGoalMessage.append("\n\n⏰ Resets in ${hoursLeft}h ${minutesLeft}m")
        } else if (elapsed >= TWENTY_FOUR_HOURS) {
            tvGoalMessage.append("\n\n🔄 Progress was reset — new day, new goals!")
        }

        // ── Back button ────────────────────────────────────────────────────
        btnBack.setOnClickListener { finish() }
    }
}