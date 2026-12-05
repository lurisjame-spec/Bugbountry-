package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.PracticeLab
import com.example.data.local.LabCompletionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MyanmarBodyFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeLabsScreen(
    labCompletions: Map<String, LabCompletionEntity>,
    onMarkLabCompleted: (labId: String, payload: String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Authorized Practice Labs") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("labs_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "ခွင့်ပြုချက်ရထားသော Safe Sandbox Scenarios (${CurriculumCatalog.labs.size} Labs) ပေါ်တွင် Nahamsec #22 နည်းစနစ်များကို လက်တွေ့ စမ်းသပ်ဖြေဆိုပါ။",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily)
                            )
                        }
                    }
                }

                items(CurriculumCatalog.labs, key = { it.id }) { lab ->
                    val saved = labCompletions[lab.id]
                    PracticeLabCard(
                        lab = lab,
                        completion = saved,
                        onSolved = { answer -> onMarkLabCompleted(lab.id, answer) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeLabCard(
    lab: PracticeLab,
    completion: LabCompletionEntity?,
    onSolved: (String) -> Unit
) {
    var userInput by remember(lab.id, completion?.userPayload) {
        mutableStateOf(completion?.userPayload ?: "")
    }
    var showHint by remember(lab.id) { mutableStateOf(false) }
    var feedbackError by remember(lab.id) { mutableStateOf<String?>(null) }
    var justVerified by remember(lab.id, completion?.completed) {
        mutableStateOf(completion?.completed == true)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lab_card_${lab.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (justVerified) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        border = BorderStroke(
            1.dp,
            if (justVerified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${lab.category} • ${lab.difficulty.labelEn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (justVerified) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Lab Completed",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Solved",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(text = lab.titleEn, style = MaterialTheme.typography.titleMedium)
            Text(
                text = lab.titleMm,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MyanmarBodyFontFamily),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = lab.scenarioMm,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily)
            )

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = lab.targetSnippet,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }

            Text(
                text = lab.taskPromptMm,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = MyanmarBodyFontFamily,
                    fontWeight = FontWeight.Medium
                )
            )

            OutlinedTextField(
                value = userInput,
                onValueChange = {
                    userInput = it
                    feedbackError = null
                },
                label = { Text("Your Answer / Payload") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lab_input_${lab.id}")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showHint = !showHint },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lab_hint_${lab.id}")
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (showHint) "Hide Hint" else "Show Hint")
                }
                Button(
                    onClick = {
                        val normalized = userInput.trim().lowercase()
                        val passed = normalized.isNotEmpty() && lab.expectedTokens.all { token ->
                            normalized.contains(token.lowercase())
                        }
                        if (passed) {
                            justVerified = true
                            feedbackError = null
                            onSolved(userInput.trim())
                        } else {
                            feedbackError = "မတူညီသေးပါ — Hint ကို ကြည့်ပြီး Keyword/Path ကို ပြန်စစ်ဆေးပါ။"
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lab_verify_${lab.id}")
                ) {
                    Text("Verify Lab")
                }
            }

            if (showHint) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "Hint: ${lab.hintMm}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }

            if (feedbackError != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = feedbackError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (justVerified) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "Solution Explanation:\n${lab.solutionExplanationMm}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractiveQuizScreen(
    recentAttempts: List<QuizAttemptEntity>,
    onRecordAttempt: (moduleId: String, score: Int, totalQuestions: Int) -> Unit,
    onBack: () -> Unit
) {
    val modules = remember {
        listOf("all" to "All Steps") + CurriculumCatalog.quizzes.map { it.moduleId to it.moduleLabel }.distinctBy { it.first }
    }
    var selectedModuleId by remember { mutableStateOf("all") }
    val activeQuestions = remember(selectedModuleId) {
        if (selectedModuleId == "all") CurriculumCatalog.quizzes
        else CurriculumCatalog.quizzes.filter { it.moduleId == selectedModuleId }
    }

    val selectedAnswers = remember(selectedModuleId) { mutableStateMapOf<String, Int>() }
    var submitted by remember(selectedModuleId) { mutableStateOf(false) }
    var lastScore by remember(selectedModuleId) { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Interactive Quiz") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quiz_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(modules) { (modId, label) ->
                            FilterChip(
                                selected = selectedModuleId == modId,
                                onClick = { selectedModuleId = modId },
                                label = { Text(label) },
                                modifier = Modifier.testTag("quiz_filter_$modId")
                            )
                        }
                    }
                }

                if (submitted) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Score: $lastScore / ${activeQuestions.size}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "ရမှတ်ကို Device Storage (Room DB) ထဲသို့ သိမ်းဆည်းပြီးပါပြီ။",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        selectedAnswers.clear()
                                        submitted = false
                                    },
                                    modifier = Modifier.testTag("quiz_retry_button")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }

                items(activeQuestions, key = { it.id }) { q ->
                    val chosen = selectedAnswers[q.id]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_question_${q.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Quiz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = q.moduleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = q.questionMm,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MyanmarBodyFontFamily)
                            )
                            q.options.forEachIndexed { idx, option ->
                                val isSelected = chosen == idx
                                val isCorrect = submitted && idx == q.correctIndex
                                val isWrongChoice = submitted && isSelected && idx != q.correctIndex
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !submitted) {
                                            selectedAnswers[q.id] = idx
                                        }
                                        .testTag("quiz_opt_${q.id}_$idx"),
                                    shape = MaterialTheme.shapes.small,
                                    color = when {
                                        isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                        isWrongChoice -> MaterialTheme.colorScheme.errorContainer
                                        isSelected -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = if (!submitted) ({ selectedAnswers[q.id] = idx }) else null
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily)
                                        )
                                    }
                                }
                            }

                            if (submitted) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = q.explanationMm,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (!submitted && activeQuestions.isNotEmpty()) {
                    item {
                        Button(
                            onClick = {
                                val score = activeQuestions.count { q -> selectedAnswers[q.id] == q.correctIndex }
                                lastScore = score
                                submitted = true
                                onRecordAttempt(selectedModuleId, score, activeQuestions.size)
                            },
                            enabled = selectedAnswers.size == activeQuestions.size,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quiz_submit_button")
                        ) {
                            Text("Submit Quiz (${selectedAnswers.size}/${activeQuestions.size})")
                        }
                    }
                }

                if (recentAttempts.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recent Saved Attempts",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(recentAttempts.take(5), key = { it.id }) { attempt ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Module: ${attempt.moduleId}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${attempt.score} / ${attempt.totalQuestions}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
