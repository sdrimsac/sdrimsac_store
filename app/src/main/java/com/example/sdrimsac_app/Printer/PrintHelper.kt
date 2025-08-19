package com.example.sdrimsac_app.Printer

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintJob
import android.print.PrintManager
import android.util.Log
import java.io.File
import java.net.URL

object PrintHelper {

    /*fun getAvailablePrinters(context: Context): List<PrinterInfo> {
        val printerDiscoveryManager = PrinterDiscoveryManager(context)
        val printers = printerDiscoveryManager.getAllPrinters()

        // Registrar la información de cada impresora
        printers.forEach { printer ->
            Log.d("PrintHelper", """
            Impresora encontrada:
            - Nombre: ${printer.name}
            - ID: ${printer.id}
            - Dirección: ${printer.address}
            - Estado: ${printer.status}
            ------------------------
        """.trimIndent())
        }
        //Log.d("PrintHelper", "Obteniendo impresoras disponibles: ${printers.size} impresoras encontradas")

        return printers
    }*/

    suspend fun getAvailablePrinters(context: Context): List<PrinterInfo> {
        Log.d("PrintHelper", "Entrando a getAvailablePrinters")
        val printerDiscoveryManager = PrinterDiscoveryManager(context)
        Log.d("PrintHelper", "PrinterDiscoveryManager creado")
        val printers = printerDiscoveryManager.getAllPrinters()
        Log.d("PrintHelper", "getAllPrinters completado")

        Log.d("PrintHelper", "Verificando si hay impresoras...")
        if (printers.isEmpty()) {
            Log.d("PrintHelper", "No se encontraron impresoras")
        } else {
            Log.d("PrintHelper", "Se encontraron ${printers.size} impresoras")
        }
        Log.d("PrintHelper", "Verificación completada")

        printers.forEach { printer ->
            Log.d("PrintHelper", """
        Impresora encontrada:
        - Nombre: ${printer.name}
        - ID: ${printer.id}
        - Dirección: ${printer.address}
        - Estado: ${printer.status}
        ------------------------
    """.trimIndent())
        }

        return printers
    }

    suspend fun isPrinterAvailable(context: Context, printerName: String): Boolean {
        val availablePrinters = getAvailablePrinters(context)
        return availablePrinters.any { it.name == printerName }
    }

    /*suspend fun sendToPrinter(context: Context, filePath: String, printerName: String, copies: Int) {
        Log.d("PrintHelper", "Sending PDF to printer: $printerName")

        if (!isPrinterAvailable(context, printerName)) {
            Log.e("PrintHelper", "Impresora '$printerName' no encontrada")
            throw IllegalArgumentException("Impresora '$printerName' no está disponible")
            return
        }
        Log.d("PrintHelper", "Enviando PDF a impresora: $printerName")
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager

        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
            .build()

        // Adaptador para imprimir un PDF desde el almacenamiento
        val file = File(filePath)
        val adapter = PdfDocumentAdapter(context, file)

        val printJob: PrintJob = printManager.print(
            printerName,
            adapter,
            attributes
        )
    }*/

    suspend fun sendToPrinter(context: Context, filePath: String, printerName: String, copies: Int): android.print.PrintJob {
        Log.d("PrintHelper", "Sending PDF to printer: $printerName")

        if (!isPrinterAvailable(context, printerName)) {
            Log.e("PrintHelper", "Impresora '$printerName' no encontrada")
            throw IllegalArgumentException("Impresora '$printerName' no está disponible")
        }

        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
            .build()

        val file = File(filePath)
        val adapter = PdfDocumentAdapter(context, file)

        return printManager.print(printerName, adapter, attributes)
    }


    /*suspend fun sendToPrinter(context: Context, filePath: String, printerName: String, copies: Int): com.example.sdrimsac_app.models.PrintJob {
        Log.d("PrintHelper", "Sending PDF to printer: $printerName")

        if (!isPrinterAvailable(context, printerName)) {
            Log.e("PrintHelper", "Impresora '$printerName' no encontrada")
            throw IllegalArgumentException("Impresora '$printerName' no está disponible")
        }

        Log.d("PrintHelper", "Enviando PDF a impresora: $printerName")
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager

        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
            .build()

        val file = File(filePath)
        val adapter = PdfDocumentAdapter(context, file)

        val androidPrintJob = printManager.print(
            printerName,
            adapter,
            attributes
        )

        // Crear y retornar tu modelo personalizado PrintJob
        return com.example.sdrimsac_app.models.PrintJob(
            area_id = 0, // Proporciona los valores correctos
            copies = copies,
            direct_printing = true,
            document_type = "PDF",
            is_from_box = false,
            multiple_boxes = false,
            orden_id = 0,
            print = filePath,
            printer = printerName,
            printing = true,
            type_user = "",
            user_establishment_id = 0,
            user_establishment_id_printer = 0,
            user_id = 0,
            zone_id = 0,
            state = com.example.sdrimsac_app.models.PrintJob.STATE_STARTED
        )
    }*/



    fun downloadPdf(url: String): ByteArray? {
        return try {
            val connection = URL(url).openConnection()
            connection.connect()
            connection.getInputStream().use { it.readBytes() }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}