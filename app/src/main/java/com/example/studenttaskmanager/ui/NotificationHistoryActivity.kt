package com.example.studenttaskmanager.ui

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.adapter.NotificationHistoryAdapter
import com.example.studenttaskmanager.storage.NotificationStorage
import com.google.android.material.appbar.MaterialToolbar

class NotificationHistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NotificationHistoryAdapter
    private lateinit var notificationStorage: NotificationStorage
    private lateinit var emptyStateText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_history)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        notificationStorage = NotificationStorage(this)
        emptyStateText = findViewById(R.id.emptyStateText)
        
        setupRecyclerView()
        loadHistory()
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.rvNotificationHistory)
        adapter = NotificationHistoryAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadHistory() {
        val history = notificationStorage.getHistory()
        if (history.isEmpty()) {
            emptyStateText.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyStateText.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            adapter.submitList(history)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_notification_history, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_clear_history) {
            notificationStorage.clearHistory()
            loadHistory()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
