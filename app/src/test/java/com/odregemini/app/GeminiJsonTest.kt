package com.odregemini.app

import com.odregemini.app.model.ChatMessage
import com.odregemini.app.model.GeminiModelOption
import com.odregemini.app.model.MessageRole
import com.odregemini.app.network.GeminiApiClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiJsonTest {

    @Test
    fun parseSseChunkExtractsCandidateText() {
        val json = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "Halo dari " },
                      { "text": "Gemini!" }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
        val parsed = GeminiApiClient.parseSseChunkText(json)
        assertEquals("Halo dari Gemini!", parsed)
    }

    @Test
    fun buildRequestIncludesSystemInstructionAndContents() {
        val history = listOf(
            ChatMessage(sessionId = 1L, role = MessageRole.USER, text = "Apa itu Android 5?"),
            ChatMessage(sessionId = 1L, role = MessageRole.MODEL, text = "Android Lollipop.")
        )
        val payload = GeminiApiClient.buildGenerateContentRequest(
            history = history,
            systemInstruction = "Jawab singkat",
            temperature = 0.7f
        )
        assertEquals(2, payload.getJSONArray("contents").length())
        assertTrue(payload.has("systemInstruction"))
        assertEquals("gemini-2.5-flash", GeminiModelOption.GEMINI_2_5_FLASH.id)
    }
}
