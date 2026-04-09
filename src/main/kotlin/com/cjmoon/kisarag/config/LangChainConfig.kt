package com.cjmoon.kisarag.config

import dev.langchain4j.model.chat.ChatLanguageModel
import dev.langchain4j.model.embedding.EmbeddingModel
import dev.langchain4j.model.ollama.OllamaChatModel
import dev.langchain4j.model.ollama.OllamaEmbeddingModel
import dev.langchain4j.store.embedding.EmbeddingStore
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore
import dev.langchain4j.data.segment.TextSegment
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

@Configuration
@EnableConfigurationProperties(AppProperties::class)
class LangChainConfig(
    private val props: AppProperties
) {

    @Bean
    fun chatModel(): ChatLanguageModel =
        OllamaChatModel.builder()
            .baseUrl(props.ollama.baseUrl)
            .modelName(props.ollama.modelName)
            .timeout(Duration.ofSeconds(props.ollama.timeout))
            .build()

    @Bean
    fun refineModel(): ChatLanguageModel =
        OllamaChatModel.builder()
            .baseUrl(props.ollama.baseUrl)
            .modelName(props.ollama.refineModelName)
            .timeout(Duration.ofSeconds(props.ollama.timeout))
            .build()

    @Bean
    fun embeddingModel(): EmbeddingModel =
        OllamaEmbeddingModel.builder()
            .baseUrl(props.ollama.baseUrl)
            .modelName(props.ollama.embeddingModelName)
            .timeout(Duration.ofSeconds(props.ollama.timeout))
            .build()

    @Bean
    fun embeddingStore(): EmbeddingStore<TextSegment> =
        ChromaEmbeddingStore.builder()
            .baseUrl(props.chroma.baseUrl)
            .collectionName(props.chroma.collectionName)
            .build()
}
