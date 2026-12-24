package com.sijill.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonRepositoryTest {

    private val sampleRecords = listOf(
        PersonRecord(
            id = 1,
            fullName = "أحمد محمد علي السالم",
            nationality = "يمني",
            age = 34,
            address = "حي السبعين",
            governorate = "صنعاء",
            charge = "مخالفة إدارية",
            entryDate = "2025/03/10",
            releaseDate = ""
        ),
        PersonRecord(
            id = 2,
            fullName = "خالد عبدالله حسن المنصور",
            nationality = "يمني",
            age = 29,
            address = "حي المعلا",
            governorate = "عدن",
            charge = "نزاع مالي",
            entryDate = "2024/11/05",
            releaseDate = "2025/05/05"
        )
    )

    @Test
    fun isReleased_reflectsReleaseDate() {
        assertFalse(sampleRecords[0].isReleased)
        assertTrue(sampleRecords[1].isReleased)
    }

    @Test
    fun filterRecords_filtersByStatus() {
        val inCustody = PersonRepository.filterRecords(sampleRecords, "", RecordFilter.IN_CUSTODY)
        assertEquals(1, inCustody.size)
        assertEquals(1L, inCustody[0].id)

        val released = PersonRepository.filterRecords(sampleRecords, "", RecordFilter.RELEASED)
        assertEquals(1, released.size)
        assertEquals(2L, released[0].id)
    }

    @Test
    fun filterRecords_searchesByNameGovernorateAndCharge() {
        assertEquals(1, PersonRepository.filterRecords(sampleRecords, "أحمد", RecordFilter.ALL).size)
        assertEquals(1, PersonRepository.filterRecords(sampleRecords, "عدن", RecordFilter.ALL).size)
        assertEquals(1, PersonRepository.filterRecords(sampleRecords, "نزاع مالي", RecordFilter.ALL).size)
        assertEquals(0, PersonRepository.filterRecords(sampleRecords, "غير موجود", RecordFilter.ALL).size)
    }
}
