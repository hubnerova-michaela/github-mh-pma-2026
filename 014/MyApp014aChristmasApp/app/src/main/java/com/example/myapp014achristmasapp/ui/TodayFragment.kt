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
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.data.AdventContent
import com.example.myapp014achristmasapp.data.AdventDatabaseInstance
import com.example.myapp014achristmasapp.data.AdventDay
import com.example.myapp014achristmasapp.data.AdventSettings
import com.example.myapp014achristmasapp.data.DayProgress
import com.example.myapp014achristmasapp.databinding.FragmentTodayBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class TodayFragment : Fragment() {

    companion object {
        // Název argumentu navigace (stejný jako <argument android:name="day"> v nav_graph.xml)
        const val ARG_DAY = "day"

        // Na Mikuláše má okénko navíc minihru
        private const val MIKULAS_DAY = 6

        // Na Štědrý den jsou jiná dvířka, padá sníh a je tu vánoční přání
        private const val CHRISTMAS_DAY = 24
    }

    private var _binding: FragmentTodayBinding? = null
    private val binding get() = _binding!!

    // Přístup k tabulce s postupem (databáze se vytvoří až při prvním použití)
    private val dao by lazy {
        AdventDatabaseInstance.getDatabase(requireContext()).dayProgressDao()
    }

    // Postup v dnešním dni – načtený z databáze, po každé změně ho uložíme znovu
    private lateinit var progress: DayProgress

    // Padající sníh (jen na Štědrý den)
    private var snowfall: Snowfall? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // DataStore i Room jsou suspend funkce -> všechno načteme v korutině
        viewLifecycleOwner.lifecycleScope.launch {
            // Dnešní den (může být nastavený testovací den)
            val today = AdventSettings.getToday(requireContext())

            // Z kalendáře přijde číslo dne jako argument. Na obrazovce Dnes argument není -> 0 -> dnešek
            val selectedDay = arguments?.getInt(ARG_DAY) ?: 0
            val day = if (selectedDay > 0) selectedDay else today

            when {
                // Ještě není prosinec
                day == 0 -> showMessage(R.string.today_not_started_title, R.string.today_not_started_text)

                // Po Štědrém dni
                day > 24 -> showMessage(R.string.today_after_title, R.string.today_after_text)

                // Advent (1.–24. prosince)
                else -> {
                    // Když den ještě nemá v databázi záznam, začneme s prázdným postupem
                    progress = dao.getDay(day) ?: DayProgress(day = day)
                    showDay(day, isToday = day == today)
                }
            }
        }
    }

    private fun showDay(day: Int, isToday: Boolean) {
        binding.tvTodayDate.text = getString(R.string.today_date, day)

        val daysLeft = 24 - day
        binding.tvDaysLeft.text = when {
            // Starší okénko otevřené z kalendáře – odpočet tu nedává smysl
            !isToday -> getString(R.string.day_detail_subtitle)
            daysLeft == 0 -> getString(R.string.today_christmas_eve)
            // Čeština má víc tvarů (1 den, 2 dny, 5 dní) -> plurals v strings.xml
            else -> resources.getQuantityString(R.plurals.today_days_left, daysLeft, daysLeft)
        }

        binding.tvDoorNumber.text = day.toString()

        // Obsah připravíme hned, ale ukážeme ho až po otevření dvířek
        val content = AdventContent.getDay(day)
        if (content != null) {
            fillContent(content)
        }
        val hasContent = content != null

        // Bez většího "odstupu kamery" by se dvířka při otočení v 3D moc deformovala
        binding.layoutDoor.cameraDistance = 8000 * resources.displayMetrics.density

        // Tlačítko do Mikulášské hry (karta je vidět jen 6. prosince, viz revealContent)
        binding.btnMikulasGame.setOnClickListener {
            findNavController().navigate(R.id.mikulasFragment)
        }

        // Štědrý den: jiná dvířka a tlačítko do Souhrnu
        if (day == CHRISTMAS_DAY) {
            styleChristmasDoor()
        }
        binding.btnChristmasSummary.setOnClickListener {
            findNavController().navigate(R.id.summaryFragment)
        }

        if (progress.opened) {
            // Okénko už bylo otevřené dřív -> rovnou ho ukážeme otevřené, bez animace
            binding.layoutDoor.rotationY = 75f
            binding.layoutDoor.isClickable = false
            revealContent(hasContent, animate = false)
        } else {
            binding.layoutDoor.setOnClickListener { openDoor(hasContent) }
        }
    }

    // Mimo advent okénko neukazujeme, jen nadpis a krátký text
    private fun showMessage(titleRes: Int, textRes: Int) {
        binding.tvTodayDate.text = getString(titleRes)
        binding.tvDaysLeft.text = getString(textRes)
        binding.layoutBoard.visibility = View.GONE
    }

    // Naplní karty textem, nastaví odkazy a načte uloženou výzvu a náladu
    private fun fillContent(content: AdventDay) {
        binding.tvSongTitle.text = content.songTitle
        binding.tvFunFact.text = content.funFact
        binding.tvVideoTitle.text = content.videoTitle

        binding.btnSpotify.setOnClickListener { openSpotify(content.spotifyUrl) }
        binding.btnYoutube.setOnClickListener { openLink(content.youtubeUrl) }
        binding.btnVideo.setOnClickListener { openLink(content.videoUrl) }

        // Výzva: nejdřív nastavíme uložený stav, až potom listener (jinak by se hned uložilo)
        binding.cbChallenge.text = content.challenge
        binding.cbChallenge.isChecked = progress.challengeDone
        binding.cbChallenge.setOnCheckedChangeListener { _, isChecked ->
            saveProgress(progress.copy(challengeDone = isChecked))
        }

        // Nálada: najdeme čip, jehož emoji je uložené v databázi, a označíme ho
        val savedChip = binding.chipGroupMood.children
            .map { it as Chip }
            .find { it.text.toString() == progress.mood }
        savedChip?.isChecked = true

        binding.chipGroupMood.setOnCheckedStateChangeListener { group, checkedIds ->
            // Žádný vybraný čip (uživatel výběr zrušil) = prázdná nálada
            val mood = if (checkedIds.isEmpty()) {
                ""
            } else {
                group.findViewById<Chip>(checkedIds[0]).text.toString()
            }
            saveProgress(progress.copy(mood = mood))
        }
    }

    // Animace otevření: dvířka se otočí kolem levého okraje jako skutečné okénko
    // (bod otáčení je nastavený v XML přes transformPivotX/Y)
    private fun openDoor(hasContent: Boolean) {
        val door = binding.layoutDoor
        door.isClickable = false // během animace a po otevření už klepnutí nic nedělá

        // Otevření uložíme hned, i kdyby uživatel z obrazovky odešel uprostřed animace
        saveProgress(progress.copy(opened = true))

        door.animate()
            .rotationY(75f) // kladný úhel = pravý okraj jde k nám; dvířka zůstanou pootevřená
            .setDuration(900)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction { revealContent(hasContent, animate = true) } // až po dokončení animace
            .start()
    }

    // Ukáže obsah (nebo hlášku, že chybí); na Mikuláše navíc kartu s minihrou
    private fun revealContent(hasContent: Boolean, animate: Boolean) {
        val target = if (hasContent) binding.layoutContent else binding.tvNoContent
        revealView(target, animate)

        if (progress.day == MIKULAS_DAY) {
            revealView(binding.cardMikulas, animate)
        }

        if (progress.day == CHRISTMAS_DAY) {
            revealView(binding.cardChristmas, animate)
            snowfall = Snowfall(binding.layoutSnow)
            snowfall?.start()
        }
    }

    // Dvířka na Štědrý den: tmavě zelená se zlatem a za nimi stromeček místo dárku
    private fun styleChristmasDoor() {
        val gold = requireContext().getColor(R.color.gold)
        binding.layoutDoor.setBackgroundResource(R.drawable.bg_door_christmas)
        binding.tvDoorNumber.setTextColor(gold)
        binding.tvDoorHint.setTextColor(gold)
        binding.tvDoorHint.setText(R.string.christmas_door_hint)
        binding.tvBehindDoor.setText(R.string.christmas_behind_door)
    }

    // Zobrazí view; při animaci se plynule vysune zespodu
    private fun revealView(view: View, animate: Boolean) {
        view.visibility = View.VISIBLE

        if (animate) {
            view.alpha = 0f
            view.translationY = 60f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .start()
        }
    }

    // Uloží změněný postup do databáze (Room) a zapamatuje si ho pro další změny
    private fun saveProgress(newProgress: DayProgress) {
        progress = newProgress
        viewLifecycleOwner.lifecycleScope.launch {
            dao.save(newProgress)
        }
    }

    // Aplikace Spotify na některých zařízeních odkaz https://open.spotify.com/... jen otevře
    // a písničku nenajde. Odkaz ve tvaru spotify:track:ID otevře rovnou danou písničku.
    private fun openSpotify(url: String) {
        val trackId = url.substringAfter("/track/").substringBefore("?")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("spotify:track:$trackId")))
        } catch (e: ActivityNotFoundException) {
            // Spotify není nainstalované, otevře se webová verze
            openLink(url)
        }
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
        // Sníh padá nekonečně dlouho -> animace musíme zastavit sami
        snowfall?.stop()
        snowfall = null
        super.onDestroyView()
        _binding = null
    }
}
