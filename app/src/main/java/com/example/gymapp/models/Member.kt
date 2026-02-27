package com.example.gymapp.models

import java.util.Calendar
import java.util.Date

data class Member(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val joinDate: Date = Date(),
    val birthday: Date? = null,
    val photoPath: String? = null,
    val paymentSchedule: PaymentSchedule = PaymentSchedule.MONTHLY,
    val lastPaymentDate: Date = Date(),
    val currentWeight: Float = 0f,
    val receiveSummaries: Boolean = true,
    val isArchived: Boolean = false // New: Archive status
) {
    fun getNextPaymentDate(): Date {
        val calendar = Calendar.getInstance()
        calendar.time = lastPaymentDate
        when (paymentSchedule) {
            PaymentSchedule.MONTHLY -> calendar.add(Calendar.MONTH, 1)
            PaymentSchedule.QUARTERLY -> calendar.add(Calendar.MONTH, 3)
            PaymentSchedule.YEARLY -> calendar.add(Calendar.YEAR, 1)
        }
        return calendar.time
    }

    fun isPaymentDue(): Boolean {
        val today = Calendar.getInstance().time
        return getNextPaymentDate().before(today)
    }

    fun isBirthdayToday(): Boolean {
        if (birthday == null) return false
        val today = Calendar.getInstance()
        val bday = Calendar.getInstance().apply { time = birthday }
        return today.get(Calendar.MONTH) == bday.get(Calendar.MONTH) &&
               today.get(Calendar.DAY_OF_MONTH) == bday.get(Calendar.DAY_OF_MONTH)
    }
}

enum class PaymentSchedule {
    MONTHLY, QUARTERLY, YEARLY
}
