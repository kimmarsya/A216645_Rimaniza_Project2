package com.example.a216645_rimaniza_lab1.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "clinic_visit_notes",
    indices = [
        Index(value = ["ownerUid"])
    ]
)
data class ClinicNoteEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val ownerUid: String,

    val clinicName: String,

    val visitDate: String,

    val notes: String,

    val photoFileName: String? = null,

    val createdAt: Long = System.currentTimeMillis()
)