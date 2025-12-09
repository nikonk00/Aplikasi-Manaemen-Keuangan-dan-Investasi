package com.example.manajemenkeuangandaninvestasi

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class register : AppCompatActivity() {

    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val log : TextView = findViewById(R.id.tvlogin)
        val etfullname : EditText = findViewById(R.id.et_fullname)
        val etemail : EditText = findViewById(R.id.et_email)
        val etpassword : EditText = findViewById(R.id.et_password)
        val btnregister : Button = findViewById(R.id.btnregister)

        database = FirebaseDatabase.getInstance().getReference("users")

        log.setOnClickListener {
            startActivity(Intent(this@register, login::class.java))
        }

        btnregister.setOnClickListener {
            val fullname = etfullname.text.toString()
            val email = etemail.text.toString()
            val password = etpassword.text.toString()

            if (fullname.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(applicationContext, "Ada Data Yang Masih Kosong!!", Toast.LENGTH_SHORT).show()
            } else {
                val sanitizedEmail = sanitizeEmail(email)
                database.child(sanitizedEmail).child("fullname").setValue(fullname)
                database.child(sanitizedEmail).child("email").setValue(email)
                database.child(sanitizedEmail).child("password").setValue(password)

                Toast.makeText(applicationContext, "Register Berhasil", Toast.LENGTH_SHORT).show()
                val registerIntent = Intent(applicationContext, login::class.java)
                startActivity(registerIntent)
            }
        }
    }
    private fun sanitizeEmail(email: String): String {
        return email.replace(".", ",")
    }
}