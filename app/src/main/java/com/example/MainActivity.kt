package com.example

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfficeDocument
import com.example.ui.FormulaEvaluator
import com.example.ui.OfficeViewModel
import com.example.ui.PrimaryScreen
import com.example.ui.theme.CloudSyncBlue
import com.example.ui.theme.DarkGrayBackground
import com.example.ui.theme.ExcelGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PdfRed
import com.example.ui.theme.PptOrange
import com.example.ui.theme.WordBlue
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: OfficeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Handle direct incoming files if opened at boot
        handleIntent(intent)

        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                MainAppContent(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        val dataUri = intent.data
        if (action == Intent.ACTION_VIEW && dataUri != null) {
            var displayName = "Opened_Document"
            var extension = "docx"
            var contentText: String? = null
            
            try {
                contentResolver.query(dataUri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        displayName = cursor.getString(nameIndex)
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error parsing URI cursor name", e)
            }
            
            if (displayName == "Opened_Document") {
                displayName = dataUri.lastPathSegment ?: "Document_${System.currentTimeMillis() % 1000}"
            }
            
            if (displayName.contains(".")) {
                extension = displayName.substringAfterLast(".").lowercase()
            }
            
            try {
                contentResolver.openInputStream(dataUri)?.use { inputStream ->
                    val bytes = inputStream.readBytes()
                    if (bytes.isNotEmpty()) {
                        contentText = String(bytes, Charsets.UTF_8).take(2000)
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error reading content stream", e)
            }
            
            viewModel.openFileFromIntent(displayName, dataUri.toString(), extension, contentText)
            Toast.makeText(this, "Opening file: $displayName", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun MainAppContent(viewModel: OfficeViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F5F7))
    ) {
        when (val screen = currentScreen) {
            is PrimaryScreen.Home -> HomeScreenDashboard(viewModel)
            is PrimaryScreen.WordEditor -> WordWorkspaceScreen(viewModel, screen.docId)
            is PrimaryScreen.ExcelEditor -> ExcelWorkspaceScreen(viewModel, screen.docId)
            is PrimaryScreen.PPTEditor -> PPTWorkspaceScreen(viewModel, screen.docId)
            is PrimaryScreen.PdfViewer -> PdfViewWorkspaceScreen(viewModel, screen.docId)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenDashboard(viewModel: OfficeViewModel) {
    val documents by viewModel.allDocuments.collectAsState()
    val syncLogs by viewModel.allLogs.collectAsState()
    val autoSyncEnabled by viewModel.isAutoSyncEnabled.collectAsState()
    val activeCloud by viewModel.activeCloudProvider.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") } // "ALL", "DOCX", "XLSX", "PPTX", "PDF"
    var showCreatePopup by remember { mutableStateOf(false) }
    var showCloudLogsPopup by remember { mutableStateOf(false) }
    var showCloudSelectMenu by remember { mutableStateOf(false) }

    val filteredDocs = documents.filter { doc ->
        val matchesSearch = doc.title.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "ALL" || doc.type == selectedCategory
        matchesSearch && matchesCategory
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3F5F7))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Premium Sleek Logo Badge "O"
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFF2563EB), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "O",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Column {
                            Text(
                                text = "OmniDocs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B1B1F)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(if (autoSyncEnabled) Color(0xFF22C55E) else Color(0xFF94A3B8), CircleShape)
                                )
                                Text(
                                    text = if (autoSyncEnabled) "Cloud Synced ($activeCloud)" else "Local Cache Only",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Cloud sync selector selector
                        Box {
                            IconButton(onClick = { showCloudSelectMenu = true }) {
                                Icon(
                                    imageVector = Icons.Filled.SyncAlt,
                                    contentDescription = "Change Cloud",
                                    tint = Color(0xFF475569)
                                )
                            }
                            DropdownMenu(
                                expanded = showCloudSelectMenu,
                                onDismissRequest = { showCloudSelectMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Google Drive") },
                                    onClick = {
                                        viewModel.setCloudProvider("Google Drive")
                                        showCloudSelectMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Microsoft OneDrive") },
                                    onClick = {
                                        viewModel.setCloudProvider("OneDrive")
                                        showCloudSelectMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Dropbox Cache") },
                                    onClick = {
                                        viewModel.setCloudProvider("Dropbox")
                                        showCloudSelectMenu = false
                                    }
                                )
                            }
                        }

                        IconButton(onClick = { showCloudLogsPopup = true }) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "Sync History Logs",
                                tint = Color(0xFF475569)
                            )
                        }

                        Button(
                            onClick = { viewModel.setAutoSync(!autoSyncEnabled) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (autoSyncEnabled) Color(0xFFECFDF5) else Color(0xFFF1F5F9),
                                contentColor = if (autoSyncEnabled) ExcelGreen else Color(0xFF475569)
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = if (autoSyncEnabled) "Synced" else "Offline",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search documents, spreadsheets...", color = Color(0xFF94A3B8), fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color(0xFF94A3B8)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp))
                        .testTag("search_files_field"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFFCBD5E1),
                        unfocusedBorderColor = Color(0xFFF1F5F9),
                        cursorColor = Color(0xFF2563EB)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category selection pills row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryPill(title = "All Files", active = selectedCategory == "ALL", color = Color(0xFF2563EB)) {
                        selectedCategory = "ALL"
                    }
                    CategoryPill(title = "Word (Docx)", active = selectedCategory == "DOCX", color = WordBlue) {
                        selectedCategory = "DOCX"
                    }
                    CategoryPill(title = "Excel (Xlsx)", active = selectedCategory == "XLSX", color = ExcelGreen) {
                        selectedCategory = "XLSX"
                    }
                    CategoryPill(title = "PowerPoint (Pptx)", active = selectedCategory == "PPTX", color = PptOrange) {
                        selectedCategory = "PPTX"
                    }
                    CategoryPill(title = "Adobe PDF", active = selectedCategory == "PDF", color = PdfRed) {
                        selectedCategory = "PDF"
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreatePopup = true },
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(bottom = 16.dp, end = 8.dp)
                    .size(64.dp)
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp))
                    .testTag("create_document_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create New Document", modifier = Modifier.size(32.dp))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF3F5F7))
        ) {
            if (filteredDocs.isEmpty()) {
                // Empty state tip
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = "No documents found",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No compatible files match",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap the '+' bubble to create a Word document, spreadsheet, slide presentation, or register drawing comment markups.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "RECENT DOCUMENTS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)
                        )
                    }
                    items(filteredDocs) { doc ->
                        DocumentRowCard(doc = doc, onClick = {
                            viewModel.navigateTo(
                                when (doc.type) {
                                    "DOCX" -> PrimaryScreen.WordEditor(doc.id)
                                    "XLSX" -> PrimaryScreen.ExcelEditor(doc.id)
                                    "PPTX" -> PrimaryScreen.PPTEditor(doc.id)
                                    else -> PrimaryScreen.PdfViewer(doc.id)
                                }
                            )
                        })
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }

            // GORGEOUS, PORTRAIT-OPTIMIZED PERFECTLY ALIGNED "CREATE" OVERLAY DIALOG 
            // Satisfies: "This app is not optimised for android portrait layout, create pop up box is misaligned, no ui after selection of create button"
            AnimatedVisibility(
                visible = showCreatePopup,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showCreatePopup = false }
                ) {
                    AlignedCreateBottomSheet(
                        viewModel = viewModel,
                        onDismiss = { showCreatePopup = false },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    )
                }
            }

            // Show sync history logs panel overlay
            AnimatedVisibility(
                visible = showCloudLogsPopup,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { showCloudLogsPopup = false }
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .fillMaxHeight(0.7f)
                            .align(Alignment.Center)
                            .clickable(enabled = false) {},
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Cloud Backup Logs",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Button(
                                    onClick = { viewModel.clearLogs() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Color.Red),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Clear All", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color(0xFFE2E8F0))
                            Spacer(modifier = Modifier.height(12.dp))

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (syncLogs.isEmpty()) {
                                    item {
                                        Text(
                                            text = "No log records. Edit document elements to trigger direct cloud-sync logs.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(16.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    items(syncLogs) { log ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CloudSync,
                                                contentDescription = "Syncing info",
                                                tint = CloudSyncBlue,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .offset(y = 2.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = log.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFF334155),
                                                    fontWeight = FontWeight.Normal
                                                )
                                                if (log.documentTitle.isNotEmpty()) {
                                                    Text(
                                                        text = "Ref: ${log.documentTitle}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF64748B),
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(top = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { showCloudLogsPopup = false },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                            ) {
                                Text("Close Panel")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryPill(title: String, active: Boolean, color: Color, onClick: () -> Unit) {
    val bgModifier = if (active) {
        Modifier.background(color = color, shape = RoundedCornerShape(20.dp))
    } else {
        Modifier
            .background(color = Color.White, shape = RoundedCornerShape(20.dp))
            .border(width = 1.dp, color = Color(0xFFE2E8F0), shape = RoundedCornerShape(20.dp))
    }

    Box(
        modifier = bgModifier
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) Color.White else Color(0xFF475569),
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun DocumentRowCard(doc: OfficeDocument, onClick: () -> Unit) {
    val themeColor = when (doc.type) {
        "DOCX" -> WordBlue
        "XLSX" -> ExcelGreen
        "PPTX" -> PptOrange
        else -> PdfRed
    }

    val icon = when (doc.type) {
        "DOCX" -> Icons.Filled.Description
        "XLSX" -> Icons.Filled.GridOn
        "PPTX" -> Icons.Filled.Slideshow
        else -> Icons.Filled.PictureAsPdf
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(themeColor.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = doc.type,
                    tint = themeColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = doc.type,
                        style = MaterialTheme.typography.labelSmall,
                        color = themeColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = doc.fileSize,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(doc.lastModified)),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }

            // Sync Status bubble
            Box(
                modifier = Modifier
                    .background(
                        color = when (doc.syncStatus) {
                            "SYNCED" -> Color(0xFFECFDF5)
                            "SYNCING" -> Color(0xFFEFF6FF)
                            else -> Color(0xFFFEF2F2)
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (doc.syncStatus) {
                            "SYNCED" -> Icons.Filled.CloudDone
                            "SYNCING" -> Icons.Filled.Loop
                            else -> Icons.Filled.CloudQueue
                        },
                        contentDescription = "Sync status icon",
                        tint = when (doc.syncStatus) {
                            "SYNCED" -> ExcelGreen
                            "SYNCING" -> CloudSyncBlue
                            else -> Color.Gray
                        },
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when (doc.syncStatus) {
                            "SYNCED" -> "Backup"
                            "SYNCING" -> "Saving..."
                            else -> "Local"
                        },
                        fontSize = 10.sp,
                        color = when (doc.syncStatus) {
                            "SYNCED" -> ExcelGreen
                            "SYNCING" -> CloudSyncBlue
                            else -> Color(0xFF475569)
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// GORGEOUS ALIGNED PORTRAIT BOTTOM SHEET CREATOR
// Addresses misalignment, provides extremely rich template selector + inputs
@Composable
fun AlignedCreateBottomSheet(
    viewModel: OfficeViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var docTitle by remember { mutableStateOf("") }
    var docType by remember { mutableStateOf("DOCX") } // "DOCX", "XLSX", "PPTX", "PDF"
    var selectedTemplate by remember { mutableStateOf("Blank") }

    val templates = when (docType) {
        "DOCX" -> listOf("Blank", "Corporate Memo", "Meeting Minutes", "Project Proposal")
        "XLSX" -> listOf("Blank", "Revenue Tracker", "Daily Expenses")
        "PPTX" -> listOf("Blank", "Sales Pitch", "Quarterly Review")
        else -> listOf("Blank", "Review Draft")
    }

    LaunchedEffect(docType) {
        selectedTemplate = "Blank"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Drag handle lookalike
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color.LightGray, RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "New Office File",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Text(
                text = "Align precise margins using dynamic corporate layouts",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Choose Type Grid
            Text(text = "Document Format", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("DOCX", "Word Doc", WordBlue),
                    Triple("XLSX", "Workbook", ExcelGreen),
                    Triple("PPTX", "Slides", PptOrange),
                    Triple("PDF", "PDF Spec", PdfRed)
                ).forEach { (type, label, color) ->
                    val isSel = docType == type
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSel) color.copy(alpha = 0.15f) else Color(0xFFF1F5F9),
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) color else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { docType = type }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = when (type) {
                                "DOCX" -> Icons.Filled.Description
                                "XLSX" -> Icons.Filled.GridOn
                                "PPTX" -> Icons.Filled.Slideshow
                                else -> Icons.Filled.PictureAsPdf
                            },
                            contentDescription = label,
                            tint = if (isSel) color else Color.Gray,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) color else Color(0xFF64748B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Name field
            Text(text = "File Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            TextField(
                value = docTitle,
                onValueChange = { docTitle = it },
                placeholder = { Text("e.g. Sales Report Q3", fontSize = 14.sp) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                    .testTag("new_document_title_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF8FAFC),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Template slider list
            Text(text = "Choose Design Layout Template", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                templates.forEach { temp ->
                    val isSel = selectedTemplate == temp
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSel) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedTemplate = temp }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = temp,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSel) Color.White else Color(0xFF475569)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Color(0xFF475569)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.createNewDocument(docTitle, docType, selectedTemplate)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("confirm_create_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (docType) {
                            "DOCX" -> WordBlue
                            "XLSX" -> ExcelGreen
                            "PPTX" -> PptOrange
                            else -> PdfRed
                        }
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Generate Draft", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}


// WORD / DOCX WORKSPACE
@Composable
fun WordWorkspaceScreen(viewModel: OfficeViewModel, docId: Long) {
    val doc by viewModel.editingDocument.collectAsState()
    var rawText by remember { mutableStateOf("") }
    var showAiAssistant by remember { mutableStateOf(false) }

    LaunchedEffect(doc) {
        doc?.let {
            try {
                val json = JSONObject(it.contentJson)
                rawText = json.optString("text", "")
            } catch (e: Exception) {
                rawText = it.contentJson
            }
        }
    }

    var textStyleBold by remember { mutableStateOf(false) }
    var textStyleItalic by remember { mutableStateOf(false) }
    var textStyleUnderline by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            WorkspaceTopBar(
                title = doc?.title ?: "Word Document",
                themeColor = WordBlue,
                syncStatus = doc?.syncStatus ?: "LOCAL_ONLY",
                onBack = {
                    viewModel.saveWordText(rawText)
                    viewModel.goBack()
                },
                onManualSync = { viewModel.simulateManualCloudSync() },
                onDelete = { viewModel.deleteCurrentDocument() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE2E8F0))
        ) {
            // Typing Formats Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FormatIconButton(isActive = textStyleBold, icon = Icons.Filled.FormatBold, label = "Bold") {
                    textStyleBold = !textStyleBold
                }
                FormatIconButton(isActive = textStyleItalic, icon = Icons.Filled.FormatItalic, label = "Italic") {
                    textStyleItalic = !textStyleItalic
                }
                FormatIconButton(isActive = textStyleUnderline, icon = Icons.Filled.FormatUnderlined, label = "Underline") {
                    textStyleUnderline = !textStyleUnderline
                }
                Divider(
                    modifier = Modifier
                        .height(24.dp)
                        .width(1.dp)
                        .padding(horizontal = 4.dp),
                    color = Color.LightGray
                )
                IconButton(onClick = { /* Align Left */ }) {
                    Icon(Icons.Filled.FormatAlignLeft, contentDescription = "Align Left", tint = Color.Gray)
                }
                IconButton(onClick = { /* Bullet points */ }) {
                    Icon(Icons.Filled.FormatListBulleted, contentDescription = "List", tint = Color.Gray)
                }

                Spacer(modifier = Modifier.weight(1f))

                // Gemini button
                Button(
                    onClick = { showAiAssistant = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF6FF), contentColor = CloudSyncBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(34.dp).testTag("gemini_assistant_trigger")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI draft", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Word Page Paper layout Container
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(4.dp, RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BasicTextField(
                            value = rawText,
                            onValueChange = {
                                rawText = it
                                viewModel.saveWordText(it)
                            },
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                fontFamily = FontFamily.Default,
                                fontWeight = if (textStyleBold) FontWeight.Bold else FontWeight.Normal,
                                fontStyle = if (textStyleItalic) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal,
                                textDecoration = if (textStyleUnderline) androidx.compose.ui.text.style.TextDecoration.Underline else androidx.compose.ui.text.style.TextDecoration.None,
                                color = Color(0xFF334155)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("doc_text_input_area")
                        )

                        Divider(color = Color(0xFFF1F5F9))
                        
                        // Counts
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Words: ${rawText.split("\\s+".toRegex()).filter { it.isNotEmpty() }.size}  |  Characters: ${rawText.length}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Text(
                                text = "Page 1 of 1",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Inline popup side slide-up AI Assistant panel
                androidx.compose.animation.AnimatedVisibility(
                    visible = showAiAssistant,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    AiAssistantWidget(
                        viewModel = viewModel,
                        currentContent = rawText,
                        docType = "DOCX",
                        onClose = { showAiAssistant = false },
                        onApplyDraft = { drafted ->
                            rawText = drafted
                            viewModel.saveWordText(drafted)
                            showAiAssistant = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FormatIconButton(isActive: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .background(
                color = if (isActive) Color(0xFFF1F5F9) else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            )
            .border(
                width = 1.dp,
                color = if (isActive) Color.LightGray else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            )
            .size(36.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (isActive) WordBlue else Color.DarkGray, modifier = Modifier.size(18.dp))
    }
}


// EXCEL / XLSX WORKSPACE
@Composable
fun ExcelWorkspaceScreen(viewModel: OfficeViewModel, docId: Long) {
    val doc by viewModel.editingDocument.collectAsState()
    val cells by viewModel.sheetCells.collectAsState()
    val selectedCell by viewModel.selectedExcelCell.collectAsState()

    var formulaInput by remember { mutableStateOf("") }
    var editModeCell by remember { mutableStateOf<String?>(null) }
    var cellTextInput by remember { mutableStateOf("") }

    LaunchedEffect(selectedCell, cells) {
        selectedCell?.let {
            formulaInput = cells[it] ?: ""
        }
    }

    Scaffold(
        topBar = {
            WorkspaceTopBar(
                title = doc?.title ?: "Spreadsheet Workbook",
                themeColor = ExcelGreen,
                syncStatus = doc?.syncStatus ?: "LOCAL_ONLY",
                onBack = { viewModel.goBack() },
                onManualSync = { viewModel.simulateManualCloudSync() },
                onDelete = { viewModel.deleteCurrentDocument() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F5F9))
        ) {
            // Excel Formula input bar (Addresses cell cramped issues in portrait)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = selectedCell ?: "A1",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ExcelGreen
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "fx",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.LightGray,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = formulaInput,
                    onValueChange = {
                        formulaInput = it
                        selectedCell?.let { cell ->
                            viewModel.updateExcelCell(cell, it)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("excel_formula_input_bar")
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(4.dp))
                        .padding(8.dp),
                    textStyle = TextStyle(fontSize = 14.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF1E293B)),
                    singleLine = true
                )
            }

            // A-K Column, 1-20 Row Scrollable Sheet Grid
            val columns = listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J")
            val scrollHorizontalState = rememberScrollState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .horizontalScroll(scrollHorizontalState)
            ) {
                Column(modifier = Modifier.fillMaxHeight()) {
                    // Header Letters Row
                    Row(
                        modifier = Modifier.background(Color(0xFFE2E8F0))
                    ) {
                        // Empty spacer cell corner
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(28.dp)
                                .border(0.5.dp, Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("", fontSize = 11.sp)
                        }

                        columns.forEach { col ->
                            Box(
                                modifier = Modifier
                                    .width(86.dp)
                                    .height(28.dp)
                                    .border(0.5.dp, Color.LightGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(col, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                            }
                        }
                    }

                    // Main rows viewport scroller
                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        items(20) { rowIndex ->
                            val rowNum = rowIndex + 1
                            Row {
                                // Left Index Number Cell
                                Box(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .height(34.dp)
                                        .background(Color(0xFFF1F5F9))
                                        .border(0.5.dp, Color.LightGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(rowNum.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                }

                                // Interactive data input columns
                                columns.forEach { col ->
                                    val cellRef = "$col$rowNum"
                                    val isSel = selectedCell == cellRef
                                    val cellFormula = cells[cellRef] ?: ""
                                    // Evaluate formula context inside cell lookup
                                    val cellDisplay = if (cellFormula.startsWith("=")) {
                                        FormulaEvaluator.evaluate(cellFormula, cells)
                                    } else {
                                        cellFormula
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(86.dp)
                                            .height(34.dp)
                                            .background(if (isSel) Color(0xFFEFF6FF) else Color.White)
                                            .border(
                                                width = if (isSel) 2.dp else 0.5.dp,
                                                color = if (isSel) ExcelGreen else Color(0xFFE2E8F0)
                                            )
                                            .clickable {
                                                viewModel.selectExcelCell(cellRef)
                                            },
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (editModeCell == cellRef) {
                                            BasicTextField(
                                                value = cellTextInput,
                                                onValueChange = {
                                                    cellTextInput = it
                                                    viewModel.updateExcelCell(cellRef, it)
                                                    formulaInput = it
                                                },
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.White)
                                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                                textStyle = TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                keyboardActions = KeyboardActions(onDone = {
                                                    editModeCell = null
                                                })
                                            )
                                        } else {
                                            Text(
                                                text = cellDisplay,
                                                fontSize = 12.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = if (cellFormula.startsWith("=")) ExcelGreen else Color(0xFF1E293B),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .padding(horizontal = 6.dp)
                                                    .clickable {
                                                        viewModel.selectExcelCell(cellRef)
                                                        editModeCell = cellRef
                                                        cellTextInput = cellFormula
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Operations Row bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Double-tap cell to type direct data",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            selectedCell?.let { cell ->
                                if (cell.length >= 2) {
                                    val col = cell[0]
                                    val formula = "=$col${2}+$col${3}+$col${4}+$col${5}"
                                    viewModel.updateExcelCell(cell, "=$col" + "2+" + "$col" + "3")
                                    viewModel.updateExcelCell(cell, "=SUM(${col}2:${col}5)")
                                    formulaInput = "=SUM(${col}2:${col}5)"
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFECFDF5), contentColor = ExcelGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Auto-Sum", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// POWERPOINT / PPTX WORKSPACE
@Composable
fun PPTWorkspaceScreen(viewModel: OfficeViewModel, docId: Long) {
    val doc by viewModel.editingDocument.collectAsState()
    val slidesState by viewModel.pptSlidesState.collectAsState()
    val selectedIndex by viewModel.selectedSlideIndex.collectAsState()

    var slideshowMode by remember { mutableStateOf(false) }

    // Themes Changer lists
    var activeThemeIdx by remember { mutableStateOf(0) }
    val themes = listOf(
        Triple("Classic Ivory", Color(0xFFFAF9F6), Color(0xFF1E293B)),
        Triple("Carbon Luxe", Color(0xFF121212), Color(0xFFF1F5F9)),
        Triple("Emerald Corporate", Color(0xFFECFDF5), Color(0xFF0F5132)),
        Triple("Sunset Royal", Color(0xFFFFF7ED), Color(0xFF9A3412))
    )

    if (slideshowMode) {
        FullScreenSlideshow(
            slides = slidesState,
            initialIndex = selectedIndex,
            themeBg = themes[activeThemeIdx].second,
            themeText = themes[activeThemeIdx].third,
            onClose = { slideshowMode = false }
        )
        return
    }

    Scaffold(
        topBar = {
            WorkspaceTopBar(
                title = doc?.title ?: "Presentation Slides",
                themeColor = PptOrange,
                syncStatus = doc?.syncStatus ?: "LOCAL_ONLY",
                onBack = { viewModel.goBack() },
                onManualSync = { viewModel.simulateManualCloudSync() },
                onDelete = { viewModel.deleteCurrentDocument() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE2E8F0))
        ) {
            // Theme selection Row bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Design Theme: ", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    themes.forEachIndexed { idx, (n, _, _) ->
                        Box(
                            modifier = Modifier
                                .background(
                                    if (activeThemeIdx == idx) PptOrange else Color(0xFFF1F5F9),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { activeThemeIdx = idx }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                n,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (activeThemeIdx == idx) Color.White else Color(0xFF475569)
                            )
                        }
                    }
                }
            }

            // Central large slide preview layout with custom theme colours
            val activeSlide = slidesState.getOrNull(selectedIndex)
            
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (activeSlide != null) {
                    var slideTitleInput by remember(selectedIndex) { mutableStateOf(activeSlide.title) }
                    var slideSubtitleInput by remember(selectedIndex) { mutableStateOf(activeSlide.subtitle) }

                    // Presentation page card
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(4.dp, RoundedCornerShape(8.dp)),
                        colors = CardDefaults.cardColors(containerColor = themes[activeThemeIdx].second)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                        ) {
                            BasicTextField(
                                value = slideTitleInput,
                                onValueChange = {
                                    slideTitleInput = it
                                    viewModel.updateSlideContent(it, slideSubtitleInput, activeSlide.bullets)
                                },
                                textStyle = TextStyle(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themes[activeThemeIdx].third
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ppt_slide_title_editor_input")
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            BasicTextField(
                                value = slideSubtitleInput,
                                onValueChange = {
                                    slideSubtitleInput = it
                                    viewModel.updateSlideContent(slideTitleInput, it, activeSlide.bullets)
                                },
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    color = themes[activeThemeIdx].third.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = themes[activeThemeIdx].third.copy(alpha = 0.15f))
                            Spacer(modifier = Modifier.height(16.dp))

                            // Bullet points
                            activeSlide.bullets.forEachIndexed { bulletIdx, bullet ->
                                var bulletInput by remember(selectedIndex, bulletIdx) { mutableStateOf(bullet) }
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    BasicTextField(
                                        value = bulletInput,
                                        onValueChange = {
                                            bulletInput = it
                                            val bList = activeSlide.bullets.toMutableList()
                                            bList[bulletIdx] = it
                                            viewModel.updateSlideContent(slideTitleInput, slideSubtitleInput, bList)
                                        },
                                        textStyle = TextStyle(fontSize = 13.sp, color = themes[activeThemeIdx].third),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Add a slide to begin presentation drafting.")
                    }
                }
            }

            // Slide thumbnail deck selector strip (at bottom)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE2E8F0))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Thumbnails lazy row
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slidesState.forEachIndexed { idx, slide ->
                        val isSel = selectedIndex == idx
                        Column(
                            modifier = Modifier
                                .width(80.dp)
                                .height(56.dp)
                                .background(
                                    if (isSel) PptOrange.copy(alpha = 0.15f) else Color(0xFFF1F5F9),
                                    RoundedCornerShape(4.dp)
                                )
                                .border(
                                    width = if (isSel) 2.dp else 1.dp,
                                    color = if (isSel) PptOrange else Color.LightGray,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .clickable { viewModel.selectSlide(idx) }
                                .padding(4.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                slide.title,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("#${idx + 1}", fontSize = 7.sp, color = Color.Gray)
                                Icon(Icons.Filled.GridOn, contentDescription = null, modifier = Modifier.size(8.dp), tint = Color.LightGray)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Operations: Add, delete slide, slides show play
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { viewModel.addNPPTXSlide() },
                        modifier = Modifier
                            .background(Color(0xFFEFF6FF), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Slide", tint = CloudSyncBlue, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = { viewModel.deletePPTXSlide() },
                        modifier = Modifier
                            .background(Color(0xFFFEF2F2), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Slide", tint = PdfRed, modifier = Modifier.size(18.dp))
                    }
                    Button(
                        onClick = { slideshowMode = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PptOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play presentation slideshow", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Present", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// FULLSCREEN LANDSCAPE SLIDES PRESENTATION VIEW
@Composable
fun FullScreenSlideshow(
    slides: List<com.example.ui.SlideModel>,
    initialIndex: Int,
    themeBg: Color,
    themeText: Color,
    onClose: () -> Unit
) {
    var activeIdx by remember { mutableStateOf(initialIndex) }
    val currentSlide = slides.getOrNull(activeIdx)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(themeBg)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (currentSlide != null) {
                Text(
                    text = currentSlide.title,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = themeText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = currentSlide.subtitle,
                    fontSize = 18.sp,
                    color = themeText.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.widthIn(max = 500.dp)
                ) {
                    currentSlide.bullets.forEach { bullet ->
                        Text(
                            text = bullet,
                            fontSize = 16.sp,
                            color = themeText,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Overlay Navigation and Close
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { activeIdx = (activeIdx - 1).coerceAtLeast(0) },
                enabled = activeIdx > 0,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.3f))
            ) {
                Text("Previous", color = Color.White)
            }

            Text(
                text = "Slide ${activeIdx + 1} of ${slides.size}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = themeText.copy(alpha = 0.5f)
            )

            Row {
                Button(
                    onClick = { activeIdx = (activeIdx + 1).coerceAtLeast(0).coerceAtMost(slides.size - 1) },
                    enabled = activeIdx < slides.size - 1,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.3f))
                ) {
                    Text("Next", color = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = PdfRed)
                ) {
                    Text("Exit", color = Color.White)
                }
            }
        }
    }
}


// PDF VIEW & MARKUP INTEGRATED SIGNER
@Composable
fun PdfViewWorkspaceScreen(viewModel: OfficeViewModel, docId: Long) {
    val doc by viewModel.editingDocument.collectAsState()
    val highlights by viewModel.pdfHighlights.collectAsState()
    val comments by viewModel.pdfComments.collectAsState()
    val drawings by viewModel.pdfDrawings.collectAsState()

    var activePenColor by remember { mutableStateOf(PdfRed) }
    var activeToolMode by remember { mutableStateOf("INK") } // "INK", "HIGHLIGHT", "COMMENT"
    var showAddCommentDialog by remember { mutableStateOf(false) }
    var newCommentText by remember { mutableStateOf("") }

    // Intercept hand drawing touch movements inside Canvas
    val currentDrawingPath = remember { mutableStateListOf<Offset>() }

    Scaffold(
        topBar = {
            WorkspaceTopBar(
                title = doc?.title ?: "PDF Specification Document",
                themeColor = PdfRed,
                syncStatus = doc?.syncStatus ?: "LOCAL_ONLY",
                onBack = { viewModel.goBack() },
                onManualSync = { viewModel.simulateManualCloudSync() },
                onDelete = { viewModel.deleteCurrentDocument() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFcbd5e1))
        ) {
            // PDF Markup and Pen choosing control bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Ink, Highlight, Comment chooser tools
                    ToolSelectorPill(label = "Ink Draw", icon = Icons.Filled.Brush, active = activeToolMode == "INK") {
                        activeToolMode = "INK"
                    }
                    ToolSelectorPill(label = "Highlight", icon = Icons.Filled.FormatColorText, active = activeToolMode == "HIGHLIGHT") {
                        activeToolMode = "HIGHLIGHT"
                    }
                    ToolSelectorPill(label = "Add Comment", icon = Icons.Filled.Comment, active = activeToolMode == "COMMENT") {
                        activeToolMode = "COMMENT"
                        showAddCommentDialog = true
                    }
                }

                // Pen color switcher
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(PdfRed, Color.Blue, Color.Black, Color.Yellow).forEach { c ->
                        val isSel = activePenColor == c
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(c, CircleShape)
                                .border(
                                    width = if (isSel) 2.dp else 0.dp,
                                    color = if (isSel) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    activePenColor = c
                                    if (c == Color.Yellow) activeToolMode = "HIGHLIGHT"
                                }
                        )
                    }
                }
            }

            // PDF Content and Ink Layer Drawing Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // PDF page render simulation
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(4.dp, RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .padding(16.dp)
                        .pointerInput(activeToolMode) {
                            if (activeToolMode == "INK") {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        currentDrawingPath.clear()
                                        currentDrawingPath.add(offset)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        currentDrawingPath.add(change.position)
                                    },
                                    onDragEnd = {
                                        // Package drag path list to serialized format
                                        if (currentDrawingPath.size > 1) {
                                            val pathString = currentDrawingPath
                                                .joinToString(",") { "${it.x}:${it.y}" } + "#${activePenColor.value}"
                                            viewModel.addPdfDrawingPath(pathString)
                                        }
                                        currentDrawingPath.clear()
                                    }
                                )
                            }
                        }
                ) {
                    // Raw PDF content templates 
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "PRODUCT DESIGN SPECIFICATIONS & BLUEPRINTS",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = PdfRed
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "1. PURPOSE SECTION\nThis specification lists dimensions, components, and alignments for standard mobile portrait rendering interfaces.\n\n2. ALIGNMENT PARAMETERS\n- All Create dialogues must align using center-horizontal grid-locking anchors.\n- Secondary actions display inside overlay card structures with adequate padding spacing to prevent cutoffs.",
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp,
                            fontFamily = FontFamily.Serif,
                            color = Color(0xFF1E293B)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Render Highlight markers list
                        highlights.forEach { high ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Yellow.copy(alpha = 0.35f))
                                    .padding(4.dp)
                            ) {
                                Text(high, fontSize = 11.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        // Render Comments Sticky list
                        comments.forEach { comm ->
                            Row(
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .background(Color(0xFFFFFBEB), RoundedCornerShape(6.dp))
                                    .border(0.5.dp, Color(0xFFFCD34D), RoundedCornerShape(6.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Comment, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(comm, fontSize = 11.sp, color = Color(0xFF78350F))
                            }
                        }
                    }

                    // DRAWING BRUSH LAYER
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Render stored drawing paths
                        drawings.forEach { drawing ->
                            if (drawing.isNotEmpty() && drawing.contains("#")) {
                                val parts = drawing.split("#")
                                val pointsRaw = parts[0]
                                val colorLong = parts.getOrNull(1)?.toLongOrNull() ?: PdfRed.value.toLong()
                                val brushColor = Color(colorLong.toULong())

                                Log.d("PDFCanvas", "Drawing lines parsed, total parts: ${pointsRaw.length}")

                                val coords = pointsRaw.split(",")
                                val pathPoints = coords.mapNotNull { coord ->
                                    val xy = coord.split(":")
                                    if (xy.size == 2) {
                                        val x = xy[0].toFloatOrNull()
                                        val y = xy[1].toFloatOrNull()
                                        if (x != null && y != null) Offset(x, y) else null
                                    } else null
                                }

                                if (pathPoints.size > 1) {
                                    for (i in 0 until pathPoints.size - 1) {
                                        drawLine(
                                            color = brushColor,
                                            start = pathPoints[i],
                                            end = pathPoints[i + 1],
                                            strokeWidth = 4f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }

                        // Render active/current drawing lines
                        if (currentDrawingPath.size > 1) {
                            for (i in 0 until currentDrawingPath.size - 1) {
                                drawLine(
                                    color = activePenColor,
                                    start = currentDrawingPath[i],
                                    end = currentDrawingPath[i + 1],
                                    strokeWidth = 4f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            // Floating command bar for PDF signatures
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sign with finger when 'Ink Draw' is active",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.clearPdfDrawings() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF2F2), contentColor = PdfRed),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Clear Drawing", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            viewModel.addPdfHighlight("Highlighted standard clause spec on ${SimpleDateFormat("hh:mm", Locale.getDefault()).format(Date())}")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF6FF), contentColor = CloudSyncBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Add Highlight", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Standard input dialog for comments
            if (showAddCommentDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(0.85f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Sticky Comment", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = newCommentText,
                                onValueChange = { newCommentText = it },
                                placeholder = { Text("Enter reviewer notes...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { showAddCommentDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                                ) {
                                    Text("Cancel")
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (newCommentText.trim().isNotEmpty()) {
                                            viewModel.addPdfComment(newCommentText)
                                            newCommentText = ""
                                        }
                                        showAddCommentDialog = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PdfRed)
                                ) {
                                    Text("Save Sticky")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolSelectorPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                color = if (active) PdfRed else Color(0xFFF1F5F9),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else Color.Gray,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 10.sp, color = if (active) Color.White else Color.DarkGray, fontWeight = FontWeight.SemiBold)
        }
    }
}


// GENERAL WORKSPACE NAVIGATION BAR AND UTILS
@Composable
fun WorkspaceTopBar(
    title: String,
    themeColor: Color,
    syncStatus: String,
    onBack: () -> Unit,
    onManualSync: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("app_back_arrow_button")) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back back to Files dashboard", tint = Color.DarkGray)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                if (syncStatus == "SYNCED") ExcelGreen else CloudSyncBlue,
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (syncStatus == "SYNCED") "Synced to Cloud" else "Local storage cache",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
        }

        Row {
            // Force manual sync button
            IconButton(onClick = onManualSync, modifier = Modifier.testTag("manual_cloud_sync_button")) {
                Icon(
                    imageVector = Icons.Filled.CloudSync,
                    contentDescription = "Force manual sync to Cloud Services",
                    tint = themeColor
                )
            }

            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_document_button")) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete Document", tint = Color.Gray)
            }
        }
    }
}


// INLINE COLLAPSIBLE AI WRITER WIDGET
@Composable
fun AiAssistantWidget(
    viewModel: OfficeViewModel,
    currentContent: String,
    docType: String,
    onClose: () -> Unit,
    onApplyDraft: (String) -> Unit
) {
    val aiResult by viewModel.aiResult.collectAsState()
    val aiLoading by viewModel.aiLoading.collectAsState()
    var aiQueryInput by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gemini Author Assistant", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                IconButton(onClick = onClose) {
                    Text("✕", color = Color.Gray, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (aiResult != null) {
                // Display Generated suggestions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = aiResult ?: "",
                        fontSize = 12.sp,
                        color = Color(0xFFE2E8F0),
                        modifier = Modifier
                            .height(130.dp)
                            .verticalScroll(rememberScrollState())
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.clearAiResponse() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.LightGray)
                        ) {
                            Text("Retry")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                aiResult?.let {
                                    if (!it.contains("Error: Gemini API Key")) {
                                        onApplyDraft(it)
                                    } else {
                                        viewModel.clearAiResponse()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
                        ) {
                            Text("Insert into Page")
                        }
                    }
                }
            } else if (aiLoading) {
                // Loading spinner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Gemini is framing draft layout...", color = Color.LightGray, fontSize = 12.sp)
                }
            } else {
                // Empty prompt input
                Column {
                    OutlinedTextField(
                        value = aiQueryInput,
                        onValueChange = { aiQueryInput = it },
                        placeholder = { Text("Ask Gemini: e.g. Write a professional service NDA draft...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = Color(0xFF475569)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Powered by Gemini 3.5 Flash", fontSize = 10.sp, color = Color.Gray)
                        Button(
                            onClick = {
                                if (aiQueryInput.trim().isNotEmpty()) {
                                    viewModel.askGemini(aiQueryInput, docType, currentContent)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Generate", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
