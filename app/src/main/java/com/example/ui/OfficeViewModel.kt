package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiManager
import com.example.data.OfficeDatabase
import com.example.data.OfficeDocument
import com.example.data.OfficeRepository
import com.example.data.SyncLog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class PrimaryScreen {
    object Home : PrimaryScreen()
    class WordEditor(val docId: Long) : PrimaryScreen()
    class ExcelEditor(val docId: Long) : PrimaryScreen()
    class PPTEditor(val docId: Long) : PrimaryScreen()
    class PdfViewer(val docId: Long) : PrimaryScreen()
}

class OfficeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: OfficeRepository

    val allDocuments: StateFlow<List<OfficeDocument>>
    val allLogs: StateFlow<List<SyncLog>>

    // Current screen orientation / routing state
    private val _currentScreen = MutableStateFlow<PrimaryScreen>(PrimaryScreen.Home)
    val currentScreen: StateFlow<PrimaryScreen> = _currentScreen.asStateFlow()

    // Active document being edited
    private val _editingDocument = MutableStateFlow<OfficeDocument?>(null)
    val editingDocument: StateFlow<OfficeDocument?> = _editingDocument.asStateFlow()

    // Syncing configurations
    private val _isAutoSyncEnabled = MutableStateFlow(true)
    val isAutoSyncEnabled: StateFlow<Boolean> = _isAutoSyncEnabled.asStateFlow()

    private val _activeCloudProvider = MutableStateFlow("Google Drive")
    val activeCloudProvider: StateFlow<String> = _activeCloudProvider.asStateFlow()

    // Sheet Editor states
    private val _sheetCells = MutableStateFlow<Map<String, String>>(emptyMap())
    val sheetCells: StateFlow<Map<String, String>> = _sheetCells.asStateFlow()

    private val _selectedExcelCell = MutableStateFlow<String?>("A1")
    val selectedExcelCell: StateFlow<String?> = _selectedExcelCell.asStateFlow()

    // PPT Editor states
    private val _pptSlides = MutableStateFlow<List<JSONObject>>(emptyList())
    // Exposing formatted slide strings so UI stays reactive
    private val _pptSlidesState = MutableStateFlow<List<SlideModel>>(emptyList())
    val pptSlidesState: StateFlow<List<SlideModel>> = _pptSlidesState.asStateFlow()

    private val _selectedSlideIndex = MutableStateFlow(0)
    val selectedSlideIndex: StateFlow<Int> = _selectedSlideIndex.asStateFlow()

    // PDF Annotation States
    private val _pdfHighlights = MutableStateFlow<List<String>>(emptyList())
    val pdfHighlights: StateFlow<List<String>> = _pdfHighlights.asStateFlow()

    private val _pdfComments = MutableStateFlow<List<String>>(emptyList())
    val pdfComments: StateFlow<List<String>> = _pdfComments.asStateFlow()

    // List of serialized screen ink stroke paths (as standard string representation)
    private val _pdfDrawings = MutableStateFlow<List<String>>(emptyList())
    val pdfDrawings: StateFlow<List<String>> = _pdfDrawings.asStateFlow()

    // AI Companion States
    private val _aiResult = MutableStateFlow<String?>(null)
    val aiResult: StateFlow<String?> = _aiResult.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    init {
        val database = OfficeDatabase.getDatabase(application)
        repository = OfficeRepository(database.officeDao())

        allDocuments = repository.allDocuments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allLogs = repository.allLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Prepopulate database if empty and start automatic back-up sync worker
        viewModelScope.launch {
            delay(300) // minor delay for DB init
            seedMockFiles()
            startPeriodicSyncWorker()
        }
    }

    // Navigation and Routing
    fun navigateTo(screen: PrimaryScreen) {
        _currentScreen.value = screen
        if (screen is PrimaryScreen.Home) {
            _editingDocument.value = null
        } else {
            loadActiveDocState(screen)
        }
    }

    fun goBack() {
        _currentScreen.value = PrimaryScreen.Home
        _editingDocument.value = null
    }

    private fun loadActiveDocState(screen: PrimaryScreen) {
        val docId = when (screen) {
            is PrimaryScreen.WordEditor -> screen.docId
            is PrimaryScreen.ExcelEditor -> screen.docId
            is PrimaryScreen.PPTEditor -> screen.docId
            is PrimaryScreen.PdfViewer -> screen.docId
            else -> 0L
        }
        if (docId != 0L) {
            viewModelScope.launch {
                val doc = repository.getDocumentById(docId)
                if (doc != null) {
                    _editingDocument.value = doc
                    parseDocSpecialState(doc)
                }
            }
        }
    }

    private fun parseDocSpecialState(doc: OfficeDocument) {
        Log.d("OfficeViewModel", "Parsing special state for document type: ${doc.type}")
        try {
            when (doc.type) {
                "XLSX" -> {
                    val json = JSONObject(doc.contentJson)
                    val cellsObj = json.optJSONObject("cells")
                    val map = mutableMapOf<String, String>()
                    if (cellsObj != null) {
                        val keys = cellsObj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            map[key] = cellsObj.optString(key)
                        }
                    }
                    _sheetCells.value = map
                    _selectedExcelCell.value = "A1"
                }
                "PPTX" -> {
                    val json = JSONObject(doc.contentJson)
                    val slidesArr = json.optJSONArray("slides")
                    val slidesList = mutableListOf<JSONObject>()
                    val modelsList = mutableListOf<SlideModel>()
                    if (slidesArr != null) {
                        for (i in 0 until slidesArr.length()) {
                            val sObj = slidesArr.getJSONObject(i)
                            slidesList.add(sObj)

                            val bulletsArr = sObj.optJSONArray("bullets")
                            val bulletsList = mutableListOf<String>()
                            if (bulletsArr != null) {
                                for (b in 0 until bulletsArr.length()) {
                                    bulletsList.add(bulletsArr.getString(b))
                                }
                            }
                            modelsList.add(
                                SlideModel(
                                    title = sObj.optString("title"),
                                    subtitle = sObj.optString("subtitle"),
                                    bullets = bulletsList
                                )
                            )
                        }
                    }
                    _pptSlides.value = slidesList
                    _pptSlidesState.value = modelsList
                    _selectedSlideIndex.value = 0
                }
                "PDF" -> {
                    val json = JSONObject(doc.contentJson)
                    val highArr = json.optJSONArray("highlights")
                    val highlights = mutableListOf<String>()
                    if (highArr != null) {
                        for (i in 0 until highArr.length()) {
                            highlights.add(highArr.getString(i))
                        }
                    }
                    _pdfHighlights.value = highlights

                    val commArr = json.optJSONArray("comments")
                    val comments = mutableListOf<String>()
                    if (commArr != null) {
                        for (i in 0 until commArr.length()) {
                            comments.add(commArr.getString(i))
                        }
                    }
                    _pdfComments.value = comments

                    val drawingsRaw = json.optString("drawings", "")
                    _pdfDrawings.value = if (drawingsRaw.isNotEmpty()) drawingsRaw.split("|||") else emptyList()
                }
            }
        } catch (e: Exception) {
            Log.e("OfficeViewModel", "Error parsing special document contents", e)
        }
    }

    // Periodic automatic background synchronization worker
    private suspend fun startPeriodicSyncWorker() {
        while (true) {
            delay(5000) // check for unsynced changes every 5 seconds
            if (_isAutoSyncEnabled.value) {
                val currentDocs = allDocuments.value
                val unsynced = currentDocs.filter { it.syncStatus == "LOCAL_ONLY" }
                for (doc in unsynced) {
                    // Update document state to SYNCING
                    val syncingDoc = doc.copy(syncStatus = "SYNCING")
                    repository.updateDocument(syncingDoc)
                    
                    val timeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    repository.insertLog(
                        message = "[$timeString] Auto-Syncing changes in document '${doc.title}' to ${_activeCloudProvider.value} cache...",
                        docId = doc.id,
                        docTitle = doc.title
                    )

                    delay(1500) // simulated upload upload transfer delay

                    // Update to SYNCED
                    val syncedDoc = syncingDoc.copy(syncStatus = "SYNCED", cloudProvider = _activeCloudProvider.value)
                    repository.updateDocument(syncedDoc)

                    val doneTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    repository.insertLog(
                        message = "[$doneTime] Successfully synced '${doc.title}' to Cloud Server (~${doc.fileSize}). Version current.",
                        docId = doc.id,
                        docTitle = doc.title
                    )
                }
            }
        }
    }

    // Save functions for different Document types
    fun saveWordText(newText: String) {
        val doc = _editingDocument.value ?: return
        if (doc.type != "DOCX") return
        
        viewModelScope.launch {
            val json = JSONObject()
            json.put("text", newText)
            
            val updatedDoc = doc.copy(
                contentJson = json.toString(),
                lastModified = System.currentTimeMillis(),
                syncStatus = "LOCAL_ONLY",
                fileSize = "${(newText.length / 1000f + 5).format(1)} KB"
            )
            repository.updateDocument(updatedDoc)
            _editingDocument.value = updatedDoc
        }
    }

    fun updateExcelCell(cellRef: String, content: String) {
        val doc = _editingDocument.value ?: return
        if (doc.type != "XLSX") return

        viewModelScope.launch {
            val updatedMap = _sheetCells.value.toMutableMap()
            updatedMap[cellRef] = content
            _sheetCells.value = updatedMap

            // Serialize updated cells map to JSON
            val json = JSONObject()
            val cellsObj = JSONObject()
            for ((key, value) in updatedMap) {
                cellsObj.put(key, value)
            }
            json.put("cells", cellsObj)

            val updatedDoc = doc.copy(
                contentJson = json.toString(),
                lastModified = System.currentTimeMillis(),
                syncStatus = "LOCAL_ONLY",
                fileSize = "${(updatedMap.size * 0.15 + 10).format(1)} KB"
            )
            repository.updateDocument(updatedDoc)
            _editingDocument.value = updatedDoc
        }
    }

    fun selectExcelCell(ref: String) {
        _selectedExcelCell.value = ref
    }

    // PPT Slide operations
    fun updateSlideContent(title: String, subtitle: String, bullets: List<String>) {
        val doc = _editingDocument.value ?: return
        if (doc.type != "PPTX") return
        val index = _selectedSlideIndex.value

        viewModelScope.launch {
            val updatedStateList = _pptSlidesState.value.toMutableList()
            if (index in updatedStateList.indices) {
                updatedStateList[index] = SlideModel(title, subtitle, bullets)
            } else {
                updatedStateList.add(SlideModel(title, subtitle, bullets))
            }
            _pptSlidesState.value = updatedStateList

            // Serialize back to json
            val jsonRoot = JSONObject()
            val slideArray = JSONArray()
            for (slide in updatedStateList) {
                val sObj = JSONObject()
                sObj.put("title", slide.title)
                sObj.put("subtitle", slide.subtitle)
                val bArr = JSONArray()
                for (b in slide.bullets) {
                    bArr.put(b)
                }
                sObj.put("bullets", bArr)
                slideArray.put(sObj)
            }
            jsonRoot.put("slides", slideArray)

            val updatedDoc = doc.copy(
                contentJson = jsonRoot.toString(),
                lastModified = System.currentTimeMillis(),
                syncStatus = "LOCAL_ONLY",
                fileSize = "${(updatedStateList.size * 12 + 25)} KB"
            )
            repository.updateDocument(updatedDoc)
            _editingDocument.value = updatedDoc
        }
    }

    fun addNPPTXSlide() {
        val doc = _editingDocument.value ?: return
        if (doc.type != "PPTX") return

        viewModelScope.launch {
            val updatedStateList = _pptSlidesState.value.toMutableList()
            updatedStateList.add(
                SlideModel(
                    title = "New Slide Title",
                    subtitle = "Theme Slide Subtitle",
                    bullets = listOf("• First bullet point content", "• Tap anywhere to edit layout")
                )
            )
            _pptSlidesState.value = updatedStateList

            // Save JSON representation
            val jsonRoot = JSONObject()
            val slideArray = JSONArray()
            for (slide in updatedStateList) {
                val sObj = JSONObject()
                sObj.put("title", slide.title)
                sObj.put("subtitle", slide.subtitle)
                val bArr = JSONArray()
                for (b in slide.bullets) {
                    bArr.put(b)
                }
                sObj.put("bullets", bArr)
                slideArray.put(sObj)
            }
            jsonRoot.put("slides", slideArray)

            val updatedDoc = doc.copy(
                contentJson = jsonRoot.toString(),
                lastModified = System.currentTimeMillis(),
                syncStatus = "LOCAL_ONLY"
            )
            repository.updateDocument(updatedDoc)
            _editingDocument.value = updatedDoc
            _selectedSlideIndex.value = updatedStateList.size - 1
        }
    }

    fun selectSlide(index: Int) {
        if (index in _pptSlidesState.value.indices) {
            _selectedSlideIndex.value = index
        }
    }

    fun deletePPTXSlide() {
        val doc = _editingDocument.value ?: return
        if (doc.type != "PPTX" || _pptSlidesState.value.size <= 1) return
        val index = _selectedSlideIndex.value

        viewModelScope.launch {
            val updatedStateList = _pptSlidesState.value.toMutableList()
            updatedStateList.removeAt(index)
            _pptSlidesState.value = updatedStateList

            // Serialize back to JSON
            val jsonRoot = JSONObject()
            val slideArray = JSONArray()
            for (slide in updatedStateList) {
                val sObj = JSONObject()
                sObj.put("title", slide.title)
                sObj.put("subtitle", slide.subtitle)
                val bArr = JSONArray()
                for (b in slide.bullets) {
                    bArr.put(b)
                }
                sObj.put("bullets", bArr)
                slideArray.put(sObj)
            }
            jsonRoot.put("slides", slideArray)

            val updatedDoc = doc.copy(
                contentJson = jsonRoot.toString(),
                lastModified = System.currentTimeMillis(),
                syncStatus = "LOCAL_ONLY"
            )
            repository.updateDocument(updatedDoc)
            _editingDocument.value = updatedDoc
            _selectedSlideIndex.value = (index - 1).coerceAtLeast(0)
        }
    }

    // PDF Annotation functions
    fun addPdfHighlight(highlight: String) {
        val doc = _editingDocument.value ?: return
        if (doc.type != "PDF") return

        viewModelScope.launch {
            val updated = _pdfHighlights.value.toMutableList()
            updated.add(highlight)
            _pdfHighlights.value = updated

            savePdfState(updated, _pdfComments.value, _pdfDrawings.value)
        }
    }

    fun addPdfComment(comment: String) {
        val doc = _editingDocument.value ?: return
        if (doc.type != "PDF") return

        viewModelScope.launch {
            val updated = _pdfComments.value.toMutableList()
            updated.add(comment)
            _pdfComments.value = updated

            savePdfState(_pdfHighlights.value, updated, _pdfDrawings.value)
        }
    }

    fun addPdfDrawingPath(pathData: String) {
        val doc = _editingDocument.value ?: return
        if (doc.type != "PDF") return

        viewModelScope.launch {
            val updated = _pdfDrawings.value.toMutableList()
            updated.add(pathData)
            _pdfDrawings.value = updated

            savePdfState(_pdfHighlights.value, _pdfComments.value, updated)
        }
    }

    fun clearPdfDrawings() {
        val doc = _editingDocument.value ?: return
        if (doc.type != "PDF") return

        viewModelScope.launch {
            _pdfDrawings.value = emptyList()
            savePdfState(_pdfHighlights.value, _pdfComments.value, emptyList())
        }
    }

    private suspend fun savePdfState(highlights: List<String>, comments: List<String>, drawings: List<String>) {
        val doc = _editingDocument.value ?: return
        val json = JSONObject()
        val highArr = JSONArray()
        for (h in highlights) highArr.put(h)
        json.put("highlights", highArr)

        val commArr = JSONArray()
        for (c in comments) commArr.put(c)
        json.put("comments", commArr)

        val drawingsJoined = drawings.joinToString("|||")
        json.put("drawings", drawingsJoined)

        val updatedDoc = doc.copy(
            contentJson = json.toString(),
            lastModified = System.currentTimeMillis(),
            syncStatus = "LOCAL_ONLY",
            fileSize = "${(highlights.size + comments.size + drawings.size) * 3 + 18} KB"
        )
        repository.updateDocument(updatedDoc)
        _editingDocument.value = updatedDoc
    }

    // Create New Files with Templates or Blank
    fun createNewDocument(title: String, type: String, templateOption: String) {
        viewModelScope.launch {
            val finalTitle = if (title.trim().isNotEmpty()) {
                if (title.contains(".")) title else "$title.${type.lowercase()}"
            } else {
                "Document_${System.currentTimeMillis() % 100000}.${type.lowercase()}"
            }

            val initialContent = generateTemplateJson(type, templateOption)
            val fileSz = when (type) {
                "DOCX" -> "12 KB"
                "XLSX" -> "22 KB"
                "PPTX" -> "48 KB"
                else -> "144 KB"
            }

            val newDoc = OfficeDocument(
                title = finalTitle,
                type = type,
                contentJson = initialContent,
                syncStatus = "LOCAL_ONLY",
                fileSize = fileSz
            )
            
            val newId = repository.insertDocument(newDoc)
            val timeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            repository.insertLog("[$timeString] Created new office file '$finalTitle' locally.", newId, finalTitle)

            // Direct route directly into editor for seamless, uninterrupted creative flow
            when (type) {
                "DOCX" -> navigateTo(PrimaryScreen.WordEditor(newId))
                "XLSX" -> navigateTo(PrimaryScreen.ExcelEditor(newId))
                "PPTX" -> navigateTo(PrimaryScreen.PPTEditor(newId))
                "PDF" -> navigateTo(PrimaryScreen.PdfViewer(newId))
            }
        }
    }

    private fun generateTemplateJson(type: String, templateOption: String): String {
        return when (type) {
            "DOCX" -> {
                val header = when (templateOption) {
                    "Corporate Memo" -> "MEMORANDUM\n\nTO: Exec Board\nFROM: Development Suite Team\nDATE: May 2026\nSUBJECT: Mobile UX Delivery"
                    "Meeting Minutes" -> "MEETING MINUTES\n\nProject Sync Details\nAttendees: Admin, VP, Architect\n\n- Key Decisions Made:\n"
                    "Project Proposal" -> "PROJECT CHARTER: MOBILE TRANSITION\n\nEXECUTIVE SUMMARY\nAiming to solve the portrait mobile edit alignment bugs."
                    else -> "Blank Word Document\n\nStart typing your legal drafts or specifications here..."
                }
                JSONObject().put("text", header).toString()
            }
            "XLSX" -> {
                val cells = JSONObject()
                when (templateOption) {
                    "Revenue Tracker" -> {
                        cells.put("A1", "Channel")
                        cells.put("B1", "Direct")
                        cells.put("C1", "Affiliate")
                        cells.put("D1", "Total")
                        cells.put("A2", "Product A Sales")
                        cells.put("B2", "12000")
                        cells.put("C2", "3400")
                        cells.put("D2", "=B2+C2")
                        cells.put("A3", "Maintenance Ops")
                        cells.put("B3", "4500")
                        cells.put("C3", "1200")
                        cells.put("D3", "=B3+C3")
                        cells.put("A4", "Gross Total Cash")
                        cells.put("B4", "=SUM(B2:B3)")
                        cells.put("C4", "=SUM(C2:C3)")
                        cells.put("D4", "=SUM(D2:D3)")
                    }
                    "Daily Expenses" -> {
                        cells.put("A1", "Expense Item")
                        cells.put("B1", "Target Allowance")
                        cells.put("C1", "Disbursed Budget")
                        cells.put("A2", "Marketing Ads")
                        cells.put("B2", "2000")
                        cells.put("C2", "2150")
                        cells.put("A3", "SaaS Subscriptions")
                        cells.put("B3", "500")
                        cells.put("C3", "480")
                        cells.put("A4", "Total Operating Spending")
                        cells.put("B4", "=SUM(B2:B3)")
                        cells.put("C4", "=SUM(C2:C3)")
                    }
                    else -> {
                        cells.put("A1", "Index Code")
                        cells.put("B1", "Primary Factor")
                        cells.put("A2", "Factor A")
                        cells.put("B2", "100")
                        cells.put("A3", "Factor B")
                        cells.put("B3", "200")
                        cells.put("A4", "Calculated Sum")
                        cells.put("B4", "=SUM(B2:B3)")
                    }
                }
                JSONObject().put("cells", cells).toString()
            }
            "PPTX" -> {
                val slidesArr = JSONArray()
                when (templateOption) {
                    "Sales Pitch" -> {
                        slidesArr.put(
                            JSONObject().put("title", "Premium Solution Proposal")
                                .put("subtitle", "Empowering operations with agile utilities")
                                .put("bullets", JSONArray().put("• Highly secure document containers").put("• Instant cloud-driven backup caches"))
                        )
                    }
                    "Quarterly Review" -> {
                        slidesArr.put(
                            JSONObject().put("title", "Q1 General Highlights")
                                .put("subtitle", "Surpassing milestones across target lines")
                                .put("bullets", JSONArray().put("• Key growth metrics up 24%").put("• Core service platform stable"))
                        )
                    }
                    else -> {
                        slidesArr.put(
                            JSONObject().put("title", "New Deck Presentation")
                                .put("subtitle", "Created via Modern Standard Template")
                                .put("bullets", JSONArray().put("• Double tap textbox to edit style").put("• Auto-align system active"))
                        )
                    }
                }
                JSONObject().put("slides", slidesArr).toString()
            }
            "PDF" -> {
                val comments = JSONArray()
                if (templateOption == "Review Draft") {
                    comments.put("Sticky Note: General legal provisions verified.")
                }
                JSONObject().put("highlights", JSONArray())
                    .put("comments", comments)
                    .put("drawings", "")
                    .toString()
            }
            else -> "{}"
        }
    }

    // Direct File Intent Opening Lifecycle
    fun openFileFromIntent(fileName: String, resolvedUri: String, fileExtension: String, extraContent: String?) {
        viewModelScope.launch {
            val matchedType = when (fileExtension.uppercase()) {
                "PDF" -> "PDF"
                "TXT", "DOCX", "DOC" -> "DOCX"
                "XLSX", "XLS", "CSV" -> "XLSX"
                "PPTX", "PPT" -> "PPTX"
                else -> "DOCX"
            }

            val docContent = if (!extraContent.isNullOrEmpty()) {
                if (matchedType == "DOCX") {
                    JSONObject().put("text", extraContent).toString()
                } else {
                    generateTemplateJson(matchedType, "Blank")
                }
            } else {
                generateTemplateJson(matchedType, "Blank")
            }

            // Verify if already registered
            val currentDocs = allDocuments.value
            val existing = currentDocs.find { it.title.equals(fileName, ignoreCase = true) }
            if (existing != null) {
                // If exists, directly load the existing record to avoid duplication
                navigateTo(
                    when (matchedType) {
                        "DOCX" -> PrimaryScreen.WordEditor(existing.id)
                        "XLSX" -> PrimaryScreen.ExcelEditor(existing.id)
                        "PPTX" -> PrimaryScreen.PPTEditor(existing.id)
                        else -> PrimaryScreen.PdfViewer(existing.id)
                    }
                )
            } else {
                // Insert a brand new working entity representing the opened file
                val newDoc = OfficeDocument(
                    title = fileName,
                    type = matchedType,
                    contentJson = docContent,
                    syncStatus = "LOCAL_ONLY",
                    fileSize = "${(docContent.length / 500f + 5).format(1)} KB"
                )
                val newId = repository.insertDocument(newDoc)
                val timeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                repository.insertLog("[$timeString] Launch source: opened external file '$fileName' direct from system launcher.", newId, fileName)

                navigateTo(
                    when (matchedType) {
                        "DOCX" -> PrimaryScreen.WordEditor(newId)
                        "XLSX" -> PrimaryScreen.ExcelEditor(newId)
                        "PPTX" -> PrimaryScreen.PPTEditor(newId)
                        else -> PrimaryScreen.PdfViewer(newId)
                    }
                )
            }
        }
    }

    fun deleteCurrentDocument() {
        val doc = _editingDocument.value ?: return
        viewModelScope.launch {
            repository.deleteDocument(doc)
            val timeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            repository.insertLog("[$timeString] Deleted document '${doc.title}' permanently.", 0, doc.title)
            navigateTo(PrimaryScreen.Home)
        }
    }

    // AI Companion integration (Gemini Model)
    fun askGemini(prompt: String, docType: String, docContent: String) {
        _aiLoading.value = true
        _aiResult.value = null

        viewModelScope.launch {
            val systemIns = """
                You are a senior professional office assistant embedded in NexOffice editing suite.
                Help the user query, draft, summarize or format their document.
                Current Document Type: $docType
                Provide structured, professional response text without unneeded chatty filler.
            """.trimIndent()

            val combinedPrompt = """
                Document Context:
                $docContent
                
                User Request:
                $prompt
            """.trimIndent()

            val response = GeminiManager.generateContent(combinedPrompt, systemIns)
            _aiResult.value = response
            _aiLoading.value = false
        }
    }

    fun clearAiResponse() {
        _aiResult.value = null
    }

    fun setAutoSync(enabled: Boolean) {
        _isAutoSyncEnabled.value = enabled
    }

    fun setCloudProvider(provider: String) {
        _activeCloudProvider.value = provider
        viewModelScope.launch {
            val timeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            repository.insertLog("[$timeString] Changed target cloud synchronization to: $provider.", 0, "")
        }
    }

    fun simulateManualCloudSync() {
        val doc = _editingDocument.value ?: return
        viewModelScope.launch {
            val timeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            repository.updateDocument(doc.copy(syncStatus = "SYNCING"))
            repository.insertLog("[$timeString] Manual cloud upload for '${doc.title}' initiated.", doc.id, doc.title)
            
            delay(1000)

            repository.updateDocument(doc.copy(syncStatus = "SYNCED", cloudProvider = _activeCloudProvider.value))
            val doneTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            repository.insertLog("[$doneTime] Sync finalized manually. Backup stored securely under Cloud Services.", doc.id, doc.title)

            // Reload active doc
            val updated = repository.getDocumentById(doc.id)
            if (updated != null) {
                _editingDocument.value = updated
            }
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    // DB seeding of initial professional data
    private suspend fun seedMockFiles() {
        val list = repository.allDocuments.stateIn(viewModelScope).value
        if (list.isNotEmpty()) return

        Log.d("OfficeViewModel", "No documents found. Seeding default template files...")

        val wordSeed = OfficeDocument(
            title = "NDA & Service Agreement.docx",
            type = "DOCX",
            contentJson = JSONObject().put("text", """CONFIDENTIAL NDA & SERVICE AGREEMENT

This Intellectual Property and Services Agreement ("Agreement") is entered into to protect proprietary technical specifications, design assets, and mathematical spreadsheet grids shared during evaluations.

1. PROPRIETARY CLAUSE
All assets, engineering blueprints, architectural descriptions, database designs, and functional models represent the exclusive structural property of the disclosing entity, protected by domestic and international copyright laws.

2. STORAGE SECURITY
The receiving party agrees to secure and safeguard all data with at least industry-grade practices, limiting accessibility strictly to senior engineers and executives on a strict need-to-know basis.

3. REMEDIES
Both parties acknowledge that unauthorized dissemination of document variables constitutes immediate, irreparable damage, entitling the disclosing party to direct court injunctions and punitive reparations.""").toString(),
            syncStatus = "SYNCED",
            cloudProvider = "Google Drive",
            fileSize = "22 KB"
        )

        val excelSeed = OfficeDocument(
            title = "Annual Operations Summary.xlsx",
            type = "XLSX",
            contentJson = JSONObject().put("cells", JSONObject()
                .put("A1", "Financial Area").put("B1", "Projected Budget").put("C1", "Actual Spending").put("D1", "Surplus/Deficit")
                .put("A2", "Product Infrastructure").put("B2", "80000").put("C2", "85500").put("D2", "=C2-B2")
                .put("A3", "Technical Content Dev").put("B3", "45000").put("C3", "42000").put("D3", "=C3-B3")
                .put("A4", "Operations & Legal Compliance").put("B4", "15000").put("C4", "16200").put("D4", "=C4-B4")
                .put("A5", "Marketing Campaigns").put("B5", "30000").put("C5", "29100").put("D5", "=C5-B5")
                .put("A6", "Aggregate Costs").put("B6", "=SUM(B2:B5)").put("C6", "=SUM(C2:C5)").put("D6", "=SUM(D2:D5)")
            ).toString(),
            syncStatus = "SYNCED",
            cloudProvider = "Google Drive",
            fileSize = "34 KB"
        )

        val pptSeed = OfficeDocument(
            title = "Premium Platform Pitch.pptx",
            type = "PPTX",
            contentJson = JSONObject().put("slides", JSONArray()
                .put(JSONObject().put("title", "NexOffice Productivity").put("subtitle", "The Smooth Portrait Editing Alternative").put("bullets", JSONArray().put("• Misaligned standard components solved").put("• Full typographic and grid control").put("• Auto backup sync tracking logs")))
                .put(JSONObject().put("title", "Advanced Spreadsheet Engine").put("subtitle", "Reactive formulas in real-time").put("bullets", JSONArray().put("• Dynamic formula chains: SUM, variance operations").put("• Complete portrait column layout").put("• Frozen header grids for tables")))
                .put(JSONObject().put("title", "Interactive PDF Annotator").put("subtitle", "Markup and direct handdrawn signatures").put("bullets", JSONArray().put("• Finger-drawn ink overlay captures signatures").put("• Yellow text-highlighting presets").put("• Sticky review notes anywhere on page")))
            ).toString(),
            syncStatus = "SYNCED",
            cloudProvider = "Google Drive",
            fileSize = "55 KB"
        )

        val pdfSeed = OfficeDocument(
            title = "Compliance Audit Spec.pdf",
            type = "PDF",
            contentJson = JSONObject()
                .put("highlights", JSONArray().put("Section 2.4: Approved with minor budget review.").put("Clause 9: Signature executed by CFO."))
                .put("comments", JSONArray().put("Comment: Ensure OneDrive parameters align").put("Note: Double check legal compliance stamp"))
                .put("drawings", "")
                .toString(),
            syncStatus = "SYNCED",
            cloudProvider = "Google Drive",
            fileSize = "188 KB"
        )

        repository.insertDocument(wordSeed)
        repository.insertDocument(excelSeed)
        repository.insertDocument(pptSeed)
        repository.insertDocument(pdfSeed)

        val timeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        repository.insertLog("[$timeString] Seeding completed: Loaded default high-fidelity template files.", 0, "System Init")
    }

    // Helper formatter
    private fun Float.format(digits: Int) = String.format(Locale.US, "%.${digits}f", this)
    private fun Double.format(digits: Int) = String.format(Locale.US, "%.${digits}f", this)
}

data class SlideModel(
    val title: String,
    val subtitle: String,
    val bullets: List<String>
)
