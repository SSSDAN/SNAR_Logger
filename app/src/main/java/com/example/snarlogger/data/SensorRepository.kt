package com.example.snarlogger.data

import android.content.Context
import android.hardware.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class SensorData(
    val ax: Float,
    val ay: Float,
    val az: Float,
    val gx: Float,
    val gy: Float,
    val gz: Float,
    val timestamp: Long
)

class SensorRepository(context: Context) : SensorEventListener {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val gyroscope =
        sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var ax = 0f
    private var ay = 0f
    private var az = 0f

    private var gx = 0f
    private var gy = 0f
    private var gz = 0f

    private val _dataFlow = MutableStateFlow(
        SensorData(0f,0f,0f,0f,0f,0f,System.currentTimeMillis())
    )
    val dataFlow: StateFlow<SensorData> = _dataFlow

    fun start(rate: Int = SensorManager.SENSOR_DELAY_GAME) {
        accelerometer?.also {
            sensorManager.registerListener(this, it, rate)
        }
        gyroscope?.also {
            sensorManager.registerListener(this, it, rate)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        var changed = false
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                ax = event.values[0]
                ay = event.values[1]
                az = event.values[2]
                changed = true
            }
            Sensor.TYPE_GYROSCOPE -> {
                gx = event.values[0]
                gy = event.values[1]
                gz = event.values[2]
                changed = true
            }
        }

        if (changed) {
            _dataFlow.value = SensorData(
                ax, ay, az,
                gx, gy, gz,
                System.currentTimeMillis()
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}