package com.odregemini.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.odregemini.app.ui.screens.GeminiChatScreen
import com.odregemini.app.ui.theme.GeminiAndroid5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: GeminiViewModel = viewModel()
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()

            GeminiAndroid5Theme(themeMode = themeMode) {
                GeminiAppRoot(vm = vm, activity = this)
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun GeminiAppRoot(vm: GeminiViewModel, activity: ComponentActivity) {
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val activeSessionId by vm.activeSessionId.collectAsStateWithLifecycle()
    val messages by vm.messages.collectAsStateWithLifecycle()
    val selectedModel by vm.selectedModel.collectAsStateWithLifecycle()
    val apiKey by vm.apiKey.collectAsStateWithLifecycle()
    val systemInstruction by vm.systemInstruction.collectAsStateWithLifecycle()
    val temperature by vm.temperature.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val inputText by vm.inputText.collectAsStateWithLifecycle()
    val pendingAttachment by vm.pendingAttachment.collectAsStateWithLifecycle()
    val isStreaming by vm.isStreaming.collectAsStateWithLifecycle()
    val liveState by vm.liveState.collectAsStateWithLifecycle()
    val apiTestStatus by vm.apiTestStatus.collectAsStateWithLifecycle()

    var pendingLiveAfterMicPerm by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            vm.attachImageUri(uri)
        }
    }

    val speechDialogLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                vm.appendSpeechToInput(spoken)
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingLiveAfterMicPerm) {
                pendingLiveAfterMicPerm = false
                vm.startLiveListening()
            } else {
                vm.openLiveMode()
            }
        } else {
            pendingLiveAfterMicPerm = false
            Toast.makeText(activity, "Izin mikrofon diperlukan untuk Gemini Live", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchWithAudioPermission(forLiveStart: Boolean) {
        val granted = ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            if (forLiveStart) vm.startLiveListening() else vm.openLiveMode()
        } else {
            pendingLiveAfterMicPerm = forLiveStart
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    GeminiChatScreen(
        sessions = sessions,
        activeSessionId = activeSessionId,
        messages = messages,
        selectedModel = selectedModel,
        apiKey = apiKey,
        systemInstruction = systemInstruction,
        temperature = temperature,
        themeMode = themeMode,
        inputText = inputText,
        pendingAttachment = pendingAttachment,
        isStreaming = isStreaming,
        liveState = liveState,
        apiTestStatus = apiTestStatus,
        onInputChange = vm::onInputChange,
        onSelectModel = vm::selectModel,
        onNewChat = vm::startNewChat,
        onSelectSession = vm::selectSession,
        onDeleteSession = vm::deleteSession,
        onSendOrStop = vm::sendOrStop,
        onSelectPromptSuggestion = vm::sendPromptText,
        onAttachClick = { imagePicker.launch("image/*") },
        onClearAttachment = vm::clearAttachment,
        onMicClick = {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Katakan sesuatu untuk Gemini...")
            }
            runCatching { speechDialogLauncher.launch(intent) }.onFailure {
                Toast.makeText(activity, "Input suara tidak tersedia di perangkat ini", Toast.LENGTH_SHORT).show()
            }
        },
        onOpenLive = { launchWithAudioPermission(forLiveStart = false) },
        onLiveMicTap = { launchWithAudioPermission(forLiveStart = true) },
        onLiveToggleMute = vm::toggleLiveMute,
        onLivePauseSpeak = vm::pauseLiveSpeaking,
        onCloseLive = vm::closeLiveMode,
        onSpeakMessage = vm::speakMessage,
        onRegenerateLast = vm::regenerateLast,
        onSaveSettings = vm::saveSettings,
        onTestApiKey = vm::testApiKey
    )
}
