package com.giraso.shaza.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.giraso.shaza.domain.model.Client
import com.giraso.shaza.domain.model.Rental
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    fun exportRentals(context: Context, rentals: List<Rental>) {
        val fileName = "rentals_export_${System.currentTimeMillis()}.csv"
        val file = File(context.cacheDir, fileName)
        
        try {
            val writer = FileWriter(file)
            writer.append("UUID,Client,Start Date,End Date,Status,Items Count\n")
            
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            
            rentals.forEach { rental ->
                writer.append("${rental.uuid},")
                writer.append("${escapeCsv(rental.clientName ?: "Unknown")},")
                writer.append("${dateFormat.format(Date(rental.startDate))},")
                writer.append("${dateFormat.format(Date(rental.endDate))},")
                writer.append("${rental.status},")
                writer.append("${rental.items.size}\n")
            }
            
            writer.flush()
            writer.close()
            
            shareFile(context, file, "Export Locations")
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun exportClients(context: Context, clients: List<Client>) {
        val fileName = "clients_export_${System.currentTimeMillis()}.csv"
        val file = File(context.cacheDir, fileName)
        
        try {
            val writer = FileWriter(file)
            writer.append("UUID,Name,Phone,Email\n")
            
            clients.forEach { client ->
                writer.append("${client.uuid},")
                writer.append("${escapeCsv(client.name)},")
                writer.append("${escapeCsv(client.phone)},")
                writer.append("${escapeCsv(client.email ?: "")}\n")
            }
            
            writer.flush()
            writer.close()
            
            shareFile(context, file, "Export Clients")
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun escapeCsv(value: String): String {
        var escaped = value.replace("\"", "\"\"")
        if (escaped.contains(",") || escaped.contains("\n")) {
            escaped = "\"$escaped\""
        }
        return escaped
    }

    private fun shareFile(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val shareIntent = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(shareIntent)
    }
}
