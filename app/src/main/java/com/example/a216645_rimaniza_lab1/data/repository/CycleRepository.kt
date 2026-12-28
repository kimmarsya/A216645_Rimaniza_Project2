
package com.example.a216645_rimaniza_lab1.data.repository

import com.example.a216645_rimaniza_lab1.data.dao.CycleDao
import com.example.a216645_rimaniza_lab1.data.entity.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CycleRepository(
    private val dao: CycleDao
) {

    // =====================================
    // PERIOD DATES
    // =====================================

    val periodDates: Flow<List<PeriodEntity>> =
        dao.getAllPeriods()

    private val periodMutex = Mutex()

    suspend fun insertPeriod(date: String) {
        dao.insertPeriod(
            PeriodEntity(date = date)
        )
    }

    suspend fun deletePeriod(date: String) {
        dao.deletePeriod(date)
    }

    suspend fun togglePeriodDate(date: String) {
        periodMutex.withLock {
            if (dao.isPeriodDate(date)) {
                dao.deletePeriod(date)
            } else {
                dao.insertPeriod(
                    PeriodEntity(date = date)
                )
            }
        }
    }


    // =====================================
    // SYMPTOM RECORDS
    // =====================================

    val symptoms: Flow<List<SymptomEntity>> =
        dao.getAllSymptoms()

    fun getSymptomsByDate(
        date: String
    ): Flow<List<SymptomEntity>> {
        return dao.getSymptomsByDate(date)
    }

    suspend fun addSymptom(
        date: String,
        symptom: String,
        severity: Int,
        notes: String = ""
    ) {
        if (symptom.isBlank()) return

        dao.insertSymptom(
            SymptomEntity(
                date = date,
                symptom = symptom.trim(),
                severity = severity.coerceIn(1, 4),
                notes = notes.trim()
            )
        )
    }

    suspend fun updateSymptom(
        symptom: SymptomEntity
    ) {
        dao.updateSymptom(
            symptom.copy(
                severity = symptom.severity.coerceIn(1, 4)
            )
        )
    }

    suspend fun deleteSymptom(id: Long) {
        dao.deleteSymptomById(id)
    }

    suspend fun deleteSymptomByDate(
        date: String,
        symptom: String
    ) {
        dao.deleteSymptomByDate(date, symptom)
    }


    // =====================================
    // USER PROFILE
    // =====================================

    val profile: Flow<ProfileEntity?> =
        dao.getProfile()

    suspend fun updateProfile(
        name: String,
        cycleLength: Int,
        periodLength: Int
    ) {
        dao.saveProfile(
            ProfileEntity(
                id = 1,
                userName = name.trim().ifBlank {
                    "LunaCycle User"
                },
                cycleLength = cycleLength.coerceIn(15, 60),
                periodLength = periodLength.coerceIn(1, 30)
            )
        )
    }


    // =====================================
    // SELF CARE
    // =====================================

    val selfCareRecords: Flow<List<SelfCareEntity>> =
        dao.getAllSelfCare()

    fun getSelfCareByDate(
        date: String
    ): Flow<List<SelfCareEntity>> {
        return dao.getSelfCareByDate(date)
    }

    suspend fun saveSelfCare(
        date: String,
        activity: String,
        isCompleted: Boolean
    ) {
        dao.saveSelfCare(
            SelfCareEntity(
                date = date,
                activity = activity,
                isCompleted = isCompleted
            )
        )
    }

    suspend fun resetDailySelfCare(date: String) {
        dao.resetDailySelfCare(date)
    }


    // =====================================
    // REMINDER SETTINGS
    // =====================================

    val reminder: Flow<ReminderEntity?> =
        dao.getReminder()

    suspend fun saveReminder(
        isEnabled: Boolean,
        daysBefore: Int,
        hour: Int,
        minute: Int
    ) {
        dao.saveReminder(
            ReminderEntity(
                id = 1,
                isEnabled = isEnabled,
                daysBefore = daysBefore.coerceIn(0, 7),
                hour = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59)
            )
        )
    }
    suspend fun saveSymptomsForDate(
        date: String,
        symptoms: List<SymptomEntity>
    ) {
        val records = symptoms
            .filter { it.symptom.isNotBlank() }
            .map {
                it.copy(
                    date = date,
                    symptom = it.symptom.trim(),
                    severity = it.severity.coerceIn(1, 4),
                    notes = it.notes.trim()
                )
            }
            .distinctBy { it.symptom }

        dao.replaceSymptomsForDate(
            date = date,
            symptoms = records
        )
    }
}
