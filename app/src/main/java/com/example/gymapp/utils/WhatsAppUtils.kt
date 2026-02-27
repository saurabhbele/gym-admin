package com.example.gymapp.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.gymapp.models.Member
import com.example.gymapp.models.WorkoutLog

object WhatsAppUtils {
    fun sendMessage(context: Context, phoneNumber: String, message: String) {
        try {
            val packageManager = context.packageManager
            val i = Intent(Intent.ACTION_VIEW)
            val url = "https://api.whatsapp.com/send?phone=$phoneNumber&text=" + Uri.encode(message)
            i.setPackage("com.whatsapp")
            i.data = Uri.parse(url)
            if (i.resolveActivity(packageManager) != null) {
                context.startActivity(i)
            } else {
                Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error opening WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendWorkoutSummary(context: Context, member: Member, logs: List<WorkoutLog>) {
        if (!member.receiveSummaries) {
            Toast.makeText(context, "Member has opted out of summaries", Toast.LENGTH_SHORT).show()
            return
        }

        val exercises = logs.map { it.exerciseType }.distinct().joinToString(", ")
        val sessionCount = logs.size

        val message = if (sessionCount > 0) {
            "Hi ${member.name}! Great work this week at IronLog! 🏋️‍♂️ You crushed $sessionCount sessions: $exercises. Keep it up! 💪"
        } else {
            "Hi ${member.name}! We missed you at IronLog this week. Hope to see you back soon! 🔥"
        }

        sendMessage(context, member.phone, message)
    }
}
