package com.example.sdrimsac_app.ui.configurations.print.pdf

import android.graphics.*
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.ByteArrayOutputStream
import java.io.File

object PdfPrintHelper {

    enum class PaperWidth(val value: Int) {
        WIDTH_80MM(80),
        WIDTH_57MM(57)
    }

    fun generatePrintDataFromPdf(pdfFilePath: String, paperWidth: PaperWidth): List<ByteArray> {
        val file = File(pdfFilePath)
        val parcelFileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(parcelFileDescriptor)
        val printPages = mutableListOf<ByteArray>()

        try {
            for (i in 0 until pdfRenderer.pageCount) {
                val page = pdfRenderer.openPage(i)
                val bitmap = renderPageToBitmap(page)
                val printData = convertBitmapToEscPos(bitmap, paperWidth.value)
                printPages.add(printData)
                page.close()
            }
        } finally {
            pdfRenderer.close()
            parcelFileDescriptor.close()
        }

        return printPages
    }

    private fun renderPageToBitmap(page: PdfRenderer.Page): Bitmap {
        val resolutionMultiplier = 2.5f
        val width = (page.width * resolutionMultiplier).toInt()
        val height = (page.height * resolutionMultiplier).toInt()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val matrix = Matrix().apply {
            setScale(resolutionMultiplier, resolutionMultiplier)
        }

        page.render(bitmap, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

        // Procesamiento de imagen
        val grayBitmap = convertToGrayscale(bitmap)
        val highContrastBitmap = increaseContrast(grayBitmap, 1.5f)

        bitmap.recycle()
        grayBitmap.recycle()

        return highContrastBitmap
    }

    private fun convertToGrayscale(bitmap: Bitmap): Bitmap {
        val grayscale = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(grayscale)
        val paint = Paint()
        val colorMatrix = ColorMatrix().apply {
            setSaturation(0f)
        }
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return grayscale
    }

    private fun increaseContrast(bitmap: Bitmap, contrastLevel: Float): Bitmap {
        val contrast = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(contrast)
        val paint = Paint()

        val scale = contrastLevel
        val translate = (-0.5f * scale + 0.5f) * 255

        val contrastMatrix = floatArrayOf(
            scale, 0f, 0f, 0f, translate,
            0f, scale, 0f, 0f, translate,
            0f, 0f, scale, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )

        paint.colorFilter = ColorMatrixColorFilter(contrastMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return contrast
    }

    fun convertBitmapToEscPos(bitmap: Bitmap, paperWidthMm: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val maxWidth = when (paperWidthMm) {
            PaperWidth.WIDTH_57MM.value -> 384
            else -> 576
        }

        val scale = maxWidth.toFloat() / bitmap.width
        val scaledHeight = (bitmap.height * scale).toInt()
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, maxWidth, scaledHeight, true)

        val bytesPerLine = (scaledBitmap.width + 7) / 8

        // Comando para imagen raster (GS v 0)
        output.write(byteArrayOf(0x1D, 0x76, 0x30, 0x00))
        output.write(
            byteArrayOf(
                (bytesPerLine % 256).toByte(),
                (bytesPerLine / 256).toByte(),
                (scaledBitmap.height % 256).toByte(),
                (scaledBitmap.height / 256).toByte()
            )
        )

        for (y in 0 until scaledBitmap.height) {
            for (x in 0 until bytesPerLine) {
                var byteValue = 0
                for (bit in 0..7) {
                    val px = x * 8 + bit
                    if (px < scaledBitmap.width) {
                        val pixel = scaledBitmap.getPixel(px, y)
                        val luminance = calculateLuminance(pixel)
                        if (luminance < 160.0) {
                            byteValue = byteValue or (1 shl (7 - bit))
                        }
                    }
                }
                output.write(byteValue)
            }
        }

        scaledBitmap.recycle()
        return output.toByteArray()
    }

    private fun calculateLuminance(pixel: Int): Double {
        val red = Color.red(pixel).toDouble()
        val green = Color.green(pixel).toDouble()
        val blue = Color.blue(pixel).toDouble()

        val gamma = 1.8
        val correctedRed = 255 * Math.pow(red / 255, gamma)
        val correctedGreen = 255 * Math.pow(green / 255, gamma)
        val correctedBlue = 255 * Math.pow(blue / 255, gamma)

        return correctedRed * 0.299 + correctedGreen * 0.587 + correctedBlue * 0.114
    }

    fun getPaperFeedCommands(lines: Int = 3): ByteArray {
        return ByteArray(lines) { 0x0A }
    }

    fun getCutCommand(): ByteArray {
        return byteArrayOf(0x1D, 0x56, 0x42, 0x00)
    }
}