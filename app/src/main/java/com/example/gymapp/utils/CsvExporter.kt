package com.example.gymapp.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.gymapp.models.Member
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object CsvExporter {
    fun exportMembersToCsv(context: Context, members: List<Member>) {
        val fileName = "GymMembersBackup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.csv"
        val file = File(context.cacheDir, fileName)

        try {
            file.bufferedWriter().use { out ->
                out.write("ID,Name,Phone,JoinDate,PaymentSchedule,LastPaymentDate,CurrentWeight\n")
                members.forEach { member ->
                    out.write("${member.id},${member.name},${member.phone},${member.joinDate},${member.paymentSchedule},${member.lastPaymentDate},${member.currentWeight}\n")
                }
            }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Backup to Google Drive / Share CSV"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
