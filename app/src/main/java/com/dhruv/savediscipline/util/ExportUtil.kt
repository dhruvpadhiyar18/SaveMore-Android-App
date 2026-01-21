package com.dhruv.savediscipline.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.dhruv.savediscipline.data.model.Transaction
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object ExportUtil {
    fun exportTransactionsToCsv(context: Context, transactions: List<Transaction>) {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "SaveMore_Export_${sdf.format(Date())}.csv"
        val file = File(context.cacheDir, fileName)
        
        file.bufferedWriter().use { writer ->
            writer.write("ID,Type,Amount,Category,PaymentMode,Date,Note\n")
            val dateSdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            transactions.forEach { 
                writer.write("${it.id},${it.type},${it.amount},${it.category},${it.paymentMode},${dateSdf.format(Date(it.timestamp))},\"${it.note ?: ""}\"\n")
            }
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export Transactions"))
    }
}
