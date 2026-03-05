package com.example.snarlogger

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.snarlogger.data.SensorData
import com.example.snarlogger.data.SensorRepository
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.components.XAxis
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class GraphsActivity : AppCompatActivity() {

    private lateinit var repo: SensorRepository

    private lateinit var chartAx: LineChart
    private lateinit var chartAy: LineChart
    private lateinit var chartAz: LineChart
    private lateinit var chartGx: LineChart
    private lateinit var chartGy: LineChart
    private lateinit var chartGz: LineChart

    private var lastUpdateTime = 0L
    private val UPDATE_INTERVAL_MS = 10L  // Ограничение частоты обновления интерфейса

    private var maxVisiblePoints = 500    // Дефолтное значение
    private var xValue = 0f               // Глобальный счетчик для оси X
    private var collectJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_graphs)

        repo = SensorRepository(this)

        chartAx = findViewById(R.id.chartAx)
        chartAy = findViewById(R.id.chartAy)
        chartAz = findViewById(R.id.chartAz)
        chartGx = findViewById(R.id.chartGx)
        chartGy = findViewById(R.id.chartGy)
        chartGz = findViewById(R.id.chartGz)

        setupChart(chartAx, "Accel X", Color.RED)
        setupChart(chartAy, "Accel Y", Color.BLUE)
        setupChart(chartAz, "Accel Z", Color.GREEN)
        setupChart(chartGx, "Gyro X", Color.MAGENTA)
        setupChart(chartGy, "Gyro Y", Color.CYAN)
        setupChart(chartGz, "Gyro Z", Color.YELLOW)

        findViewById<android.widget.Button>(R.id.buttonBackGraphs)
            .setOnClickListener { finish() }

        // Адаптируем количество точек под ширину экрана
        chartAx.post {
            if (chartAx.width > 0) {
                maxVisiblePoints = chartAx.width / 2 // Например, 1 точка на 2 пикселя
            }
        }
    }

    override fun onResume() {
        super.onResume()
        repo.start()

        // Запускаем сбор данных
        collectJob = lifecycleScope.launch {
            repo.dataFlow.collect { data ->
                val now = System.currentTimeMillis()
                if (now - lastUpdateTime < UPDATE_INTERVAL_MS) return@collect
                lastUpdateTime = now

                addEntryAll(data)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        repo.stop()
        collectJob?.cancel() // Обязательно отменяем Job, чтобы не плодить подписки
    }

    private fun setupChart(chart: LineChart, label: String, color: Int) {
        val dataSet = LineDataSet(mutableListOf(), label).apply {
            this.color = color
            setDrawCircles(false)
            lineWidth = 1.5f
            setDrawValues(false) // Убираем цифры над каждой точкой для производительности
        }

        chart.data = LineData(dataSet)

        chart.description.isEnabled = false
        chart.axisRight.isEnabled = false
        chart.xAxis.setDrawLabels(false)
        chart.xAxis.setDrawGridLines(false)
        chart.axisLeft.setDrawGridLines(false)

        chart.setTouchEnabled(false)
        chart.setScaleEnabled(false)
        chart.setPinchZoom(false)
        chart.isAutoScaleMinMaxEnabled = true

        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
    }

    private fun addEntry(chart: LineChart, value: Float) {
        val data = chart.data ?: return
        val dataSet = data.getDataSetByIndex(0) as? LineDataSet ?: return

        // Используем монотонно растущий xValue
        data.addEntry(Entry(xValue, value), 0)

        // Удаляем старые точки, если их слишком много
        if (dataSet.entryCount > maxVisiblePoints) {
            dataSet.removeFirst()
        }

        data.notifyDataChanged()
        chart.notifyDataSetChanged()

        // Ограничиваем видимую область и прокручиваем график
        chart.setVisibleXRangeMaximum(maxVisiblePoints.toFloat())
        chart.moveViewToX(xValue)
    }

    private fun addEntryAll(data: SensorData) {
        addEntry(chartAx, data.ax)
        addEntry(chartAy, data.ay)
        addEntry(chartAz, data.az)
        addEntry(chartGx, data.gx)
        addEntry(chartGy, data.gy)
        addEntry(chartGz, data.gz)

        xValue += 1f // Увеличиваем счетчик после добавления данных во все графики

        chartAx.invalidate()
        chartAy.invalidate()
        chartAz.invalidate()
        chartGx.invalidate()
        chartGy.invalidate()
        chartGz.invalidate()
    }
}