package com.cjmoon.kisarag.dto

import com.cjmoon.kisarag.rag.SourceInfo

data class QuestionRequest(
    val question: String
)

data class QuestionResponse(
    val question: String,
    val answer: String,
    val sources: List<SourceInfo>
)

data class IngestResponse(
    val message: String,
    val count: Int
)

data class ErrorResponse(
    val status: Int,
    val code: String,
    val message: String,
    val timestamp: String = java.time.LocalDateTime.now().toString()
)
