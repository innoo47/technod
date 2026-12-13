# TechNod

신입 백엔드 개발자 준비생이 Java, DB, Spring Boot, CS, OOP 면접 질문에 서술형으로 답하고, Claude API로 점수·피드백·꼬리 질문을 받는 웹 서비스입니다. 개인 학습 프로젝트이며, **OOP·아키텍처·유지보수 연습**이 이 프로젝트의 목적입니다. 코드를 쓸 때는 기능이 동작하는 것만큼 아래 설계 규칙을 지키는 것을 중요하게 봅니다.

## 설계 문서 (기준 문서)

구현 중 판단이 필요하면 아래 문서를 먼저 확인하고, 문서와 다르게 구현해야 하면 임의로 바꾸지 말고 먼저 묻습니다. 설계를 바꾸면 해당 문서도 함께 고칩니다.

| 문서 | 위치 |
|---|---|
| 기획 개요 (범위, 결정 사항) | [Notion: TechNod 기획 개요](https://app.notion.com/p/4262bf4d572681d1879dce45bd00b59e) |
| 아키텍처·패키지 설계 (SOLID, 디자인 패턴) | [Notion](https://app.notion.com/p/42d2bf4d5726819cab14faf188a6dd98) |
| ERD | [Notion](https://app.notion.com/p/42d2bf4d5726813ea82aed4c11a07334) |
| REST API | [Notion](https://app.notion.com/p/42d2bf4d5726816da888edb7f5988b93) |
| AI 채점 프롬프트·응답 형식 | [Notion](https://app.notion.com/p/42d2bf4d572681adb42cc77494c8acf8) |
| 요구사항 명세(FR/NFR)·WBS | [Google Sheets: TechNod 요구사항 명세서](https://docs.google.com/spreadsheets/d/1T2KXNLAp8UNdM8-O2gRcmZ581MAi2Pamb8LS8cNDG6s/edit) |
| 화면설계서 (SCR-01~08) | [Google Slides: TechNod 화면설계서](https://docs.google.com/presentation/d/1hpvJfXJn2tuvcm9KFDGlWDiAn_P7hSs-_3pAFJaCdwA/edit) |
| 디자인 시안 (실행 가능한 HTML) | `design/prototype.html`, 아이콘 `design/technod-icon.svg` |

### 문서 동기화

구현하면서 위 문서에 적힌 내용이 바뀌거나 추가되거나 빠지면, 같은 작업 안에서 해당 문서도 고친다. 코드와 문서가 어긋난 채로 작업을 끝내지 않는다.

| 바뀐 것 | 고칠 문서 |
|---|---|
| 범위, 결정 사항, 설정값(`technod.*`) | 기획 개요, 이 CLAUDE.md |
| 패키지·클래스 구성, 의존 방향, SOLID·패턴 적용 위치 | 아키텍처·패키지 설계 |
| 테이블, 컬럼, 제약, 인덱스 | ERD |
| 엔드포인트, 요청·응답 필드, `ErrorCode` | REST API |
| 프롬프트, `GradingOutput`, 재시도·실패 처리 | AI 채점 프롬프트·응답 형식 |
| 요구사항(FR/NFR) 추가·변경·삭제 | 요구사항 명세서의 요구사항 탭 |
| 작업 시작·완료 | 요구사항 명세서의 WBS 탭 상태 열 |
| 화면 구성, 화면 문구, 흐름 | 화면설계서, `design/prototype.html` |

- 문서와 다르게 구현해야 할 때는 먼저 묻는다. 동의를 받으면 코드와 문서를 함께 고친다.
- 문서에 없는 내부 구현(private 메서드, 테스트 보조 클래스 등)은 문서에 옮기지 않는다.
- 작업을 마칠 때 어느 문서의 어느 부분을 고쳤는지 알린다. 문서를 고치지 못했으면(권한, 연결 오류 등) 그 사실과 고쳐야 할 내용을 알린다.
- Notion은 Notion 커넥터, Sheets·Slides는 Google 커넥터로 제자리에서 고친다. 새 문서를 만들지 않는다.

## 기술 스택

- 백엔드: Java 21, Spring Boot 4.2, Spring Data JPA, Spring Security(JWT), Gradle 9(Groovy DSL), Lombok, springdoc(Swagger)
  - Spring Boot 4는 3.x와 스타터 이름이 다르다(예: `spring-boot-starter-webmvc`, H2 콘솔은 `spring-boot-h2console` 모듈). 3.x 자료를 그대로 옮기지 말고 4.x 문서로 확인한다.
  - Lombok은 엔티티에서만 최소한으로 쓴다(`@Getter`, `@NoArgsConstructor(access = PROTECTED)`). `@Setter`, `@Data`는 쓰지 않는다. DTO는 record.
- 프론트엔드: React(Vite), React Router, axios
- DB: 개발 H2, 운영 AWS RDS(MySQL 8, utf8mb4). 두 DB에서 모두 동작하는 타입만 쓴다(JSON 컬럼 대신 TEXT + `AttributeConverter`).
- AI 채점: Anthropic Java SDK(`com.anthropic:anthropic-java`)로 Claude Messages API 호출
- 배포: AWS EC2 + RDS, 프로필 사진은 S3

라이브러리·SDK의 API를 쓰거나 설정할 때는 기억에 의존하지 말고 Context7 등으로 최신 문서를 확인한 뒤 작성한다. 특히 Anthropic SDK의 클래스·빌더 이름은 추측하지 않는다.

## 폴더 구조

`~/Desktop/Dev/SubProject`는 사이드 프로젝트를 모아 두는 폴더이고, TechNod는 그 안의 `technod/`에서 진행한다. Claude Code도 `technod/`에서 실행한다.

```
technod/
├── CLAUDE.md
├── design/      디자인 시안 (수정 시 화면설계서와 맞춘다)
├── backend/     Spring Boot (com.technod)
└── frontend/    React (Vite)
```

## 명령어 (backend/)

| 목적 | 명령 |
|---|---|
| 빌드 + 테스트 + 커버리지 검사 | `./gradlew build` |
| 테스트만 | `./gradlew test` |
| 로컬 실행 (H2, 프로필 `local`이 기본) | `./gradlew bootRun` |
| 운영 프로필 실행 | `SPRING_PROFILES_ACTIVE=prod DB_URL=... DB_USERNAME=... DB_PASSWORD=... ./gradlew bootRun` |
| 커버리지 리포트 | `build/reports/jacoco/test/html/index.html` |

설정은 `application.yml`(공통, `technod.*` 결정값) / `application-local.yml`(H2, 콘솔 `/h2-console`) / `application-prod.yml`(RDS, 접속 정보는 환경 변수)로 나뉜다. 작업을 끝내면 `./gradlew build`가 통과하는지 확인한다.

## 백엔드 아키텍처 규칙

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

## 도메인 규칙과 결정 사항

바뀔 수 있는 숫자는 코드에 박지 말고 `application.yml`의 `technod.*` 설정값으로 둔다.

| 항목 | 값 | 설정 |
|---|---|---|
| 면접 스택 | Java, DB, Spring Boot, CS, OOP (스택별 20문항) | `stack` 테이블 |
| 오답 노트 | 질문별 **가장 최근** 풀이가 70점 미만인 질문. 다시 풀어 70점 이상이면 빠진다 | `technod.wrong-note.threshold=70` |
| 하루 채점 횟수 | 30회. 채점 **성공**만 센다. Asia/Seoul 자정 기준 | `technod.grading.daily-limit=30` |
| 답변 길이 | 1~3,000자 | DTO `@Size` |
| 닉네임 / 비밀번호 | 2~10자, 중복 허용 / 8자 이상, BCrypt | DTO 검증 |
| 프로필 사진 | JPG·PNG·WEBP, 5MB 이하, 매직 넘버로 형식 확인. DB에는 URL이 아닌 저장소 키 저장 | `member.profile_image_key` |
| JWT | access 1시간(응답 본문, 프론트는 메모리에만 보관) / refresh 14일(HttpOnly·Secure·SameSite=Strict 쿠키, Path=`/api/auth`, DB에 SHA-256 해시로 저장, 재발급마다 교체, 이미 교체된 토큰이 오면 그 회원 토큰 전부 삭제) | `technod.jwt.*` |

## DB 규칙

- 테이블 5개: `member`, `refresh_token`, `stack`, `question`, `attempt`. 통계 전용 테이블은 만들지 않고 `attempt`를 집계한다.
- 이름은 snake_case 단수형. 모든 테이블에 `created_at`, 수정되는 테이블에만 `updated_at`(`BaseTimeEntity`). `attempt`는 수정하지 않으므로 `updated_at`이 없다.
- FK에 `ON DELETE CASCADE`를 쓰지 않는다. 함께 지울 것은 코드(이벤트 리스너)에서 지운다.
- 질문은 삭제하지 않고 `active=false`로 숨긴다.
- enum은 `@Enumerated(EnumType.STRING)`.
- 인덱스: `attempt(member_id, created_at)`, `attempt(member_id, question_id, created_at)`, `question(stack_id, active)`, `refresh_token(member_id)`.

## API 규칙

- 모든 경로는 `/api` 아래, URL은 복수형 kebab-case, JSON 필드는 camelCase, 시간은 `+09:00` 오프셋을 포함한 ISO-8601.
- 인증 없이 열린 API: 회원가입, 로그인, 토큰 재발급, 스택 목록. 나머지는 모두 access token 필요.
- 오류 응답은 항상 `{ "code": "...", "message": "..." }`. 코드·HTTP 상태·한국어 화면 문구는 `ErrorCode` enum 한곳에 둔다. 입력 검증 오류는 `errors` 배열로 필드별 사유를 함께 보낸다.
- 남의 리소스 요청은 403이 아니라 404로 응답한다. 로그인 실패는 이메일·비밀번호 중 무엇이 틀렸는지 구분하지 않는다.
- 질문 응답 DTO에는 `gradingCriteria`, `modelAnswer` 필드를 **두지 않는다**. 모범 답안은 채점 결과 응답에서 처음 내려간다.
- 목록은 `?page=&size=`, 응답은 `{ content, page, size, hasNext }`.
- 엔드포인트 목록과 요청·응답 예시는 REST API 문서를 따른다.

## AI 채점 규칙

- 답변 하나당 Messages API 1회 호출. 에이전트·도구 호출은 쓰지 않는다.
- 모델 `claude-opus-5-5`, effort `medium`, `max_tokens` 16000, 타임아웃 60초. 모두 `technod.grading.*` 설정값이다. 모델은 사용자의 결정 없이 바꾸지 않는다.
- 응답은 구조화된 출력(`GradingOutput` record: score, summary, strengths, improvements, followUpQuestion)으로 받는다. 스키마가 형식을 보장해도 값 범위는 `GradingResultParser`가 다시 검사한다.
- 거절 대비로 서버 쪽 `fallbacks: "default"`(베타 `server-side-fallback-2026-07-01`)를 켠다. `stop_reason`을 확인한 뒤에 내용을 읽는다.
- system 프롬프트(루브릭: 정확성 40 / 핵심 개념 35 / 구조·구체성 25)는 고정하고 `cache_control`로 캐시한다. 질문·채점 기준·답변은 user 메시지에 태그로 감싸 넣고, 답변 속 태그 문자열은 이스케이프한다. 프롬프트 원문은 채점 설계 문서에 있다.
- 실패 처리: 429·5xx·연결 오류는 SDK 기본 재시도(2회) 후 실패, 거절·타임아웃은 바로 실패, 응답 잘림(`max_tokens`)·값 검증 실패는 `RetryingAnswerGrader`가 1회 재시도. 최종 실패는 `GRADING_FAILED`(503)이며 풀이를 저장하지 않는다.
- API 키는 환경 변수 `ANTHROPIC_API_KEY`로만 받는다. 설정 파일·저장소·로그에 키를 남기지 않는다.
- Claude 호출 트랜잭션: 외부 호출 중에는 DB 트랜잭션을 잡지 않고, 결과 저장 구간에만 트랜잭션을 건다.

## 테스트 규칙

- 테스트에서 실제 Claude API를 호출하지 않는다. 서비스 테스트는 `FakeAnswerGrader`를 쓴다.
- 도메인은 순수 단위 테스트, 서비스는 단위 테스트, 리포지토리는 `@DataJpaTest`, 컨트롤러는 `@WebMvcTest`.
- `AnswerGraderContractTest`(추상 테스트 클래스)로 모든 `AnswerGrader` 구현체의 계약을 검증한다.
- ArchUnit으로 위 의존 규칙(계층 방향, 패키지 순환 금지)을 검증한다.
- 커버리지: JaCoCo로 `domain`·`service` 라인 80% 이상. 설정·DTO는 측정에서 제외한다.
- 채점 품질 평가 세트(`src/test/resources/grading-eval/`)는 비용이 드는 수동 검증이라 일반 빌드·CI에서 돌리지 않는다.

## 프론트엔드 규칙

- 폴더: `src/app`(라우터, 로그인 상태), `src/shared`(api, ui, lib), `src/features/{auth,practice,history,mypage}`. 여러 기능이 함께 쓰는 것만 `shared`로 올린다.
- axios 인터셉터 한곳에서 `TOKEN_EXPIRED` → 재발급 → 원래 요청 재시도를 처리한다. 동시에 여러 401이 와도 재발급은 한 번만 한다. 앱 시작 시 재발급을 한 번 불러 로그인 상태를 복구한다.
- 로그인 만료로 화면을 옮겨도 작성 중인 답변은 sessionStorage에 보관해 잃지 않는다.
- 디자인은 `design/prototype.html`을 따른다: 흰 바탕, 포인트 색 초록 `#1A7F47` 하나, 오류만 빨강 `#B93A2A`, IBM Plex Sans KR, 본문 폭 720px 왼쪽 정렬, 헤더는 전체 폭. 꾸밈용 장식(흘러가는 문구, 가짜 통계 등)을 넣지 않는다.
- 화면 문구는 한국어 해요체. 오류 문구는 무엇이 잘못됐고 어떻게 하면 되는지 말한다.

## 작업 방식

- 작업 단위는 WBS 번호(3.x 환경 구성 → 4.x 백엔드 → 5.x 프론트엔드 → 6.x 테스트 → 7.x 배포)를 따른다. 작업을 시작하고 끝낼 때 WBS의 상태 열을 직접 갱신한다(위 "문서 동기화").
- 범위 밖 기능(꼬리 질문 이어 답하기, 난이도 필터, AI 질문 생성, 소셜 로그인)은 확장 단계라 MVP에서 구현하지 않는다.
- 기능을 하나 끝낼 때마다 의존 방향, 중복, 책임 분리를 점검한다(WBS 6.4).
- 브라우저 작업은 Chrome의 inu 프로필(inu9947@gmail.com)로 한다.
- 아직 정하지 않은 것: 채점 응답 시간 목표(NFR-07, 실측 후 결정).

## Git 규칙 (GitHub Flow + 이슈)

- 저장소: [innoo47/technod](https://github.com/innoo47/technod) (공개). 루트(`technod/`)가 저장소 루트다.
- 모든 작업은 GitHub 이슈에서 시작한다. WBS 항목 하나가 이슈 하나다(제목 `[WBS 4.1] ...`, 라벨·마일스톤은 단계 이름). 이슈 본문에 할 일 체크리스트, 관련 FR/NFR, 화면, 참고 문서, 브랜치 이름이 있다.
- WBS에 없는 작업(버그, 문서 정리 등)도 먼저 이슈를 만든다. WBS에 새 항목이 생기면 시트 WBS 탭에 행을 추가하고 이슈를 만들어 이슈 열에 번호를 적는다.
- `main`은 항상 빌드가 통과하는 상태로 둔다. `main`에 직접 커밋하지 않는다.
- 브랜치: `{type}/{이슈번호}-{WBS번호}-{짧은-이름}` (예: `feat/2-4.1-member-auth`). 이슈 본문의 브랜치 이름을 그대로 쓴다.
- 커밋 메시지: Conventional Commits 형식에 한국어 설명과 이슈 번호. `feat: 회원가입 API 추가 (#2)`. type은 `feat`, `fix`, `refactor`, `test`, `docs`, `chore`.
- 작업을 시작하면 WBS 상태를 "진행 중"으로 바꾼다. 작업이 끝나면 PR을 만든다. PR 본문은 `.github/pull_request_template.md`를 따르고 `Closes #이슈번호`로 이슈를 연결한다. 이슈 체크리스트를 확인해 끝낸 항목에 체크한다.
- 병합은 사용자가 한다. 병합되면 이슈가 닫히고, WBS 상태를 "완료"로 바꾼다. 관련 요구사항이 모두 구현되면 요구사항 탭 상태도 바꾼다.
- 비밀값(API 키, DB 비밀번호, `.env`)은 커밋하지 않는다.
