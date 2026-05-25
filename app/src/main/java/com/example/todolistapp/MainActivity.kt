package com.example.todolistapp

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var database: TaskDatabase
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var etTaskInput: EditText
    private lateinit var btnAddTask: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var tvTaskCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize database
        database = TaskDatabase.getDatabase(this)

        // Find views
        etTaskInput = findViewById(R.id.etTaskInput)
        btnAddTask = findViewById(R.id.btnAddTask)
        recyclerView = findViewById(R.id.recyclerView)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvTaskCount = findViewById(R.id.tvTaskCount)

        // Setup RecyclerView
        taskAdapter = TaskAdapter(
            onTaskChecked = { task, isChecked ->
                updateTask(task.copy(isCompleted = isChecked))
            },
            onTaskDeleted = { task ->
                deleteTask(task)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }

        // Add task button click
        btnAddTask.setOnClickListener {
            addTask()
        }

        // Add task when pressing "Done" on keyboard
        etTaskInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTask()
                true
            } else false
        }

        // Observe tasks from database (auto-updates UI!)
        lifecycleScope.launch {
            database.taskDao().getAllTasks().collect { tasks ->
                taskAdapter.submitList(tasks)
                // Show/hide empty state
                if (tasks.isEmpty()) {
                    recyclerView.visibility = android.view.View.GONE
                    tvEmpty.visibility = android.view.View.VISIBLE
                } else {
                    recyclerView.visibility = android.view.View.VISIBLE
                    tvEmpty.visibility = android.view.View.GONE
                }
            }
        }

        // Observe task count
        lifecycleScope.launch {
            database.taskDao().getRemainingCount().collect { count ->
                tvTaskCount.text = if (count == 0) {
                    getString(R.string.all_done)
                } else {
                    getString(R.string.tasks_remaining, count)
                }
            }
        }
    }

    private fun addTask() {
        val title = etTaskInput.text.toString().trim()
        if (title.isEmpty()) {
            etTaskInput.error = "Please enter a task!"
            return
        }

        lifecycleScope.launch {
            database.taskDao().insertTask(Task(title = title))
        }

        etTaskInput.setText("")
        hideKeyboard()
    }

    private fun updateTask(task: Task) {
        lifecycleScope.launch {
            database.taskDao().updateTask(task)
        }
    }

    private fun deleteTask(task: Task) {
        lifecycleScope.launch {
            database.taskDao().deleteTask(task)
        }
        // Show undo snackbar
        Snackbar.make(recyclerView, getString(R.string.task_deleted), Snackbar.LENGTH_LONG)
            .setAction(getString(R.string.undo)) {
                lifecycleScope.launch {
                    database.taskDao().insertTask(task)
                }
            }
            .setBackgroundTint(getColor(R.color.surface))
            .setTextColor(getColor(R.color.white))
            .setActionTextColor(getColor(R.color.accent))
            .show()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etTaskInput.windowToken, 0)
    }
}