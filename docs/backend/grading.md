---
paths:
  - "backend/src/main/java/com/technod/grading/**"
  - "backend/src/main/java/com/technod/attempt/**"
  - "backend/src/test/java/com/technod/grading/**"
  - "backend/src/test/java/com/technod/attempt/**"
  - "backend/src/test/resources/grading-eval/**"
  - "backend/src/main/resources/application*.yml"
---

# AI 채점 규칙

- 답변 하나당 Messages API 1회 호출. 에이전트·도구 호출은 쓰지 않는다.
- 모델 `claude-opus-5-5`, effort `medium`, `max_tokens` 16000, 타임아웃 60초(SDK 재시도까지 합친 전체 시간. SDK는 시간 초과도 재시도하므로 비동기로 호출해 직접 제한하고 취소한다). 모두 `technod.grading.*` 설정값이다. 모델은 사용자의 결정 없이 바꾸지 않는다.
- 응답은 구조화된 출력(`GradingOutput` record: score, summary, strengths, improvements, followUpQuestion)으로 받는다. 스키마가 형식을 보장해도 값 범위는 `GradingResultParser`가 다시 검사한다.
- 거절 대비로 서버 쪽 `fallbacks: "default"`(베타 `server-side-fallback-2026-07-01`)를 켠다. `stop_reason`을 확인한 뒤에 내용을 읽는다.
- system 프롬프트(루브릭: 정확성 40 / 핵심 개념 35 / 구조·구체성 25)는 고정하고 `cache_control`로 캐시한다. 질문·채점 기준·답변은 user 메시지에 태그로 감싸 넣고, 답변 속 태그 문자열은 이스케이프한다. 프롬프트 원문은 채점 설계 문서에 있다.
- 실패 처리: 429·5xx·연결 오류는 SDK 기본 재시도(2회) 후 실패, 거절·타임아웃은 바로 실패, 응답 잘림(`max_tokens`)·값 검증 실패는 `RetryingAnswerGrader`가 1회 재시도(`GradingFailedException.isRetryable()`로 판단). 최종 실패는 `GRADING_FAILED`(503)이며 풀이를 저장하지 않는다.
- API 키는 환경 변수 `ANTHROPIC_API_KEY`로만 받는다. 설정 파일·저장소·로그에 키를 남기지 않는다.
- Claude 호출 트랜잭션: 외부 호출 중에는 DB 트랜잭션을 잡지 않고, 결과 저장 구간에만 트랜잭션을 건다.
