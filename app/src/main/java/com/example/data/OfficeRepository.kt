package com.example.data

import kotlinx.coroutines.flow.Flow

class OfficeRepository(private val officeDao: OfficeDao) {
    val allDocuments: Flow<List<OfficeDocument>> = officeDao.getAllDocuments()
    val allLogs: Flow<List<SyncLog>> = officeDao.getAllLogs()

    suspend fun getDocumentById(id: Long): OfficeDocument? {
        return officeDao.getDocumentById(id)
    }

    suspend fun insertDocument(doc: OfficeDocument): Long {
        return officeDao.insertDocument(doc)
    }

    suspend fun updateDocument(doc: OfficeDocument) {
        officeDao.updateDocument(doc)
    }

    suspend fun deleteDocument(doc: OfficeDocument) {
        officeDao.deleteDocument(doc)
    }

    suspend fun insertLog(message: String, docId: Long, docTitle: String) {
        officeDao.insertLog(
            SyncLog(
                message = message,
                documentId = docId,
                documentTitle = docTitle
            )
        )
    }

    suspend fun clearLogs() {
        officeDao.clearLogs()
    }
}
