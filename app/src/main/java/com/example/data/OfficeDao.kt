package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OfficeDao {
    @Query("SELECT * FROM office_documents ORDER BY lastModified DESC")
    fun getAllDocuments(): Flow<List<OfficeDocument>>

    @Query("SELECT * FROM office_documents WHERE id = :id")
    suspend fun getDocumentById(id: Long): OfficeDocument?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: OfficeDocument): Long

    @Update
    suspend fun updateDocument(doc: OfficeDocument)

    @Delete
    suspend fun deleteDocument(doc: OfficeDocument)

    @Query("SELECT * FROM sync_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<SyncLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SyncLog)

    @Query("DELETE FROM sync_logs")
    suspend fun clearLogs()
}
