package com.odregemini.app.model

enum class GeminiModelOption(
    val id: String,
    val displayName: String,
    val badge: String,
    val description: String
) {
    GEMINI_2_5_FLASH(
        id = "gemini-2.5-flash",
        displayName = "2.5 Flash",
        badge = "Cepat",
        description = "Cepat & cerdas untuk tugas harian"
    ),
    GEMINI_2_5_PRO(
        id = "gemini-2.5-pro",
        displayName = "2.5 Pro",
        badge = "Pro",
        description = "Penalaran mendalam & coding kompleks"
    ),
    GEMINI_2_0_FLASH(
        id = "gemini-2.0-flash",
        displayName = "2.0 Flash",
        badge = "Klasik",
        description = "Ringan & responsif"
    )
}

enum class MessageRole {
    USER,
    MODEL
}

enum class ThemeMode(val label: String) {
    DARK("Gelap"),
    LIGHT("Terang"),
    SYSTEM("Sistem")
}

data class ImageAttachment(
    val base64Jpeg: String,
    val mimeType: String = "image/jpeg",
    val previewName: String = "Foto"
)

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val sessionId: Long,
    val role: MessageRole,
    val text: String,
    val imageBase64: String? = null,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ChatSession(
    val id: Long,
    val title: String,
    val modelId: String,
    val updatedAtMs: Long
)

enum class GeminiLivePhase {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

data class GeminiLiveState(
    val active: Boolean = false,
    val phase: GeminiLivePhase = GeminiLivePhase.IDLE,
    val isMuted: Boolean = false,
    val lastUserTranscript: String = "",
    val lastModelReply: String = "",
    val statusHint: String = "Ketuk mikrofon atau mulai berbicara"
)
