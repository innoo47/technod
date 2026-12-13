# TechNod 백엔드 규칙

루트 `CLAUDE.md`(개요, 결정 사항, 작업 방식, Git)와 함께 적용한다. API 규칙은 `.claude/rules/api.md`, AI 채점 규칙은 `.claude/rules/grading.md`에 있다.

## 기술 스택

- 백엔드: Java 21, Spring Boot 4.2, Spring Data JPA, Spring Security(JWT), Gradle 9(Groovy DSL), Lombok, springdoc(Swagger)
  - Spring Boot 4는 3.x와 스타터 이름이 다르다(예: `spring-boot-starter-webmvc`, H2 콘솔은 `spring-boot-h2console` 모듈). 3.x 자료를 그대로 옮기지 말고 4.x 문서로 확인한다.
  - Lombok은 엔티티에서만 최소한으로 쓴다(`@Getter`, `@NoArgsConstructor(access = PROTECTED)`). `@Setter`, `@Data`는 쓰지 않는다. DTO는 record.
- DB: 개발 H2, 운영 AWS RDS(MySQL 8, utf8mb4). 두 DB에서 모두 동작하는 타입만 쓴다(JSON 컬럼 대신 TEXT + `AttributeConverter`).
- AI 채점: Anthropic Java SDK(`com.anthropic:anthropic-java`)로 Claude Messages API 호출

## 명령어 (backend/)

| 목적 | 명령 |
|---|---|
| 빌드 + 테스트 + 커버리지 검사 | `./gradlew build` |
| 테스트만 | `./gradlew test` |
| 로컬 실행 (H2, 프로필 `local`이 기본) | `./gradlew bootRun` |
| 운영 프로필 실행 | `SPRING_PROFILES_ACTIVE=prod DB_URL=... DB_USERNAME=... DB_PASSWORD=... ./gradlew bootRun` |
| 커버리지 리포트 | `build/reports/jacoco/test/html/index.html` |

설정은 `application.yml`(공통, `technod.*` 결정값) / `application-local.yml`(H2, 콘솔 `/h2-console`) / `application-prod.yml`(RDS, 접속 정보는 환경 변수)로 나뉜다. 작업을 끝내면 `./gradlew build`가 통과하는지 확인한다.

## 아키텍처 규칙

**도메인별 패키지 + 계층형(MVC)** 구조를 쓰고, 클린 아키텍처에서는 외부 연동 분리와 도메인 규칙 위치만 가져온다.

```
com.technod
├── global     config, security, error, storage, common
├── member     회원, 인증, refresh token
├── question   스택, 질문
├── attempt    풀이 기록 (채점 요청의 흐름)
├── grading    AnswerGrader 인터페이스와 Claude 구현체 (컨트롤러 없음)
└── stats      통계 조회 (읽기 전용)
```

각 도메인 패키지 안은 `controller / service / domain / repository / dto`로 나눈다.

### 의존 규칙 (ArchUnit 테스트로 강제)

- 계층: controller → service → domain·repository 방향으로만 의존한다. controller가 repository를 직접 부르지 않는다.
- 패키지: `attempt → question, grading`, `stats → attempt, question`, 모두 → `global`. 순환 의존 금지.
- `attempt`는 회원을 `Long memberId`로만 참조하고 `Member` 엔티티를 import하지 않는다.
- 회원 탈퇴 정리는 `member`가 `MemberWithdrawnEvent`를 발행하고 `attempt`의 리스너가 처리한다(같은 트랜잭션, attempt·refresh_token 삭제 후 member 삭제).
- `grading`은 다른 도메인을 모른다. 필요한 값은 `GradingRequest`로만 받는다.

### SOLID와 디자인 패턴 (필수)

다섯 원칙을 모두 지키고, 아래 패턴은 정해진 위치에 적용한다. 새 클래스를 설계할 때 어느 원칙·패턴에 해당하는지 설명할 수 있어야 하며, 해결할 문제가 없는 곳에 패턴을 억지로 넣지 않는다.

