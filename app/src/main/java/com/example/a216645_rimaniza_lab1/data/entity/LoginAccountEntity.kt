package com.example.a216645_rimaniza_lab1.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "login_accounts")
data class LoginAccountEntity(

    @PrimaryKey
    val uid: String,

    val name: String,

    val email: String,

    val lastSyncedAt: Long
)