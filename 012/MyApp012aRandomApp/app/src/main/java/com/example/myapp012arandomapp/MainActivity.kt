package com.example.myapp012arandomapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp012arandomapp.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var secretNumber = 0
    private var attempts = 0
    private var maxNumber = 10 // podle obtížnosti

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        newNumber()

        // při změně obtížnosti začne nová hra
        binding.rgDifficulty.setOnCheckedChangeListener { _, checkedId ->
            maxNumber = when (checkedId) {
                R.id.rb50 -> 50
                R.id.rb100 -> 100
                else -> 10
            }
            newNumber()
            binding.etGuess.text.clear()
        }

        binding.btnCheck.setOnClickListener {
            val guess = binding.etGuess.text.toString().toIntOrNull()

            if (guess == null) {
                Toast.makeText(this, "Musíš zadat číslo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (guess !in 1..maxNumber) {
                Toast.makeText(this, "Zadej číslo od 1 do $maxNumber!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            attempts++

            when {
                guess == secretNumber -> {
                    Toast.makeText(this, "Správně :-) Počet pokusů: $attempts", Toast.LENGTH_SHORT).show()
                    newNumber()
                }
                guess < secretNumber -> {
                    Toast.makeText(this, "Vedle! Zkus větší číslo.", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Toast.makeText(this, "Vedle! Zkus menší číslo.", Toast.LENGTH_SHORT).show()
                }
            }

            showAttempts()
            binding.etGuess.text.clear()
        }

        binding.btnNewGame.setOnClickListener {
            newNumber()
            binding.etGuess.text.clear()
            Toast.makeText(this, "Nové číslo je vylosované", Toast.LENGTH_SHORT).show()
        }
    }

    // nextInt nebere horní mez, proto +1
    private fun newNumber() {
        secretNumber = Random.nextInt(1, maxNumber + 1)
        attempts = 0
        binding.tvTitle.text = getString(R.string.title, maxNumber)
        showAttempts()
    }

    private fun showAttempts() {
        binding.tvAttempts.text = getString(R.string.attempts, attempts)
    }
}