| 원칙·패턴 | 적용 위치 |
|---|---|
| SRP | `AuthService`(토큰) / `MemberService`(회원 정보), 채점은 `ClaudeAnswerGrader`(호출) / `RetryingAnswerGrader`(재시도) / `GradingPromptFactory`(프롬프트) / `GradingResultParser`(파싱·검증)로 분리 |
| OCP | 새 채점 방식은 `AnswerGrader` 구현체 추가, 새 스택은 `stack` 테이블 행 추가, 새 오류는 `ErrorCode` 항목 추가만으로 확장 |
| LSP | 모든 `AnswerGrader` 구현체는 계약을 지킨다: 점수 0~100, 목록은 null이 아닌 리스트, 실패는 `GradingFailedException`. `AnswerGraderContractTest`를 모든 구현체가 통과해야 한다 |
| ISP | `AttemptRepository`(저장·조회) / `StatsQueryRepository`(집계) 분리, 화면별 응답 DTO 분리, `FileStorage`·`AnswerGrader`는 최소 메서드만 |
| DIP | 서비스는 `AnswerGrader`, `FileStorage`, `PasswordEncoder` 인터페이스에만 의존. 구현체는 Spring 설정에서 주입 |
| 전략 | `AnswerGrader` ← `ClaudeAnswerGrader`, `FakeAnswerGrader` / `FileStorage` ← `LocalFileStorage`(local), `S3FileStorage`(prod) |
| 어댑터 | `ClaudeAnswerGrader`(SDK ↔ `GradingRequest`/`GradingResult`), `StringListConverter`(List ↔ JSON 문자열) |
| 데코레이터 | `RetryingAnswerGrader`가 실제 채점기를 감싼다. 설정에서 `new RetryingAnswerGrader(new ClaudeAnswerGrader(...))`로 조립 |
| 정적 팩토리 메서드 | `Attempt.create(...)`, `Score.of(int)` |
| 팩토리 | `GradingPromptFactory` (프롬프트는 이 클래스에서만 만든다) |
| 옵저버 | `MemberWithdrawnEvent` → `MemberWithdrawnListener` |
| 값 객체 | `Score`(0~100 검증), `Feedback` (`@Embeddable`, 불변) |
| 책임 연쇄 | `JwtAuthenticationFilter`(인증), `GlobalExceptionHandler`(예외) |

### 계층별 책임

- controller: `@Valid` 요청 검증, `@LoginMember Long memberId` 꺼내기, 서비스 호출, 응답 DTO 반환. 규칙 판단 금지.
- service: 트랜잭션 경계와 흐름 조율, 이벤트 발행. 점수 범위 검사 같은 규칙을 직접 구현하지 않는다.
- domain: 엔티티·값 객체, 상태 변경 메서드, 규칙 검증. Spring 빈을 주입받지 않는다(예: 비밀번호 변경은 `PasswordEncoder`를 인자로 받는다).
- API 요청·응답은 record DTO로만 주고받고 JPA 엔티티를 밖으로 내보내지 않는다.

## DB 규칙

- 테이블 5개: `member`, `refresh_token`, `stack`, `question`, `attempt`. 통계 전용 테이블은 만들지 않고 `attempt`를 집계한다.
- 이름은 snake_case 단수형. 모든 테이블에 `created_at`, 수정되는 테이블에만 `updated_at`(`BaseTimeEntity`). `attempt`는 수정하지 않으므로 `updated_at`이 없다.
- FK에 `ON DELETE CASCADE`를 쓰지 않는다. 함께 지울 것은 코드(이벤트 리스너)에서 지운다.
- 질문은 삭제하지 않고 `active=false`로 숨긴다.
- enum은 `@Enumerated(EnumType.STRING)`.
- 인덱스: `attempt(member_id, created_at)`, `attempt(member_id, question_id, created_at)`, `question(stack_id, active)`, `refresh_token(member_id)`.

## 테스트 규칙

- 테스트에서 실제 Claude API를 호출하지 않는다. 서비스 테스트는 `FakeAnswerGrader`를 쓴다.
- 도메인은 순수 단위 테스트, 서비스는 단위 테스트, 리포지토리는 `@DataJpaTest`, 컨트롤러는 `@WebMvcTest`.
- `AnswerGraderContractTest`(추상 테스트 클래스)로 모든 `AnswerGrader` 구현체의 계약을 검증한다.
- ArchUnit으로 위 의존 규칙(계층 방향, 패키지 순환 금지)을 검증한다.
- 커버리지: JaCoCo로 `domain`·`service` 라인 80% 이상. 설정·DTO는 측정에서 제외한다.
- 채점 품질 평가 세트(`src/test/resources/grading-eval/`)는 비용이 드는 수동 검증이라 일반 빌드·CI에서 돌리지 않는다.
