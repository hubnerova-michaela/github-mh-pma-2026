package com.example.myapp014achristmasapp.ui

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.AdventDatabaseInstance
import com.example.myapp014achristmasapp.data.AdventSettings
import com.example.myapp014achristmasapp.data.DayProgress
import com.example.myapp014achristmasapp.databinding.FragmentCalendarBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dao = AdventDatabaseInstance.getDatabase(requireContext()).dayProgressDao()

        viewLifecycleOwner.lifecycleScope.launch {
            val today = AdventSettings.getToday(requireContext())

            // Flow z Room: deska se překreslí pokaždé, když se v databázi změní postup
            dao.getAll().collect { allProgress ->
                drawBoard(today, allProgress)
            }
        }
    }

    // Vytvoří všech 24 okének a vloží je do mřížky
    private fun drawBoard(today: Int, allProgress: List<DayProgress>) {
        binding.gridBoard.removeAllViews()

        for (spot in CalendarBoard.spots) {
            val progress = allProgress.find { it.day == spot.day } // null = den ještě nemá záznam
            val state = stateOf(spot.day, today, progress)
            binding.gridBoard.addView(createWindow(spot, state, progress))
        }
    }

    // Stav okénka: otevřené má přednost, pak dnešní, minulé neotevřené jsou zmeškané, budoucí zamčené
    private fun stateOf(day: Int, today: Int, progress: DayProgress?): WindowState {
        return when {
            progress?.opened == true -> WindowState.OPENED
            day == today -> WindowState.TODAY
            day < today -> WindowState.MISSED
            else -> WindowState.LOCKED
        }
    }

    private fun createWindow(spot: WindowSpot, state: WindowState, progress: DayProgress?): TextView {
        val window = TextView(requireContext())

        // Místo v mřížce: řádek a sloupec + kolik políček okénko zabírá.
        // FILL = okénko vyplní svá políčka (výchozí je zarovnání podle účaří textu,
        //        to by dvouřádková otevřená okénka posunulo níž).
        // Váha 1f u sloupců = šířka desky se rozdělí mezi 4 sloupce rovnoměrně (proto width = 0).
        val params = GridLayout.LayoutParams(
            GridLayout.spec(spot.row, spot.rowSpan, GridLayout.FILL),
            GridLayout.spec(spot.col, spot.colSpan, GridLayout.FILL, 1f)
        )
        val gap = dp(4)
        params.width = 0
        params.height = spot.rowSpan * dp(76) + (spot.rowSpan - 1) * 2 * gap
        params.setMargins(gap, gap, gap, gap)
        window.layoutParams = params

        window.gravity = Gravity.CENTER
        window.setTypeface(window.typeface, Typeface.BOLD)
        window.textSize = if (spot.day == 24) 40f else 24f // v sp

        when (state) {
            WindowState.OPENED -> {
                // Otevřené: tmavě zelené, ukazuje náladu dne (nebo dárek, když žádná není)
                val emoji = if (progress != null && progress.mood.isNotEmpty()) {
                    progress.mood
                } else {
                    getString(R.string.calendar_opened_emoji)
                }
                window.text = getString(R.string.calendar_opened_window, emoji, spot.day)
                window.textSize = 18f
                window.setTextColor(requireContext().getColor(R.color.cream))
                window.background = shapeBackground(spot.shape, R.color.pine)
            }

            WindowState.TODAY -> {
                // Dnešní: zlaté s krémovým okrajem
                window.text = spot.day.toString()
                window.setTextColor(requireContext().getColor(R.color.gold_dark))
                val background = shapeBackground(spot.shape, R.color.gold)
                background.setStroke(dp(3), requireContext().getColor(R.color.cream))
                window.background = background
            }

            WindowState.MISSED -> {
                // Zmeškané: tmavé s šedým čárkovaným okrajem
                window.text = spot.day.toString()
                window.setTextColor(requireContext().getColor(R.color.missed_grey))
                val background = shapeBackground(spot.shape, R.color.pine_dark)
                background.setStroke(dp(2), requireContext().getColor(R.color.missed_grey), dp(6).toFloat(), dp(4).toFloat())
                window.background = background
            }

            WindowState.LOCKED -> {
                // Zamčené: pastelové barvy, střídají se podle čísla dne
                val pastels = listOf(R.color.cream, R.color.mint, R.color.blush)
                window.text = spot.day.toString()
                window.setTextColor(requireContext().getColor(R.color.pine_night))
                window.background = shapeBackground(spot.shape, pastels[spot.day % pastels.size])
            }
        }

        window.setOnClickListener { onWindowClick(spot.day, state) }
        return window
    }

    // Pozadí okénka podle tvaru – GradientDrawable je kódová obdoba <shape> z XML drawable
    private fun shapeBackground(shape: WindowShape, colorRes: Int): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.setColor(requireContext().getColor(colorRes))

        when (shape) {
            WindowShape.SQUARE -> drawable.cornerRadius = dp(14).toFloat()
            WindowShape.CIRCLE -> drawable.shape = GradientDrawable.OVAL
            WindowShape.ARCH -> {
                // Oblouk: nahoře velké zaoblení, dole malé.
                // Pořadí rohů: levý horní, pravý horní, pravý dolní, levý dolní (každý má x a y)
                val top = dp(40).toFloat()
                val bottom = dp(8).toFloat()
                drawable.cornerRadii = floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom)
            }
        }
        return drawable
    }

    private fun onWindowClick(day: Int, state: WindowState) {
        if (state == WindowState.LOCKED) {
            Snackbar.make(binding.root, getString(R.string.calendar_locked, day), Snackbar.LENGTH_SHORT).show()
        } else {
            // Detail dne je stejná obrazovka jako Dnes, jen dostane číslo dne jako argument navigace
            findNavController().navigate(
                R.id.action_calendar_to_day,
                bundleOf(TodayFragment.ARG_DAY to day)
            )
        }
    }

    // Převod dp na pixely (velikosti v kódu se zadávají v pixelech)
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
