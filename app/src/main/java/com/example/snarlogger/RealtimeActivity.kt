package com.example.snarlogger

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.snarlogger.data.SensorRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class RealtimeActivity : ComponentActivity() {

    private lateinit var repo: SensorRepository
    private lateinit var textView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        textView = TextView(this).apply {
            textSize = 22f
            setPadding(32, 32, 32, 32)
        }

        val back = Button(this).apply {
            text = "Назад"
            setOnClickListener { finish() }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(textView)
            addView(back)
        }

        setContentView(layout)

        repo = SensorRepository(this)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repo.dataFlow.collect {
                    textView.text = """
                        ax = ${it.ax}
                        ay = ${it.ay}
                        az = ${it.az}
                        
                        gx = ${it.gx}
                        gy = ${it.gy}
                        gz = ${it.gz}
                    """.trimIndent()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        repo.start()
    }

    override fun onPause() {
        super.onPause()
        repo.stop()
    }
}