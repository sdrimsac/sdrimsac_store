package com.example.sdrimsac_app.Printer

import android.app.Activity
import android.content.Context
import android.print.PrintJobInfo
import android.util.Log
import com.example.sdrimsac_app.models.PrintJob
import java.io.File
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrinterManager (
    private val context: Context,
    private val printHelper: PrintHelper
) {
    private var currentActivity: Activity? = null

    fun setActivity(activity: Activity) {
        currentActivity = activity
    }

    fun print(job: PrintJob, onComplete: () -> Unit) {
        currentActivity?.let { activity ->
            (activity as LifecycleOwner).lifecycleScope.launch(Dispatchers.IO) {
                try {
                    Log.d("PrinterManager", "Descargando PDF desde ${job.print}...")
                    val pdfBytes = printHelper.downloadPdf(job.print)

                    if (pdfBytes == null) {
                        Log.e("PrinterManager", "No se pudo descargar el PDF")
                        job.state = PrintJob.STATE_FAILED
                        return@launch
                    }

                    val tempFile = File.createTempFile("print_job_", ".pdf").apply {
                        writeBytes(pdfBytes)
                        deleteOnExit()
                    }

                    withContext(Dispatchers.Main) {
                        try {
                            val androidPrintJob = printHelper.sendToPrinter(
                                activity,
                                tempFile.absolutePath,
                                job.printer,
                                job.copies
                            )

                            Log.d("PrintJob", "Trabajo de impresión enviado")

                            activity.lifecycleScope.launch {
                                try {
                                    while (!androidPrintJob.isCompleted &&
                                        !androidPrintJob.isFailed &&
                                        !androidPrintJob.isCancelled) {

                                        delay(1000)
                                        Log.d("PrintJob", "Estado actual: ${androidPrintJob.info?.state}")
                                    }

                                    when {
                                        androidPrintJob.isCompleted -> job.state = PrintJob.STATE_COMPLETED
                                        androidPrintJob.isFailed || androidPrintJob.isCancelled -> job.state = PrintJob.STATE_FAILED
                                    }

                                } catch (e: Exception) {
                                    job.state = PrintJob.STATE_FAILED
                                    Log.e("PrintJob", "Error monitoreando impresión: ${e.message}")
                                } finally {
                                    tempFile.delete()
                                    onComplete()
                                }
                            }

                        } catch (e: Exception) {
                            job.state = PrintJob.STATE_FAILED
                            Log.e("PrintJob", "Error enviando a impresora: ${e.message}")
                            tempFile.delete()
                            onComplete()
                        }
                    }
                } catch (e: Exception) {
                    job.state = PrintJob.STATE_FAILED
                    Log.e("PrinterManager", "Error general: ${e.message}")
                    onComplete()
                }
            }
        } ?: Log.e("PrinterManager", "Error: Activity no disponible")
    }
}
