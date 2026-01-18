package com.example.studenttaskmanager.adapter

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.model.Task
import com.example.studenttaskmanager.util.DateUtils

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onTaskDelete: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.taskTitle)
        private val descriptionText: TextView = itemView.findViewById(R.id.taskDescription)
        private val dateTimeText: TextView = itemView.findViewById(R.id.taskDateTime)
        private val checkBox: CheckBox = itemView.findViewById(R.id.taskCheckBox)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
        private val taskImage: ImageView = itemView.findViewById(R.id.taskImage)

        fun bind(task: Task) {
            titleText.text = task.title
            descriptionText.text = task.description
            dateTimeText.text = DateUtils.formatDateTime(task.dateTime)

            checkBox.setOnCheckedChangeListener(null)
            checkBox.isChecked = task.isDone

            if (task.isDone) {
                titleText.paintFlags = titleText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                descriptionText.paintFlags = descriptionText.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                titleText.setTextColor(ContextCompat.getColor(itemView.context, android.R.color.darker_gray))
                itemView.alpha = 0.6f
            } else {
                titleText.paintFlags = titleText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                descriptionText.paintFlags = descriptionText.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                titleText.setTextColor(ContextCompat.getColor(itemView.context, R.color.black))
                itemView.alpha = 1.0f
            }

            if (!task.imagePath.isNullOrEmpty()) {
                val bitmap = BitmapFactory.decodeFile(task.imagePath)
                if (bitmap != null) {
                    taskImage.setImageBitmap(bitmap)
                    taskImage.visibility = View.VISIBLE
                } else {
                    taskImage.visibility = View.GONE
                }
            } else {
                taskImage.visibility = View.GONE
            }

            itemView.setOnClickListener { onTaskClick(task) }

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                onTaskChecked(task, isChecked)
            }

            deleteButton.setOnClickListener { onTaskDelete(task) }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean = oldItem == newItem
    }
}