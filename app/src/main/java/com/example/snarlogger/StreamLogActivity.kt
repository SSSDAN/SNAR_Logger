package com.example.snarlogger

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.snarlogger.data.SensorRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


private var updateIntervalMs = 1000L
private const val MAX_LINES = 999
class StreamLogActivity : ComponentActivity() {

    private lateinit var repo: SensorRepository
    private val logList = ArrayDeque<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val listView = ListView(this).apply {
            transcriptMode = ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL
        }
        val back = Button(this).apply {
            text = "Назад"
            setOnClickListener { finish() }
        }

        adapter = ArrayAdapter(this,
            android.R.layout.simple_list_item_1,
            mutableListOf()
        )
        listView.adapter = adapter

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(listView,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(back)
        }

        setContentView(layout)
        repo = SensorRepository(this)
    }

    // In StreamLogActivity.kt
    private var logJob: Job? = null

    override fun onResume() {
        super.onResume()
        repo.start()

        logJob = lifecycleScope.launch {
            // repeatOnLifecycle ensures the loop only runs when Activity is STARTEDrepeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                delay(updateIntervalMs)
                val data = repo.dataFlow.value
                val line = "%.2f %.2f %.2f | %.2f %.2f %.2f".format(
                    data.ax, data.ay, data.az, data.gx, data.gy, data.gz
                )

                if (logList.size >= MAX_LINES) {
                    logList.removeFirst()
                }
                logList.addLast(line)

                // Update adapter more efficiently if possible,
                // but at least ensure only ONE loop is doing this.
                adapter.clear()
                adapter.addAll(logList)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        repo.stop()
        logJob?.cancel() // Explicitly cancel to be safe
    }
}