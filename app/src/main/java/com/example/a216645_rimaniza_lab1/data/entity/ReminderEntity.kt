
package com.example.a216645_rimaniza_lab1.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminder_settings")
data class ReminderEntity(

    @PrimaryKey
    val id: Int = 1,

    val isEnabled: Boolean = false,

    val daysBefore: Int = 3,

    val hour: Int = 9,

    val minute: Int = 0

)
