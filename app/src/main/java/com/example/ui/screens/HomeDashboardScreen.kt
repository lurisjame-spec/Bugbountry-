package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.DifficultyLevel
import com.example.data.curriculum.FlowchartStep
import com.example.ui.theme.MyanmarBodyFontFamily
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun HomeDashboardScreen(
    uiState: DashboardUiState,
    displayName: String,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectDifficulty: (DifficultyLevel?) -> Unit,
    onOpenFlowchartImage: () -> Unit,
    onOpenStep: (FlowchartStep) -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenLabs: () -> Unit,
    onOpenNotebook: () -> Unit,
    onOpenTutor: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stepsToShow = if (uiState.selectedDifficultyFilter == null) {
        CurriculumCatalog.steps
    } else {
        CurriculumCatalog.steps.filter { step ->
            step.difficulty == uiState.selectedDifficultyFilter ||
                step.lessons.any { it.difficulty == uiState.selectedDifficultyFilter }
        }
    }

    val progressFraction = if (uiState.totalLessons > 0) {
        uiState.completedCount.toFloat() / uiState.totalLessons.toFloat()
    } else 0f

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NAHMASEC #22 • COSMIN NOTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "မင်္ဂလာပါ, ${displayName.substringBefore(" ").ifBlank { "Hunter" }}",
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleDarkMode(!uiState.preferences.darkMode) },
                            modifier = Modifier.testTag("toggle_dark_mode_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.preferences.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "Toggle Dark Mode"
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "AI & Account Settings"
                            )
                        }
                    }
                }
            }

            // Progress Hero Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Complete 10-Step Flowchart Progress",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${uiState.completedCount} / ${uiState.totalLessons} Lessons Completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = "${(progressFraction * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatPill(
                                    icon = Icons.Filled.Bookmark,
                                    label = "${uiState.bookmarkedCount} Saved",
                                    modifier = Modifier.weight(1f)
                                )
                                StatPill(
                                    icon = Icons.Filled.Science,
                                    label = "${uiState.completedLabsCount}/${CurriculumCatalog.labs.size} Labs",
                                    modifier = Modifier.weight(1f)
                                )
                                StatPill(
                                    icon = Icons.Filled.NoteAlt,
                                    label = "${uiState.bugReports.size} Reports",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Action Tiles (Original Flowchart, Labs, Quiz, Notebook, AI Tutor)
            item {
                Text(
                    text = "Core Practice & Study Tools",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActionTile(
                            title = "Original Flowchart",
                            subtitle = "Notes #22 Diagram",
                            icon = Icons.Filled.AccountTree,
                            onClick = onOpenFlowchartImage,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_original_flowchart")
                        )
                        ActionTile(
                            title = "Burmese AI Tutor",
                            subtitle = "Gemini Q&A",
                            icon = Icons.Filled.Psychology,
                            onClick = onOpenTutor,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_ai_tutor")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActionTile(
                            title = "Authorized Labs",
                            subtitle = "${CurriculumCatalog.labs.size} Interactive Labs",
                            icon = Icons.Filled.Science,
                            onClick = onOpenLabs,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_labs")
                        )
                        ActionTile(
                            title = "Interactive Quiz",
                            subtitle = "${CurriculumCatalog.quizzes.size} Questions",
                            icon = Icons.Filled.Quiz,
                            onClick = onOpenQuiz,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tile_quiz")
                        )
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenNotebook)
                            .testTag("tile_notebook_pdf"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NoteAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Column {
                                    Text(
                                        text = "Bug Report Notebook & Study Notes",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${uiState.bugReports.size} Reports • ${uiState.notes.size} Notes • One-tap PDF Export",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Notebook"
                            )
                        }
                    }
                }
            }

            // Daily Schedule Card (Step 9 Summary)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Cosmin's Daily Schedule (~9 Hours/Day)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "8 AM – 2 PM / 11 AM – 5 PM blocks • Burnout ဖြစ်လျှင် နားပါ — ကိုယ်တိုင်ပင်ပန်းနေချိန်တွင် Productive မဖြစ်နိုင်ပါ။",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Difficulty Filter Chips (Beginner / Intermediate / Advanced Courses)
            item {
                Text(
                    text = "Course Tracks (Beginner / Intermediate / Advanced)",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedDifficultyFilter == null,
                            onClick = { onSelectDifficulty(null) },
                            label = { Text("All Steps (1–10)") },
                            modifier = Modifier.testTag("filter_all")
                        )
                    }
                    items(DifficultyLevel.entries) { level ->
                        FilterChip(
                            selected = uiState.selectedDifficultyFilter == level,
                            onClick = {
                                onSelectDifficulty(
                                    if (uiState.selectedDifficultyFilter == level) null else level
                                )
                            },
                            label = { Text("${level.labelEn} (${level.labelMm})") },
                            modifier = Modifier.testTag("filter_${level.name.lowercase()}")
                        )
                    }
                }
            }

            // Flowchart Step Cards
            items(stepsToShow, key = { it.id }) { step ->
                val doneInStep = step.lessons.count { uiState.progressMap[it.id]?.completed == true }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenStep(step) }
                        .testTag("dashboard_step_${step.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${step.branchLabel} • ${step.difficulty.labelEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (doneInStep == step.lessons.size && step.lessons.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Step Completed",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = "$doneInStep/${step.lessons.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = step.titleEn,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = step.titleMm,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MyanmarBodyFontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = step.subtitleMm,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
