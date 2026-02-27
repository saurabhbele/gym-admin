package com.example.gymapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.gymapp.models.Member
import com.example.gymapp.models.PaymentSchedule
import java.util.Date

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val joinDate: Long,
    val birthday: Long?,
    val photoPath: String?,
    val paymentSchedule: String,
    val lastPaymentDate: Long,
    val currentWeight: Float,
    val receiveSummaries: Boolean
)

fun MemberEntity.toDomain() = Member(
    id = id,
    name = name,
    phone = phone,
    joinDate = Date(joinDate),
    birthday = birthday?.let { Date(it) },
    photoPath = photoPath,
    paymentSchedule = PaymentSchedule.valueOf(paymentSchedule),
    lastPaymentDate = Date(lastPaymentDate),
    currentWeight = currentWeight,
    receiveSummaries = receiveSummaries
)

fun Member.toEntity() = MemberEntity(
    id = id,
    name = name,
    phone = phone,
    joinDate = joinDate.time,
    birthday = birthday?.time,
    photoPath = photoPath,
    paymentSchedule = paymentSchedule.name,
    lastPaymentDate = lastPaymentDate.time,
    currentWeight = currentWeight,
    receiveSummaries = receiveSummaries
)
