package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.BugReportEntity
import com.example.data.local.PersonalNoteEntity
import com.example.data.remote.ReportSeverity
import com.example.export.PdfExporter
import com.example.ui.theme.MyanmarBodyFontFamily

@Composable
fun NotebookScreen(
    notes: List<PersonalNoteEntity>,
    bugReports: List<BugReportEntity>,
    onSaveNote: (existingId: String?, lessonId: String, title: String, content: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSaveBugReport: (
        existingId: String?,
        title: String,
        target: String,
        vulnClass: String,
        severity: ReportSeverity,
        stepsToReproduce: String,
        impact: String,
        remediation: String
    ) -> Unit,
    onDeleteBugReport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingReport by remember { mutableStateOf<BugReportEntity?>(null) }
    var showReportDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<PersonalNoteEntity?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingReport = null
                        showReportDialog = true
                    } else {
                        editingNote = null
                        showNoteDialog = true
                    }
                },
                modifier = Modifier.testTag("notebook_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = if (selectedTab == 0) "New Bug Report" else "New Study Note"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bug Report Notebook",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Cloud-Synced Reports & Notes • PDF Export",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            PdfExporter.exportAllNotesAndReportsPdf(context, notes, bugReports)
                                .onSuccess { file -> PdfExporter.sharePdf(context, file) }
                                .onFailure {
                                    Toast.makeText(context, "PDF Export failed: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                        },
                        modifier = Modifier.testTag("export_all_pdf_button")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export All")
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Bug Reports (${bugReports.size})") },
                        modifier = Modifier.testTag("tab_bug_reports")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Study Notes (${notes.size})") },
                        modifier = Modifier.testTag("tab_study_notes")
                    )
                }

                if (selectedTab == 0) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (bugReports.isEmpty()) {
                            item {
                                EmptyNotebookCard(
                                    icon = Icons.Filled.BugReport,
                                    title = "No Bug Reports Yet",
                                    subtitle = "Tap + to draft a professional bug bounty report with Severity, Steps to Reproduce, Impact, Remediation, and one-tap PDF export."
                                )
                            }
                        } else {
                            items(bugReports, key = { it.id }) { report ->
                                BugReportCard(
                                    report = report,
                                    onExportPdf = {
                                        PdfExporter.exportBugReportPdf(context, report)
                                            .onSuccess { file -> PdfExporter.sharePdf(context, file) }
                                            .onFailure {
                                                Toast.makeText(context, "PDF Export failed", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    onEdit = {
                                        editingReport = report
                                        showReportDialog = true
                                    },
                                    onDelete = { onDeleteBugReport(report.id) }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (notes.isEmpty()) {
                            item {
                                EmptyNotebookCard(
                                    icon = Icons.Filled.NoteAlt,
                                    title = "No Study Notes Yet",
                                    subtitle = "Tap + to write Burmese/English recon commands, JS patterns, or API endpoints you want to remember."
                                )
                            }
                        } else {
                            items(notes, key = { it.id }) { note ->
                                PersonalNoteCard(
                                    note = note,
                                    onEdit = {
                                        editingNote = note
                                        showNoteDialog = true
                                    },
                                    onDelete = { onDeleteNote(note.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        BugReportEditorDialog(
            initial = editingReport,
            onDismiss = { showReportDialog = false },
            onSave = { title, target, vulnClass, severity, steps, impact, remediation ->
                onSaveBugReport(editingReport?.id, title, target, vulnClass, severity, steps, impact, remediation)
                showReportDialog = false
            }
        )
    }

    if (showNoteDialog) {
        NoteEditorDialog(
            initial = editingNote,
            onDismiss = { showNoteDialog = false },
            onSave = { lessonId, title, content ->
                onSaveNote(editingNote?.id, lessonId, title, content)
                showNoteDialog = false
            }
        )
    }
}

@Composable
private fun EmptyNotebookCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BugReportCard(
    report: BugReportEntity,
    onExportPdf: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_card_${report.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = when (report.severity) {
                        "Critical", "High" -> MaterialTheme.colorScheme.errorContainer
                        "Medium" -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = "${report.severity} • ${report.vulnClass}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onExportPdf, modifier = Modifier.testTag("export_pdf_${report.id}")) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export PDF")
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_report_${report.id}")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Report")
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_report_${report.id}")) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Report")
                    }
                }
            }
            Text(text = report.title, style = MaterialTheme.typography.titleMedium)
            if (report.target.isNotBlank()) {
                Text(
                    text = "Target: ${report.target}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            if (report.stepsToReproduce.isNotBlank()) {
                Text(
                    text = report.stepsToReproduce,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                    maxLines = 4
                )
            }
        }
    }
}

@Composable
private fun PersonalNoteCard(
    note: PersonalNoteEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("note_card_${note.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.lessonId.ifBlank { "General Study Note" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_note_${note.id}")) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Note")
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_note_${note.id}")) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Note")
                    }
                }
            }
            Text(text = note.title, style = MaterialTheme.typography.titleMedium)
            if (note.content.isNotBlank()) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily)
                )
            }
        }
    }
}

@Composable
private fun BugReportEditorDialog(
    initial: BugReportEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, ReportSeverity, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var target by remember { mutableStateOf(initial?.target ?: "") }
    var vulnClass by remember { mutableStateOf(initial?.vulnClass ?: "IDOR") }
    var severity by remember { mutableStateOf(ReportSeverity.fromString(initial?.severity)) }
    var steps by remember { mutableStateOf(initial?.stepsToReproduce ?: "") }
    var impact by remember { mutableStateOf(initial?.impact ?: "") }
    var remediation by remember { mutableStateOf(initial?.remediation ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Bug Report" else "Edit Bug Report") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 200) title = it },
                    label = { Text("Report Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { if (it.length <= 300) target = it },
                    label = { Text("Target / Endpoint") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = vulnClass,
                    onValueChange = { if (it.length <= 80) vulnClass = it },
                    label = { Text("Vulnerability Class (IDOR, SSRF, XSS, Info Disclosure...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Severity", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ReportSeverity.entries) { item ->
                        FilterChip(
                            selected = severity == item,
                            onClick = { severity = item },
                            label = { Text(item.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = steps,
                    onValueChange = { if (it.length <= 10000) steps = it },
                    label = { Text("Steps To Reproduce") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = impact,
                    onValueChange = { if (it.length <= 4000) impact = it },
                    label = { Text("Impact") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = remediation,
                    onValueChange = { if (it.length <= 4000) remediation = it },
                    label = { Text("Remediation") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, target, vulnClass, severity, steps, impact, remediation) },
                enabled = title.isNotBlank() && vulnClass.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NoteEditorDialog(
    initial: PersonalNoteEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var lessonId by remember { mutableStateOf(initial?.lessonId ?: "general") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var content by remember { mutableStateOf(initial?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Study Note" else "Edit Study Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lessonId,
                    onValueChange = { if (it.length <= 64) lessonId = it },
                    label = { Text("Module / Lesson Tag") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 200) title = it },
                    label = { Text("Note Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { if (it.length <= 10000) content = it },
                    label = { Text("Content") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(lessonId, title, content) },
                enabled = title.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
