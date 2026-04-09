package com.cjmoon.kisarag.api

import com.cjmoon.kisarag.dto.QuestionRequest
import com.cjmoon.kisarag.dto.QuestionResponse
import com.cjmoon.kisarag.exception.ApiException
import com.cjmoon.kisarag.exception.ErrorCode
import com.cjmoon.kisarag.rag.SecurityRagChain
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class QuestionController(
    private val ragChain: SecurityRagChain
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @PostMapping("/ask")
    fun ask(@RequestBody request: QuestionRequest): ResponseEntity<QuestionResponse> {
        if (request.question.isBlank()) {
            throw ApiException(ErrorCode.QUESTION_EMPTY)
        }
        if (request.question.length > 1000) {
            throw ApiException(ErrorCode.QUESTION_TOO_LONG)
        }

        log.info("질문 수신: {}", request.question)

        val result = ragChain.ask(request.question)
        return ResponseEntity.ok(
            QuestionResponse(
                question = request.question,
                answer = result.answer,
                sources = result.sources
            )
        )
    }
}
