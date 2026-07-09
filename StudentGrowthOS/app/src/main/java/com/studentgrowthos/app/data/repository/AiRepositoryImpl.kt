package com.studentgrowthos.app.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.studentgrowthos.app.domain.repository.AiRepository
import javax.inject.Inject

/**
 * Wraps Gemini API calls. In production, route this through a Firebase Cloud Function /
 * backend proxy instead of calling Gemini directly from the client, so the API key never
 * ships inside the APK and requests can be rate-limited per user server-side.
 */
class AiRepositoryImpl @Inject constructor(
    private val model: GenerativeModel
) : AiRepository {

    override suspend fun askStudyAssistant(prompt: String, contextSummary: String): Result<String> = runCatching {
        val fullPrompt = """
            You are a supportive, concise AI study mentor for a college/university student.
            Student context: $contextSummary

            Student's question: $prompt

            Give a clear, encouraging, and actionable answer. Keep it under 200 words unless
            the question needs a step-by-step explanation.
        """.trimIndent()

        val response = model.generateContent(fullPrompt)
        response.text ?: "I couldn't generate a response right now — please try again."
    }

    override suspend fun generateDailyRecommendation(contextSummary: String): Result<String> = runCatching {
        val prompt = """
            Based on this student's current stats: $contextSummary
            Write ONE short, specific, motivating recommendation (max 2 sentences) for what
            they should focus on today. Be warm but direct, no generic fluff.
        """.trimIndent()
        val response = model.generateContent(prompt)
        response.text ?: "Keep showing up today — consistency beats intensity."
    }
}
