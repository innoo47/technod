---
paths:
  - "backend/src/test/**"
  - "backend/build.gradle"
---

# 테스트 규칙

- 테스트에서 실제 Claude API를 호출하지 않는다. 서비스 테스트는 `FakeAnswerGrader`를, `ClaudeAnswerGrader` 테스트는 로컬 `FakeClaudeServer`를 쓴다.
- 도메인은 순수 단위 테스트, 서비스는 단위 테스트, 리포지토리는 `@DataJpaTest`, 컨트롤러는 `@WebMvcTest`.
- 테스트 DB에는 초기 데이터가 없어 학습 콘텐츠 반영도 꺼 둔다(`technod.learning.import-on-startup: false`). 실제 콘텐츠는 `LearningContentTest`가 초기 데이터와 함께 반영해 검사한다.
- `AnswerGraderContractTest`(추상 테스트 클래스)로 모든 `AnswerGrader` 구현체의 계약을 검증한다.
- ArchUnit으로 `docs/backend/architecture.md`의 의존 규칙(계층 방향, 패키지 순환 금지)을 검증한다.
- 커버리지: JaCoCo로 `domain`·`service` 라인 80% 이상. 설정·DTO는 측정에서 제외한다.
- 채점 품질 평가 세트(`src/test/resources/grading-eval/`)는 비용이 드는 수동 검증이라 일반 빌드·CI에서 돌리지 않는다.
