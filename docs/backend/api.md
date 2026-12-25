---
paths:
  - "backend/src/main/java/com/technod/*/controller/**"
  - "backend/src/main/java/com/technod/*/dto/**"
  - "backend/src/main/java/com/technod/global/**"
  - "backend/src/test/java/com/technod/*/controller/**"
  - "frontend/src/**"
---

# API 규칙

- 모든 경로는 `/api` 아래, URL은 복수형 kebab-case, JSON 필드는 camelCase, 시간은 `+09:00` 오프셋을 포함한 ISO-8601.
- 인증 없이 열린 API: 회원가입, 로그인, 토큰 재발급, 스택 목록, 스택별 학습 본문 수. 나머지는 모두 access token 필요.
- 오류 응답은 항상 `{ "code": "...", "message": "..." }`. 코드·HTTP 상태·한국어 화면 문구는 `ErrorCode` enum 한곳에 둔다. 입력 검증 오류는 `errors` 배열로 필드별 사유를 함께 보낸다.
- 남의 리소스 요청은 403이 아니라 404로 응답한다. 로그인 실패는 이메일·비밀번호 중 무엇이 틀렸는지 구분하지 않는다.
- 질문 응답 DTO에는 `gradingCriteria`, `modelAnswer` 필드를 **두지 않는다**. 모범 답안은 채점 결과 응답에서 처음 내려간다.
- 학습 본문 응답의 확인 문제에도 정답·설명·힌트 필드를 **두지 않는다**. 답을 제출한 뒤에도 정답 번호는 알려 주지 않는다.
- 목록은 `?page=&size=`, 응답은 `{ content, page, size, hasNext }`.
- 엔드포인트 목록과 요청·응답 예시는 REST API 문서를 따른다.
