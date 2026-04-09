package com.cjmoon.kisarag.exception

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val status: HttpStatus,
    val code: String,
    val defaultMessage: String
) {
    // 400 Bad Request
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "잘못된 요청입니다."),
    QUESTION_EMPTY(HttpStatus.BAD_REQUEST, "QUESTION_EMPTY", "질문을 입력해주세요."),
    QUESTION_TOO_LONG(HttpStatus.BAD_REQUEST, "QUESTION_TOO_LONG", "질문은 1000자 이내로 입력해주세요."),
    INVALID_FILE(HttpStatus.BAD_REQUEST, "INVALID_FILE", "PDF 파일만 업로드 가능합니다."),
    FILE_EMPTY(HttpStatus.BAD_REQUEST, "FILE_EMPTY", "빈 파일은 업로드할 수 없습니다."),

    // 404 Not Found
    DOCUMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "DOCUMENT_NOT_FOUND", "관련 문서를 찾을 수 없습니다."),
    DATA_DIR_NOT_FOUND(HttpStatus.NOT_FOUND, "DATA_DIR_NOT_FOUND", "데이터 디렉토리가 존재하지 않습니다."),
    NO_PDF_FILES(HttpStatus.NOT_FOUND, "NO_PDF_FILES", "처리할 PDF 파일이 없습니다."),

    // 502 Bad Gateway (외부 서비스 오류)
    LLM_ERROR(HttpStatus.BAD_GATEWAY, "LLM_ERROR", "LLM 모델 호출에 실패했습니다."),
    VECTOR_STORE_ERROR(HttpStatus.BAD_GATEWAY, "VECTOR_STORE_ERROR", "벡터 저장소 연결에 실패했습니다."),
    EMBEDDING_ERROR(HttpStatus.BAD_GATEWAY, "EMBEDDING_ERROR", "임베딩 처리에 실패했습니다."),

    // 500 Internal Server Error
    PDF_PARSE_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "PDF_PARSE_ERROR", "PDF 파싱에 실패했습니다."),
    INGEST_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "INGEST_ERROR", "문서 임베딩 처리에 실패했습니다."),
    UPLOAD_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "UPLOAD_ERROR", "파일 업로드 처리에 실패했습니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "서버 내부 오류가 발생했습니다.");
}