package com.spatialcontacts.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.fasterxml.uuid.Generators
import java.util.*

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey val id: UUID = Generators.timeBasedGenerator().generate(),
    val name: String,
    val role: String? = null,
    val company: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val photoUri: String? = null,
    val notes: String? = null,
    val positionX: Double = 0.0,
    val positionY: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun copyWithUpdatedPosition(x: Double, y: Double): Contact = copy(
        positionX = x,
        positionY = y,
        updatedAt = System.currentTimeMillis()
    )

    fun copyWithUpdates(
        name: String? = null,
        role: String? = null,
        company: String? = null,
        phone: String? = null,
        email: String? = null,
        photoUri: String? = null,
        notes: String? = null
    ): Contact = copy(
        name = name ?: this.name,
        role = role ?? this.role,
        company = company ?? this.company,
        phone = phone ?? this.phone,
        email = email ?? this.email,
        photoUri = photoUri ?? this.photoUri,
        notes = notes ?? this.notes,
        updatedAt = System.currentTimeMillis()
    )
}