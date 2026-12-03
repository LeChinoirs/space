package com.spatialcontacts

import android.app.Application
import com.spatialcontacts.data.local.AppDatabase
import com.spatialcontacts.ui.util.Haptics

class SpatialContactsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize database
        AppDatabase.getDatabase(this)
        // Initialize haptics
        Haptics.initialize(this)
    }

    companion object {
        var context: SpatialContactsApp? = null
            private set
    }
}