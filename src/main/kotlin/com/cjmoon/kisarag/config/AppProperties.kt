package com.cjmoon.kisarag.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app")
data class AppProperties(
    val ollama: OllamaProperties,
    val chroma: ChromaProperties,
    val pdf: PdfProperties
) {
    data class OllamaProperties(
        val baseUrl: String,
        val modelName: String,
        val refineModelName: String,
        val embeddingModelName: String,
        val timeout: Long
    )

    data class ChromaProperties(
        val baseUrl: String,
        val collectionName: String
    )

    data class PdfProperties(
        val dataDir: String,
        val chunkSize: Int,
        val chunkOverlap: Int
    )
}
