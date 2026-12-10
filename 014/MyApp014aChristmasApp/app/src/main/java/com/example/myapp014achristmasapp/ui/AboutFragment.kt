package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.databinding.FragmentAboutBinding

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Verzi nepíšeme ručně – načteme ji z balíčku aplikace (versionName v build.gradle.kts)
        val packageInfo = requireContext().packageManager
            .getPackageInfo(requireContext().packageName, 0)
        binding.tvVersion.text = getString(R.string.about_version, packageInfo.versionName)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
