package org.ldv.projetchatbott.dto.gemini

data class GeminiChatResponse(
    val candidates: List<GeminiCandidate> = emptyList()
)