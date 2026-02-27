package com.example.gymapp.models

import java.util.Date

data class WorkoutLog(
    val id: String = "",
    val memberId: String = "",
    val exerciseType: String = "", // e.g., "Biceps", "Chest"
    val date: Date = Date(),
    val notes: String = ""
)
