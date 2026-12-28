package com.example.a216645_rimaniza_lab1

import com.example.a216645_rimaniza_lab1.data.remote.NearbyCareRepository
import com.example.a216645_rimaniza_lab1.data.remote.distanceKm
import org.junit.Assert.*
import org.junit.Test

class NearbyCareRepositoryTest {

    @Test
    fun filterUsesCorrectCoordinatesAndRadius() {
        val filter = NearbyCareRepository.buildFilter(
            2.929123,
            101.777456
        )

        assertEquals(
            "circle:101.777,2.929,5000",
            filter
        )
    }

    @Test
    fun distanceAtSameLocationIsZero() {
        assertEquals(
            0.0,
            distanceKm(2.93, 101.77, 2.93, 101.77),
            0.001
        )
    }

    @Test
    fun distanceOneDegreeAtEquator() {
        assertEquals(
            111.2,
            distanceKm(0.0, 0.0, 1.0, 0.0),
            0.2
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidCoordinatesRejected() {
        NearbyCareRepository.buildFilter(100.0, 0.0)
    }
}