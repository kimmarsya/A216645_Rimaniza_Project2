// data class
package com.example.a216645_rimaniza_lab1

data class CycleLog(
    val id: Long,
    val date: String,
    val symptom: String,
    val severity: Int,
    val mood: String = ""
)
