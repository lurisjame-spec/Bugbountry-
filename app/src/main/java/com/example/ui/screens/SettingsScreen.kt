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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ai.ConnectionTestResult
import com.example.security.AppPreferencesState
import com.example.security.GeminiAuthMode
import com.example.security.GeminiKeyTier
import com.example.security.GeminiModelOption
import com.example.ui.theme.MyanmarBodyFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: AppPreferencesState,
    userEmail: String,
    userId: String,
    cloudSyncError: String?,
    connectionResult: ConnectionTestResult?,
    isTestingConnection: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectAuthMode: (GeminiAuthMode) -> Unit,
    onSelectKeyTier: (GeminiKeyTier) -> Unit,
    onSelectModelId: (String) -> Unit,
    onSaveApiKey: (rawKey: String, tier: GeminiKeyTier) -> Unit,
    onClearApiKey: () -> Unit,
    onTestConnection: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var apiKeyInput by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var selectedTierDraft by remember(preferences.keyTier) { mutableStateOf(preferences.keyTier) }

    val availableModels = remember(preferences.authMode) {
        GeminiModelOption.entries.filter { model ->
            if (preferences.authMode == GeminiAuthMode.FIREBASE_AI_LOGIC) {
                model.supportsFirebaseAiLogic
            } else {
                model.supportsRestApi
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gemini AI & Account Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Gemini AI Mode
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Gemini AI Engine Mode", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = "App ထဲတွင် Built-in Firebase AI Logic သို့မဟုတ် သင့်ကိုယ်ပိုင် Free / Paid Gemini API Key ကို ရွေးချယ်အသုံးပြုနိုင်သည်။",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            GeminiAuthMode.entries.forEach { mode ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectAuthMode(mode) }
                                        .testTag("auth_mode_${mode.name.lowercase()}"),
                                    shape = MaterialTheme.shapes.small,
                                    color = if (preferences.authMode == mode) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = preferences.authMode == mode,
                                            onClick = { onSelectAuthMode(mode) }
                                        )
                                        Column {
                                            Text(mode.label, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = if (mode == GeminiAuthMode.FIREBASE_AI_LOGIC) {
                                                    "No API key required • Protected by Firebase App Check"
                                                } else {
                                                    "Use your own Google AI Studio Free or Paid API key"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Personal Gemini API Key Manager (Free & Paid)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Personal Gemini API Key (Keystore Encrypted)", style = MaterialTheme.typography.titleMedium)
                            if (preferences.hasStoredApiKey) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Saved Key: ${preferences.maskedApiKey}",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            Text(
                                                text = "Tier: ${preferences.keyTier.label}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = onClearApiKey,
                                            modifier = Modifier.testTag("clear_api_key_button")
                                        ) {
                                            Text("Clear")
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GeminiKeyTier.entries.forEach { tier ->
                                    FilterChip(
                                        selected = selectedTierDraft == tier,
                                        onClick = {
                                            selectedTierDraft = tier
                                            onSelectKeyTier(tier)
                                        },
                                        label = { Text(tier.label) },
                                        modifier = Modifier.testTag("key_tier_${tier.name.lowercase()}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = apiKeyInput,
                                onValueChange = { apiKeyInput = it },
                                label = {
                                    Text(
                                        if (preferences.hasStoredApiKey) "Replace Gemini API Key" else "Enter Gemini API Key"
                                    )
                                },
                                singleLine = true,
                                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showKey = !showKey }) {
                                        Icon(
                                            imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = "Toggle API Key Visibility"
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gemini_api_key_input")
                            )

                            Button(
                                onClick = {
                                    onSaveApiKey(apiKeyInput, selectedTierDraft)
                                    apiKeyInput = ""
                                },
                                enabled = apiKeyInput.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("save_api_key_button")
                            ) {
                                Text(if (preferences.hasStoredApiKey) "Replace & Encrypt Key" else "Save & Encrypt Key")
                            }
                        }
                    }
                }

                // 3. Model Selection & Connection Test
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Gemini Model Selection", style = MaterialTheme.typography.titleMedium)

                            availableModels.forEach { model ->
                                val selected = preferences.selectedModelId == model.id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectModelId(model.id) }
                                        .testTag("model_${model.id}"),
                                    shape = MaterialTheme.shapes.small,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { onSelectModelId(model.id) }
                                        )
                                        Column {
                                            Text(model.displayName, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${model.id} • ${model.description}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            OutlinedButton(
                                onClick = onTestConnection,
                                enabled = !isTestingConnection,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_gemini_connection_button")
                            ) {
                                if (isTestingConnection) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Testing Gemini Connection & Quota...")
                                } else {
                                    Icon(Icons.Filled.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Test Gemini Connection & Quota")
                                }
                            }

                            when (connectionResult) {
                                is ConnectionTestResult.Success -> {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                            Text(
                                                text = connectionResult.details,
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                                is ConnectionTestResult.Error -> {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                            Text(
                                                text = connectionResult.message,
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MyanmarBodyFontFamily),
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                                null -> Unit
                            }
                        }
                    }
                }

                // 4. Appearance & Cloud Sync / Account
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text("Dark Mode", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "High-contrast security terminal theme",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = preferences.darkMode,
                                    onCheckedChange = onToggleDarkMode,
                                    modifier = Modifier.testTag("settings_dark_mode_switch")
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Column {
                                    Text(
                                        text = "Signed in: ${userEmail.ifBlank { userId }}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = cloudSyncError ?: "Cloud Firestore real-time sync active",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (cloudSyncError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Button(
                                onClick = onSignOut,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }
        }
    }
}
