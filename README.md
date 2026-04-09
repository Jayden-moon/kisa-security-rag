# KISA Security RAG

KISA(한국인터넷진흥원) 보안 가이드 문서를 기반으로 보안 관련 질문에 답변하는 RAG(Retrieval-Augmented Generation) API 서버

## 주요 특징

- **멀티 모델 체인** - LLaMA 3(문서 분석) + Qwen 2.5(한국어 교정) 2단계 파이프라인
- **RAG 기반 답변** - KISA 보안 가이드 PDF를 벡터DB에 임베딩하여 근거 기반 답변 생성
- **출처 표시** - 답변에 참조한 문서명과 페이지 정보 포함
- **PDF 업로드** - API를 통해 신규 보안 가이드 추가 가능

## 아키텍처

```
                    ┌──────────────────────────────────────────┐
                    │              RAG Pipeline                 │
                    │                                          │
 질문 ──────────────┤  1. 벡터 유사도 검색 (ChromaDB)           │
                    │         ↓                                │
                    │  2. [Chain 1] LLaMA 3: 문서 기반 답변     │
                    │         ↓                                │
                    │  3. [Chain 2] Qwen 2.5: 한국어 번역/교정  │
                    │         ↓                                │
 한국어 답변 ◀──────┤  4. 출처 정보 포함하여 응답               │
                    └──────────────────────────────────────────┘

 PDF 업로드 ───▶ PDFBox 파싱 ───▶ 텍스트 청킹 ───▶ 임베딩 ───▶ ChromaDB 저장
```

## 기술 스택

| 레이어 | 기술 |
|---|---|
| Framework | Kotlin + Spring Boot 3.3 |
| LLM 통합 | LangChain4j 0.36.2 |
| 분석 모델 | LLaMA 3 (Ollama) |
| 교정 모델 | Qwen 2.5 (Ollama) |
| 임베딩 모델 | nomic-embed-text (Ollama) |
| 벡터 DB | ChromaDB 0.5.23 |
| PDF 파싱 | Apache PDFBox (via LangChain4j) |

## 빠른 시작

### 1. 사전 요구사항

- Java 21+
- Docker
- Ollama (네이티브 설치 권장 - GPU 가속)

### 2. Ollama 설치 및 모델 다운로드

```bash
# macOS
brew install ollama
ollama serve &

# 모델 다운로드
ollama pull llama3
ollama pull qwen2.5
ollama pull nomic-embed-text
```

> Docker에서 Ollama를 실행하면 CPU만 사용되어 매우 느립니다.
> Apple Silicon Mac에서는 네이티브 설치를 권장합니다 (Metal GPU 가속).

### 3. ChromaDB 실행

```bash
docker compose up -d chroma
```

### 4. KISA PDF 준비

`data/` 디렉토리에 KISA 보안 가이드 PDF를 넣습니다.

