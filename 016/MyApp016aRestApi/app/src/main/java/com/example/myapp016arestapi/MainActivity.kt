package com.example.myapp016arestapi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp016arestapi.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Veřejné API pro programátorské vtipy (safe-mode filtruje nevhodný obsah)
    private val apiUrl = "https://v2.jokeapi.dev/joke/Programming?safe-mode&type=twopart"

    // Veřejné překladové API MyMemory (zdarma, bez registrace).
    // langpair=en|cs znamená překlad z angličtiny do češtiny ("|" je v URL zapsané jako %7C)
    private val translateUrl = "https://api.mymemory.translated.net/get?langpair=en%7Ccs&q="

    // Aktuální vtip v původním znění (anglicky) – z něj se dělá překlad
    private var currentJoke: Joke? = null

    // Historie posledních načtených vtipů (nejnovější je nahoře)
    private val history = mutableListOf<Joke>()
    private lateinit var historyAdapter: JokeHistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Nastavení RecyclerView pro historii
        historyAdapter = JokeHistoryAdapter(history)
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = historyAdapter

        // Načtení nového vtipu po kliknutí na tlačítko
        binding.btnLoadJoke.setOnClickListener {
            loadJoke()
        }

        // Sdílení aktuálního vtipu do jiné aplikace
        binding.btnShare.setOnClickListener {
            shareJoke()
        }

        // Uložení aktuálního vtipu jako oblíbeného (DataStore)
        binding.btnFavorite.setOnClickListener {
            saveFavorite()
        }

        // Po přepnutí překladu zobrazíme aktuální vtip znovu (česky, nebo v originále)
        binding.switchTranslate.setOnCheckedChangeListener { _, _ ->
            val joke = currentJoke ?: return@setOnCheckedChangeListener
            lifecycleScope.launch {
                setLoading(true)
                showJoke(joke)
                setLoading(false)
            }
        }

        // Zobrazení uloženého oblíbeného vtipu
        observeFavorite()

        // Volitelně: načteme první vtip rovnou při spuštění aplikace
        loadJoke()
    }

    private fun loadJoke() {
        // Spustíme korutinu navázanou na životní cyklus aktivity (při zavření aplikace se sama zruší)
        lifecycleScope.launch {
            // 1. Příprava UI před stahováním (běží na hlavním vlákně)
            setLoading(true)

            try {
                // 2. Přepnutí na vlákno na pozadí (Dispatchers.IO) pro síťový požadavek
                val responseText = withContext(Dispatchers.IO) {
                    URL(apiUrl).readText()
                }

                // 3. Zpracování JSON odpovědi
                val json = JSONObject(responseText)
                val joke = Joke(
                    setup = json.getString("setup"),
                    delivery = json.getString("delivery")
                )
                currentJoke = joke

                // 4. Zobrazení výsledku v UI (případně přeloženého) a uložení do historie
                val shownJoke = showJoke(joke)
                addToHistory(shownJoke)

            } catch (e: Exception) {
                // Ošetření chyby (např. vypnutý internet nebo nedostupný server)
                currentJoke = null
                binding.tvSetup.text = "Nepodařilo se načíst data."
                binding.tvDelivery.text = "Zkontroluj připojení k internetu."
                Toast.makeText(
                    this@MainActivity,
                    "Chyba připojení: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                // 5. Blok finally se provede vždy (při úspěchu i při chybě)
                setLoading(false)
            }
        }
    }

    // Zobrazí vtip v TextView. Když je zapnutý překlad, nejdřív ho přeloží do češtiny.
    // Vrací vtip v podobě, v jaké se opravdu zobrazil (kvůli historii).
    private suspend fun showJoke(joke: Joke): Joke {
        var shownJoke = joke

        if (binding.switchTranslate.isChecked) {
            try {
                shownJoke = Joke(
                    setup = translateToCzech(joke.setup),
                    delivery = translateToCzech(joke.delivery)
                )
            } catch (e: Exception) {
                // Překlad se nepovedl – zobrazíme aspoň původní anglický vtip
                Toast.makeText(
                    this,
                    "Překlad se nepodařil, zobrazuji originál.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.tvSetup.text = shownJoke.setup
        binding.tvDelivery.text = shownJoke.delivery
        return shownJoke
    }

    // Přeloží text přes REST API MyMemory – stejný princip jako u vtipů (URL + JSONObject)
    private suspend fun translateToCzech(text: String): String {
        // Text musí být v URL zakódovaný (mezery, otazníky, uvozovky...)
        val encodedText = URLEncoder.encode(text, "UTF-8")

        val responseText = withContext(Dispatchers.IO) {
            URL(translateUrl + encodedText).readText()
        }

        // Odpověď vypadá takto: {"responseData": {"translatedText": "..."}, "responseStatus": 200, ...}
        val json = JSONObject(responseText)
        if (json.getInt("responseStatus") != 200) {
            // Např. vyčerpaný denní limit – místo překladu by přišla jen chybová hláška
            throw IOException(json.optString("responseDetails"))
        }
        return json.getJSONObject("responseData").getString("translatedText")
    }

    // Přidá vtip na začátek historie, nejstarší vtip nad limit smaže
    private fun addToHistory(joke: Joke) {
        history.add(0, joke)
        historyAdapter.notifyItemInserted(0)

        if (history.size > MAX_HISTORY) {
            history.removeAt(history.lastIndex)
            historyAdapter.notifyItemRemoved(history.size)
        }

        // Posuneme seznam nahoru, aby byl nový vtip vidět
        binding.rvHistory.scrollToPosition(0)
    }

    // Zapne/vypne indikátor načítání a tlačítka
    private fun setLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnLoadJoke.isEnabled = !isLoading
        binding.switchTranslate.isEnabled = !isLoading

        // Sdílet a uložit má smysl jen tehdy, když je nějaký vtip opravdu načtený
        val hasJoke = !isLoading && currentJoke != null
        binding.btnShare.isEnabled = hasJoke
        binding.btnFavorite.isEnabled = hasJoke
    }

    // Text vtipu tak, jak je právě zobrazený (otázka + pointa)
    private fun shownJokeText(): String {
        return "${binding.tvSetup.text}\n${binding.tvDelivery.text}"
    }

    private fun shareJoke() {
        // Implicitní intent pro sdílení prostého textu (stejně jako v MyApp015aIntentsDialog)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shownJokeText())
        }

        startActivity(Intent.createChooser(sendIntent, "Sdílet vtip přes:"))
    }

    private fun saveFavorite() {
        val jokeText = shownJokeText()

        lifecycleScope.launch {
            try {
                // edit je suspend funkce, zápis na disk provede DataStore mimo hlavní vlákno
                dataStore.edit { preferences ->
                    preferences[FAVORITE_JOKE_KEY] = jokeText
                }
                Toast.makeText(this@MainActivity, "Uloženo jako oblíbený vtip", Toast.LENGTH_SHORT).show()
            } catch (e: IOException) {
                Toast.makeText(this@MainActivity, "Vtip se nepodařilo uložit", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Sleduje DataStore – po každé změně (i po startu aplikace) se oblíbený vtip sám překreslí
    private fun observeFavorite() {
        lifecycleScope.launch {
            dataStore.data.collect { preferences ->
                binding.tvFavorite.text =
                    preferences[FAVORITE_JOKE_KEY] ?: "Zatím žádný – ulož si vtip tlačítkem Oblíbený ⭐."
            }
        }
    }

    companion object {
        // Kolik vtipů si historie pamatuje
        private const val MAX_HISTORY = 10
    }
}
