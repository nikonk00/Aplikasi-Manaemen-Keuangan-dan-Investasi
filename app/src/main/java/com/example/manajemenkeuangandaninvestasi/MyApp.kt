package com.example.manajemenkeuangandaninvestasi

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()

        Log.d("MyApp", "FirebaseApp initialization started")
        FirebaseApp.initializeApp(this)
        Log.d("MyApp", "FirebaseApp initialization completed")
    }
}
