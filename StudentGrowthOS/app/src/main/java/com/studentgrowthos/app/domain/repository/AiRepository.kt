package com.studentgrowthos.app.domain.repository

interface AiRepository {
    /** Sends a free-form doubt/question to Gemini with student context and returns the answer. */
    suspend fun askStudyAssistant(prompt: String, contextSummary: String): Result<String>

    /** Generates a short personalized study/productivity recommendation from current stats. */
    suspend fun generateDailyRecommendation(contextSummary: String): Result<String>
}
