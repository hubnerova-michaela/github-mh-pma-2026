package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.AdventContent
import com.example.myapp014achristmasapp.data.AdventSettings
import com.example.myapp014achristmasapp.databinding.FragmentTodayBinding
import kotlinx.coroutines.launch

class TodayFragment : Fragment() {

    private var _binding: FragmentTodayBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Dnešní den čteme z DataStore (může být nastavený testovací den) -> korutina
        viewLifecycleOwner.lifecycleScope.launch {
            val today = AdventSettings.getToday(requireContext())
            showDay(today)
        }
    }

    private fun showDay(today: Int) {
        when {
            // Ještě není prosinec
            today == 0 -> {
                binding.tvTodayDate.text = getString(R.string.today_not_started_title)
                binding.tvDaysLeft.text = getString(R.string.today_not_started_text)
                binding.tvTodayPreview.text = ""
            }

            // Po Štědrém dni
            today > 24 -> {
                binding.tvTodayDate.text = getString(R.string.today_after_title)
                binding.tvDaysLeft.text = getString(R.string.today_after_text)
                binding.tvTodayPreview.text = ""
            }

            // Advent (1.–24. prosince)
            else -> {
                binding.tvTodayDate.text = getString(R.string.today_date, today)

                val daysLeft = 24 - today
                binding.tvDaysLeft.text = if (daysLeft == 0) {
                    getString(R.string.today_christmas_eve)
                } else {
                    // Čeština má víc tvarů (1 den, 2 dny, 5 dní) -> plurals v strings.xml
                    resources.getQuantityString(R.plurals.today_days_left, daysLeft, daysLeft)
                }

                val content = AdventContent.getDay(today)
                binding.tvTodayPreview.text = if (content != null) {
                    getString(R.string.today_song, content.songTitle)
                } else {
                    getString(R.string.today_no_content)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
