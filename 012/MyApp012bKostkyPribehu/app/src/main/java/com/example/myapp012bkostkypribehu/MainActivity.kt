package com.example.myapp012bkostkypribehu

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp012bkostkypribehu.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dieViews: List<TextView>

    // postavy, místa, věci, počasí, co se stane, nálada
    private val dice = listOf(
        listOf("🧙", "🐉", "🤖", "👻", "🦊", "🧑‍🚀"),
        listOf("🏰", "🏝️", "🌋", "🚀", "🏚️", "🌲"),
        listOf("🔑", "🗺️", "💎", "📜", "⌛", "🎁"),
        listOf("🌙", "⛈️", "❄️", "☀️", "🌈", "🌫️"),
        listOf("💥", "🔥", "🎉", "🚪", "📞", "🕳️"),
        listOf("❤️", "😱", "🤫", "😂", "🎭", "❓")
    )

    private val faces = IntArray(6) // co padlo na které kostce
    private var sentence = 0

    private val roundTime = 120 // sekund
    private var secondsLeft = roundTime
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dieViews = listOf(binding.die1, binding.die2, binding.die3, binding.die4, binding.die5, binding.die6)

        if (savedInstanceState != null) {
            // po otočení displeje, ať se kostky nepřehodí
            savedInstanceState.getIntArray("faces")?.copyInto(faces)
            sentence = savedInstanceState.getInt("sentence")
            secondsLeft = savedInstanceState.getInt("seconds")
            dieViews.forEachIndexed { i, view -> view.text = dice[i][faces[i]] }
            showSentence()
        } else {
            rollAll()
        }

        dieViews.forEachIndexed { i, view ->
            view.setOnClickListener { rollDie(i) }
        }

        binding.btnRoll.setOnClickListener { rollAll() }

        binding.btnTimer.setOnClickListener {
            if (timer == null) startTimer() else pauseTimer()
        }

        showTime()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray("faces", faces)
        outState.putInt("sentence", sentence)
        outState.putInt("seconds", secondsLeft)
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    private fun rollDie(i: Int) {
        faces[i] = Random.nextInt(6)
        val view = dieViews[i]
        view.text = dice[i][faces[i]]
        view.animate().rotationBy(360f).setDuration(400).start()
    }

    private fun rollAll() {
        for (i in dice.indices) rollDie(i)

        val sentences = resources.getStringArray(R.array.first_sentences)
        sentence = Random.nextInt(sentences.size)
        showSentence()

        // nové kolo, čas zase od začátku
        pauseTimer()
        secondsLeft = roundTime
        showTime()
    }

    private fun showSentence() {
        val sentences = resources.getStringArray(R.array.first_sentences)
        binding.tvSentence.text = sentences[sentence]
    }

    private fun startTimer() {
        if (secondsLeft == 0) secondsLeft = roundTime

        timer = object : CountDownTimer(secondsLeft * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                // +999 aby to hned neskočilo na 1:59
                secondsLeft = ((millisUntilFinished + 999) / 1000).toInt()
                showTime()
            }

            override fun onFinish() {
                secondsLeft = 0
                timer = null
                showTime()
                binding.btnTimer.setText(R.string.button_start)
                Toast.makeText(this@MainActivity, R.string.time_up, Toast.LENGTH_LONG).show()
            }
        }.start()

        binding.btnTimer.setText(R.string.button_pause)
    }

    private fun pauseTimer() {
        timer?.cancel()
        timer = null
        binding.btnTimer.setText(R.string.button_start)
    }

    private fun showTime() {
        binding.tvTimer.text = getString(R.string.time_format, secondsLeft / 60, secondsLeft % 60)
    }
}
