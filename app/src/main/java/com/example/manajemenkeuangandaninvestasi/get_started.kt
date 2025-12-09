package com.example.manajemenkeuangandaninvestasi

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class get_started : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_get_started)

        val btn : Button = findViewById(R.id.btnstarted)

        btn.setOnClickListener {
            startActivity(Intent(this@get_started, login::class.java))
        }
    }
}