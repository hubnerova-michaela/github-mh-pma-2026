package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.TextView
import androidx.datastore.preferences.core.edit
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.AdventSettings
import com.example.myapp014achristmasapp.data.dataStore
import com.example.myapp014achristmasapp.databinding.FragmentMikulasBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.random.Random

class MikulasFragment : Fragment() {

    companion object {
        private const val GAME_LENGTH_MS = 20_000L // hra trvá 20 s
        private const val STEP_MS = 700L           // každých 0,7 s se objeví nová postavička
        private const val ANGEL_CHANCE = 0.7f      // 70 % anděl, 30 % čert
        private const val GOOD_SCORE = 12          // od tolika bodů je Mikuláš spokojený
    }

    private var _binding: FragmentMikulasBinding? = null
    private val binding get() = _binding!!

    private var timer: CountDownTimer? = null
    private val cells = mutableListOf<TextView>() // 9 políček herní desky
    private var score = 0
    private var bestScore = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMikulasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        createCells()
        showScore()
        binding.tvTime.text = getString(R.string.game_time, GAME_LENGTH_MS / 1000)

        // Nejlepší skóre je uložené v DataStore (stejně jako testovací den)
        viewLifecycleOwner.lifecycleScope.launch {
            bestScore = requireContext().dataStore.data.first()[AdventSettings.MIKULAS_BEST_KEY] ?: 0
            binding.tvBest.text = getString(R.string.game_best, bestScore)
        }

        binding.btnStartGame.setOnClickListener { startGame() }
    }

    // Vytvoří 9 políček (3 × 3) – stejný princip jako okénka v kalendáři
    private fun createCells() {
        for (i in 0 until 9) {
            val cell = TextView(requireContext())

            // i / 3 = řádek, i % 3 = sloupec (0, 1, 2, 0, 1, 2, ...)
            val params = GridLayout.LayoutParams(
                GridLayout.spec(i / 3, GridLayout.FILL),
                GridLayout.spec(i % 3, GridLayout.FILL, 1f)
            )
            params.width = 0
            params.height = dp(96)
            params.setMargins(dp(5), dp(5), dp(5), dp(5))
            cell.layoutParams = params

            cell.gravity = Gravity.CENTER
            cell.textSize = 44f
            cell.setBackgroundResource(R.drawable.bg_game_cell)
            cell.setOnClickListener { onCellClick(cell) }

            binding.gridGame.addView(cell)
            cells.add(cell)
        }
    }

    private fun startGame() {
        score = 0
        showScore()
        binding.tvResult.visibility = View.GONE
        binding.btnStartGame.isEnabled = false // během hry nejde spustit znovu

        // CountDownTimer: onTick se volá každých STEP_MS, onFinish po skončení času
        timer = object : CountDownTimer(GAME_LENGTH_MS, STEP_MS) {
            override fun onTick(millisUntilFinished: Long) {
                // +999, aby se hned na začátku neukázalo 19 s místo 20 s
                val secondsLeft = (millisUntilFinished + 999) / 1000
                binding.tvTime.text = getString(R.string.game_time, secondsLeft)
                showNextFigure()
            }

            override fun onFinish() {
                timer = null
                endGame()
            }
        }.start()
    }

    // Vyprázdní desku a na náhodné políčko dá anděla, nebo čerta
    private fun showNextFigure() {
        clearCells()
        val cell = cells.random()
        cell.text = if (Random.nextFloat() < ANGEL_CHANCE) {
            getString(R.string.game_angel)
        } else {
            getString(R.string.game_devil)
        }
    }

    private fun onCellClick(cell: TextView) {
        when (cell.text.toString()) {
            getString(R.string.game_angel) -> score++
            getString(R.string.game_devil) -> score--
            else -> return // prázdné políčko – nic se neděje
        }
        cell.text = "" // postavička po klepnutí zmizí, takže ji nejde chytit dvakrát
        showScore()
    }

    private fun endGame() {
        clearCells()
        binding.tvTime.text = getString(R.string.game_time, 0)

        binding.tvResult.text = if (score >= GOOD_SCORE) {
            getString(R.string.game_result_good)
        } else {
            getString(R.string.game_result_bad)
        }
        binding.tvResult.visibility = View.VISIBLE

        // Nové nejlepší skóre uložíme
        if (score > bestScore) {
            bestScore = score
            binding.tvBest.text = getString(R.string.game_best, bestScore)
            viewLifecycleOwner.lifecycleScope.launch {
                requireContext().dataStore.edit { prefs ->
                    prefs[AdventSettings.MIKULAS_BEST_KEY] = bestScore
                }
            }
        }

        binding.btnStartGame.setText(R.string.game_again)
        binding.btnStartGame.isEnabled = true
    }

    private fun clearCells() {
        for (cell in cells) {
            cell.text = ""
        }
    }

    private fun showScore() {
        binding.tvScore.text = getString(R.string.game_score, score)
    }

    // Převod dp na pixely (velikosti v kódu se zadávají v pixelech)
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        // Časovač musíme zastavit, jinak by dál běžel a sahal na binding, který už je null
        timer?.cancel()
        timer = null
        cells.clear()
        super.onDestroyView()
        _binding = null
    }
}
