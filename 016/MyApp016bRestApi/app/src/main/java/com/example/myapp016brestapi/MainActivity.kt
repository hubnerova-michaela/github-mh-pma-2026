package com.example.myapp016brestapi

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp016brestapi.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Kategorie podporované JokeAPI (v safe-mode)
    private val categories = listOf("Programming", "Pun", "Misc", "Any")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Naplnění Spinneru kategoriemi
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )
        binding.spinnerCategory.adapter = adapter

        binding.btnLoadJoke.setOnClickListener {
            loadJoke()
        }

        // Načtení prvního vtipu hned při spuštění
        loadJoke()
    }

    private fun loadJoke() {
        // Získání aktuálně vybrané kategorie ze Spinneru
        val selectedCategory = binding.spinnerCategory.selectedItem.toString()

        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnLoadJoke.isEnabled = false

            try {
                // Zavolání REST API přes Retrofit (běží na pozadí, vrací rovnou Kotlin objekt)
                val joke = RetrofitInstance.api.getJokeByCategory(selectedCategory)

                if (!joke.error) {
                    binding.tvSetup.text = joke.setup
                    binding.tvDelivery.text = joke.delivery
                } else {
                    binding.tvSetup.text = "Server vrátil chybu."
                    binding.tvDelivery.text = ""
                }

            } catch (e: Exception) {
                binding.tvSetup.text = "Nepodařilo se načíst data."
                binding.tvDelivery.text = "Zkontroluj připojení k internetu."
                Toast.makeText(
                    this@MainActivity,
                    "Chyba: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnLoadJoke.isEnabled = true
            }
        }
    }
}
