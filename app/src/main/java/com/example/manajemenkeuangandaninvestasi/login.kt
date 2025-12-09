package com.example.manajemenkeuangandaninvestasi

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.database.*

class login : AppCompatActivity() {

    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val btn : Button = findViewById(R.id.btnlogin)
        val regis : TextView = findViewById(R.id.tvregister)
        val etemail : EditText = findViewById(R.id.et_email)
        val etpassword : EditText = findViewById(R.id.et_password)

        database = FirebaseDatabase.getInstance().getReference("users")

        btn.setOnClickListener {
            val email = etemail.text.toString()
            val password = etpassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(applicationContext, "Email atau Password kosong!", Toast.LENGTH_SHORT).show()
            } else {
                val sanitizedEmail = sanitizeEmail(email)
                database.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.child(sanitizedEmail).exists()) {
                            val storedPassword = snapshot.child(sanitizedEmail).child("password").getValue(String::class.java)
                            if (storedPassword == password) {
                                saveEmailToSharedPreferences(email)
                                Toast.makeText(applicationContext, "Login berhasil!", Toast.LENGTH_SHORT).show()
                                val loginIntent = Intent(applicationContext, MainActivity::class.java)
                                startActivity(loginIntent)
                            } else {
                                Toast.makeText(applicationContext, "Password salah!", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(applicationContext, "Username tidak ditemukan!", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(applicationContext, "Error: ${error.message}", Toast.LENGTH_LONG).show()
//                        Log.e("FirebaseError", "Database Error: ${error.details}")
                    }

                })
            }
        }

        regis.setOnClickListener {
            startActivity(Intent(this@login, register::class.java))
        }
    }
    private fun sanitizeEmail(email: String): String {
        return email.replace(".", ",")
    }

    private fun saveEmailToSharedPreferences(email: String) {
        val sharedPreferences = getSharedPreferences("UserProfile", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("email", email) // Simpan email ke SharedPreferences
        editor.apply() // Commit perubahan
    }
}