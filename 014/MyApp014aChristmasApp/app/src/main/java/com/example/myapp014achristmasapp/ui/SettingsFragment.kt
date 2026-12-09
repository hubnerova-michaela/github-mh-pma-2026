package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.datastore.preferences.core.edit
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.AdventDatabaseInstance
import com.example.myapp014achristmasapp.data.AdventSettings
import com.example.myapp014achristmasapp.data.dataStore
import com.example.myapp014achristmasapp.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Skutečné datum v telefonu (pro srovnání)
        val date = LocalDate.now()
        binding.tvRealDate.text =
            getString(R.string.settings_real_date, date.dayOfMonth, date.monthValue, date.year)

        // 1. Načtení uložených hodnot z DataStore
        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = requireContext().dataStore.data.first()
            binding.switchSimulate.isChecked = prefs[AdventSettings.SIMULATE_KEY] ?: false
            binding.sliderDay.value = (prefs[AdventSettings.SIMULATED_DAY_KEY] ?: 1).toFloat()
            binding.sliderDay.isEnabled = binding.switchSimulate.isChecked
            updateDayText()
        }

        // 2. Posuvník jde použít, jen když je testovací režim zapnutý
        binding.switchSimulate.setOnCheckedChangeListener { _, isChecked ->
            binding.sliderDay.isEnabled = isChecked
        }

        // 3. Při posunutí hned přepíšeme text s vybraným dnem
        binding.sliderDay.addOnChangeListener { _, _, _ ->
            updateDayText()
        }

        // 4. Uložení do DataStore (asynchronně, nezablokuje UI)
        binding.btnSave.setOnClickListener {
            val simulate = binding.switchSimulate.isChecked
            val day = binding.sliderDay.value.toInt()

            viewLifecycleOwner.lifecycleScope.launch {
                requireContext().dataStore.edit { prefs ->
                    prefs[AdventSettings.SIMULATE_KEY] = simulate
                    prefs[AdventSettings.SIMULATED_DAY_KEY] = day
                }
                Snackbar.make(binding.root, R.string.settings_saved, Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnResetProgress.setOnClickListener { confirmReset() }
    }

    // Potvrzovací dialog před smazáním postupu (smazání nejde vrátit).
    // MaterialAlertDialogBuilder = stejné jako AlertDialog.Builder, jen převezme barvy a písmo z tématu
    private fun confirmReset() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.settings_reset_title)
            .setMessage(R.string.settings_reset_message)
            .setPositiveButton(R.string.settings_reset_confirm) { _, _ -> resetProgress() }
            .setNegativeButton(R.string.settings_reset_cancel, null)
            .show()
    }

    private fun resetProgress() {
        viewLifecycleOwner.lifecycleScope.launch {
            AdventDatabaseInstance.getDatabase(requireContext()).dayProgressDao().deleteAll()
            Snackbar.make(binding.root, R.string.settings_reset_done, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun updateDayText() {
        val day = binding.sliderDay.value.toInt()
        binding.tvSimulatedDay.text = getString(R.string.settings_simulated_day, day)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
