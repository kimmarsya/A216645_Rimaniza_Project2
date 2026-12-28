
package com.example.a216645_rimaniza_lab1.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class ProfileEntity(

    @PrimaryKey
    val id: Int = 1,

    val userName: String = "LunaCycle User",

    val cycleLength: Int = 28,

    val periodLength: Int = 5

)
