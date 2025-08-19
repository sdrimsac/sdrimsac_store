package com.example.sdrimsac_app.Printer

import android.content.Context
import com.example.sdrimsac_app.models.PrintJob
import java.util.LinkedList
import java.util.Queue
import android.util.Log

object PrintQueueManager {
    private val queue: Queue<PrintJob> = LinkedList()
    private var isPrinting = false
    private lateinit var printerManager: PrinterManager

    fun initialize(context: Context) {
        printerManager = PrinterManager(context, PrintHelper)
        Log.d("PrintQueueManager", "PrinterManager initialized")
    }

    fun getPrinterManager() = printerManager

    fun addToPrintQueue(job: PrintJob) {
        Log.d("PrintQueueManager", "Adding job to queue: ${job.print} on printer ${job.printer}")
        queue.add(job)
        processQueue()
    }

    private fun processQueue() {
        if (isPrinting || queue.isEmpty()) return

        isPrinting = true
        val job = queue.poll()

        printerManager.print(job) {
            isPrinting = false
            processQueue()
        }
    }
}
