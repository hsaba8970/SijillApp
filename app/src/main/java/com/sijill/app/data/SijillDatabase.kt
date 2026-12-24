package com.sijill.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PersonRecord::class],
    version = 1,
    exportSchema = false
)
abstract class SijillDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao

    companion object {
        @Volatile
        private var INSTANCE: SijillDatabase? = null

        fun getInstance(context: Context): SijillDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SijillDatabase::class.java,
                    "sijill_database.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
