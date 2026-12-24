package com.sijill.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Query("SELECT * FROM person_records ORDER BY createdAt DESC")
    fun getAllRecords(): Flow<List<PersonRecord>>

    @Query("SELECT * FROM person_records WHERE id = :id")
    fun getRecordById(id: Long): Flow<PersonRecord?>

    @Query("SELECT * FROM person_records WHERE id = :id")
    suspend fun getRecordByIdOnce(id: Long): PersonRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: PersonRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<PersonRecord>)

    @Update
    suspend fun update(record: PersonRecord)

    @Delete
    suspend fun delete(record: PersonRecord)

    @Query("DELETE FROM person_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
