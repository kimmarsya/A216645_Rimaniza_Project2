package com.example.a216645_rimaniza_lab1.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import androidx.room.Transaction
import androidx.room.OnConflictStrategy
import com.example.a216645_rimaniza_lab1.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {

    // =====================================
    // PERIOD DATES
    // =====================================

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPeriod(period: PeriodEntity)

    @Query("SELECT * FROM period_dates ORDER BY date ASC")
    fun getAllPeriods(): Flow<List<PeriodEntity>>

    @Query("DELETE FROM period_dates WHERE date = :date")
    suspend fun deletePeriod(date: String)

    @Query("SELECT EXISTS(SELECT 1 FROM period_dates WHERE date = :date)")
    suspend fun isPeriodDate(date: String): Boolean


    // =====================================
    // SYMPTOM RECORDS
    // =====================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom(symptom: SymptomEntity)

    @Query("SELECT * FROM symptom_records ORDER BY date DESC, id DESC")
    fun getAllSymptoms(): Flow<List<SymptomEntity>>

    @Query("SELECT * FROM symptom_records WHERE date = :date ORDER BY symptom ASC")
    fun getSymptomsByDate(date: String): Flow<List<SymptomEntity>>

    @Update
    suspend fun updateSymptom(symptom: SymptomEntity)

    @Delete
    suspend fun deleteSymptom(symptom: SymptomEntity)

    @Query("DELETE FROM symptom_records WHERE id = :id")
    suspend fun deleteSymptomById(id: Long)

    @Query("DELETE FROM symptom_records WHERE date = :date AND symptom = :symptom")
    suspend fun deleteSymptomByDate(
        date: String,
        symptom: String
    )


    // =====================================
    // USER PROFILE
    // =====================================

    @Upsert
    suspend fun saveProfile(profile: ProfileEntity)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<ProfileEntity?>


    // =====================================
    // LOGIN ACCOUNT
    // =====================================

    @Upsert
    suspend fun saveLoginAccount(
        account: LoginAccountEntity
    )

    @Query("SELECT * FROM login_accounts WHERE uid = :uid")
    suspend fun getLoginAccount(
        uid: String
    ): LoginAccountEntity?


    // =====================================
    // SELF CARE
    // =====================================

    @Upsert
    suspend fun saveSelfCare(record: SelfCareEntity)

    @Query("SELECT * FROM self_care_records ORDER BY date DESC")
    fun getAllSelfCare(): Flow<List<SelfCareEntity>>

    @Query("SELECT * FROM self_care_records WHERE date = :date")
    fun getSelfCareByDate(
        date: String
    ): Flow<List<SelfCareEntity>>

    @Query("DELETE FROM self_care_records WHERE date = :date")
    suspend fun resetDailySelfCare(date: String)


    // =====================================
    // REMINDER SETTINGS
    // =====================================

    @Upsert
    suspend fun saveReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM reminder_settings WHERE id = 1")
    fun getReminder(): Flow<ReminderEntity?>


    @Query("DELETE FROM symptom_records WHERE date = :date")
    suspend fun deleteSymptomsForDate(date: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptoms(
        symptoms: List<SymptomEntity>
    )

    @Transaction
    suspend fun replaceSymptomsForDate(
        date: String,
        symptoms: List<SymptomEntity>
    ) {

        deleteSymptomsForDate(date)

        if (symptoms.isNotEmpty()) {
            insertSymptoms(symptoms)
        }
    }
}