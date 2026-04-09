# API Specification

Base URL: `http://localhost:8090`

---

## 1. 보안 질문 (RAG)

### `POST /api/v1/ask`

KISA 보안 가이드를 기반으로 보안 관련 질문에 답변

**Request**
```json
{
  "question": "SQL Injection 방어 방법은?"
}
```

**Response (200)**
```json
{
  "question": "SQL Injection 방어 방법은?",
  "answer": "SQL Injection을 방어하기 위해서는...",
  "sources": [
    {
      "fileName": "소프트웨어_개발_보안_가이드.pdf",
      "pageNumber": 42
    }
  ]
}
```

**Error (400)** - 빈 질문
```json
{
  "status": 400,
  "code": "QUESTION_EMPTY",
  "message": "질문을 입력해주세요.",
  "timestamp": "2026-04-09T14:30:00.123"
}
```

**Error (404)** - 관련 문서 없음
```json
{
  "status": 404,
  "code": "DOCUMENT_NOT_FOUND",
  "message": "관련 문서를 찾을 수 없습니다. KISA 보안 가이드 PDF를 먼저 업로드해주세요.",
  "timestamp": "2026-04-09T14:30:00.123"
}
```

**Error (502)** - LLM 호출 실패
```json
{
  "status": 502,
  "code": "LLM_ERROR",
  "message": "LLaMA 3 모델 호출 실패: Connection refused",
  "timestamp": "2026-04-09T14:30:00.123"
}
```

---

## 2. 전체 PDF 임베딩

### `POST /api/v1/documents/ingest-all`

`./data` 디렉토리의 모든 PDF 파일을 파싱하여 벡터DB에 임베딩

**Request**: Body 없음

**Response (200)**
```json
{
  "message": "PDF 임베딩 완료",
  "count": 3
}
```

**Error (404)** - 디렉토리/파일 없음
```json
{
  "status": 404,
  "code": "DATA_DIR_NOT_FOUND",
  "message": "데이터 디렉토리가 존재하지 않습니다: ./data",
  "timestamp": "2026-04-09T14:30:00.123"
}
```

---

## 3. PDF 파일 업로드

### `POST /api/v1/documents/upload`

단일 PDF 파일을 업로드하여 즉시 임베딩

**Request**: `multipart/form-data`
- `file`: PDF 파일

**Response (200)**
```json
{
  "message": "PDF 업로드 및 임베딩 완료: 시큐어코딩_가이드.pdf",
  "count": 1
}
```

**Error (400)** - 잘못된 파일
```json
{
  "status": 400,
  "code": "INVALID_FILE",
  "message": "PDF 파일만 업로드 가능합니다.",
  "timestamp": "2026-04-09T14:30:00.123"
}
```

---

## 4. 헬스 체크

### `GET /health`

서버 상태 확인

**Response (200)**
```json
{
  "status": "UP",
  "service": "kisa-security-rag"
}
```

---

## 공통 에러 응답

모든 에러는 `GlobalExceptionHandler`에 의해 아래 형식으로 반환됩니다.

```json
{
  "status": 500,
  "code": "INTERNAL_ERROR",
  "message": "서버 내부 오류가 발생했습니다.",
  "timestamp": "2026-04-09T14:30:00.123"
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| `status` | int | HTTP 상태 코드 |
| `code` | string | 에러 코드 (ErrorCode enum) |
| `message` | string | 사람이 읽을 수 있는 에러 메시지 |
| `timestamp` | string | 에러 발생 시각 (ISO 8601) |
