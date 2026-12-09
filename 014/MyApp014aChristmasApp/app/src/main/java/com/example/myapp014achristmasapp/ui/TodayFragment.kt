package com.example.myapp014achristmasapp.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.AdventContent
import com.example.myapp014achristmasapp.data.AdventDay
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
            today == 0 -> showMessage(R.string.today_not_started_title, R.string.today_not_started_text)

            // Po Štědrém dni
            today > 24 -> showMessage(R.string.today_after_title, R.string.today_after_text)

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

                binding.tvDoorNumber.text = today.toString()

                // Obsah připravíme hned, ale ukážeme ho až po otevření dvířek
                val content = AdventContent.getDay(today)
                if (content != null) {
                    fillContent(content)
                }

                binding.layoutDoor.setOnClickListener {
                    openDoor(hasContent = content != null)
                }
            }
        }
    }

    // Mimo advent okénko neukazujeme, jen nadpis a krátký text
    private fun showMessage(titleRes: Int, textRes: Int) {
        binding.tvTodayDate.text = getString(titleRes)
        binding.tvDaysLeft.text = getString(textRes)
        binding.layoutBoard.visibility = View.GONE
    }

    // Naplní karty textem a tlačítkům nastaví odkazy
    private fun fillContent(content: AdventDay) {
        binding.tvSongTitle.text = content.songTitle
        binding.tvFunFact.text = content.funFact
        binding.tvVideoTitle.text = content.videoTitle
        binding.tvChallenge.text = content.challenge

        binding.btnSong.setOnClickListener { openLink(content.songUrl) }
        binding.btnVideo.setOnClickListener { openLink(content.videoUrl) }
    }

    // Animace otevření: dvířka se otočí kolem levého okraje jako skutečné okénko
    private fun openDoor(hasContent: Boolean) {
        val door = binding.layoutDoor
        door.isClickable = false // během animace a po otevření už klepnutí nic nedělá

        // Bod otáčení = levý okraj dvířek (jako panty)
        door.pivotX = 0f
        door.pivotY = door.height / 2f
        // Bez většího "odstupu kamery" by se dvířka při otočení v 3D moc deformovala
        door.cameraDistance = 8000 * resources.displayMetrics.density

        door.animate()
            .rotationY(75f) // kladný úhel = pravý okraj jde k nám; dvířka zůstanou pootevřená
            .setDuration(900)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction { revealContent(hasContent) } // spustí se až po dokončení animace
            .start()
    }

    // Obsah (nebo hláška, že chybí) se plynule vysune zespodu
    private fun revealContent(hasContent: Boolean) {
        val target = if (hasContent) binding.layoutContent else binding.tvNoContent

        target.alpha = 0f
        target.translationY = 60f
        target.visibility = View.VISIBLE
        target.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .start()
    }

    // Otevře odkaz v aplikaci, která ho umí zobrazit (YouTube, Spotify, prohlížeč...)
    private fun openLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.today_link_error, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        // Když uživatel odejde uprostřed animace, zrušíme ji.
        // withEndAction se pak nespustí a nesáhne na binding, který už je null.
        binding.layoutDoor.animate().cancel()
        super.onDestroyView()
        _binding = null
    }
}
