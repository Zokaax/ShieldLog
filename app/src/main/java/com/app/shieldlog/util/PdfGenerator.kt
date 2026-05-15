package com.app.shieldlog.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.DeviceTemplate
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    fun generateReceptionReport(
        context: Context,
        device: Device,
        template: DeviceTemplate?,
        status: CustomStatus? = null
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        var page = pdfDocument.startPage(pageInfo)
        var canvas: Canvas = page.canvas
        val paint = Paint()

        var y = 40f

        // Header
        paint.textSize = 20f
        paint.isFakeBoldText = true
        canvas.drawText("Comprobante de Recepción - ShieldLog", 40f, y, paint)
        y += 40f

        // Client Info
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("Información del Cliente", 40f, y, paint)
        y += 20f
        paint.isFakeBoldText = false
        canvas.drawText("Nombre: ${device.clientName}", 40f, y, paint)
        y += 20f
        canvas.drawText("ID/Cédula: ${device.clientId}", 40f, y, paint)
        y += 30f

        // Device Info
        paint.isFakeBoldText = true
        canvas.drawText("Detalles del Equipo", 40f, y, paint)
        y += 20f
        paint.isFakeBoldText = false
        canvas.drawText("Tipo: ${template?.name ?: "General"}", 40f, y, paint)
        y += 20f
        canvas.drawText("Estado: ${status?.name ?: device.status}", 40f, y, paint)
        y += 30f

        // Technical Data
        paint.isFakeBoldText = true
        canvas.drawText("Ficha Técnica", 40f, y, paint)
        y += 20f
        paint.isFakeBoldText = false
        
        template?.fields?.forEach { field ->
            val rawValue = device.values.find { it.fieldId == field.id }?.value ?: "N/A"
            val value = if (field.type == com.app.shieldlog.domain.model.FieldType.BOOLEAN) {
                if (rawValue.toBoolean()) "Si" else "No"
            } else rawValue

            canvas.drawText("${field.label}: $value", 60f, y, paint)
            y += 20f
        }
        
        y += 40f
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        canvas.drawText("Fecha de Ingreso: ${sdf.format(Date(device.createdAt))}", 40f, y, paint)
        y += 20f
        canvas.drawText("Última Actualización: ${sdf.format(Date(device.updatedAt))}", 40f, y, paint)

        // Images Section
        if (device.photos.isNotEmpty()) {
            y += 40f
            paint.isFakeBoldText = true
            canvas.drawText("Evidencia Fotográfica", 40f, y, paint)
            y += 30f

            val col1X = 40f
            val col2X = 300f
            val imageWidth = 255f
            val imageHeight = 190f
            val verticalSpacing = 20f
            var currentColumn = 0

            device.photos.forEach { photoUri ->
                // Verificar si necesitamos nueva página antes de dibujar
                if (y + imageHeight > 800f) {
                    pdfDocument.finishPage(page)
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    y = 40f
                    currentColumn = 0
                }

                try {
                    val inputStream: InputStream? = context.contentResolver.openInputStream(Uri.parse(photoUri))
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()

                    if (bitmap != null) {
                        val posX = if (currentColumn == 0) col1X else col2X
                        
                        // Calcular escalado manteniendo relación de aspecto dentro del recuadro
                        val scale = minOf(imageWidth / bitmap.width, imageHeight / bitmap.height)
                        val finalW = bitmap.width * scale
                        val finalH = bitmap.height * scale
                        
                        // Centrar la imagen en su columna si es más pequeña que el ancho máximo
                        val offsetX = (imageWidth - finalW) / 2f
                        
                        val scaledBitmap = Bitmap.createScaledBitmap(
                            bitmap, 
                            finalW.toInt(), 
                            finalH.toInt(), 
                            true
                        )
                        
                        canvas.drawBitmap(scaledBitmap, posX + offsetX, y, null)
                        
                        // Actualizar posición para la siguiente imagen
                        if (currentColumn == 0) {
                            currentColumn = 1
                        } else {
                            currentColumn = 0
                            y += imageHeight + verticalSpacing
                        }
                        
                        scaledBitmap.recycle()
                        bitmap.recycle()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            // Si terminamos en la primera columna, avanzar Y para el pie de página
            if (currentColumn == 1) {
                y += imageHeight + verticalSpacing
            }
        }

        // Footer / Terms
        if (y > 750f) {
            pdfDocument.finishPage(page)
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            y = 40f
        } else {
            y += 40f
        }

        paint.textSize = 10f
        paint.color = Color.DKGRAY
        
        val disclaimer = status?.description?.ifBlank { "Este documento es un comprobante de recepción." } 
            ?: "Este documento es un comprobante de recepción."
            
        canvas.drawText(disclaimer, 40f, y, paint)
        y += 15f
        canvas.drawText("ShieldLog no se hace responsable por software no original o pérdida de datos.", 40f, y, paint)

        pdfDocument.finishPage(page)

        val cleanClientName = device.clientName.replace(Regex("[^a-zA-Z0-9]"), "_").lowercase()
        val fileName = "informe_tecnico_$cleanClientName.pdf"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }
}
