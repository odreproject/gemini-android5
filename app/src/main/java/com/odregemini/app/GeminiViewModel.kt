package com.odregemini.app

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.odregemini.app.data.ChatDatabaseHelper
import com.odregemini.app.data.PreferencesManager
import com.odregemini.app.model.ChatMessage
import com.odregemini.app.model.ChatSession
import com.odregemini.app.model.GeminiLivePhase
import com.odregemini.app.model.GeminiLiveState
import com.odregemini.app.model.GeminiModelOption
import com.odregemini.app.model.ImageAttachment
import com.odregemini.app.model.MessageRole
import com.odregemini.app.model.ThemeMode
import com.odregemini.app.network.GeminiApiClient
import com.odregemini.app.util.ImageUtils
import com.odregemini.app.util.VoiceHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GeminiViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val db = ChatDatabaseHelper(application)
    private val apiClient = GeminiApiClient()
    private val voiceHelper = VoiceHelper(application)

    private var streamJob: Job? = null

    private val _sessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val sessions: StateFlow<List<ChatSession>> = _sessions.asStateFlow()

    private val _activeSessionId = MutableStateFlow<Long?>(null)
    val activeSessionId: StateFlow<Long?> = _activeSessionId.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _selectedModel = MutableStateFlow(
        GeminiModelOption.entries.firstOrNull { it.id == prefs.selectedModelId }
            ?: GeminiModelOption.GEMINI_2_5_FLASH
    )
    val selectedModel: StateFlow<GeminiModelOption> = _selectedModel.asStateFlow()

    private val _apiKey = MutableStateFlow(prefs.apiKey)
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    private val _systemInstruction = MutableStateFlow(prefs.systemInstruction)
    val systemInstruction: StateFlow<String> = _systemInstruction.asStateFlow()

    private val _temperature = MutableStateFlow(prefs.temperature)
    val temperature: StateFlow<Float> = _temperature.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.themeMode)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _pendingAttachment = MutableStateFlow<ImageAttachment?>(null)
    val pendingAttachment: StateFlow<ImageAttachment?> = _pendingAttachment.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _apiTestStatus = MutableStateFlow<String?>(null)
    val apiTestStatus: StateFlow<String?> = _apiTestStatus.asStateFlow()

    private val _liveState = MutableStateFlow(GeminiLiveState())
    val liveState: StateFlow<GeminiLiveState> = _liveState.asStateFlow()

    init {
        voiceHelper.initTts()
        loadSessions()
    }

    private fun loadSessions() {
        viewModelScope.launch(Dispatchers.IO) {
            val all = db.getAllSessions()
            _sessions.value = all
        }
    }

    fun onInputChange(text: String) {
        _inputText.value = text
    }

    fun selectModel(model: GeminiModelOption) {
        _selectedModel.value = model
        prefs.selectedModelId = model.id
    }

    fun startNewChat() {
        cancelStreaming()
        _activeSessionId.value = null
        _messages.value = emptyList()
        _pendingAttachment.value = null
    }

    fun selectSession(sessionId: Long) {
        cancelStreaming()
        _activeSessionId.value = sessionId
        viewModelScope.launch(Dispatchers.IO) {
            _messages.value = db.getMessagesForSession(sessionId)
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            db.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                _activeSessionId.value = null
                _messages.value = emptyList()
            }
            _sessions.value = db.getAllSessions()
        }
    }

    fun attachImageUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val b64 = ImageUtils.uriToCompressedBase64(getApplication(), uri)
            if (b64 != null) {
                _pendingAttachment.value = ImageAttachment(base64Jpeg = b64)
            }
        }
    }

    fun clearAttachment() {
        _pendingAttachment.value = null
    }

    fun sendPromptText(prompt: String) {
        _inputText.value = prompt
        sendOrStop()
    }

    fun sendOrStop() {
        if (_isStreaming.value) {
            cancelStreaming()
            return
        }
        val prompt = _inputText.value.trim()
        val attachment = _pendingAttachment.value
        if (prompt.isEmpty() && attachment == null) return

        _inputText.value = ""
        _pendingAttachment.value = null
        executeChatTurn(prompt, attachment?.base64Jpeg, speakResultInLive = false)
    }

    fun regenerateLast() {
        if (_isStreaming.value) return
        val current = _messages.value
        val lastUser = current.lastOrNull { it.role == MessageRole.USER } ?: return
        val trimmed = current.dropLastWhile { it.role == MessageRole.MODEL }
        _messages.value = trimmed
        streamAssistantReply(lastUser.sessionId, trimmed, speakResultInLive = false)
    }

    private fun executeChatTurn(
        userText: String,
        imageBase64: String?,
        speakResultInLive: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            var sessionId = _activeSessionId.value
            val modelId = _selectedModel.value.id
            if (sessionId == null) {
                val title = userText.ifBlank { "Analisis Gambar" }.take(38)
                val created = db.createSession(title, modelId)
                sessionId = created.id
                _activeSessionId.value = sessionId
                _sessions.value = db.getAllSessions()
            } else {
                db.touchSession(sessionId, modelId)
            }

            val userMsg = ChatMessage(
                sessionId = sessionId,
                role = MessageRole.USER,
                text = userText,
                imageBase64 = imageBase64
            )
            val savedUserId = db.insertMessage(userMsg)
            val persistedUser = userMsg.copy(id = savedUserId)
            val updatedList = _messages.value + persistedUser
            _messages.value = updatedList

            streamAssistantReply(sessionId, updatedList, speakResultInLive)
        }
    }

    private fun streamAssistantReply(
        sessionId: Long,
        conversationHistory: List<ChatMessage>,
        speakResultInLive: Boolean
    ) {
        val placeholderId = System.currentTimeMillis() + 1L
        val placeholder = ChatMessage(
            id = placeholderId,
            sessionId = sessionId,
            role = MessageRole.MODEL,
            text = "",
            isStreaming = true
        )
        _messages.update { it + placeholder }
        _isStreaming.value = true

        streamJob = viewModelScope.launch {
            val result = apiClient.streamChat(
                apiKey = _apiKey.value,
                modelId = _selectedModel.value.id,
                history = conversationHistory,
                systemInstruction = _systemInstruction.value,
                temperature = _temperature.value
            ) { partial ->
                _messages.update { list ->
                    list.map { if (it.id == placeholderId) it.copy(text = partial) else it }
                }
            }

            _isStreaming.value = false
            result.onSuccess { fullText ->
                val finalMsg = ChatMessage(
                    sessionId = sessionId,
                    role = MessageRole.MODEL,
                    text = fullText.ifBlank { "(Tidak ada respons)" },
                    isStreaming = false
                )
                val dbId = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    db.insertMessage(finalMsg)
                }
                _messages.update { list ->
                    list.map { if (it.id == placeholderId) finalMsg.copy(id = dbId) else it }
                }
                if (speakResultInLive && _liveState.value.active) {
                    _liveState.update {
                        it.copy(
                            phase = GeminiLivePhase.SPEAKING,
                            lastModelReply = finalMsg.text,
                            statusHint = "Gemini sedang berbicara..."
                        )
                    }
                    voiceHelper.speak(finalMsg.text) {
                        _liveState.update {
                            it.copy(
                                phase = GeminiLivePhase.IDLE,
                                statusHint = "Ketuk mikrofon untuk melanjutkan"
                            )
                        }
                    }
                }
            }.onFailure { err ->
                val errText = err.message ?: "Gagal menghubungi Gemini API"
                val errMsg = ChatMessage(
                    id = placeholderId,
                    sessionId = sessionId,
                    role = MessageRole.MODEL,
                    text = errText,
                    isStreaming = false,
                    isError = true
                )
                _messages.update { list ->
                    list.map { if (it.id == placeholderId) errMsg else it }
                }
                if (speakResultInLive && _liveState.value.active) {
                    _liveState.update {
                        it.copy(phase = GeminiLivePhase.IDLE, statusHint = errText)
                    }
                }
            }
        }
    }

    fun cancelStreaming() {
        apiClient.cancelActiveStream()
        streamJob?.cancel()
        streamJob = null
        _isStreaming.value = false
        _messages.update { list ->
            list.map { if (it.isStreaming) it.copy(isStreaming = false) else it }
        }
    }

    fun speakMessage(text: String) {
        voiceHelper.speak(text)
    }

    fun appendSpeechToInput(spoken: String) {
        val prev = _inputText.value
        _inputText.value = if (prev.isBlank()) spoken else "$prev $spoken"
    }

    // --- Gemini Live ---

    fun openLiveMode() {
        _liveState.value = GeminiLiveState(
            active = true,
            phase = GeminiLivePhase.IDLE,
            statusHint = "Ketuk mikrofon untuk mulai berbicara dengan Gemini"
        )
    }

    fun startLiveListening() {
        if (_liveState.value.isMuted) {
            _liveState.update { it.copy(statusHint = "Mikrofon dimatikan (Mute)") }
            return
        }
        voiceHelper.stopSpeaking()
        _liveState.update {
            it.copy(phase = GeminiLivePhase.LISTENING, statusHint = "Silakan bicara sekarang...")
        }
        voiceHelper.startListening(
            onResult = { transcript ->
                _liveState.update {
                    it.copy(
                        phase = GeminiLivePhase.THINKING,
                        lastUserTranscript = transcript,
                        statusHint = "Mengirim ke Gemini..."
                    )
                }
                executeChatTurn(transcript, imageBase64 = null, speakResultInLive = true)
            },
            onError = { msg ->
                _liveState.update {
                    it.copy(phase = GeminiLivePhase.IDLE, statusHint = msg)
                }
            }
        )
    }

    fun toggleLiveMute() {
        val next = !_liveState.value.isMuted
        if (next) voiceHelper.stopListening()
        _liveState.update {
            it.copy(
                isMuted = next,
                phase = if (next) GeminiLivePhase.IDLE else it.phase,
                statusHint = if (next) "Mikrofon dibisukan" else "Mikrofon aktif"
            )
        }
    }

    fun pauseLiveSpeaking() {
        voiceHelper.stopSpeaking()
        _liveState.update {
            it.copy(phase = GeminiLivePhase.IDLE, statusHint = "Suara dijeda. Ketuk mic untuk bicara.")
        }
    }

    fun closeLiveMode() {
        voiceHelper.stopListening()
        voiceHelper.stopSpeaking()
        _liveState.value = GeminiLiveState(active = false)
    }

    // --- Settings ---

    fun saveSettings(apiKey: String, systemPrompt: String, temp: Float, theme: ThemeMode) {
        prefs.apiKey = apiKey
        prefs.systemInstruction = systemPrompt
        prefs.temperature = temp
        prefs.themeMode = theme

        _apiKey.value = prefs.apiKey
        _systemInstruction.value = prefs.systemInstruction
        _temperature.value = prefs.temperature
        _themeMode.value = prefs.themeMode
        _apiTestStatus.value = null
    }

    fun testApiKey(candidateKey: String) {
        _apiTestStatus.value = "Memeriksa..."
        viewModelScope.launch {
            val res = apiClient.verifyApiKey(candidateKey.trim(), _selectedModel.value.id)
            _apiTestStatus.value = res.fold(
                onSuccess = { it },
                onFailure = { it.message ?: "API Key tidak valid" }
            )
        }
    }

    override fun onCleared() {
        cancelStreaming()
        voiceHelper.release()
        db.close()
        super.onCleared()
    }
}
