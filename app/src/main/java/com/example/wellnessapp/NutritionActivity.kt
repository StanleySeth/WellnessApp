package com.example.wellnessapp

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NutritionActivity : AppCompatActivity() {

    private var rewardedAd: RewardedAd? = null

    // Map CheckBox IDs to SharedPreferences keys
    private val checkboxKeys: Map<Int, String> = mapOf(
        R.id.cbWater           to "check_water",
        R.id.cbVegetables      to "check_vegetables",
        R.id.cbSugaryDrinks    to "check_no_drinks",
        R.id.cbProtein         to "check_protein",
        R.id.cbMindful         to "check_mindful",
        R.id.cbSleep           to "check_sleep"
    )

    // Bonus tips shown after a rewarded ad
    private val rewardTips = listOf(
        "💧 Hydration Hack\n\nAdd a squeeze of lemon or a few mint leaves to your water. It boosts Vitamin C, aids digestion, and makes staying hydrated feel like an actual treat — not a chore!",
        "🌈 Eat the Rainbow\n\nThe deeper and more varied the colours on your plate, the broader the range of antioxidants and phytonutrients you get. Aim for at least 3 different colours per meal.",
        "🌾 Go Whole Grain\n\nSwap refined grains for whole grains — oats, brown rice, and whole-wheat bread keep you fuller for longer and stabilise your blood sugar throughout the day.",
        "🌅 Morning Ritual\n\nDrink a full glass of water before your first coffee or meal. It rehydrates your body after sleep, kickstarts your metabolism, and reduces morning hunger pangs.",
        "🥜 Snack Smarter\n\nA small handful of almonds or walnuts provides healthy fats, protein, and minerals. It's the perfect afternoon snack that keeps energy levels stable without a sugar crash.",
        "🫒 Switch Your Oil\n\nCook with extra-virgin olive oil instead of butter or vegetable oil. Its monounsaturated fats actively support heart health and help reduce inflammation in the body.",
        "🍳 Cook More at Home\n\nHome cooking gives you full control over ingredients, portions, and quality — and studies show it leads to healthier choices and saves money too!",
        "☀️ Time Your Biggest Meal\n\nYour metabolism is most active in the middle of the day. Try making lunch your largest meal and keeping dinner lighter — your body will thank you at bedtime.",
        "🦠 Feed Your Gut\n\nFermented foods like yoghurt, kefir, kimchi, and sauerkraut nourish your gut microbiome. A thriving gut improves mood, immunity, digestion, and even the quality of your sleep.",
        "🎉 You're a Wellness Champion!\n\nEvery single healthy choice you make today is an investment in a longer, happier, and more energetic tomorrow. Keep going — the best version of you is already on the way! 💪"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nutrition)

        loadImagesWithGlide()
        loadRewardedAd(this)
        resetChecklistIfNewDay()
        restoreChecklistState()
        attachChecklistListeners()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun loadImagesWithGlide() {
        // Hero Image
        findViewById<ImageView>(R.id.ivHeroImage)?.let {
            Glide.with(this).load(R.drawable.nutrition_banner).into(it)
        }
        // Tip 1
        findViewById<ImageView>(R.id.ivTip1)?.let {
            Glide.with(this).load(R.drawable.image5).into(it)
        }
        // Tip 2
        findViewById<ImageView>(R.id.ivTip2)?.let {
            Glide.with(this).load(R.drawable.glass_of_water).into(it)
        }
        // Tip 3
        findViewById<ImageView>(R.id.ivTip3)?.let {
            Glide.with(this).load(R.drawable.image6).into(it)
        }
        // Tip 4
        findViewById<ImageView>(R.id.ivTip4)?.let {
            Glide.with(this).load(R.drawable.avoid_junk).into(it)
        }
    }

    private fun resetChecklistIfNewDay() {
        val prefs = getSharedPreferences("nutrition_checklist", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val savedDate = prefs.getString("last_saved_date", "")

        if (savedDate != today) {
            val editor = prefs.edit()
            checkboxKeys.values.forEach { key -> editor.putBoolean(key, false) }
            editor.putString("last_saved_date", today)
            editor.apply()
            Toast.makeText(this, "Your checklist has been reset for today.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun restoreChecklistState() {
        val prefs = getSharedPreferences("nutrition_checklist", Context.MODE_PRIVATE)
        checkboxKeys.forEach { (viewId, prefKey) ->
            findViewById<CheckBox>(viewId)?.isChecked = prefs.getBoolean(prefKey, false)
        }
    }

    private fun attachChecklistListeners() {
        checkboxKeys.forEach { (viewId, prefKey) ->
            findViewById<CheckBox>(viewId)?.setOnCheckedChangeListener { _, isChecked ->
                getSharedPreferences("nutrition_checklist", Context.MODE_PRIVATE)
                    .edit().putBoolean(prefKey, isChecked).apply()
                checkAllComplete()
            }
        }
    }

    private fun checkAllComplete() {
        val allDone = checkboxKeys.keys.all { viewId ->
            findViewById<CheckBox>(viewId)?.isChecked == true
        }
        if (allDone) {
            Toast.makeText(this, "🏅 Amazing! You've completed today's wellness checklist!", Toast.LENGTH_LONG).show()
        }
    }

    private fun loadRewardedAd(context: Context) {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            context,
            "ca-app-pub-5989693106677988/5901530726",
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                }
            }
        )
    }

    fun showRewardedAd(view: View) {
        if (rewardedAd != null) {
            rewardedAd?.show(this) {
                showRewardDialog()
                loadRewardedAd(this)
            }
        } else {
            Toast.makeText(this, "Ad not ready yet.", Toast.LENGTH_SHORT).show()
            loadRewardedAd(this)
        }
    }

    private fun showRewardDialog() {
        val tip = rewardTips.random()
        AlertDialog.Builder(this)
            .setTitle("🏆 Reward Unlocked!")
            .setMessage(tip)
            .setPositiveButton("Love it! 🙌") { dialog, _ -> dialog.dismiss() }
            .setNegativeButton("Get Another Tip") { dialog, _ ->
                dialog.dismiss()
                showRewardDialog()
            }
            .setCancelable(false)
            .show()
    }
}
