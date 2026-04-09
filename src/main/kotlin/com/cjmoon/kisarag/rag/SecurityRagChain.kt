package com.cjmoon.kisarag.rag

import dev.langchain4j.data.segment.TextSegment
import dev.langchain4j.model.chat.ChatLanguageModel
import dev.langchain4j.model.embedding.EmbeddingModel
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever
import dev.langchain4j.store.embedding.EmbeddingStore
import com.cjmoon.kisarag.exception.ApiException
import com.cjmoon.kisarag.exception.ErrorCode
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component

@Component
class SecurityRagChain(
    @Qualifier("chatModel") private val chatModel: ChatLanguageModel,
    @Qualifier("refineModel") private val refineModel: ChatLanguageModel,
    private val embeddingModel: EmbeddingModel,
    private val embeddingStore: EmbeddingStore<TextSegment>
) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val contentRetriever = EmbeddingStoreContentRetriever.builder()
        .embeddingStore(embeddingStore)
        .embeddingModel(embeddingModel)
        .maxResults(5)
        .minScore(0.6)
        .build()

    fun ask(question: String): RagAnswer {
        // 1. 관련 문서 검색
        val query = dev.langchain4j.rag.query.Query.from(question)
        val contents = contentRetriever.retrieve(query)

        if (contents.isEmpty()) {
            throw ApiException(ErrorCode.DOCUMENT_NOT_FOUND, "관련 문서를 찾을 수 없습니다. KISA 보안 가이드 PDF를 먼저 업로드해주세요.")
        }

        // 2. 컨텍스트 구성
        val context = contents.joinToString("\n\n---\n\n") { it.textSegment().text() }

        // 3. [Chain Step 1] LLaMA 3 - 문서 기반 답변 생성 (영어)
        log.info("[Chain 1/2] LLaMA 3 답변 생성 중...")
        val analysisPrompt = """
            |You are a KISA (Korea Internet & Security Agency) security guide expert.
            |Answer the question based ONLY on the reference documents below.
            |If not found in documents, say "NOT_FOUND".
            |Include specific code examples or remediation steps when possible.
            |
            |Reference documents:
            |$context
            |
            |Question: $question
        """.trimMargin()

        val englishAnswer = try {
            chatModel.generate(analysisPrompt)
        } catch (e: Exception) {
            throw ApiException(ErrorCode.LLM_ERROR, "LLaMA 3 모델 호출 실패: ${e.message}", e)
        }
        log.info("[Chain 1/2] LLaMA 3 답변 완료")

        // 4. [Chain Step 2] Qwen 2.5 - 한국어 번역 및 교정
        log.info("[Chain 2/2] Qwen 2.5 한국어 교정 중...")
        val refinePrompt = """
            |당신은 한국어 보안 문서 전문 번역가입니다.
            |아래 보안 관련 답변을 자연스러운 한국어로 번역하고 교정해주세요.
            |
            |규칙:
            |1. 기술 용어(SQL Injection, XSS, CSRF 등)는 영어 그대로 유지
            |2. 코드 블록은 번역하지 않고 그대로 유지
            |3. 자연스럽고 전문적인 한국어로 작성
            |4. 원문의 내용을 빠뜨리지 말 것
            |5. "NOT_FOUND"가 포함되어 있으면 "해당 내용은 제공된 가이드에서 확인되지 않습니다."로 대체
            |
            |원문:
            |$englishAnswer
        """.trimMargin()

        val koreanAnswer = try {
            refineModel.generate(refinePrompt)
        } catch (e: Exception) {
            throw ApiException(ErrorCode.LLM_ERROR, "Qwen 2.5 모델 호출 실패: ${e.message}", e)
        }
        log.info("[Chain 2/2] Qwen 2.5 교정 완료")

        // 5. 소스 정보 추출
        val sources = contents.map { content ->
            val metadata = content.textSegment().metadata()
            SourceInfo(
                fileName = metadata.getString("file_name") ?: "unknown",
                pageNumber = metadata.getInteger("page_number") ?: 0
            )
        }.distinctBy { it.fileName to it.pageNumber }

        return RagAnswer(
            answer = koreanAnswer,
            sources = sources
        )
    }
}

data class RagAnswer(
    val answer: String,
    val sources: List<SourceInfo>
)

data class SourceInfo(
    val fileName: String,
    val pageNumber: Int
)
