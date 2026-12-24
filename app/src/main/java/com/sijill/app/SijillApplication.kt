package com.sijill.app

import android.app.Application
import com.sijill.app.data.PersonRepository
import com.sijill.app.data.SijillDatabase

class SijillApplication : Application() {
    val database: SijillDatabase by lazy { SijillDatabase.getInstance(this) }
    val repository: PersonRepository by lazy { PersonRepository(database.personDao()) }
}
