package com.example.gymapp.models

import java.util.Date

data class WeightLog(
    val id: String = "",
    val memberId: String = "",
    val weight: Float = 0f,
    val date: Date = Date()
)
