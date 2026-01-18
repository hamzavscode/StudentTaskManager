package com.example.studenttaskmanager.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.model.NotificationHistoryItem
import com.example.studenttaskmanager.util.DateUtils

class NotificationHistoryAdapter : RecyclerView.Adapter<NotificationHistoryAdapter.ViewHolder>() {

    private var historyList: List<NotificationHistoryItem> = emptyList()

    fun submitList(list: List<NotificationHistoryItem>) {
        historyList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = historyList[position]
        holder.title.text = item.title
        holder.message.text = item.message
        holder.time.text = DateUtils.formatDateTime(item.timestamp)
    }

    override fun getItemCount(): Int = historyList.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.notificationTitle)
        val message: TextView = view.findViewById(R.id.notificationMessage)
        val time: TextView = view.findViewById(R.id.notificationTime)
    }
}
