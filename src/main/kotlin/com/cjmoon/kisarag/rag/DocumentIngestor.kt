package com.cjmoon.kisarag.rag

import com.cjmoon.kisarag.config.AppProperties
import com.cjmoon.kisarag.exception.ApiException
import com.cjmoon.kisarag.exception.ErrorCode
import dev.langchain4j.data.document.Document
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser
import dev.langchain4j.data.document.splitter.DocumentSplitters
import dev.langchain4j.data.segment.TextSegment
import dev.langchain4j.model.embedding.EmbeddingModel
import dev.langchain4j.store.embedding.EmbeddingStore
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.name

@Component
class DocumentIngestor(
    private val embeddingModel: EmbeddingModel,
    private val embeddingStore: EmbeddingStore<TextSegment>,
    private val props: AppProperties
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val pdfParser = ApachePdfBoxDocumentParser()

    fun ingestAll(): Int {
        val dataDir = Path.of(props.pdf.dataDir)
        if (!Files.exists(dataDir)) {
            throw ApiException(ErrorCode.DATA_DIR_NOT_FOUND, "데이터 디렉토리가 존재하지 않습니다: $dataDir")
        }

        val pdfFiles = Files.list(dataDir)
            .filter { it.extension.equals("pdf", ignoreCase = true) }
            .toList()

        if (pdfFiles.isEmpty()) {
            throw ApiException(ErrorCode.NO_PDF_FILES, "PDF 파일이 없습니다: $dataDir")
        }

        var totalSegments = 0
        pdfFiles.forEach { pdfPath ->
            log.info("PDF 처리 중: {}", pdfPath.name)
            val document = loadPdf(pdfPath)
            buildIngestor().ingest(document)
            totalSegments++
            log.info("완료: {}", pdfPath.name)
        }

        log.info("총 {} 개 PDF 임베딩 완료", totalSegments)
        return totalSegments
    }

    fun ingestUploaded(file: MultipartFile): Int {
        val tempFile = Files.createTempFile("kisa-", ".pdf")
        try {
            file.transferTo(tempFile.toFile())
            val document = loadPdf(tempFile)
            buildIngestor().ingest(document)
            log.info("PDF 업로드 임베딩 완료: {}", file.originalFilename)
            return 1
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            throw ApiException(ErrorCode.UPLOAD_ERROR, "업로드 처리 중 오류: ${e.message}", e)
        } finally {
            Files.deleteIfExists(tempFile)
        }
    }

    fun ingestSingle(pdfPath: Path): Boolean {
        val document = loadPdf(pdfPath)
        buildIngestor().ingest(document)
        log.info("PDF 임베딩 완료: {}", pdfPath.name)
        return true
    }

    private fun buildIngestor(): EmbeddingStoreIngestor =
        EmbeddingStoreIngestor.builder()
            .documentSplitter(
                DocumentSplitters.recursive(props.pdf.chunkSize, props.pdf.chunkOverlap)
            )
            .embeddingModel(embeddingModel)
            .embeddingStore(embeddingStore)
            .build()

    private fun loadPdf(path: Path): Document =
        try {
            val document = Files.newInputStream(path).use { stream ->
                pdfParser.parse(stream)
            }
            document.metadata().put("file_name", path.name)
            document
        } catch (e: Exception) {
            throw ApiException(ErrorCode.PDF_PARSE_ERROR, "PDF 파싱 실패: ${path.name} - ${e.message}", e)
        }
}
