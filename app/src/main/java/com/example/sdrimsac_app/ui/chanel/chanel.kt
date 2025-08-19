package com.example.sdrimsac_app.ui.chanel

import com.pusher.client.Pusher
import com.pusher.client.PusherOptions
import com.pusher.client.channel.SubscriptionEventListener
import com.pusher.client.connection.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicBoolean

private val isSocketActive = AtomicBoolean(false)
private var heartbeatJob: Job? = null
fun connectToLaravelSocket(socketChannel: String, appKey: String) {
    val options = PusherOptions().apply {
        setCluster("mt1")
        setHost("restobar.sdrclientes.site")
        setWsPort(6001)
        isEncrypted = false
        setUseTLS(false)
    }

    val pusher = Pusher(appKey, options)

    // Nos suscribimos solo una vez al canal
    //val channel = pusher.subscribe("print_orden")

    /*val channel = pusher.subscribe("print_orden", object : com.pusher.client.channel.ChannelEventListener {
        override fun onSubscriptionSucceeded(channelName: String) {
            println("✅ Suscripción exitosa al canal: $channelName")
        }

        override fun onEvent(channelName: String, eventName: String, data: String) {
            println("📡 Evento recibido en canal $channelName: $eventName")
            println("📝 Datos: $data")
        }

        override fun onError(message: String, e: Exception?) {
            println("❌ Error en el canal: $message")
            e?.printStackTrace()
        }
    })*/
    val channel = pusher.subscribe("print_orden", object : com.pusher.client.channel.ChannelEventListener {
        override fun onSubscriptionSucceeded(channelName: String) {
            println("✅ Suscripción exitosa al canal: $channelName")
        }

        override fun onEvent(event: com.pusher.client.channel.PusherEvent) {
            println("📡 Evento recibido en canal ${event.channelName}")
            println("📝 Datos: ${event.data}")
        }

        override fun onError(message: String, e: Exception?) {
            println("❌ Error en el canal: $message")
            e?.printStackTrace()
        }
    })

    println("Estado del canal: ${channel.name} - ${if (channel.isSubscribed) "Suscrito" else "No suscrito"}")

    // Usamos el mismo formato de evento que en Laravel Echo
    val eventName = ".print-order-$socketChannel"

    // Bind del evento principal
    channel.bind(eventName, SubscriptionEventListener { event ->
        println("📩 Evento recibido: ${event.data}")
        try {
            val json = JSONObject(event.data)
            val directPrinting = json.optBoolean("direct_printing", false)
            val printing = json.optBoolean("printing", false)

            if (directPrinting && printing) {
                println("🖨 Imprimiendo directo: ${json.optString("print")}")
            } else if (printing) {
                println("🖨 Imprimir en ventana: ${json.optString("print")}")
            }
        } catch (ex: Exception) {
            println("❌ Error procesando evento: ${ex.message}")
        }
    })

    // Manejo de la reconexión
    pusher.connection.bind(ConnectionState.DISCONNECTED, object : com.pusher.client.connection.ConnectionEventListener {
        override fun onConnectionStateChange(change: com.pusher.client.connection.ConnectionStateChange) {
            println("🔄 Reconectando...")
            pusher.connect()
        }

        override fun onError(message: String?, code: String?, e: Exception?) {
            println("❌ Error en reconexión: $message")
        }
    })

    // Conexión inicial con manejo de estados
    pusher.connect(object : com.pusher.client.connection.ConnectionEventListener {
        override fun onConnectionStateChange(change: com.pusher.client.connection.ConnectionStateChange) {
            when (change.currentState) {
                ConnectionState.CONNECTED -> {
                    println("✅ Conexión exitosa!")
                    isSocketActive.set(true)
                    startHeartbeat()
                }
                ConnectionState.DISCONNECTED -> {
                    println("❌ Desconectado del servidor")
                    isSocketActive.set(false)
                    stopHeartbeat()
                }

                else -> println("Estado: ${change.currentState}")
            }
        }

        override fun onError(message: String?, code: String?, e: Exception?) {
            println("❌ Error de conexión:")
            println("   Mensaje: $message")
            println("   Código: $code")
            e?.printStackTrace()
        }
    }, ConnectionState.ALL)

    println("Estado inicial: ${pusher.connection.state}")
}

private fun startHeartbeat() {
    heartbeatJob = CoroutineScope(Dispatchers.IO).launch {
        while (isSocketActive.get()) {
            println("💓 Socket activo - ${java.time.LocalDateTime.now()}")
            delay(30000) // Muestra mensaje cada 30 segundos
        }
    }
}

private fun stopHeartbeat() {
    heartbeatJob?.cancel()
    heartbeatJob = null
}


