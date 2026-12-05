package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ConnectionTestResult
import com.example.ai.GeminiTutorService
import com.example.ai.TutorChatMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface TutorUiState {
    data object Idle : TutorUiState
    data object Loading : TutorUiState
    data class Streaming(val partialReply: String, val modelLabel: String) : TutorUiState
    data class Error(val message: String) : TutorUiState
}

class TutorViewModel(
    private val geminiTutorService: GeminiTutorService
) : ViewModel() {

    private val _messages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                isUser = false,
                text = "မင်္ဂလာပါ! ကျွန်တော်က Nahamsec Stream Interview Notes #22 (Cosmin / inhibitor181) ကို အခြေခံထားတဲ့ Burmese Bug Bounty AI Tutor ဖြစ်ပါတယ်။\n\nVertical/Horizontal Recon, JS Suffix Hunting, Burp Reflector, Param Miner, IDOR, SSRF သို့မဟုတ် API Endpoint Analysis နဲ့ပတ်သက်ပြီး မြန်မာလို မေးမြန်းနိုင်ပါတယ်။",
                modelUsed = "Burmese Bug Bounty Tutor"
            )
        )
    )
    val messages: StateFlow<List<TutorChatMessage>> = _messages.asStateFlow()

    private val _tutorState = MutableStateFlow<TutorUiState>(TutorUiState.Idle)
    val tutorState: StateFlow<TutorUiState> = _tutorState.asStateFlow()

    private val _connectionStatus = MutableStateFlow<ConnectionTestResult?>(null)
    val connectionStatus: StateFlow<ConnectionTestResult?> = _connectionStatus.asStateFlow()

    private val _isTestingConnection = MutableStateFlow(false)
    val isTestingConnection: StateFlow<Boolean> = _isTestingConnection.asStateFlow()

    fun sendMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        if (_tutorState.value is TutorUiState.Loading || _tutorState.value is TutorUiState.Streaming) return

        val historySnapshot = _messages.value
        val userMsg = TutorChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed
        )
        _messages.value = historySnapshot + userMsg
        _tutorState.value = TutorUiState.Loading

        viewModelScope.launch {
            var latestReply = ""
            var latestModel = ""
            try {
                geminiTutorService.sendMessageStream(historySnapshot, trimmed).collect { (partial, modelLabel) ->
                    latestReply = partial
                    latestModel = modelLabel
                    _tutorState.value = TutorUiState.Streaming(partial, modelLabel)
                }
                if (latestReply.isNotBlank()) {
                    _messages.value = _messages.value + TutorChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = latestReply,
                        modelUsed = latestModel
                    )
                    _tutorState.value = TutorUiState.Idle
                } else {
                    _tutorState.value = TutorUiState.Error("AI response is empty. Please try again.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor generation failed", e)
                _tutorState.value = TutorUiState.Error(
                    e.localizedMessage ?: "Failed to contact Gemini API."
                )
            }
        }
    }

    fun testConnection() {
        if (_isTestingConnection.value) return
        viewModelScope.launch {
            _isTestingConnection.value = true
            _connectionStatus.value = null
            try {
                _connectionStatus.value = geminiTutorService.testConnection()
            } catch (e: CancellationException) {
                throw e
            } finally {
                _isTestingConnection.value = false
            }
        }
    }

    fun clearConnectionStatus() {
        _connectionStatus.value = null
    }

    fun clearChat() {
        _messages.value = _messages.value.take(1)
        _tutorState.value = TutorUiState.Idle
    }

    private companion object {
        const val TAG = "TutorViewModel"
    }
}
