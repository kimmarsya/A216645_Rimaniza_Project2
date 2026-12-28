package com.example.a216645_rimaniza_lab1

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.a216645_rimaniza_lab1.data.database.LunaCycleDatabase
import com.example.a216645_rimaniza_lab1.data.entity.PeriodEntity
import com.example.a216645_rimaniza_lab1.data.entity.SymptomEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPersistenceTest {
    @Test fun dataSurvivesDatabaseReopeningAndCanBeDeleted() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "project2_room_test"
        context.deleteDatabase(name)
        fun open() = Room.databaseBuilder(context, LunaCycleDatabase::class.java, name).build()
        try {
            val first = open()
            try {
                first.cycleDao().insertPeriod(PeriodEntity("2026-12-15"))
                first.cycleDao().insertSymptom(
                    SymptomEntity(date = "2026-12-15", symptom = "Cramps", severity = 2)
                )
            } finally { first.close() }

            val second = open()
            try {
                val dao = second.cycleDao()
                assertTrue(dao.isPeriodDate("2026-12-15"))
                val log = dao.getSymptomsByDate("2026-12-15").first().single()
                assertEquals("Cramps", log.symptom)
                assertEquals(2, log.severity)
                dao.deleteSymptomById(log.id)
                dao.deletePeriod("2026-12-15")
                assertTrue(dao.getSymptomsByDate("2026-12-15").first().isEmpty())
                assertFalse(dao.isPeriodDate("2026-12-15"))
            } finally { second.close() }
        } finally { context.deleteDatabase(name) }
    }
}
