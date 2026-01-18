package com.example.studenttaskmanager.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.adapter.TaskAdapter
import com.example.studenttaskmanager.permission.PermissionManager
import com.example.studenttaskmanager.scheduler.WorkManagerScheduler
import com.example.studenttaskmanager.storage.TaskStorage
import com.example.studenttaskmanager.util.Constants
import com.google.android.material.floatingactionbutton.FloatingActionButton
import pub.devrel.easypermissions.EasyPermissions

class MainActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {

    private lateinit var recyclerView: RecyclerView
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var searchInput: EditText
    private lateinit var btnAll: Button
    private lateinit var btnPending: Button
    private lateinit var btnDone: Button

    private lateinit var taskStorage: TaskStorage
    private lateinit var permissionManager: PermissionManager
    private lateinit var workManagerScheduler: WorkManagerScheduler

    private var currentFilter = "ALL"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        taskStorage = TaskStorage(this)
        permissionManager = PermissionManager(this)
        workManagerScheduler = WorkManagerScheduler(this)

        setupViews()
        setupRecyclerView()
        setupFilters()
        loadTasks()

        checkAndRequestNotificationPermission()


    }

    private fun setupViews() {
        recyclerView = findViewById(R.id.recyclerView)
        fabAdd = findViewById(R.id.fabAdd)
        searchInput = findViewById(R.id.searchInput)
        btnAll = findViewById(R.id.btnAll)
        btnPending = findViewById(R.id.btnPending)
        btnDone = findViewById(R.id.btnDone)

        fabAdd.setOnClickListener {
            openAddTaskActivity()
        }
        
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    private fun setupFilters() {
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { applyFilters() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnAll.setOnClickListener {
            currentFilter = "ALL"
            updateFilterButtonsUI()
            applyFilters()
        }
        btnPending.setOnClickListener {
            currentFilter = "PENDING"
            updateFilterButtonsUI()
            applyFilters()
        }
        btnDone.setOnClickListener {
            currentFilter = "DONE"
            updateFilterButtonsUI()
            applyFilters()
        }

        updateFilterButtonsUI()
    }

    private fun updateFilterButtonsUI() {
        val selectedBg = R.drawable.bg_chip_selected
        val unselectedBg = R.drawable.bg_chip_unselected
        val white = ContextCompat.getColor(this, android.R.color.white)
        val accent = ContextCompat.getColor(this, R.color.colorAccent)

        btnAll.background = ContextCompat.getDrawable(this, if (currentFilter == "ALL") selectedBg else unselectedBg)
        btnAll.setTextColor(if (currentFilter == "ALL") white else accent)

        btnPending.background = ContextCompat.getDrawable(this, if (currentFilter == "PENDING") selectedBg else unselectedBg)
        btnPending.setTextColor(if (currentFilter == "PENDING") white else accent)

        btnDone.background = ContextCompat.getDrawable(this, if (currentFilter == "DONE") selectedBg else unselectedBg)
        btnDone.setTextColor(if (currentFilter == "DONE") white else accent)
    }

    private fun applyFilters() {
        val query = searchInput.text.toString().lowercase().trim()
        val allTasks = taskStorage.getTasks()

        val filteredTasks = allTasks.filter { task ->
            val matchesQuery = task.title.lowercase().contains(query) ||
                    task.description.lowercase().contains(query)

            val matchesStatus = when (currentFilter) {
                "PENDING" -> !task.isDone
                "DONE" -> task.isDone
                else -> true
            }

            matchesQuery && matchesStatus
        }.sortedBy { it.dateTime }

        taskAdapter.submitList(filteredTasks)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_notifications -> {
                val intent = Intent(this, NotificationHistoryActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun openAddTaskActivity() {
        val intent = Intent(this, AddTaskActivity::class.java)
        startActivity(intent)
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                val intent = Intent(this, EditTaskActivity::class.java).apply {
                    putExtra(Constants.EXTRA_TASK_ID, task.id)
                }
                startActivity(intent)
            },
            onTaskChecked = { task, isChecked ->
                val updatedTask = task.copy(isDone = isChecked)
                taskStorage.updateTask(updatedTask)
                applyFilters()
            },
            onTaskDelete = { task ->
                taskStorage.deleteTask(task.id)
                applyFilters()
                Toast.makeText(this, "Tâche supprimée", Toast.LENGTH_SHORT).show()
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
    }

    private fun loadTasks() {
        applyFilters()
    }

    private fun checkAndRequestNotificationPermission() {
        if (!permissionManager.hasNotificationPermission()) {
            permissionManager.requestNotificationPermission(this)
        } else {
            scheduleBackgroundWork()
        }
    }

    private fun scheduleBackgroundWork() {
        if (permissionManager.hasNotificationPermission()) {
            workManagerScheduler.scheduleAllWorkers()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }

    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        if (requestCode == Constants.RC_NOTIFICATIONS_ONLY) {
            scheduleBackgroundWork()
        }
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        if (requestCode == Constants.RC_NOTIFICATIONS_ONLY) {
            Toast.makeText(this, "Les rappels ne fonctionneront pas sans notifications", Toast.LENGTH_LONG).show()
        }
    }
}
