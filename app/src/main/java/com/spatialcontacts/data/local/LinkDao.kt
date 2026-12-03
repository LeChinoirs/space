package com.spatialcontacts.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.spatialcontacts.data.model.Link
import java.util.UUID

@Dao
interface LinkDao {
    @Query("SELECT * FROM links")
    fun getAllLinks(): LiveData<List<Link>>

    @Query("SELECT * FROM links WHERE sourceId = :id OR targetId = :id")
    fun getLinksForContact(id: UUID): LiveData<List<Link>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLink(link: Link)

    @Query("DELETE FROM links WHERE (sourceId = :source AND targetId = :target) OR (sourceId = :target AND targetId = :source)")
    suspend fun deleteLink(source: UUID, target: UUID)

    @Query("DELETE FROM links WHERE sourceId = :id OR targetId = :id")
    suspend fun deleteLinksForContact(id: UUID)

    @Query("SELECT COUNT(*) FROM links WHERE (sourceId = :source AND targetId = :target) OR (sourceId = :target AND targetId = :source)")
    suspend fun linkExists(source: UUID, target: UUID): Int
}