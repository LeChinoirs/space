package com.spatialcontacts.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.data.model.Link
import java.util.UUID

@Database(
    entities = [Contact::class, Link::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun linkDao(): LinkDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spatial_contacts.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @androidx.room.TypeConverter
    fun fromUuid(uuid: UUID?): String? = uuid?.toString()

    @androidx.room.TypeConverter
    fun toUuid(str: String?): UUID? = str?.let { UUID.fromString(it) }
}