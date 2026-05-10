package com.example.todotasksmanager

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var taskList: MutableList<TaskModel>
    private lateinit var adapter: TaskAdapter
    private lateinit var preferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        preferences = getSharedPreferences("tasks", MODE_PRIVATE)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val editText = findViewById<EditText>(R.id.editTask)
        val button = findViewById<Button>(R.id.btnAdd)

        taskList = loadTasks()

        adapter = TaskAdapter(taskList) {
            saveTasks()
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        button.setOnClickListener {
            val text = editText.text.toString()

            if (text.isNotEmpty()) {
                taskList.add(TaskModel(text, false))
                adapter.notifyDataSetChanged()
                saveTasks()
                editText.text.clear()
            }
        }
    }

    private fun saveTasks() {
        val json = Gson().toJson(taskList)
        preferences.edit().putString("task_list", json).apply()
    }

    private fun loadTasks(): MutableList<TaskModel> {
        val json = preferences.getString("task_list", null)
        val type = object : TypeToken<MutableList<TaskModel>>() {}.type

        return if (json != null) {
            Gson().fromJson(json, type)
        } else {
            mutableListOf()
        }
    }
}