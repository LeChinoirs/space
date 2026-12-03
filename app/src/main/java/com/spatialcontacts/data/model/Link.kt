package com.spatialcontacts.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(
    tableName = "links",
    primaryKeys = ["sourceId", "targetId"]
)
data class Link(
    val sourceId: UUID,
    val targetId: UUID,
    val createdAt: Long = System.currentTimeMillis()
) {
    // Ensure consistent ordering for equality/lookup
    fun orderedPair(): Pair<UUID, UUID> =
        if (sourceId.toString() < targetId.toString()) sourceId to targetId else targetId to sourceId

    companion object {
        fun create(source: UUID, target: UUID): Link = Link(
            sourceId = if (source.toString() < target.toString()) source else target,
            targetId = if (source.toString() < target.toString()) target else source
        )
    }
}