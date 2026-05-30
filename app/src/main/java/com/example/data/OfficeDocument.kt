package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "office_documents")
data class OfficeDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "DOCX", "XLSX", "PPTX", "PDF"
    val contentJson: String,
    val lastModified: Long = System.currentTimeMillis(),
    val syncStatus: String = "LOCAL_ONLY", // "SYNCED", "SYNCING", "LOCAL_ONLY"
    val cloudProvider: String = "Google Drive",
    val fileSize: String = "15 KB"
)
