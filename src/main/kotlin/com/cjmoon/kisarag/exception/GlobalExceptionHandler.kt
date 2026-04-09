package com.cjmoon.kisarag.exception

import com.cjmoon.kisarag.dto.ErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.multipart.MaxUploadSizeExceededException

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ApiException::class)
    fun handleApiException(e: ApiException): ResponseEntity<ErrorResponse> {
        log.error("[{}] {}", e.errorCode.code, e.message, e.cause)
        return ResponseEntity
            .status(e.errorCode.status)
            .body(ErrorResponse(
                status = e.errorCode.status.value(),
                code = e.errorCode.code,
                message = e.message
            ))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleBadRequest(e: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .badRequest()
            .body(ErrorResponse(
                status = 400,
                code = ErrorCode.INVALID_REQUEST.code,
                message = "요청 본문을 파싱할 수 없습니다."
            ))
    }

    @ExceptionHandler(MaxUploadSizeExceededException::class)
    fun handleMaxUploadSize(e: MaxUploadSizeExceededException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .badRequest()
            .body(ErrorResponse(
                status = 400,
                code = ErrorCode.INVALID_FILE.code,
                message = "파일 크기가 허용 범위를 초과했습니다."
            ))
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(e: Exception): ResponseEntity<ErrorResponse> {
        log.error("처리되지 않은 예외 발생", e)
        return ResponseEntity
            .internalServerError()
            .body(ErrorResponse(
                status = 500,
                code = ErrorCode.INTERNAL_ERROR.code,
                message = ErrorCode.INTERNAL_ERROR.defaultMessage
            ))
    }
}