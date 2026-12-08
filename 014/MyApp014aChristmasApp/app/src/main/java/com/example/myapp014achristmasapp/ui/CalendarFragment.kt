package com.example.myapp014achristmasapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapp014achristmasapp.R

class CalendarFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Zatím jen zobrazí layout, obsah doplníme v dalších krocích
        return inflater.inflate(R.layout.fragment_calendar, container, false)
    }
}
