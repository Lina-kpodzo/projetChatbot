package org.ldv.projetchatbott.service

import org.ldv.projetchatbott.dto.gemini.GeminiChatRequest
import org.ldv.projetchatbott.dto.gemini.GeminiChatResponse
import org.ldv.projetchatbott.dto.gemini.GeminiContent
import org.ldv.projetchatbott.dto.gemini.GeminiPart
import org.ldv.projetchatbott.model.entity.ModeleIA
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class GeminiService(
    private val restClientBuilder: RestClient.Builder,

    @Value("\${gemini.api.key}")
    private val apiKey: String
) : IAService {

    override fun getFournisseur(): String = "Gemini"

    override fun envoyerPrompt(prompt: String, modele: ModeleIA): String {

        val request = GeminiChatRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            )
        )

        val response = restClientBuilder.build()
            .post()
            .uri(modele.urlAPI)
            .header("x-goog-api-key", apiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(GeminiChatResponse::class.java)

        val texte = response?.candidates?.firstOrNull()
            ?.content?.parts?.firstOrNull()
            ?.text

        return texte ?: "Aucune réponse reçue de Gemini."
    }
}