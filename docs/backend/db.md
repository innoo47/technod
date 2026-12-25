---
paths:
  - "backend/src/main/java/com/technod/*/domain/**"
  - "backend/src/main/java/com/technod/*/repository/**"
  - "backend/src/test/java/com/technod/*/repository/**"
  - "backend/src/main/resources/**"
---

# DB 규칙

- 테이블 10개: `member`, `refresh_token`, `stack`, `question`, `attempt`, `lesson`, `lesson_basic`, `quiz`, `lesson_question`, `lesson_progress`. 통계 전용 테이블은 만들지 않고 `attempt`를 집계한다.
- 이름은 snake_case 단수형. 모든 테이블에 `created_at`(값이 없는 연결 테이블 `lesson_basic`, `lesson_question`은 예외), 수정되는 테이블에만 `updated_at`. 수정되는 엔티티는 `BaseTimeEntity`, 수정하지 않는 엔티티(`refresh_token`, `attempt`, `quiz`, `lesson_progress`)는 `BaseCreatedTimeEntity`를 상속한다.
- `attempt.member_id`와 `lesson_progress.member_id`는 엔티티에 연관관계가 없어 Hibernate가 FK를 만들지 않는다(개발 H2에는 FK가 없다). 운영 스키마를 만들 때(WBS 7.1) FK를 직접 추가한다.
- FK에 `ON DELETE CASCADE`를 쓰지 않는다. 함께 지울 것은 코드(이벤트 리스너)에서 지운다.
- 질문은 삭제하지 않고 `active=false`로 숨긴다. 학습 글(`lesson`)도 같다.
- enum은 `@Enumerated(EnumType.STRING)`.
- 인덱스: `attempt(member_id, created_at)`, `attempt(member_id, question_id, created_at)`, `question(stack_id, active)`, `lesson(stack_id, display_order)`, `quiz(lesson_id, position)`, `refresh_token(member_id)`.
