package com.odregemini.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.odregemini.app.model.ChatMessage
import com.odregemini.app.model.ChatSession
import com.odregemini.app.model.MessageRole

/**
 * Lightweight SQLite persistence compatible with Android 5.0 (API 21) and low-RAM devices.
 */
class ChatDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                model_id TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                session_id INTEGER NOT NULL,
                role TEXT NOT NULL,
                text TEXT NOT NULL,
                image_base64 TEXT,
                is_error INTEGER NOT NULL DEFAULT 0,
                timestamp INTEGER NOT NULL,
                FOREIGN KEY(session_id) REFERENCES sessions(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS messages")
        db.execSQL("DROP TABLE IF EXISTS sessions")
        onCreate(db)
    }

    fun createSession(title: String, modelId: String): ChatSession {
        val now = System.currentTimeMillis()
        val cv = ContentValues().apply {
            put("title", title)
            put("model_id", modelId)
            put("updated_at", now)
        }
        val id = writableDatabase.insert("sessions", null, cv)
        return ChatSession(id = id, title = title, modelId = modelId, updatedAtMs = now)
    }

    fun getAllSessions(): List<ChatSession> {
        val list = mutableListOf<ChatSession>()
        readableDatabase.rawQuery(
            "SELECT id, title, model_id, updated_at FROM sessions ORDER BY updated_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    ChatSession(
                        id = cursor.getLong(0),
                        title = cursor.getString(1),
                        modelId = cursor.getString(2),
                        updatedAtMs = cursor.getLong(3)
                    )
                )
            }
        }
        return list
    }

    fun updateSessionTitle(sessionId: Long, title: String) {
        val cv = ContentValues().apply {
            put("title", title)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("sessions", cv, "id = ?", arrayOf(sessionId.toString()))
    }

    fun touchSession(sessionId: Long, modelId: String) {
        val cv = ContentValues().apply {
            put("model_id", modelId)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.update("sessions", cv, "id = ?", arrayOf(sessionId.toString()))
    }

    fun deleteSession(sessionId: Long) {
        writableDatabase.delete("messages", "session_id = ?", arrayOf(sessionId.toString()))
        writableDatabase.delete("sessions", "id = ?", arrayOf(sessionId.toString()))
    }

    fun insertMessage(message: ChatMessage): Long {
        val cv = ContentValues().apply {
            put("session_id", message.sessionId)
            put("role", message.role.name)
            put("text", message.text)
            put("image_base64", message.imageBase64)
            put("is_error", if (message.isError) 1 else 0)
            put("timestamp", message.timestampMs)
        }
        return writableDatabase.insert("messages", null, cv)
    }

    fun getMessagesForSession(sessionId: Long): List<ChatMessage> {
        val list = mutableListOf<ChatMessage>()
        readableDatabase.rawQuery(
            "SELECT id, session_id, role, text, image_base64, is_error, timestamp FROM messages WHERE session_id = ? ORDER BY id ASC",
            arrayOf(sessionId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    ChatMessage(
                        id = cursor.getLong(0),
                        sessionId = cursor.getLong(1),
                        role = runCatching { MessageRole.valueOf(cursor.getString(2)) }.getOrDefault(MessageRole.USER),
                        text = cursor.getString(3),
                        imageBase64 = cursor.getString(4),
                        isStreaming = false,
                        isError = cursor.getInt(5) == 1,
                        timestampMs = cursor.getLong(6)
                    )
                )
            }
        }
        return list
    }

    companion object {
        private const val DB_NAME = "odre_gemini.db"
        private const val DB_VERSION = 1
    }
}
