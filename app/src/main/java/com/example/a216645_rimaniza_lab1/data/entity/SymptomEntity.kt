
package com.example.a216645_rimaniza_lab1.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "symptom_records",
    indices = [
        Index(
            value = ["date", "symptom"],
            unique = true
        )
    ]
)
data class SymptomEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val date: String,

    val symptom: String,

    val severity: Int,

    val notes: String = ""

)
