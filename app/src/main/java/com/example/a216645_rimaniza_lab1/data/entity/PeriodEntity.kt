
package com.example.a216645_rimaniza_lab1.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "period_dates")
data class PeriodEntity(

    @PrimaryKey
    val date: String

)
