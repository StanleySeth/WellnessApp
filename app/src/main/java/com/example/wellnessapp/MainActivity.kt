package com.example.wellnessapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

private var mInterstitialAd: InterstitialAd? = null

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
//        The above code enable us to run the code
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        MobileAds.initialize(this) {}
        val adView = findViewById<AdView>(R.id.adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        // Load the interstitial ad
        loadInterstitialAd()

//        Find buttons by use of their ID
        val healthButton = findViewById<Button>(R.id.Healthy_recipes)
        val nutritionButton = findViewById<Button>(R.id.Nutrition_advice)
        val meditationButton = findViewById<Button>(R.id.Meditation)
        val hydrationButton = findViewById<Button>(R.id.Hydration_alert)
        val exerciseButton = findViewById<Button>(R.id.Start_exercise)
        val motivationButton = findViewById<Button>(R.id.Daily_motivation)
        val goalsButton = findViewById<Button>(R.id.Weekly_goals)
        val progressButton = findViewById<Button>(R.id.Check_progress)
        val runmorebutton = findViewById<Button>(R.id.learnmore)

//        Set onClick listener to the buttons as you do the intent to the different pages/activities
        healthButton.setOnClickListener {
            val intent = Intent(applicationContext, HealthActivity::class.java)
            startActivity(intent)
            showInterstitialAd()
        }
//        =========================================
        nutritionButton.setOnClickListener {
            val intent = Intent(applicationContext, NutritionActivity::class.java)
            startActivity(intent)

        }
//        ===========================================
        meditationButton.setOnClickListener {
            val intent = Intent(applicationContext, MeditationActivity::class.java)
            startActivity(intent)
        }
//        ====================================
        hydrationButton.setOnClickListener {
            val intent = Intent(applicationContext, HydrationActivity::class.java)
            startActivity(intent)
            showInterstitialAd()
        }
//        =====================================
        exerciseButton.setOnClickListener {
            val intent = Intent(applicationContext, ExerciseActivity::class.java)
            startActivity(intent)
        }
//        =========================================
        motivationButton.setOnClickListener {
            val intent = Intent(applicationContext, MotivationActivity::class.java)
            startActivity(intent)
        }
//        =========================================
        goalsButton.setOnClickListener {
            val intent = Intent(applicationContext, WeeklyGoalsActivity::class.java)
            startActivity(intent)
            showInterstitialAd()
        }
//        ===========================================
        progressButton.setOnClickListener {
            val intent = Intent(applicationContext, ProgressActivity::class.java)
            startActivity(intent)
        }

//        Below is an implicit intent
        runmorebutton.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, "https://www.healthline.com/health/how-to-maintain-a-healthy-lifestyle".toUri())
            startActivity(intent)
        }
    }

    fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        //Requests interstitial ads
        InterstitialAd.load(
            this,
            "ca-app-pub-3940256099942544/1033173712", // Test ID
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {
                    mInterstitialAd = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    mInterstitialAd = null
                }
            }
        )
    }
    //Function checks if ad already running not to run anothet one and overlap - which is wrong
    fun showInterstitialAd() {
        if (mInterstitialAd != null) {
            mInterstitialAd?.show(this)
            mInterstitialAd = null // Reset after showing
            loadInterstitialAd() // Load the next one
        }
    }

}