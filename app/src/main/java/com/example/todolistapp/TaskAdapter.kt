package com.example.todolistapp

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onTaskDeleted: (Task) -> Unit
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
        private val taskCard: ConstraintLayout = itemView.findViewById(R.id.taskCard)
        private val cbTask: CheckBox = itemView.findViewById(R.id.cbTask)
        private val tvTaskTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(task: Task) {
            tvTaskTitle.text = task.title

            // Prevent checkbox listener from firing during bind
            cbTask.setOnCheckedChangeListener(null)
            cbTask.isChecked = task.isCompleted

            // Style based on completion status
            if (task.isCompleted) {
                // Strikethrough text
                tvTaskTitle.paintFlags = tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                tvTaskTitle.alpha = 0.5f
                taskCard.background = ContextCompat.getDrawable(itemView.context, R.drawable.bg_task_card_done)
            } else {
                // Normal text
                tvTaskTitle.paintFlags = tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                tvTaskTitle.alpha = 1.0f
                taskCard.background = ContextCompat.getDrawable(itemView.context, R.drawable.bg_task_card)
            }

            // Listeners
            cbTask.setOnCheckedChangeListener { _, isChecked ->
                onTaskChecked(task, isChecked)
            }

            btnDelete.setOnClickListener {
                onTaskDeleted(task)
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
    }
}
