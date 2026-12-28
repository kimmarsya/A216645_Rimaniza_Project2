
package com.example.a216645_rimaniza_lab1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a216645_rimaniza_lab1.data.entity.*
import com.example.a216645_rimaniza_lab1.data.repository.CycleRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class PeriodCycle(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val duration: Int
)

class CycleViewModel(
    private val repository: CycleRepository
) : ViewModel() {

    // =====================================
    // ROOM STATEFLOW
    // =====================================

    val periodDates: StateFlow<List<String>> =
        repository.periodDates
            .map { records ->
                records.map { it.date }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    val logs: StateFlow<List<SymptomEntity>> =
        repository.symptoms.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val profile: StateFlow<ProfileEntity> =
        repository.profile
            .map { it ?: ProfileEntity() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = ProfileEntity()
            )

    val selfCareProgress: StateFlow<List<SelfCareEntity>> =
        repository.selfCareRecords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val reminder: StateFlow<ReminderEntity> =
        repository.reminder
            .map { it ?: ReminderEntity() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = ReminderEntity()
            )


    // =====================================
    // PERIOD MANAGEMENT
    // =====================================

    fun togglePeriodDate(date: String) {
        val selectedDate = LocalDate.parse(date)

        if (selectedDate.isAfter(LocalDate.now())) return

        viewModelScope.launch {
            repository.togglePeriodDate(date)
        }
    }

    fun isPeriodDate(date: String): Boolean {
        return periodDates.value.contains(date)
    }

    fun getTotalPeriodDays(): Int {
        return periodDates.value.size
    }

    fun getLatestPeriodDate(): String? {
        return periodDates.value.maxOrNull()
    }

    fun getPeriodDay(date: String): Int? {

        if (!isPeriodDate(date)) return null

        val currentDate = LocalDate.parse(date)
        var startDate = currentDate

        while (
            periodDates.value.contains(
                startDate.minusDays(1).toString()
            )
        ) {
            startDate = startDate.minusDays(1)
        }

        return ChronoUnit.DAYS.between(
            startDate,
            currentDate
        ).toInt() + 1
    }


    // =====================================
    // CYCLE HISTORY
    // =====================================

    private fun buildCycles(
        dates: List<String>
    ): List<PeriodCycle> {

        val sortedDates = dates
            .mapNotNull {
                runCatching {
                    LocalDate.parse(it)
                }.getOrNull()
            }
            .distinct()
            .sorted()

        if (sortedDates.isEmpty()) {
            return emptyList()
        }

        val cycles = mutableListOf<PeriodCycle>()

        var startDate = sortedDates.first()
        var endDate = startDate

        for (date in sortedDates.drop(1)) {

            if (date == endDate.plusDays(1)) {

                endDate = date

            } else {

                cycles.add(
                    PeriodCycle(
                        startDate = startDate,
                        endDate = endDate,
                        duration = ChronoUnit.DAYS.between(
                            startDate,
                            endDate
                        ).toInt() + 1
                    )
                )

                startDate = date
                endDate = date
            }
        }

        cycles.add(
            PeriodCycle(
                startDate = startDate,
                endDate = endDate,
                duration = ChronoUnit.DAYS.between(
                    startDate,
                    endDate
                ).toInt() + 1
            )
        )

        return cycles.reversed()
    }

    val cycleHistory: StateFlow<List<PeriodCycle>> =
        periodDates
            .map { buildCycles(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )


    // =====================================
    // PERIOD PREDICTION
    // =====================================

    val nextPredictedPeriod: StateFlow<LocalDate?> =
        combine(
            cycleHistory,
            profile
        ) { cycles, userProfile ->

            cycles.firstOrNull()
                ?.startDate
                ?.plusDays(
                    userProfile.cycleLength.toLong()
                )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun getDaysUntilNextPeriod(): Long? {

        val predictedDate =
            nextPredictedPeriod.value ?: return null

        return ChronoUnit.DAYS.between(
            LocalDate.now(),
            predictedDate
        )
    }

    fun isPredictedPeriodDate(
        date: String
    ): Boolean {

        val predictedStart =
            nextPredictedPeriod.value ?: return false

        val selectedDate = LocalDate.parse(date)

        val predictedEnd = predictedStart.plusDays(
            profile.value.periodLength.toLong() - 1
        )

        return !selectedDate.isBefore(predictedStart) &&
                !selectedDate.isAfter(predictedEnd)
    }


    // =====================================
    // SYMPTOM MANAGEMENT
    // =====================================

    fun addSymptom(
        date: String,
        symptom: String,
        severity: Int,
        notes: String = ""
    ) {
        if (symptom.isBlank()) return

        viewModelScope.launch {
            repository.addSymptom(
                date = date,
                symptom = symptom,
                severity = severity,
                notes = notes
            )
        }
    }

    fun deleteSymptom(id: Long) {
        viewModelScope.launch {
            repository.deleteSymptom(id)
        }
    }

    fun updateSymptom(symptom: SymptomEntity) {
        viewModelScope.launch {
            repository.updateSymptom(symptom)
        }
    }

    fun getSymptomsByDate(
        date: String
    ): List<SymptomEntity> {

        return logs.value.filter {
            it.date == date
        }
    }

    fun deleteSymptomByDate(
        date: String,
        symptom: String
    ) {
        viewModelScope.launch {
            repository.deleteSymptomByDate(
                date,
                symptom
            )
        }
    }


    // =====================================
    // PROFILE MANAGEMENT
    // =====================================

    fun updateProfile(
        name: String,
        cycleLength: Int,
        periodLength: Int = profile.value.periodLength
    ) {
        viewModelScope.launch {
            repository.updateProfile(
                name = name,
                cycleLength = cycleLength,
                periodLength = periodLength
            )
        }
    }


    // =====================================
    // SELF CARE MANAGEMENT
    // =====================================

    fun isSelfCareCompleted(
        date: String,
        activity: String
    ): Boolean {

        return selfCareProgress.value.any {
            it.date == date &&
                    it.activity == activity &&
                    it.isCompleted
        }
    }

    fun toggleSelfCare(
        date: String,
        activity: String
    ) {

        val newStatus =
            !isSelfCareCompleted(date, activity)

        viewModelScope.launch {
            repository.saveSelfCare(
                date = date,
                activity = activity,
                isCompleted = newStatus
            )
        }
    }

    fun resetDailySelfCare(date: String) {
        viewModelScope.launch {
            repository.resetDailySelfCare(date)
        }
    }


    // =====================================
    // HEALTH INSIGHTS
    // =====================================

    fun getAverageSeverity(): Double {

        val records = logs.value

        if (records.isEmpty()) return 0.0

        return records.map {
            it.severity
        }.average()
    }

    fun getMostFrequentSymptom(): String {

        return logs.value
            .groupingBy { it.symptom }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "None"
    }

    fun getSymptomFrequency(): Map<String, Int> {

        return logs.value
            .groupingBy { it.symptom }
            .eachCount()
            .toList()
            .sortedByDescending { it.second }
            .toMap()
    }

    fun getAveragePeriodDuration(): Double {

        val cycles = cycleHistory.value

        if (cycles.isEmpty()) return 0.0

        return cycles.map {
            it.duration
        }.average()
    }

    fun getAverageCycleLength(): Double {

        val cycles = cycleHistory.value
            .sortedBy { it.startDate }

        if (cycles.size < 2) return 0.0

        return cycles.zipWithNext { first, second ->

            ChronoUnit.DAYS.between(
                first.startDate,
                second.startDate
            ).toDouble()

        }.average()
    }


    // =====================================
    // REMINDER SETTINGS
    // =====================================

    fun saveReminder(
        isEnabled: Boolean,
        daysBefore: Int,
        hour: Int,
        minute: Int
    ) {
        viewModelScope.launch {
            repository.saveReminder(
                isEnabled = isEnabled,
                daysBefore = daysBefore,
                hour = hour,
                minute = minute
            )
        }
    }
    suspend fun saveSymptomsForDate(
        date: String,
        symptoms: List<SymptomEntity>
    ) {
        require(
            !LocalDate.parse(date).isAfter(LocalDate.now())
        ) {
            "Future symptoms cannot be recorded."
        }

        repository.saveSymptomsForDate(
            date = date,
            symptoms = symptoms
        )
    }
    fun setSelfCareCompleted(
        date: String,
        activity: String,
        isCompleted: Boolean
    ) {
        viewModelScope.launch {
            repository.saveSelfCare(
                date = date,
                activity = activity,
                isCompleted = isCompleted
            )
        }
    }
    suspend fun persistReminderSettings(
        isEnabled: Boolean,
        daysBefore: Int,
        hour: Int,
        minute: Int
    ) {
        repository.saveReminder(
            isEnabled = isEnabled,
            daysBefore = daysBefore,
            hour = hour,
            minute = minute
        )
    }
}
