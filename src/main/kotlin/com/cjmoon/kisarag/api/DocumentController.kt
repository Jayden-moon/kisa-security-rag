package com.cjmoon.kisarag.api

import com.cjmoon.kisarag.dto.IngestResponse
import com.cjmoon.kisarag.exception.ApiException
import com.cjmoon.kisarag.exception.ErrorCode
import com.cjmoon.kisarag.rag.DocumentIngestor
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/documents")
class DocumentController(
    private val ingestor: DocumentIngestor
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @PostMapping("/ingest-all")
    fun ingestAll(): ResponseEntity<IngestResponse> {
        log.info("전체 PDF 임베딩 시작")
        val count = ingestor.ingestAll()
        return ResponseEntity.ok(IngestResponse("PDF 임베딩 완료", count))
    }

    @PostMapping("/upload")
    fun upload(@RequestParam("file") file: MultipartFile): ResponseEntity<IngestResponse> {
        if (file.isEmpty) {
            throw ApiException(ErrorCode.FILE_EMPTY)
        }
        if (!file.originalFilename.orEmpty().endsWith(".pdf", ignoreCase = true)) {
            throw ApiException(ErrorCode.INVALID_FILE)
        }

        log.info("PDF 업로드: {}", file.originalFilename)

        val count = ingestor.ingestUploaded(file)
        return ResponseEntity.ok(
            IngestResponse("PDF 업로드 및 임베딩 완료: ${file.originalFilename}", count)
        )
    }
}
