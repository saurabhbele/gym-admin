package com.example.gymapp.models

import java.util.Date

data class Attendance(
    val id: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val timestamp: Date = Date()
)
