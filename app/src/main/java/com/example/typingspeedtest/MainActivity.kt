package com.example.typingspeedtest // Make sure this matches your package name

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    // UI elements for the typing screen
    private lateinit var tvTimer: TextView
    private lateinit var tvParagraph: TextView
    private lateinit var etUserInput: EditText
    private lateinit var btnDone: Button

    // UI elements for the results screen
    private lateinit var tvWpmResult: TextView
    private lateinit var tvAccuracyResult: TextView
    private lateinit var btnReset: Button
    private lateinit var tvOriginalParagraphResult: TextView
    private lateinit var tvYourTypingResult: TextView

    // Layout containers
    private lateinit var typingLayout: LinearLayout
    private lateinit var resultsLayout: LinearLayout

    private var countDownTimer: CountDownTimer? = null
    private var isTestRunning = false
    private val totalTestTime: Long = 60000
    private var timeRemaining: Long = totalTestTime

    private val paragraphs = listOf(
        "The quick brown fox jumps over the lazy dog. This sentence contains every letter of the alphabet.",
        "Never underestimate the power of a good book. It can transport you to new worlds and broaden your horizons.",
        "The sun always shines brightest after the rain. Remember that challenges are temporary and new opportunities will come.",
        "Technology has revolutionized the way we live and work. From communication to entertainment, its impact is undeniable."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize all UI elements from the XML
        initializeViews()

        // Set click listeners for the buttons
        btnReset.setOnClickListener {
            resetTest()
        }

        btnDone.setOnClickListener {
            // The Done button now simply shows the results.
            // The test is already finished at this point.
            showResults()
        }

        etUserInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            // This is the correct place for onTextChanged
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!isTestRunning && s.toString().isNotEmpty()) {
                    startTest()
                }
            }

            // This is the correct place for afterTextChanged
            override fun afterTextChanged(s: Editable?) {
                // FIX: This logic is improved to be more reliable.
                if (!isTestRunning) return // Don't do anything if the test is already over

                val typedText = s.toString()
                val paragraphText = tvParagraph.text.toString()

                // If the user has typed the full paragraph
                if (typedText.length >= paragraphText.length) {
                    finishTest() // Immediately stop the timer and the test
                    btnDone.visibility = View.VISIBLE // Show the Done button
                }
            }
        })

        resetTest()
    }

    private fun initializeViews() {
        typingLayout = findViewById(R.id.typingLayout)
        resultsLayout = findViewById(R.id.resultsLayout)
        tvTimer = findViewById(R.id.tvTimer)
        tvParagraph = findViewById(R.id.tvParagraph)
        etUserInput = findViewById(R.id.etUserInput)
        btnDone = findViewById(R.id.btnDone)
        tvWpmResult = findViewById(R.id.tvWpmResult)
        tvAccuracyResult = findViewById(R.id.tvAccuracyResult)
        btnReset = findViewById(R.id.btnReset)
        tvOriginalParagraphResult = findViewById(R.id.tvOriginalParagraphResult)
        tvYourTypingResult = findViewById(R.id.tvYourTypingResult)
    }

    private fun startTest() {
        isTestRunning = true
        countDownTimer = object : CountDownTimer(timeRemaining, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeRemaining = millisUntilFinished
                tvTimer.text = "Time: ${millisUntilFinished / 1000}s"
            }

            // This is the correct place for onFinish
            override fun onFinish() {
                tvTimer.text = "Time: 0s"
                finishTest()
                // FIX: Directly show results when time runs out.
                showResults()
            }
        }.start()
    }

    private fun finishTest() {
        if (!isTestRunning) return
        isTestRunning = false
        countDownTimer?.cancel()
        etUserInput.isEnabled = false // Disable further typing
    }

    private fun showResults() {
        val typedText = etUserInput.text.toString()
        val originalText = tvParagraph.text.toString()

        val accuracy = calculateAccuracy(originalText, typedText)
        tvAccuracyResult.text = "Accuracy:\n$accuracy%"

        val timeElapsedInMinutes = (totalTestTime - timeRemaining) / 60000.0
        val wpm = if (timeElapsedInMinutes > 0) {
            val wordCount = typedText.length / 5.0
            (wordCount / timeElapsedInMinutes).roundToInt()
        } else {
            // If no time has passed, WPM is effectively infinite, but 0 is a safe display value.
            typedText.length / 5 * 60
        }
        tvWpmResult.text = "WPM:\n$wpm"

        tvOriginalParagraphResult.text = originalText
        tvYourTypingResult.text = typedText

        typingLayout.visibility = View.GONE
        resultsLayout.visibility = View.VISIBLE
    }

    private fun calculateAccuracy(original: String, typed: String): Int {
        var correctChars = 0
        val minLength = minOf(original.length, typed.length)
        for (i in 0 until minLength) {
            if (original[i] == typed[i]) {
                correctChars++
            }
        }
        return if (typed.isNotEmpty()) {
            (correctChars.toDouble() / typed.length * 100).roundToInt()
        } else {
            0
        }
    }

    private fun resetTest() {
        countDownTimer?.cancel()
        isTestRunning = false
        timeRemaining = totalTestTime

        typingLayout.visibility = View.VISIBLE
        resultsLayout.visibility = View.GONE
        btnDone.visibility = View.GONE

        tvTimer.text = "Time: ${totalTestTime / 1000}s"
        tvParagraph.text = paragraphs.random()
        etUserInput.text.clear()
        etUserInput.isEnabled = true
    }
}