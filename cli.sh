#!/bin/bash

BASE_URL="http://localhost:8090"

show_menu() {
    echo ""
    echo "=== KISA Security RAG CLI ==="
    echo "1) 헬스 체크"
    echo "2) PDF 전체 임베딩"
    echo "3) 보안 질문하기"
    echo "4) PDF 파일 업로드"
    echo "5) 서버 실행 (bootRun)"
    echo "6) Docker 시작"
    echo "7) Docker 중지"
    echo "q) 종료"
    echo "============================="
    echo -n "선택: "
}

health_check() {
    echo ""
    echo "[헬스 체크]"
    curl -s "$BASE_URL/health" | python3 -c "import sys,json; print(json.dumps(json.load(sys.stdin),ensure_ascii=False,indent=2))"
}

ingest_all() {
    echo ""
    echo "[PDF 전체 임베딩 시작...]"
    curl -s -X POST "$BASE_URL/api/v1/documents/ingest-all" | python3 -c "import sys,json; print(json.dumps(json.load(sys.stdin),ensure_ascii=False,indent=2))"
}

ask_question() {
    echo ""
    echo -n "질문 입력: "
    read -r question
    if [ -z "$question" ]; then
        echo "질문을 입력해주세요."
        return
    fi
    echo ""
    echo "[답변 생성 중... (시간이 걸릴 수 있습니다)]"
    curl -s -X POST "$BASE_URL/api/v1/ask" \
        -H "Content-Type: application/json" \
        -d "{\"question\": \"$question\"}" | python3 -c "import sys,json; print(json.dumps(json.load(sys.stdin),ensure_ascii=False,indent=2))"
}

upload_pdf() {
    echo ""
    echo -n "PDF 파일 경로: "
    read -r filepath
    if [ ! -f "$filepath" ]; then
        echo "파일을 찾을 수 없습니다: $filepath"
        return
    fi
    echo "[PDF 업로드 중...]"
    curl -s -X POST "$BASE_URL/api/v1/documents/upload" \
        -F "file=@$filepath" | python3 -c "import sys,json; print(json.dumps(json.load(sys.stdin),ensure_ascii=False,indent=2))"
}

start_server() {
    echo ""
    echo "[서버 실행]"
    echo "별도 터미널에서 실행하세요:"
    echo "  cd $(pwd) && ./gradlew bootRun"
}

docker_up() {
    echo ""
    echo "[Docker 시작]"
    docker compose up -d
    echo ""
    echo "Ollama: http://localhost:11434"
    echo "ChromaDB: http://localhost:8000"
}

docker_down() {
    echo ""
    echo "[Docker 중지]"
    docker compose down
}

cd "$(dirname "$0")"

while true; do
    show_menu
    read -r choice
    case $choice in
        1) health_check ;;
        2) ingest_all ;;
        3) ask_question ;;
        4) upload_pdf ;;
        5) start_server ;;
        6) docker_up ;;
        7) docker_down ;;
        q|Q) echo "종료합니다."; exit 0 ;;
        *) echo "잘못된 선택입니다." ;;
    esac
done
