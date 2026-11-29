package com.example.myapp010asharedtasklist

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp010asharedtasklist.databinding.ActivityMainBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TaskAdapter

    private val collectionName = "tasks_2026"
    private val channelId = "tasks_channel"

    //proměnná pro uchování předchozího stavu seznamu
    private var previousTasks: List<Task> = emptyList()

    // vybraný termín pro nový úkol
    private var selectedDueDate: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()

        // notifikace
        createNotificationChannel()
        requestNotificationPermission()

        db = Firebase.firestore

        // Nastavení adapteru
        adapter = TaskAdapter(
            tasks = emptyList(),
            onChecked = { task -> toggleCompleted(task) },
            onDelete = { task -> deleteTask(task) }
        )

        binding.recyclerViewTasks.adapter = adapter
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)

        // termín splnění
        binding.buttonDueDate.setOnClickListener { showDueDatePicker() }
        binding.buttonClearDueDate.setOnClickListener { setSelectedDueDate(null) }

        // Přidání úkolu
        binding.buttonAdd.setOnClickListener {
            val title = binding.inputTask.text.toString().trim()
            if (title.isNotEmpty()) {
                addTask(title, selectedDueDate)
                binding.inputTask.text.clear()
                setSelectedDueDate(null)
            }
        }

        // Realtime sledování Firestore
        listenForTasks()
    }

    private fun addTask(title: String, dueDate: LocalDate?) {
        val task = Task(title = title, completed = false, dueDate = dueDate?.toTimestamp())
        db.collection(collectionName).add(task)
    }

    // podle id, ne podle title (jinak se změní všechny úkoly se stejným názvem)
    private fun toggleCompleted(task: Task) {
        db.collection(collectionName)
            .document(task.id)
            .update("completed", !task.completed)
    }

    private fun deleteTask(task: Task) {
        db.collection(collectionName)
            .document(task.id)
            .delete()
    }

    private fun listenForTasks() {
        db.collection(collectionName)
            // Sleduje kolekci v reálném čase
            .addSnapshotListener { snapshots, _ ->

                // Převede dokumenty z Firestore na seznam objektů Task
                // seřazení podle termínu, bez termínu na konec
                val taskList = (snapshots?.toObjects(Task::class.java) ?: emptyList())
                    .sortedWith(compareBy(nullsLast()) { it.dueDate })

                // Porovná starý a nový seznam (detekce změn)
                detectChanges(previousTasks, taskList)

                // Uložíme aktuální stav jako "předchozí"
                previousTasks = taskList

                // Aktualizuje RecyclerView novým seznamem úkolů
                adapter.submitList(taskList)
            }
    }

    // Porovná starý a nový seznam úkolů a zjistí, zda některý nebyl nově dokončen
    private fun detectChanges(oldList: List<Task>, newList: List<Task>) {
        newList.forEach { newTask ->

            // Najdeme odpovídající úkol ve starém seznamu
            val oldTask = oldList.find { it.id == newTask.id }

            // Pokud dříve nebyl dokončený, ale teď je → zobrazíme notifikaci
            if (oldTask != null && !oldTask.completed && newTask.completed) {
                showNotification(
                    getString(R.string.notification_task_completed_title),
                    getString(R.string.notification_task_completed_text, newTask.title)
                )
            }
        }
    }

    private fun showDueDatePicker() {
        // jen dnešek a dál
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.now())
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.date_picker_title)
            .setSelection((selectedDueDate ?: LocalDate.now()).toDatePickerSelection())
            .setCalendarConstraints(constraints)
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            setSelectedDueDate(datePickerSelectionToLocalDate(selection))
        }
        picker.show(supportFragmentManager, "due_date_picker")
    }

    private fun setSelectedDueDate(date: LocalDate?) {
        selectedDueDate = date
        binding.buttonDueDate.text = if (date == null) {
            getString(R.string.button_due_date_none)
        } else {
            getString(R.string.button_due_date_set, date.formatDueDate())
        }
        binding.buttonClearDueDate.visibility = if (date == null) View.GONE else View.VISIBLE
    }

    private fun createNotificationChannel() {
        // NotificationChannel existuje až od Androidu O (API 26)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(title: String, message: String) {
        // Kontrola povolení pro notifikace (API 33+)
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return  // povolení není -> notifikaci nezobrazíme
            }
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(this)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }
}
