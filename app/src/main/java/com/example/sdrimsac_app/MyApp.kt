package com.example.sdrimsac_app

import android.app.Application
import android.util.Log
import com.example.sdrimsac_app.Printer.PusherManager


class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        PusherManager.connect(
            appKey = "public-key-1234",
            socketChannel = "uUNkPzQl5l",
            context = this,

        ) { data ->
            Log.d("Pusher", "📢 Evento recibido: $data")
        }
    }
}