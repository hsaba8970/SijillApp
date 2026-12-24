package com.sijill.app.data

import kotlinx.coroutines.flow.Flow

enum class RecordFilter {
    ALL,
    IN_CUSTODY,
    RELEASED
}

class PersonRepository(private val dao: PersonDao) {

    val allRecords: Flow<List<PersonRecord>> = dao.getAllRecords()

    fun getRecordById(id: Long): Flow<PersonRecord?> = dao.getRecordById(id)

    suspend fun getRecordByIdOnce(id: Long): PersonRecord? = dao.getRecordByIdOnce(id)

    suspend fun insert(record: PersonRecord): Long = dao.insert(record)

    suspend fun update(record: PersonRecord) = dao.update(record)

    suspend fun delete(record: PersonRecord) = dao.delete(record)

    suspend fun insertSampleData() {
        val samples = listOf(
            PersonRecord(
                fullName = "أحمد محمد علي السالم",
                nationality = "يمني",
                age = 34,
                address = "حي السبعين - شارع الستين",
                governorate = "صنعاء",
                charge = "مخالفة إدارية",
                entryDate = "2025/03/10",
                releaseDate = ""
            ),
            PersonRecord(
                fullName = "خالد عبدالله حسن المنصور",
                nationality = "يمني",
                age = 29,
                address = "حي المعلا - الشارع الرئيسي",
                governorate = "عدن",
                charge = "نزاع مالي",
                entryDate = "2024/11/05",
                releaseDate = "2025/05/05"
            ),
            PersonRecord(
                fullName = "سعيد ناصر صالح القحطاني",
                nationality = "يمني",
                age = 41,
                address = "شارع جمال - وسط المدينة",
                governorate = "تعز",
                charge = "قضية مرورية",
                entryDate = "2025/01/20",
                releaseDate = ""
            )
        )
        dao.insertAll(samples)
    }

    companion object {
        fun filterRecords(
            records: List<PersonRecord>,
            query: String,
            filter: RecordFilter
        ): List<PersonRecord> {
            val trimmed = query.trim().lowercase()
            return records.filter { record ->
                val matchesFilter = when (filter) {
                    RecordFilter.ALL -> true
                    RecordFilter.IN_CUSTODY -> !record.isReleased
                    RecordFilter.RELEASED -> record.isReleased
                }
                val matchesQuery = trimmed.isEmpty() ||
                    record.fullName.lowercase().contains(trimmed) ||
                    record.governorate.lowercase().contains(trimmed) ||
                    record.charge.lowercase().contains(trimmed) ||
                    record.nationality.lowercase().contains(trimmed) ||
                    record.address.lowercase().contains(trimmed)
                matchesFilter && matchesQuery
            }
        }
    }
}
