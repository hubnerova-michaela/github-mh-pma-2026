package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.AdventDatabaseInstance
import com.example.myapp014achristmasapp.data.AdventSettings
import com.example.myapp014achristmasapp.data.DayProgress
import com.example.myapp014achristmasapp.databinding.FragmentSummaryBinding
import kotlinx.coroutines.launch

class SummaryFragment : Fragment() {

    private var _binding: FragmentSummaryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dao = AdventDatabaseInstance.getDatabase(requireContext()).dayProgressDao()

        viewLifecycleOwner.lifecycleScope.launch {
            val today = AdventSettings.getToday(requireContext())
            showMessage(today)

            // Stejný Flow jako v kalendáři – statistiky jsou vždy podle aktuálních dat
            dao.getAll().collect { allProgress ->
                showStats(allProgress)
            }
        }
    }

    // Zpráva nahoře podle toho, ve které části adventu jsme
    private fun showMessage(today: Int) {
        binding.tvSummaryMessage.text = when {
            today == 0 -> getString(R.string.summary_not_started)
            today > 24 -> getString(R.string.summary_finished)
            today == 24 -> getString(R.string.summary_last_day)
            else -> {
                val windowsLeft = 24 - today
                resources.getQuantityString(R.plurals.summary_windows_left, windowsLeft, windowsLeft)
            }
        }
    }

    private fun showStats(allProgress: List<DayProgress>) {
        // count { } spočítá řádky, které splňují podmínku
        val openedCount = allProgress.count { it.opened }
        val challengesCount = allProgress.count { it.challengeDone }

        binding.tvOpenedCount.text = getString(R.string.summary_count, openedCount, 24)
        binding.progressOpened.setProgressCompat(openedCount, true) // true = s animací

        binding.tvChallengesCount.text = getString(R.string.summary_count, challengesCount, 24)
        binding.progressChallenges.setProgressCompat(challengesCount, true)

        val streak = longestStreak(allProgress)
        binding.tvStreak.text = resources.getQuantityString(R.plurals.summary_streak, streak, streak)

        showMoods(allProgress)
    }

    // Nejdelší řada otevřených dní za sebou (např. 3., 4. a 5. prosinec = 3 dny)
    private fun longestStreak(allProgress: List<DayProgress>): Int {
        val openedDays = allProgress.filter { it.opened }.map { it.day }

        var longest = 0
        var current = 0
        for (day in 1..24) {
            if (day in openedDays) {
                current++
                if (current > longest) longest = current
            } else {
                current = 0 // řada se přerušila
            }
        }
        return longest
    }

    // Pod každou náladou ukáže, kolikrát byla vybraná, a najde tu nejčastější
    private fun showMoods(allProgress: List<DayProgress>) {
        // Dvojice: TextView v layoutu + emoji nálady, kterou v něm počítáme
        val moodViews = listOf(
            binding.tvMoodGreat to getString(R.string.mood_great),
            binding.tvMoodHappy to getString(R.string.mood_happy),
            binding.tvMoodOk to getString(R.string.mood_ok),
            binding.tvMoodTired to getString(R.string.mood_tired),
            binding.tvMoodSad to getString(R.string.mood_sad)
        )

        var topMood = ""
        var topCount = 0

        for ((textView, emoji) in moodViews) {
            val count = allProgress.count { it.mood == emoji }
            textView.text = getString(R.string.summary_mood_count, emoji, count)

            if (count > topCount) {
                topCount = count
                topMood = emoji
            }
        }

        binding.tvTopMood.text = if (topCount > 0) {
            getString(R.string.summary_top_mood, topMood)
        } else {
            getString(R.string.summary_no_mood)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
