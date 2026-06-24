package com.example.maharshtraazan

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class SplashActivity : AppCompatActivity() {

    private val SPLASH_DELAY = 5000L // 5 seconds for beautiful animation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Hide the action bar for full screen experience
        supportActionBar?.hide()

        // Start Islamic pattern animations
        startIslamicAnimations()

        // Animate the Azan voice
        animateAzanVoice()

        // Animate the quote
        animateQuote()

        // Navigate to MainActivity after 4 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Close splash activity so user can't go back to it
        }, SPLASH_DELAY)
    }

    private fun startIslamicAnimations() {
        try {
            // Get simple pattern views
            val pattern1 = findViewById<ImageView>(R.id.pattern_1) // Crescent
            val pattern2 = findViewById<ImageView>(R.id.pattern_2) // Dots

            // Load gentle animations
            val gentleRotateAnimation = AnimationUtils.loadAnimation(this, R.anim.rotate_slow)
            val gentlePulseAnimation = AnimationUtils.loadAnimation(this, R.anim.rotate_reverse)

            // Apply gentle animations
            pattern1.startAnimation(gentleRotateAnimation) // Gentle rotating crescent
            pattern2.startAnimation(gentlePulseAnimation)   // Gentle pulsing dots
        } catch (e: Exception) {
            // Handle animation errors gracefully
            e.printStackTrace()
        }
    }

    private fun animateAzanVoice() {
        try {
            // Animate premium gold lines with elegant timing
            val lines = listOf(
                findViewById<View>(R.id.freq_bar_1),
                findViewById<View>(R.id.freq_bar_2),
                findViewById<View>(R.id.freq_bar_3),
                findViewById<View>(R.id.freq_bar_4),
                findViewById<View>(R.id.freq_bar_5),
                findViewById<View>(R.id.freq_bar_6),
                findViewById<View>(R.id.freq_bar_7),
                findViewById<View>(R.id.freq_bar_8),
                findViewById<View>(R.id.freq_bar_9),
                findViewById<View>(R.id.freq_bar_10)
            )

            // Apply elegant wave-like animations to each line
            lines.forEachIndexed { index, line ->
                val animationDuration = Random.nextLong(600, 1200) // Slower, more elegant
                val startDelay = index * 100L // Sequential wave effect
                val scaleY = Random.nextFloat() * 0.8f + 0.4f // More subtle scaling
                val alpha = Random.nextFloat() * 0.4f + 0.6f // Gentle alpha changes

                line.animate()
                    .scaleY(scaleY)
                    .alpha(alpha)
                    .setDuration(animationDuration)
                    .setStartDelay(startDelay)
                    .withEndAction {
                        // Create continuous elegant animation loop
                        animateLineContinuously(line)
                    }
                    .start()
            }
        } catch (e: Exception) {
            // Handle animation errors gracefully
            e.printStackTrace()
        }
    }

    private fun animateLineContinuously(line: View) {
        val animationDuration = Random.nextLong(800, 1500) // Slower, more premium feel
        val scaleY = Random.nextFloat() * 0.6f + 0.5f // Subtle scaling
        val alpha = Random.nextFloat() * 0.3f + 0.7f // Gentle alpha changes

        line.animate()
            .scaleY(scaleY)
            .alpha(alpha)
            .setDuration(animationDuration)
            .withEndAction {
                // Continue the elegant loop
                animateLineContinuously(line)
            }
            .start()
    }

    private fun animateQuote() {
        try {
            val quote = findViewById<TextView>(R.id.splash_quote)
            val fadeInUpAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
            quote.startAnimation(fadeInUpAnimation)
        } catch (e: Exception) {
            // Handle animation errors gracefully
            e.printStackTrace()
        }
    }
}