| 문서 | 다운로드 |
|---|---|
| 소프트웨어 개발 보안 가이드 | [KISA 다운로드](https://www.kisa.or.kr/2060204/form?postSeq=5) |
| JavaScript 시큐어코딩 가이드 | [KISA 다운로드](https://www.kisa.or.kr/2060204/form?postSeq=14) |
| Python 시큐어코딩 가이드 | [KISA 다운로드](https://www.kisa.or.kr/2060204/form?postSeq=13) |

### 5. 앱 실행

```bash
./gradlew bootRun
```

### 6. PDF 임베딩

```bash
curl -X POST http://localhost:8090/api/v1/documents/ingest-all
```

### 7. 질문하기

```bash
curl -X POST http://localhost:8090/api/v1/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "SQL Injection 방어 방법을 알려줘"}'
```

또는 CLI 도구 사용:

```bash
./cli.sh
```

## API 엔드포인트

| Method | Path | 설명 |
|---|---|---|
| `POST` | `/api/v1/ask` | 보안 질문 (RAG) |
| `POST` | `/api/v1/documents/ingest-all` | data/ 폴더 PDF 전체 임베딩 |
| `POST` | `/api/v1/documents/upload` | 단일 PDF 업로드 및 임베딩 |
| `GET` | `/health` | 서버 상태 확인 |

### 질문 API 예시

**Request**
```json
{
  "question": "XSS 공격을 방어하려면 어떻게 해야 하나요?"
}
```

**Response**
```json
{
  "question": "XSS 공격을 방어하려면 어떻게 해야 하나요?",
  "answer": "XSS(Cross-Site Scripting) 공격을 방어하기 위해서는...",
  "sources": [
    {
      "fileName": "소프트웨어_개발보안_가이드(2021.12.29).pdf",
      "pageNumber": 0
    }
  ]
}
```

## 멀티 모델 체인

이 프로젝트는 LangChain4j를 활용하여 두 개의 LLM을 체인으로 연결합니다.

```
[Chain Step 1] LLaMA 3 - 문서 분석 및 답변 생성
    - KISA 가이드 문서를 기반으로 정확한 보안 답변 생성
    - 영어로 답변하여 LLM의 분석 능력 극대화

[Chain Step 2] Qwen 2.5 - 한국어 번역 및 교정
    - 영어 답변을 자연스러운 한국어로 번역
    - 기술 용어(SQL Injection, XSS 등)는 원문 유지
    - 코드 블록은 번역하지 않고 보존
```

### 왜 멀티 모델인가?

| 단일 모델 | 멀티 모델 체인 |
|---|---|
| LLaMA 3의 한국어 품질이 낮음 | 각 모델의 장점만 활용 |
| 한국어 지시를 무시하는 경우 발생 | LLaMA 3: 영어 분석력 / Qwen 2.5: 한국어 품질 |
| 답변 품질이 불안정 | 일관된 한국어 답변 보장 |

## 에러 처리

글로벌 예외 핸들러(`@RestControllerAdvice`)를 통해 모든 API 에러를 일관된 형식으로 반환합니다.

**에러 응답 형식**
```json
{
  "status": 400,
  "code": "QUESTION_EMPTY",
  "message": "질문을 입력해주세요.",
  "timestamp": "2026-04-09T14:30:00.123"
}
```

**에러 코드 목록**

| 코드 | HTTP | 설명 |
|---|---|---|
| `QUESTION_EMPTY` | 400 | 빈 질문 |
| `QUESTION_TOO_LONG` | 400 | 1000자 초과 |
| `INVALID_FILE` | 400 | PDF 아닌 파일 업로드 |
| `FILE_EMPTY` | 400 | 빈 파일 업로드 |
| `INVALID_REQUEST` | 400 | 요청 파싱 실패 |
| `DOCUMENT_NOT_FOUND` | 404 | 관련 문서 없음 |
| `DATA_DIR_NOT_FOUND` | 404 | 데이터 디렉토리 없음 |
| `NO_PDF_FILES` | 404 | PDF 파일 없음 |
| `LLM_ERROR` | 502 | LLM 모델 호출 실패 |
| `VECTOR_STORE_ERROR` | 502 | 벡터DB 연결 실패 |
| `EMBEDDING_ERROR` | 502 | 임베딩 처리 실패 |
| `PDF_PARSE_ERROR` | 500 | PDF 파싱 실패 |
| `INGEST_ERROR` | 500 | 임베딩 저장 실패 |
| `UPLOAD_ERROR` | 500 | 업로드 처리 실패 |
| `INTERNAL_ERROR` | 500 | 서버 내부 오류 |

## 프로젝트 구조

```
kisa-security-rag/
├── src/main/kotlin/com/cjmoon/kisarag/
│   ├── KisaSecurityRagApplication.kt
│   ├── config/
│   │   ├── AppProperties.kt        # 설정 바인딩
│   │   └── LangChainConfig.kt      # LLM, 임베딩, 벡터DB 빈 등록
│   ├── rag/
│   │   ├── DocumentIngestor.kt      # PDF → 청킹 → 임베딩 → 저장
│   │   └── SecurityRagChain.kt      # 멀티 모델 RAG 체인
│   ├── api/
│   │   ├── QuestionController.kt    # POST /api/v1/ask
│   │   ├── DocumentController.kt    # POST /api/v1/documents/*
│   │   └── HealthController.kt      # GET /health
│   ├── exception/
│   │   ├── ErrorCode.kt             # 에러 코드 enum 정의
│   │   ├── ApiException.kt          # 커스텀 예외 클래스
│   │   └── GlobalExceptionHandler.kt # 글로벌 예외 핸들러
│   └── dto/
│       └── ApiDtos.kt               # Request/Response DTO
├── data/                            # KISA PDF 파일
├── docs/
│   ├── ARCHITECTURE.md              # 아키텍처 문서
│   └── API_SPEC.md                  # API 명세서
├── cli.sh                           # CLI 테스트 도구
├── docker-compose.yml               # ChromaDB
├── build.gradle.kts
└── README.md
```

## 설정

`src/main/resources/application.yml`

```yaml
app:
  ollama:
    base-url: http://localhost:11434
    model-name: llama3              # 분석 모델
    refine-model-name: qwen2.5     # 교정 모델
    embedding-model-name: nomic-embed-text
    timeout: 120
  chroma:
    base-url: http://localhost:8000
    collection-name: kisa-security-docs
  pdf:
    data-dir: ./data
    chunk-size: 1000
    chunk-overlap: 200
```

## 상세 문서

- [ARCHITECTURE.md](docs/ARCHITECTURE.md) - 시스템 아키텍처
- [API_SPEC.md](docs/API_SPEC.md) - API 상세 명세
