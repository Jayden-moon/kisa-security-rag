# Architecture

## 개요

KISA 보안 가이드 문서를 기반으로 보안 관련 질문에 답변하는 RAG(Retrieval-Augmented Generation) API 서버

## 기술 스택

| 레이어 | 기술 |
|---|---|
| Framework | Spring Boot 3.3 + Kotlin |
| LLM | LLaMA 3 (Ollama) |
| Embedding | nomic-embed-text (Ollama) |
| Vector Store | ChromaDB |
| LLM 통합 | LangChain4j |
| PDF 파싱 | Apache PDFBox (via LangChain4j) |

## RAG 파이프라인

```
[Ingest 단계]
PDF 업로드 → PDFBox 파싱 → 텍스트 청킹 (1000자/200 오버랩)
    → Ollama 임베딩 (nomic-embed-text) → ChromaDB 저장

[Query 단계]
질문 입력 → 임베딩 → ChromaDB 유사도 검색 (Top 5, min 0.6)
    → 컨텍스트 + 프롬프트 구성 → LLaMA 3 답변 생성 → 응답
```

## 패키지 구조

```
com.cjmoon.kisarag/
├── config/           # 설정 (Ollama, Chroma, Properties)
├── rag/              # RAG 핵심 로직
│   ├── DocumentIngestor   # PDF 로드 → 청킹 → 임베딩 → 저장
│   └── SecurityRagChain   # 질문 → 검색 → LLM 답변
├── api/              # REST 컨트롤러
│   ├── QuestionController    # POST /api/v1/ask
│   ├── DocumentController    # POST /api/v1/documents/*
│   └── HealthController      # GET /health
└── dto/              # Request/Response DTO
```

## 의존성 흐름

```
Controller → RAG (SecurityRagChain, DocumentIngestor) → LangChain4j → Ollama/Chroma
```

## 인프라 구성

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  Spring Boot │────▶│    Ollama    │     │   ChromaDB   │
│   :8080      │     │   :11434     │     │    :8000     │
│              │────▶│  LLaMA 3    │     │              │
│              │     │  nomic-embed │     │              │
│              │────────────────────────▶│              │
└──────────────┘     └──────────────┘     └──────────────┘
```
