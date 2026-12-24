package com.sijill.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "person_records")
data class PersonRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val nationality: String,
    val age: Int,
    val address: String,
    val governorate: String,
    val charge: String,
    val entryDate: String,
    val releaseDate: String = "",
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isReleased: Boolean
        get() = releaseDate.isNotBlank()
}
