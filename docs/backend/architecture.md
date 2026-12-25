---
paths:
  - "backend/src/**"
---

# 백엔드 아키텍처 규칙

**도메인별 패키지 + 계층형(MVC)** 구조를 쓰고, 클린 아키텍처에서는 외부 연동 분리와 도메인 규칙 위치만 가져온다.

```
com.technod
├── global     config, security, error, storage, common
├── member     회원, 인증, refresh token
├── question   스택, 질문
├── attempt    풀이 기록 (채점 요청의 흐름)
├── learning   학습 본문·기초, 확인 문제, 진도, 콘텐츠 반영(content)
├── grading    AnswerGrader 인터페이스와 Claude 구현체 (컨트롤러 없음)
└── stats      통계 조회 (읽기 전용)
```

각 도메인 패키지 안은 `controller / service / domain / repository / dto`로 나눈다.

## 의존 규칙 (ArchUnit 테스트로 강제)

- 계층: controller → service → domain·repository 방향으로만 의존한다. controller가 repository를 직접 부르지 않는다.
- 패키지: `attempt → question, grading`, `learning → question`, `stats → attempt, question`, 모두 → `global`. 순환 의존 금지.
- `attempt`와 `learning`은 회원을 `Long memberId`로만 참조하고 `Member` 엔티티를 import하지 않는다. `member` 패키지에서 import해도 되는 것은 `MemberWithdrawnEvent`뿐이다.
- 회원 탈퇴 정리는 `member`가 `MemberWithdrawnEvent`를 발행하고 `attempt`와 `learning`의 리스너가 각자 처리한다(같은 트랜잭션, attempt·lesson_progress·refresh_token 삭제 후 member 삭제).
- `grading`은 다른 도메인을 모른다. 필요한 값은 `GradingRequest`로만 받는다.

## SOLID와 디자인 패턴 (필수)

다섯 원칙을 모두 지키고, 아래 패턴은 정해진 위치에 적용한다. 새 클래스를 설계할 때 어느 원칙·패턴에 해당하는지 설명할 수 있어야 하며, 해결할 문제가 없는 곳에 패턴을 억지로 넣지 않는다.

| 원칙·패턴 | 적용 위치 |
|---|---|
| SRP | `AuthService`(토큰) / `MemberService`(회원 정보), 채점은 `ClaudeAnswerGrader`(호출) / `RetryingAnswerGrader`(재시도) / `GradingPromptFactory`(프롬프트) / `GradingResultParser`(파싱·검증)로, 콘텐츠 반영은 `ContentSource`(읽기) / `LessonContentParser`(해석) / `LessonContentValidator`(검사) / `LessonImporter`(DB 반영)로 분리 |
| OCP | 새 채점 방식은 `AnswerGrader` 구현체 추가, 새 스택은 `stack` 테이블 행 추가, 새 오류는 `ErrorCode` 항목 추가만으로 확장 |
| LSP | 모든 `AnswerGrader` 구현체는 계약을 지킨다: 점수 0~100, 목록은 null이 아닌 리스트, 실패는 `GradingFailedException`. `AnswerGraderContractTest`를 모든 구현체가 통과해야 한다 |
| ISP | `AttemptRepository`(저장·조회) / `StatsQueryRepository`(집계) 분리, 화면별 응답 DTO 분리, `FileStorage`·`AnswerGrader`는 최소 메서드만 |
| DIP | 서비스는 `AnswerGrader`, `FileStorage`, `PasswordEncoder` 인터페이스에만 의존. 구현체는 Spring 설정에서 주입 |
| 전략 | `AnswerGrader` ← `ClaudeAnswerGrader`, `FakeAnswerGrader` / `FileStorage` ← `LocalFileStorage`(local), `S3FileStorage`(prod) / `ContentSource` ← `ClasspathContentSource`, `InMemoryContentSource`(테스트) |
| 어댑터 | `ClaudeAnswerGrader`(SDK ↔ `GradingRequest`/`GradingResult`), `StringListConverter`(List ↔ JSON 문자열) |
| 데코레이터 | `RetryingAnswerGrader`가 실제 채점기를 감싼다. 설정에서 `new RetryingAnswerGrader(new ClaudeAnswerGrader(...))`로 조립 |
| 정적 팩토리 메서드 | `Attempt.create(...)`, `Score.of(int)`, `Lesson.main(...)`·`Lesson.basic(...)` |
| 팩토리 | `GradingPromptFactory` (프롬프트는 이 클래스에서만 만든다) |
| 옵저버 | `MemberWithdrawnEvent` → `MemberWithdrawnListener`(attempt), `LessonProgressCleaner`(learning) |
| 값 객체 | `Score`(0~100 검증), `Feedback` (`@Embeddable`, 불변) |
| 책임 연쇄 | `JwtAuthenticationFilter`(인증), `GlobalExceptionHandler`(예외) |

## 계층별 책임

- controller: `@Valid` 요청 검증, `@LoginMember Long memberId` 꺼내기, 서비스 호출, 응답 DTO 반환. 규칙 판단 금지.
- service: 트랜잭션 경계와 흐름 조율, 이벤트 발행. 점수 범위 검사 같은 규칙을 직접 구현하지 않는다.
- domain: 엔티티·값 객체, 상태 변경 메서드, 규칙 검증. Spring 빈을 주입받지 않는다(예: 비밀번호 변경은 `PasswordEncoder`를 인자로 받는다).
- API 요청·응답은 record DTO로만 주고받고 JPA 엔티티를 밖으로 내보내지 않는다.
