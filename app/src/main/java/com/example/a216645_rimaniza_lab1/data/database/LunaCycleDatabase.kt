package com.example.a216645_rimaniza_lab1.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.a216645_rimaniza_lab1.data.dao.CycleDao
import com.example.a216645_rimaniza_lab1.data.dao.ClinicNoteDao
import com.example.a216645_rimaniza_lab1.data.entity.*
import com.google.firebase.auth.FirebaseAuth
import java.security.MessageDigest

@Database(
    entities = [

        PeriodEntity::class,
        SymptomEntity::class,
        ProfileEntity::class,
        SelfCareEntity::class,
        ReminderEntity::class,
        ClinicNoteEntity::class,
        LoginAccountEntity::class

    ],

    version = 3,
    exportSchema = false
)

abstract class LunaCycleDatabase : RoomDatabase() {

    abstract fun cycleDao(): CycleDao

    abstract fun clinicNoteDao(): ClinicNoteDao

    companion object {

        private val instances =
            mutableMapOf<String, LunaCycleDatabase>()


        // Migration from version 1 to version 2

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `clinic_visit_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerUid` TEXT NOT NULL,
                        `clinicName` TEXT NOT NULL,
                        `visitDate` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `photoFileName` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    `index_clinic_visit_notes_ownerUid`
                    ON `clinic_visit_notes` (`ownerUid`)
                    """.trimIndent()
                )
            }
        }


        // Migration from version 2 to version 3
        // Add local login account table

        private val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `login_accounts` (
                        `uid` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `lastSyncedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`uid`)
                    )
                    """.trimIndent()
                )
            }
        }


        // Get database for a specific account

        fun getDatabase(
            context: Context,
            userId: String
        ): LunaCycleDatabase {

            val currentUser =
                FirebaseAuth.getInstance().currentUser

            require(
                currentUser != null &&
                        !currentUser.isAnonymous &&
                        currentUser.uid == userId
            ) {
                "A registered user must be logged in."
            }

            return synchronized(this) {

                instances.getOrPut(userId) {

                    val databaseName =
                        "lunacycle_${hashUserId(userId)}"

                    Room.databaseBuilder(
                        context.applicationContext,
                        LunaCycleDatabase::class.java,
                        databaseName
                    )
                        .addMigrations(
                            MIGRATION_1_2,
                            MIGRATION_2_3
                        )
                        .build()
                }
            }
        }


        // Get database using current account

        fun getDatabase(
            context: Context
        ): LunaCycleDatabase {

            val user =
                FirebaseAuth.getInstance().currentUser

            check(
                user != null &&
                        !user.isAnonymous
            ) {
                "No registered user is logged in."
            }

            return getDatabase(
                context = context,
                userId = user.uid
            )
        }


        // Generate safe database filename

        private fun hashUserId(
            userId: String
        ): String {

            return MessageDigest
                .getInstance("SHA-256")
                .digest(
                    userId.toByteArray(Charsets.UTF_8)
                )
                .joinToString("") {
                    "%02x".format(it)
                }
        }
    }
}