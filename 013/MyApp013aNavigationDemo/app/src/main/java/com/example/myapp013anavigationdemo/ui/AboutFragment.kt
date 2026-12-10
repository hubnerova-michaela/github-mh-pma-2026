package com.example.myapp013anavigationdemo.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapp013anavigationdemo.R

class AboutFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Jen zobrazí layout s nápisem, podle kterého poznáme, na jaké obrazovce jsme
        return inflater.inflate(R.layout.fragment_about, container, false)
    }
}
