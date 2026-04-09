package com.example.wellnessapp

import android.animation.ObjectAnimator
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.CheckBox
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class WeeklyGoalsActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME       = "WeeklyGoalsPrefs"
        private const val KEY_GOAL_1       = "goal_exercise"
        private const val KEY_GOAL_2       = "goal_water"
        private const val KEY_GOAL_3       = "goal_sleep"
        private const val KEY_GOAL_4       = "goal_meditation"
        private const val KEY_TIMESTAMP    = "weekly_timestamp"
        private const val SEVEN_DAYS_MS    = 7 * 24 * 60 * 60 * 1000L
    }

    // ── Views ──────────────────────────────────────────────────────────────
    private lateinit var checkGoal1: CheckBox
    private lateinit var checkGoal2: CheckBox
    private lateinit var checkGoal3: CheckBox
    private lateinit var checkGoal4: CheckBox

    private lateinit var progressGoal1: ProgressBar
    private lateinit var progressGoal2: ProgressBar
    private lateinit var progressGoal3: ProgressBar
    private lateinit var progressGoal4: ProgressBar
    private lateinit var overallWeeklyProgressBar: ProgressBar

    private lateinit var tvStatusGoal1: TextView
    private lateinit var tvStatusGoal2: TextView
    private lateinit var tvStatusGoal3: TextView
    private lateinit var tvStatusGoal4: TextView
    private lateinit var tvOverallWeeklyPercent: TextView
    private lateinit var tvWeeklySummary: TextView
    private lateinit var tvResetCountdown: TextView

    private lateinit var btnTrackProgress: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_weekly_goals)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        loadAndApplyState()
        attachListeners()
    }

    // ── Bind all views ─────────────────────────────────────────────────────
    private fun bindViews() {
        checkGoal1 = findViewById(R.id.checkGoal1)
        checkGoal2 = findViewById(R.id.checkGoal2)
        checkGoal3 = findViewById(R.id.checkGoal3)
        checkGoal4 = findViewById(R.id.checkGoal4)

        progressGoal1 = findViewById(R.id.progressGoal1)
        progressGoal2 = findViewById(R.id.progressGoal2)
        progressGoal3 = findViewById(R.id.progressGoal3)
        progressGoal4 = findViewById(R.id.progressGoal4)
        overallWeeklyProgressBar = findViewById(R.id.overallWeeklyProgressBar)

        tvStatusGoal1          = findViewById(R.id.tvStatusGoal1)
        tvStatusGoal2          = findViewById(R.id.tvStatusGoal2)
        tvStatusGoal3          = findViewById(R.id.tvStatusGoal3)
        tvStatusGoal4          = findViewById(R.id.tvStatusGoal4)
        tvOverallWeeklyPercent = findViewById(R.id.tvOverallWeeklyPercent)
        tvWeeklySummary        = findViewById(R.id.tvWeeklySummary)
        tvResetCountdown       = findViewById(R.id.tvResetCountdown)

        btnTrackProgress = findViewById(R.id.btnTrackProgress)
    }

    // ── Load saved state and handle weekly reset ───────────────────────────
    private fun loadAndApplyState() {
        val prefs     = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val now       = System.currentTimeMillis()
        val lastSave  = prefs.getLong(KEY_TIMESTAMP, 0L)
        val elapsed   = now - lastSave

        if (elapsed >= SEVEN_DAYS_MS || lastSave == 0L) {
            // Week has passed — wipe all goal states
            prefs.edit().apply {
                putBoolean(KEY_GOAL_1, false)
                putBoolean(KEY_GOAL_2, false)
                putBoolean(KEY_GOAL_3, false)
                putBoolean(KEY_GOAL_4, false)
                putLong(KEY_TIMESTAMP, now)
                apply()
            }

            checkGoal1.isChecked = false
            checkGoal2.isChecked = false
            checkGoal3.isChecked = false
            checkGoal4.isChecked = false

        } else {
            // Restore persisted checkboxes
            checkGoal1.isChecked = prefs.getBoolean(KEY_GOAL_1, false)
            checkGoal2.isChecked = prefs.getBoolean(KEY_GOAL_2, false)
            checkGoal3.isChecked = prefs.getBoolean(KEY_GOAL_3, false)
            checkGoal4.isChecked = prefs.getBoolean(KEY_GOAL_4, false)
        }

        // Animate individual goal progress bars on load
        animateBar(progressGoal1, 71)
        animateBar(progressGoal2, 86)
        animateBar(progressGoal3, 43)
        animateBar(progressGoal4, 29)

        // Show time left until the week resets
        showResetCountdown(lastSave, elapsed)

        // Refresh all dynamic UI based on restored state
        updateAllGoalCards()
        updateOverallProgress(animate = true)
    }

    // ── Checkbox and button listeners ──────────────────────────────────────
    private fun attachListeners() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        fun saveAndRefresh(key: String, checked: Boolean) {
            prefs.edit().putBoolean(key, checked).apply()
            updateAllGoalCards()
            updateOverallProgress(animate = false)
        }

        checkGoal1.setOnCheckedChangeListener { _, checked -> saveAndRefresh(KEY_GOAL_1, checked) }
        checkGoal2.setOnCheckedChangeListener { _, checked -> saveAndRefresh(KEY_GOAL_2, checked) }
        checkGoal3.setOnCheckedChangeListener { _, checked -> saveAndRefresh(KEY_GOAL_3, checked) }
        checkGoal4.setOnCheckedChangeListener { _, checked -> saveAndRefresh(KEY_GOAL_4, checked) }

        btnTrackProgress.setOnClickListener {
            val intent = Intent(this, ProgressActivity::class.java).apply {
                putExtra("goal1", checkGoal1.isChecked)
                putExtra("goal2", checkGoal2.isChecked)
                putExtra("goal3", checkGoal3.isChecked)
                putExtra("goal4", checkGoal4.isChecked)
            }
            startActivity(intent)
        }
    }

    // ── Update each goal card label and progress bar colour ────────────────
    private fun updateAllGoalCards() {
        updateGoalCard(checkGoal1, progressGoal1, tvStatusGoal1, "5 of 7 days")
        updateGoalCard(checkGoal2, progressGoal2, tvStatusGoal2, "6 of 7 days")
        updateGoalCard(checkGoal3, progressGoal3, tvStatusGoal3, "3 of 7 days")
        updateGoalCard(checkGoal4, progressGoal4, tvStatusGoal4, "2 of 7 days")
    }

    private fun updateGoalCard(
        check: CheckBox,
        bar: ProgressBar,
        tvStatus: TextView,
        daysText: String
    ) {
        val achieved = check.isChecked

        // Swap bar colour: green when achieved, blue otherwise
        val color = if (achieved)
            ContextCompat.getColor(this, android.R.color.holo_green_dark)
        else
            ContextCompat.getColor(this, R.color.blue_primary)

        bar.progressTintList = ColorStateList.valueOf(color)

        // Status label
        tvStatus.text = if (achieved) "✅ Achieved — $daysText" else "⏳ $daysText"
        tvStatus.setTextColor(
            if (achieved) color else ContextCompat.getColor(this, R.color.gray_text)
        )
    }

    // ── Recalculate and animate the overall progress bar ──────────────────
    private fun updateOverallProgress(animate: Boolean) {
        val achieved = listOf(checkGoal1, checkGoal2, checkGoal3, checkGoal4)
            .count { it.isChecked }

        val percent = (achieved * 100) / 4

        if (animate) {
            animateBar(overallWeeklyProgressBar, percent)
        } else {
            overallWeeklyProgressBar.progress = percent
        }

        // Colour the overall bar
        val overallColor = when (achieved) {
            4    -> ContextCompat.getColor(this, android.R.color.holo_green_dark)
            0    -> ContextCompat.getColor(this, android.R.color.darker_gray)
            else -> ContextCompat.getColor(this, R.color.blue_primary)
        }
        overallWeeklyProgressBar.progressTintList = ColorStateList.valueOf(overallColor)

        tvOverallWeeklyPercent.text = "$achieved of 4 goals achieved ($percent%)"

        tvWeeklySummary.text = when (achieved) {
            4    -> "🏆 Incredible! You completed ALL your weekly goals!"
            3    -> "🔥 So close! Just 1 goal left — finish strong!"
            2    -> "👍 Halfway there! Keep the momentum going."
            1    -> "💪 Great start! 3 more goals to crush this week."
            else -> "✅ Check off goals above as you complete them!"
        }
    }

    // ── Smooth bar animation helper ────────────────────────────────────────
    private fun animateBar(bar: ProgressBar, targetProgress: Int) {
        bar.progress = 0
        Handler(Looper.getMainLooper()).postDelayed({
            ObjectAnimator.ofInt(bar, "progress", 0, targetProgress).apply {
                duration     = 900L
                interpolator = DecelerateInterpolator()
                start()
            }
        }, 300L)
    }

    // ── Countdown until the weekly reset ──────────────────────────────────
    private fun showResetCountdown(lastSave: Long, elapsed: Long) {
        if (lastSave == 0L || elapsed >= SEVEN_DAYS_MS) {
            tvResetCountdown.text = "🔄 Goals were reset — fresh week ahead!"
            return
        }
        val remaining   = SEVEN_DAYS_MS - elapsed
        val days        = (remaining / (1000 * 60 * 60 * 24)).toInt()
        val hours       = ((remaining % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)).toInt()
        val minutes     = ((remaining % (1000 * 60 * 60)) / (1000 * 60)).toInt()
        tvResetCountdown.text = "⏰ Weekly reset in ${days}d ${hours}h ${minutes}m"
    }
}
