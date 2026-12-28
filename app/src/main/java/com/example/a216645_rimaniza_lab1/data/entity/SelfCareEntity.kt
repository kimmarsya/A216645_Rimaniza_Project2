
package com.example.a216645_rimaniza_lab1.data.entity

import androidx.room.Entity

@Entity(
    tableName = "self_care_records",
    primaryKeys = ["date", "activity"]
)
data class SelfCareEntity(

    val date: String,

    val activity: String,

    val isCompleted: Boolean = false

)
