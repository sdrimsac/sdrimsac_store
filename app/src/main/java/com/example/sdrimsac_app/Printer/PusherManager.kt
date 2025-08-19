package com.example.sdrimsac_app.Printer

import android.content.Context
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions
import com.pusher.client.channel.PusherEvent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.sdrimsac_app.models.PrintJob
import com.pusher.client.connection.ConnectionEventListener
import com.pusher.client.connection.ConnectionStateChange
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object PusherManager {
    private lateinit var pusher: Pusher
    private const val CHANNEL_ID = "websocket_notifications"
    // Al inicio de PusherManager
    private lateinit var printQueueManager: PrintQueueManager


    fun connect(appKey: String, socketChannel: String, context: Context, onEvent: (String) -> Unit) {

        PrintQueueManager.initialize(context)

        val options = PusherOptions()
            .setCluster("mt1")
            .setHost("demo.sdrclientes.site")
            .setWsPort(6001)
            .setEncrypted(false)

        pusher = Pusher(appKey, options)

        pusher.connect(object : ConnectionEventListener {
            override fun onConnectionStateChange(change: ConnectionStateChange) {
                Log.d("PusherManager", "Estado: ${change.currentState}")

                when (change.currentState.toString()) {
                    "CONNECTED" -> {
                        val channel = pusher.subscribe("print_orden")
                        Log.d("PusherManager", "Suscrito al canal print_orden")

                        channel.bind("print-order-$socketChannel") { event: PusherEvent ->
                            Log.d("PusherManager", "📢 Evento recibido sin punto: ${event.data}")

                            val dataJson = JSONObject(event.data ?: "{}")
                            val data = dataJson.getJSONObject("data")

                            val printing = data.optBoolean("printing")
                            val directPrinting = data.optBoolean("direct_printing")
                            val copies = data.optInt("copies", 1)
                            val printer = data.optString("printer", "")
                            val print = data.optString("print", "")

                            //val canPrint = true
                            Log.d("PusherManager", "JSON recibido: ${event.data}")
                            Log.d("PusherManager", "Valores: directPrinting=$directPrinting, printing=$printing")

                            if (directPrinting && printing) {
                                PrintQueueManager.addToPrintQueue(
                                    PrintJob(
                                        area_id = data.optInt("area_id", 0),
                                        copies = copies,
                                        direct_printing = directPrinting,
                                        document_type = data.optString("document_type", ""),
                                        is_from_box = data.optBoolean("is_from_box", false),
                                        multiple_boxes = data.optBoolean("multiple_boxes", false),
                                        orden_id = data.optInt("orden_id", 0),
                                        print = data.optString("print", ""),
                                        printer = data.optString("printer", ""),
                                        printing = printing,
                                        type_user = data.optString("type_user", ""),
                                        user_establishment_id = data.optInt("user_establishment_id", 0),
                                        user_establishment_id_printer = data.optInt("user_establishment_id_printer", 0),
                                        user_id = data.optInt("user_id", 0),
                                        zone_id = data.optInt("zone_id", 0)
                                    )
                                )
                            }

                            val mensaje = event.data ?: "Evento sin datos"
                            showNotification(context, "📢 Nuevo evento", mensaje)
                            onEvent(mensaje)
                        }
                    }
                }
            }

            override fun onError(message: String, code: String?, e: Exception?) {
                Log.e("PusherManager", "Error: $message, código: $code", e)
            }
        })

        createNotificationChannel(context)
    }

    private fun showNotification(context: Context, title: String, message: String) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    private fun createNotificationChannel(context: Context) {
        Log.d("PusherManager", "Creando canal de notificaciones")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "WebSocket Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones cuando llegan eventos del backend"
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun disconnect() {
        pusher.disconnect()
    }
}

class PdfDocumentAdapter(private val context: Context, private val file: File) : PrintDocumentAdapter() {
    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback?.onLayoutCancelled()
            return
        }

        val pdi = PrintDocumentInfo.Builder(file.name)
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .build()
        callback?.onLayoutFinished(pdi, true)
    }

    override fun onWrite(
        pages: Array<PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?
    ) {
        try {
            FileInputStream(file).use { input ->
                FileOutputStream(destination?.fileDescriptor).use { output ->
                    input.copyTo(output)
                }
            }
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback?.onWriteFailed(e.message)
        }
    }
}



