package com.example.snarlogger

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnRealtime).setOnClickListener {
            startActivity(Intent(this, RealtimeActivity::class.java))
        }

        findViewById<Button>(R.id.btnLog).setOnClickListener {
            startActivity(Intent(this, StreamLogActivity::class.java))
        }

        findViewById<Button>(R.id.btnGraphs).setOnClickListener {
            startActivity(Intent(this, GraphsActivity::class.java))
        }
    }
}